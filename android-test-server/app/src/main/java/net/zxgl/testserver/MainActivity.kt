package net.zxgl.testserver

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import org.json.JSONObject
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.net.NetworkInterface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    companion object { private const val MAX_RESOURCE_TEST_BYTES = 64L * 1024L * 1024L }
    private val REQUEST_PICK_DB_EXPORT_DIR = 39034
    private lateinit var status: TextView
    private lateinit var details: TextView
    private lateinit var timeView: TextView
    private lateinit var logView: TextView
    private lateinit var databaseSummary: TextView
    private lateinit var backupStatus: TextView
    private lateinit var testResultView: TextView
    private lateinit var storagePathsView: TextView
    private lateinit var characterNameInput: EditText
    private lateinit var characterList: LinearLayout
    private lateinit var testEndpointsButton: Button
    private lateinit var startServerButton: Button
    private lateinit var stopServerButton: Button
    private var isTestingEndpoints = false
    private var startRequestPending = false
    private var startRequestAtMs = 0L
    private lateinit var databaseRefreshButton: Button
    private lateinit var createCharacterButton: Button
    private lateinit var refreshCharactersButton: Button
    private var lastRenderedServerState: String = ""
    private val handler = Handler(Looper.getMainLooper())
    private val logRefresh = object : Runnable {
        override fun run() {
            refreshLogs()
            handler.postDelayed(this, 1500)
        }
    }
    private val clockRefresh = object : Runnable {
        override fun run() {
            refreshStatus()
            refreshClockAndUptime()
            handler.postDelayed(this, 500)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ServerLog.init(applicationContext)
        BackupScheduler.scheduleNext(applicationContext)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 28, 24, 24)
        }
        content.addView(TextView(this).apply { text = "诛仙归来 · 手机测试服务端"; textSize = 23f })
        content.addView(TextView(this).apply { text = "APP 版本：${BuildConfig.VERSION_NAME}    协议版本：1"; textSize = 14f })
        status = TextView(this).apply { textSize = 18f; setPadding(0, 22, 0, 8) }
        timeView = TextView(this).apply {
            textSize = 15f
            setPadding(0, 4, 0, 10)
        }
        details = TextView(this).apply {
            textSize = 14f
            text = "启动后可测试本机接口。当前是模拟服务端，不会连接或修改官方服务器。"
            setPadding(0, 8, 0, 16)
        }
        content.addView(status)
        content.addView(timeView)
        content.addView(details)
        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            startServerButton = Button(this@MainActivity).apply { text = "启动"; setOnClickListener { startServer() } }
            stopServerButton = Button(this@MainActivity).apply { text = "停止"; setOnClickListener { stopServer() } }
            addView(startServerButton, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = 6 })
            addView(stopServerButton, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = 6 })
        })
        testEndpointsButton = Button(this).apply { text = "测试接口"; setOnClickListener { testEndpoints() } }
        content.addView(testEndpointsButton)
        content.addView(TextView(this).apply { text = "数据与备份"; textSize = 18f; setPadding(0, 20, 0, 6) })
        content.addView(TextView(this).apply {
            text = "默认使用 APP 内置备份目录，无需系统文件夹选择器；每天凌晨 03:00 自动备份。"
            textSize = 13f
        })
        // 备份默认保存在 APP 内置目录，不依赖 Android 系统文件夹选择器。
        content.addView(TextView(this).apply {
            text = "本地数据库"
            textSize = 18f
            setPadding(0, 20, 0, 6)
        })
        databaseSummary = TextView(this).apply {
            textSize = 14f
            setPadding(12, 10, 12, 10)
            background = roundedPanel()
        }
        content.addView(databaseSummary)
        backupStatus = TextView(this).apply {
            textSize = 13f
            setPadding(12, 10, 12, 10)
            background = roundedPanel()
            text = "备份状态：${DatabaseBackup.getLastBackupText(applicationContext)}"
        }
        content.addView(backupStatus)
        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(Button(this@MainActivity).apply { text = "备份"; setOnClickListener { runManualBackup() } },
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = 3 })
            addView(Button(this@MainActivity).apply { text = "恢复"; setOnClickListener { showInternalBackupPicker() } },
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = 3; marginEnd = 3 })
            addView(Button(this@MainActivity).apply { text = "刷新"; setOnClickListener {
                refreshDatabaseSummary(); refreshBackupStatus()
                ServerLog.add(applicationContext, "用户刷新数据库与备份状态"); refreshLogs()
            } }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = 3; marginEnd = 3 })
            addView(Button(this@MainActivity).apply {
                text = "选择导出目录"
                setOnClickListener {
                    startActivityForResult(AppFileManager.directoryPickerIntent(this@MainActivity), REQUEST_PICK_DB_EXPORT_DIR)
                }
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = 3; marginEnd = 3 })
            addView(Button(this@MainActivity).apply {
                text = "导出"
                setOnClickListener { runExportBackup() }
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = 3 })
        })
        storagePathsView = TextView(this).apply { textSize = 12f; setPadding(14, 12, 14, 12); background = roundedPanel() }
        content.addView(storagePathsView)
        content.addView(Button(this).apply {
            text = "资源更新管理"
            setOnClickListener { startActivity(Intent(this@MainActivity, ResourceManagerActivity::class.java)) }
        })
        databaseRefreshButton = Button(this).apply {
            text = "刷新数据库状态"
            setOnClickListener { refreshDatabaseSummary() }
        }
        content.addView(TextView(this).apply {
            text = "角色数据库管理"
            textSize = 18f
            setPadding(0, 18, 0, 6)
        })
        characterNameInput = EditText(this).apply {
            hint = "输入测试角色名称（最多24个字符）"
            setSingleLine(true)
        }
        content.addView(characterNameInput)
        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            createCharacterButton = Button(this@MainActivity).apply {
                text = "创建角色"; setOnClickListener { createTestCharacter() }
            }
            refreshCharactersButton = Button(this@MainActivity).apply {
                text = "刷新角色"; setOnClickListener {
                    ServerLog.add(applicationContext, "用户手动刷新角色列表")
                    refreshCharacterList(); refreshLogs()
                }
            }
            addView(createCharacterButton, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = 6 })
            addView(refreshCharactersButton, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = 6 })
        })
        characterList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 4, 0, 8)
        }
        content.addView(characterList)
        content.addView(TextView(this).apply {
            text = "运行日志（保留最近 500 条）"
            textSize = 18f
            setPadding(0, 20, 0, 8)
        })
        val logScroll = ScrollView(this).apply {
            isFillViewport = true
            addView(TextView(this@MainActivity).also {
                logView = it
                it.textSize = 12f
                it.typeface = android.graphics.Typeface.MONOSPACE
                it.setTextIsSelectable(true)
                it.setPadding(10, 10, 10, 10)
            })
        }
        content.addView(logScroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, (220 * resources.displayMetrics.density).toInt()
        ))
        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(Button(this@MainActivity).apply {
                text = "清空日志"
                setOnClickListener {
                    ServerLog.add(applicationContext, "用户清空运行日志")
                    ServerLog.clear(applicationContext)
                    ServerLog.add(applicationContext, "运行日志已清空")
                    refreshLogs()
                }
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(Button(this@MainActivity).apply {
                text = "复制日志"
                setOnClickListener {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("运行日志", ServerLog.getText(applicationContext)))
                    ServerLog.add(applicationContext, "用户复制运行日志到剪贴板")
                    refreshLogs()
                }
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        })
        setContentView(ScrollView(this).apply { addView(content) })
        refreshStatus()
        refreshClockAndUptime()
        refreshDatabaseSummary()
        refreshCharacterList()
        refreshLogs()
        refreshBackupStatus()
        refreshStoragePaths()
        ServerLog.add(applicationContext, "APP 页面已打开，版本 ${BuildConfig.VERSION_NAME}")
        val now = java.util.Calendar.getInstance()
        if (now.get(java.util.Calendar.HOUR_OF_DAY) >= 3) {
            Thread {
                val result = DatabaseBackup.backupIfDue(applicationContext)
                ServerLog.add(applicationContext, "启动补做数据库备份：$result")
                runOnUiThread { refreshBackupStatus() }
            }.start()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_PICK_DB_EXPORT_DIR || resultCode != RESULT_OK) return
        val directory = data?.getStringExtra(AppFileManager.EXTRA_SELECTED_DIRECTORY)
        if (directory.isNullOrBlank()) {
            Toast.makeText(this, "没有收到有效的导出目录", Toast.LENGTH_LONG).show()
            return
        }
        try {
            DatabaseBackup.setExportDirectory(applicationContext, java.io.File(directory))
            val message = "数据库导出目录已设置：${DatabaseBackup.getExportDirectoryPath(applicationContext)}"
            ServerLog.add(applicationContext, message)
            Toast.makeText(this, "导出目录设置成功", Toast.LENGTH_LONG).show()
            refreshStoragePaths()
            refreshLogs()
        } catch (e: Exception) {
            Toast.makeText(this, "设置导出目录失败：${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun runManualBackup() {
        ServerLog.add(applicationContext, "用户发起手动数据库备份")
        backupStatus.text = "备份状态：正在备份…"
        Thread {
            val result = DatabaseBackup.backupIfDue(applicationContext, force = true)
            ServerLog.add(applicationContext, "手动数据库备份：$result")
            runOnUiThread {
                refreshBackupStatus()
                Toast.makeText(this, result, Toast.LENGTH_LONG).show()
                refreshLogs()
            }
        }.start()
    }

    private fun runExportBackup() {
        if (DatabaseBackup.getExportDirectoryPath(applicationContext).isNullOrBlank()) {
            Toast.makeText(this, "请先点击“选择导出目录”", Toast.LENGTH_LONG).show()
            return
        }
        backupStatus.text = "数据库备份：正在导出…"
        Thread {
            val result = DatabaseBackup.exportLatestBackup(applicationContext)
            ServerLog.add(applicationContext, result)
            runOnUiThread {
                refreshBackupStatus()
                Toast.makeText(this, result, Toast.LENGTH_LONG).show()
                refreshLogs()
            }
        }.start()
    }

    private fun showInternalBackupPicker() {
        if (TestServerService.isRunning || TestServerService.serverState != "STOPPED") {
            Toast.makeText(this, "请先停止测试服务端，再恢复数据库", Toast.LENGTH_LONG).show()
            return
        }
        val backups = DatabaseBackup.listInternalBackups(applicationContext)
        if (backups.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("没有可恢复的备份")
                .setMessage("内置备份目录中暂时没有备份文件。请先点击“备份”。\n\n目录：${DatabaseBackup.getInternalBackupPathText(applicationContext)}")
                .setPositiveButton("知道了", null)
                .show()
            return
        }
        val labels = backups.map { file ->
            val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(file.lastModified()))
            "$time  (${file.length() / 1024} KB)"
        }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("选择要恢复的备份")
            .setItems(labels) { _, which ->
                val selected = backups[which]
                AlertDialog.Builder(this)
                    .setTitle("确认恢复数据库")
                    .setMessage("将从以下备份恢复，并替换当前角色数据库：\n${selected.name}\n\n恢复前会先在内置目录创建当前数据库保护备份。")
                    .setNegativeButton("取消", null)
                    .setPositiveButton("确认恢复") { _, _ -> runRestoreFile(selected) }
                    .show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showBackupDirectoryInfo() {
        val path = DatabaseBackup.getInternalBackupPathText(applicationContext)
        AlertDialog.Builder(this)
            .setTitle("APP 内置备份目录")
            .setMessage("$path\n\n备份保存在 APP 专属目录中，不需要额外存储权限。卸载 APP 或清除 APP 数据会删除该目录，请定期另行复制重要备份。")
            .setPositiveButton("知道了", null)
            .show()
    }

    private fun runRestoreFile(file: java.io.File) {
        ServerLog.add(applicationContext, "用户选择内置数据库备份：${file.name}")
        backupStatus.text = "恢复状态：正在校验备份并恢复…"
        Thread {
            val result = DatabaseBackup.restoreFromFile(applicationContext, file)
            runOnUiThread {
                refreshBackupStatus()
                Toast.makeText(this, result, Toast.LENGTH_LONG).show()
                ServerLog.add(applicationContext, result)
                refreshLogs()
                if (result.startsWith("数据库恢复成功")) {
                    databaseSummary.text = "数据库已恢复。启动测试服务端后可查看角色数据。"
                }
            }
        }.start()
    }

    private fun refreshBackupStatus() {
        if (!::backupStatus.isInitialized) return
        val count = DatabaseBackup.listInternalBackups(applicationContext).size
        val exportPath = DatabaseBackup.getExportDirectoryPath(applicationContext) ?: "尚未设置"
        backupStatus.text = "自动备份：APP 内置目录（无需授权）\n现有备份：$count 个（最多保留 7 个）\n最近成功备份：${DatabaseBackup.getLastBackupText(applicationContext)}\n自动备份时间：每天凌晨 03:00\n外部导出目录：$exportPath"
        refreshStoragePaths()
    }

    private fun refreshStoragePaths() {
        if (!::storagePathsView.isInitialized) return
        val exportPath = DatabaseBackup.getExportDirectoryPath(applicationContext) ?: "尚未设置"
        val resourcePath = ResourceCatalog.rootPath(applicationContext)?.absolutePath ?: "尚未设置"
        storagePathsView.text = "内置备份目录：${DatabaseBackup.getInternalBackupPathText(applicationContext)}\n数据库导出目录：$exportPath\n资源目录：$resourcePath\n备份目录无需额外授权；卸载 APP 或清除数据会删除内置备份。\n数据库文件：${getDatabasePath("zx-test-server.db").absolutePath}\n日志目录：${ServerLog.getDirectoryPath(applicationContext)}\n当前日志文件：${ServerLog.getCurrentFilePath(applicationContext)}"
    }

    private fun roundedPanel(): GradientDrawable = GradientDrawable().apply {
        setColor(Color.rgb(245, 247, 250))
        cornerRadius = 14f * resources.displayMetrics.density
        setStroke((resources.displayMetrics.density).toInt().coerceAtLeast(1), Color.rgb(220, 225, 232))
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
        handler.removeCallbacks(logRefresh)
        handler.removeCallbacks(clockRefresh)
        handler.post(logRefresh)
        handler.post(clockRefresh)
    }

    override fun onPause() {
        handler.removeCallbacks(logRefresh)
        handler.removeCallbacks(clockRefresh)
        super.onPause()
    }

    private fun startServer() {
        val state = TestServerService.serverState
        if (state != "STOPPED" || TestServerService.isRunning || startRequestPending) {
            refreshStatus()
            return
        }
        startRequestPending = true
        startRequestAtMs = System.currentTimeMillis()
        startServerButton.isEnabled = false
        startServerButton.text = "启动中…"
        refreshStatus()
        try {
            val intent = Intent(this, TestServerService::class.java).setAction(TestServerService.ACTION_START)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
            ServerLog.add(applicationContext, "用户启动服务端，已锁定重复启动操作")
            details.text = "正在启动测试服务端，请稍候…"
        } catch (e: Exception) {
            startRequestPending = false
            ServerLog.add(applicationContext, "启动服务端请求失败：" + e.javaClass.simpleName)
            Toast.makeText(this, "启动失败：" + (e.message ?: e.javaClass.simpleName), Toast.LENGTH_LONG).show()
            refreshStatus()
        }
        refreshLogs()
    }
    private fun stopServer() {
        if (TestServerService.serverState == "STOPPED" || TestServerService.serverState == "STOPPING") {
            refreshStatus()
            return
        }
        stopServerButton.isEnabled = false
        stopServerButton.text = "停止中…"
        try {
            startService(Intent(this, TestServerService::class.java).setAction(TestServerService.ACTION_STOP))
            ServerLog.add(applicationContext, "用户停止服务端，已锁定重复停止操作")
        } catch (e: Exception) {
            ServerLog.add(applicationContext, "停止服务端请求失败：${e.javaClass.simpleName}")
        }
        refreshStatus()
        refreshLogs()
    }

    private fun refreshStatus() {
        when (TestServerService.serverState) {
            "STARTING" -> {
                status.text = "状态：正在启动…"
                details.text = "正在启动测试服务端，请稍候。"
            }
            "RUNNING" -> {
                status.text = "状态：后台运行中"
                details.text = "管理 HTTP：http://127.0.0.1:8787\n登录网关：http://127.0.0.1:19011\n游戏 TCP：127.0.0.1:19012\n局域网管理：http://${localIp()}:8787\n锁屏后仍会尽量保持运行。"
            }
            "STOPPING" -> {
                status.text = "状态：正在停止…"
                details.text = "正在关闭服务端，完成后将锁定接口和角色管理功能。"
            }
            else -> {
                status.text = "状态：已停止"
                details.text = "测试服务端已停止。接口测试和角色数据库管理已锁定；启动服务端后才能使用。"
            }
        }
        val currentState = TestServerService.serverState
        if (currentState != "STOPPED" || (startRequestPending && System.currentTimeMillis() - startRequestAtMs > 5000L)) startRequestPending = false
        val stateChanged = currentState != lastRenderedServerState
        lastRenderedServerState = currentState
        val running = currentState == "RUNNING" && TestServerService.isRunning
        if (::startServerButton.isInitialized) {
            startServerButton.isEnabled = currentState == "STOPPED" && !TestServerService.isRunning && !startRequestPending
            startServerButton.text = if (currentState == "STARTING") "启动中…" else "启动"
        }
        if (::stopServerButton.isInitialized) {
            stopServerButton.isEnabled = currentState == "STARTING" || running
            stopServerButton.text = if (currentState == "STOPPING") "停止中…" else "停止"
        }
        if (::testEndpointsButton.isInitialized) testEndpointsButton.isEnabled = running && !isTestingEndpoints
        if (::databaseRefreshButton.isInitialized) databaseRefreshButton.isEnabled = running
        if (::createCharacterButton.isInitialized) createCharacterButton.isEnabled = running
        if (::refreshCharactersButton.isInitialized) refreshCharactersButton.isEnabled = running
        if (::characterNameInput.isInitialized) characterNameInput.isEnabled = running
        if (::characterList.isInitialized) {
            for (i in 0 until characterList.childCount) {
                val row = characterList.getChildAt(i) as? LinearLayout ?: continue
                for (j in 0 until row.childCount) {
                    val child = row.getChildAt(j)
                    if (child is Button) child.isEnabled = running
                }
            }
        }
        if (!running && currentState == "STOPPED") {
            if (::databaseSummary.isInitialized) databaseSummary.text = "服务器已停止，数据库管理已锁定。启动服务器后可查看和管理数据。"
            if (stateChanged && ::characterList.isInitialized) {
                characterList.removeAllViews()
                characterList.addView(TextView(this).apply { text = "服务器已停止，角色列表暂不可用。" })
            }
        } else if (running && ::databaseSummary.isInitialized && databaseSummary.text.startsWith("服务器已停止")) {
            refreshDatabaseSummary()
            refreshCharacterList()
        }
    }

    private fun refreshClockAndUptime() {
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val uptime = if (TestServerService.isRunning && TestServerService.startedAtEpochMs > 0L) {
            formatDuration(System.currentTimeMillis() - TestServerService.startedAtEpochMs)
        } else "未运行"
        if (::timeView.isInitialized) {
            timeView.text = "手机当前时间：$now\n本次运行时长：$uptime"
        }
    }

    private fun formatDuration(durationMs: Long): String {
        val total = (durationMs.coerceAtLeast(0L) / 1000L)
        val days = total / 86400
        val hours = (total % 86400) / 3600
        val minutes = (total % 3600) / 60
        val seconds = total % 60
        return if (days > 0) "${days}天 ${hours}小时 ${minutes}分 ${seconds}秒"
        else String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun refreshDatabaseSummary() {
        if (!::databaseSummary.isInitialized) return
        if (!TestServerService.isRunning || TestServerService.serverState != "RUNNING") {
            databaseSummary.text = "服务器已停止，数据库管理已锁定。"
            return
        }
        try {
            val database = TestDatabase(applicationContext)
            databaseSummary.text = database.getStatsText()
            database.close()
            ServerLog.add(applicationContext, "数据库状态查询成功")
        } catch (e: Exception) {
            databaseSummary.text = "数据库读取失败：${e.javaClass.simpleName}"
            ServerLog.add(applicationContext, "数据库状态查询失败：${e.javaClass.simpleName}")
        }
    }

    private fun createTestCharacter() {
        if (!TestServerService.isRunning || TestServerService.serverState != "RUNNING") {
            refreshStatus()
            Toast.makeText(this, "请先启动测试服务端", Toast.LENGTH_SHORT).show()
            return
        }
        val name = characterNameInput.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(this, "请先输入角色名称", Toast.LENGTH_SHORT).show()
            return
        }
        val database = TestDatabase(applicationContext)
        try {
            database.createCharacter(JSONObject().put("name", name))
            ServerLog.add(applicationContext, "创建测试角色成功")
            characterNameInput.text.clear()
            Toast.makeText(this, "测试角色已保存到本地数据库", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            ServerLog.add(applicationContext, "创建测试角色失败：${e.javaClass.simpleName}")
            Toast.makeText(this, e.message ?: "创建角色失败", Toast.LENGTH_LONG).show()
        } finally {
            database.close()
        }
        refreshDatabaseSummary()
        refreshCharacterList()
    }

    private fun refreshCharacterList() {
        if (!::characterList.isInitialized) return
        if (!TestServerService.isRunning || TestServerService.serverState != "RUNNING") {
            characterList.removeAllViews()
            characterList.addView(TextView(this).apply { text = "服务器已停止，角色列表暂不可用。" })
            return
        }
        characterList.removeAllViews()
        val database = TestDatabase(applicationContext)
        try {
            val characters = database.getCharacters()
            ServerLog.add(applicationContext, "角色列表读取成功，角色数量：${characters.length()}")
            if (characters.length() == 0) {
                characterList.addView(TextView(this).apply { text = "暂无角色；可以创建一个测试角色。" })
            } else {
                for (i in 0 until characters.length()) {
                    val character = characters.getJSONObject(i)
                    val id = character.getString("id")
                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(14, 12, 14, 12)
                        background = roundedPanel()
                    }
                    val summary = TextView(this).apply {
                        text = "${character.optString("name")}  ·  Lv.${character.optInt("level")}\n职业：${character.optString("classId")}  地图：${character.optString("mapId")}"
                        textSize = 15f
                        setPadding(4, 4, 4, 8)
                    }
                    row.addView(summary, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
                    row.addView(Button(this).apply {
                        text = "删除角色"
                        isEnabled = TestServerService.isRunning && TestServerService.serverState == "RUNNING"
                        setOnClickListener {
                            if (!TestServerService.isRunning || TestServerService.serverState != "RUNNING") {
                                refreshStatus()
                                Toast.makeText(this@MainActivity, "请先启动测试服务端", Toast.LENGTH_SHORT).show()
                                return@setOnClickListener
                            }
                            val db = TestDatabase(applicationContext)
                            val deleted = db.deleteCharacter(id)
                            db.close()
                            ServerLog.add(applicationContext, if (deleted) "删除测试角色成功" else "删除测试角色失败：角色不存在")
                            refreshDatabaseSummary()
                            refreshCharacterList()
                            Toast.makeText(this@MainActivity, "角色已删除", Toast.LENGTH_SHORT).show()
                            refreshLogs()
                        }
                    })
                    characterList.addView(row, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                        bottomMargin = (8 * resources.displayMetrics.density).toInt()
                    })
                }
            }
        } catch (e: Exception) {
            ServerLog.add(applicationContext, "读取角色列表失败：${e.javaClass.simpleName}")
            characterList.addView(TextView(this).apply { text = "读取角色失败：${e.javaClass.simpleName}" })
        } finally {
            database.close()
        }
    }

    private fun refreshLogs() {
        if (::logView.isInitialized) logView.text = ServerLog.getText(applicationContext)
    }

    private fun testEndpoints() {
        if (isTestingEndpoints) return
        if (!TestServerService.isRunning || TestServerService.serverState != "RUNNING") {
            ServerLog.add(applicationContext, "接口测试未执行：服务端尚未启动")
            Toast.makeText(this, "请先启动服务端，再测试接口。", Toast.LENGTH_SHORT).show()
            refreshLogs()
            return
        }
        isTestingEndpoints = true
        testEndpointsButton.isEnabled = false
        testEndpointsButton.text = "测试中…"
        ServerLog.add(applicationContext, "开始执行 HTTP 接口连通性测试")
        Thread {
            val paths = listOf(
                "/health", "/api/version", "/api/zones", "/api/characters",
                "/api/database/status", "/resource/version", "/resource/filelist.txt"
            )
            val results = mutableListOf<String>()
            var manifestText: String? = null
            for (path in paths) {
                var connection: HttpURLConnection? = null
                val requestStartedAt = System.currentTimeMillis()
                try {
                    connection = (URL("http://127.0.0.1:8787$path").openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 3000
                        readTimeout = 10000
                    }
                    val code = connection.responseCode
                    val stream = if (code in 200..399) connection.inputStream else connection.errorStream
                    val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    if (path == "/resource/filelist.txt" && code in 200..299) manifestText = body
                    val elapsed = System.currentTimeMillis() - requestStartedAt
                    results.add("${if (code in 200..299) "成功" else "失败"}  GET $path  HTTP $code  耗时 $elapsed ms\n响应内容：${body.take(1200)}")
                    ServerLog.add(applicationContext, "接口测试 GET $path -> HTTP $code")
                } catch (e: Exception) {
                    results.add("失败  GET $path\n${e.javaClass.simpleName}: ${e.message ?: "连接错误"}")
                    ServerLog.add(applicationContext, "接口测试 GET $path 失败：${e.javaClass.simpleName}")
                } finally {
                    connection?.disconnect()
                }
            }

            val firstEntry = manifestText?.lineSequence()?.map { it.trim() }
                ?.firstOrNull { it.isNotEmpty() }
            if (manifestText == null) {
                results.add("资源文件下载测试：跳过（资源清单接口不可用）")
            } else if (firstEntry == null) {
                results.add("资源文件下载测试：跳过（资源清单为空，尚无可下载资源）")
            } else {
                try {
                    val fields = firstEntry.split('|')
                    require(fields.size == 4) { "清单第一条记录不是四字段格式" }
                    val relativePath = fields[0]
                    val expectedMd5 = fields[1].lowercase()
                    val expectedSize = fields[2].toLong()
                    require(expectedMd5.matches(Regex("[0-9a-f]{32}"))) { "清单 MD5 格式无效" }
                    require(expectedSize >= 0L) { "清单文件大小无效" }
                    require(!relativePath.startsWith("/") && !relativePath.contains('\\') &&
                        relativePath.split('/').none { it.isBlank() || it == "." || it == ".." }) {
                        "清单文件路径不安全"
                    }
                    if (expectedSize > MAX_RESOURCE_TEST_BYTES) {
                        results.add("资源文件下载测试：跳过（首个资源文件 ${expectedSize} 字节，超过 ${MAX_RESOURCE_TEST_BYTES} 字节测试上限）")
                    } else {
                        val encodedPath = relativePath.split('/').joinToString("/") {
                            URLEncoder.encode(it, "UTF-8").replace("+", "%20")
                        }
                        val url = URL("http://127.0.0.1:8787/resource/files/$encodedPath")
                        val connection = (url.openConnection() as HttpURLConnection).apply {
                            requestMethod = "GET"
                            connectTimeout = 5000
                            readTimeout = 15000
                        }
                        try {
                            val code = connection.responseCode
                            if (code != 200) {
                                results.add("资源文件下载测试：失败 HTTP $code\n路径：$relativePath")
                            } else {
                                val digest = MessageDigest.getInstance("MD5")
                                var actualSize = 0L
                                connection.inputStream.buffered().use { input ->
                                    val buffer = ByteArray(64 * 1024)
                                    while (true) {
                                        val count = input.read(buffer)
                                        if (count < 0) break
                                        actualSize += count
                                        digest.update(buffer, 0, count)
                                    }
                                }
                                val actualMd5 = digest.digest().joinToString("") { "%02x".format(it) }
                                val sizeOk = actualSize == expectedSize
                                val md5Ok = actualMd5 == expectedMd5
                                results.add(
                                    "资源文件下载测试：${if (sizeOk && md5Ok) "成功" else "失败"}\n" +
                                        "文件：$relativePath\n" +
                                        "HTTP：$code\n" +
                                        "大小：${actualSize} / ${expectedSize} 字节（${if (sizeOk) "一致" else "不一致"}）\n" +
                                        "MD5：${if (md5Ok) "一致" else "不一致"}"
                                )
                                ServerLog.add(applicationContext, "资源文件下载测试 $relativePath：${if (sizeOk && md5Ok) "通过" else "校验失败"}")
                            }
                        } finally {
                            connection.disconnect()
                        }
                    }
                } catch (e: Exception) {
                    results.add("资源文件下载测试：失败\n${e.javaClass.simpleName}: ${e.message ?: "未知错误"}")
                    ServerLog.add(applicationContext, "资源文件下载测试失败：${e.javaClass.simpleName}")
                }
            }

            val output = results.joinToString("\n\n")
            runOnUiThread {
                isTestingEndpoints = false
                testEndpointsButton.text = "测试接口"
                testEndpointsButton.isEnabled = TestServerService.isRunning && TestServerService.serverState == "RUNNING"
                val resultText = TextView(this).apply {
                    text = "接口测试完成（共 ${results.size} 项）\n\n$output"
                    textSize = 14f
                    setPadding(18, 12, 18, 12)
                    setTextIsSelectable(true)
                }
                val resultScroll = ScrollView(this).apply {
                    addView(resultText)
                    isFillViewport = true
                }
                AlertDialog.Builder(this)
                    .setTitle("接口测试结果")
                    .setView(resultScroll)
                    .setPositiveButton("关闭", null)
                    .show()
                refreshLogs()
            }
        }.start()
    }

    private fun localIp(): String = try {
        NetworkInterface.getNetworkInterfaces().toList()
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { !it.isLoopbackAddress && it.hostAddress?.contains(':') == false }
            ?.hostAddress ?: "未获取"
    } catch (_: Exception) { "未获取" }
}
