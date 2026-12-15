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
import org.json.JSONObject
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.net.NetworkInterface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var details: TextView
    private lateinit var timeView: TextView
    private lateinit var logView: TextView
    private lateinit var databaseSummary: TextView
    private lateinit var backupStatus: TextView
    private lateinit var testResultView: TextView
    private lateinit var storagePathsView: TextView
    private val REQUEST_BACKUP_FOLDER = 39032
    private val REQUEST_RESTORE_FILE = 39033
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
            addView(Button(this@MainActivity).apply { text = "目录"; setOnClickListener { showBackupDirectoryInfo() } },
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = 3 })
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
        if (requestCode == REQUEST_RESTORE_FILE && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                val flags = data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                contentResolver.takePersistableUriPermission(uri, flags)
            } catch (_: Exception) { }
            AlertDialog.Builder(this)
                .setTitle("确认恢复数据库")
                .setMessage("恢复会替换当前角色数据库。APP 会先自动备份当前数据库，校验备份文件后再恢复。确定继续吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("确认恢复") { _, _ -> runRestore(uri) }
                .show()
            return
        }
        if (requestCode == REQUEST_BACKUP_FOLDER && resultCode == RESULT_OK) {
            val uri = data?.data
            if (uri == null) {
                ServerLog.add(applicationContext, "文件夹选择结束，但系统没有返回目录 URI")
                Toast.makeText(this, "没有收到所选文件夹，请重新选择", Toast.LENGTH_LONG).show()
                refreshLogs()
                return
            }
            val requestedFlags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            try {
                val hasRead = requestedFlags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0
                val hasWrite = requestedFlags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION != 0
                require(hasRead && hasWrite) { "系统没有同时授予读取和写入权限。请在系统选择器中选中文件夹后，点击“使用此文件夹”并确认允许。" }
                contentResolver.takePersistableUriPermission(uri, requestedFlags)
                val persisted = contentResolver.persistedUriPermissions.any {
                    it.uri == uri && it.isReadPermission && it.isWritePermission
                }
                require(persisted) { "系统未保存长期读写授权，请重新选择文件夹并确认授权" }
                val accessCheck = DatabaseBackup.verifyFolderAccess(applicationContext, uri)
                require(accessCheck.startsWith("可读写")) { accessCheck }
                DatabaseBackup.saveTreeUri(applicationContext, uri)
                ServerLog.add(applicationContext, "已设置数据库自动备份文件夹：${DatabaseBackup.getFolderPathText(applicationContext)}；长期读写权限验证成功")
                Toast.makeText(this, "备份目录设置成功，长期读写权限已验证", Toast.LENGTH_LONG).show()
                refreshBackupStatus()
                refreshStoragePaths()
                BackupScheduler.scheduleNext(applicationContext)
            } catch (e: Exception) {
                ServerLog.add(applicationContext, "设置备份文件夹失败：${e.javaClass.simpleName}：${e.message ?: "无详细信息"}")
                Toast.makeText(this, "目录授权失败：${e.message}", Toast.LENGTH_LONG).show()
                refreshLogs()
            }
            return
        }
        if (requestCode == REQUEST_BACKUP_FOLDER && resultCode == RESULT_CANCELED) {
            ServerLog.add(applicationContext, "用户取消选择备份目录，原有目录设置未更改")
            Toast.makeText(this, "未选择备份目录，自动备份尚未启用", Toast.LENGTH_LONG).show()
            refreshLogs()
        }
    }

    private fun openRestorePicker() {
        if (TestServerService.isRunning || TestServerService.serverState != "STOPPED") {
            Toast.makeText(this, "请先停止测试服务端，再恢复数据库", Toast.LENGTH_LONG).show()
            return
        }
        val picker = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "application/zip"
            addCategory(Intent.CATEGORY_OPENABLE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        ServerLog.add(applicationContext, "用户打开数据库备份恢复文件选择器")
        startActivityForResult(picker, REQUEST_RESTORE_FILE)
    }

    private fun explainBackupFolderPermission() {
        AlertDialog.Builder(this)
            .setTitle("授权备份目录")
            .setMessage("下一步将打开 Android 系统文件夹选择器。\n\n1. 选择一个你能访问的普通文件夹（建议“内部存储/ Documents/ZXBackup”）。\n2. 点击“使用此文件夹”。\n3. 在系统确认窗口中点击“允许”。\n\n完成后，APP 才能在该目录创建、读取和管理每日备份文件。这里不会申请整个手机存储权限。请勿选择 Android/data、Android/obb 等系统限制目录。")
            .setNegativeButton("取消", null)
            .setPositiveButton("继续选择") { _, _ -> openBackupFolderPicker() }
            .show()
    }

    private fun openBackupFolderPicker() {
        try {
            // Ask the Android DocumentsUI provider to open directly at the existing
            // primary-storage Documents directory instead of its empty "Recent" view.
            val documentsUri = android.provider.DocumentsContract.buildTreeDocumentUri(
                "com.android.externalstorage.documents",
                "primary:Documents"
            )
            val picker = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI, documentsUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            ServerLog.add(applicationContext, "正在打开系统备份文件夹选择器，初始位置设为手机内部存储/Documents")
            startActivityForResult(picker, REQUEST_BACKUP_FOLDER)
        } catch (e: Exception) {
            ServerLog.add(applicationContext, "无法打开备份文件夹选择器：${e.javaClass.simpleName}：${e.message ?: "无详细信息"}")
            Toast.makeText(this, "无法打开系统文件夹选择器：${e.message ?: e.javaClass.simpleName}", Toast.LENGTH_LONG).show()
            refreshLogs()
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

    private fun runRestore(uri: android.net.Uri) {
        ServerLog.add(applicationContext, "用户选择数据库备份恢复操作")
        backupStatus.text = "恢复状态：正在校验备份并恢复…"
        Thread {
            val result = DatabaseBackup.restoreFrom(applicationContext, uri)
            runOnUiThread {
                refreshBackupStatus()
                Toast.makeText(this, result, Toast.LENGTH_LONG).show()
                ServerLog.add(applicationContext, result)
                refreshLogs()
                if (result.startsWith("数据库恢复成功")) {
                    databaseSummary.text = "数据库已恢复。启动测试服务端后可查看角色数据。"
                }
                try {
                    contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) { }
            }
        }.start()
    }

    private fun refreshBackupStatus() {
        if (!::backupStatus.isInitialized) return
        val count = DatabaseBackup.listInternalBackups(applicationContext).size
        backupStatus.text = "自动备份：APP 内置目录（无需授权）\n现有备份：$count 个（最多保留 7 个）\n最近成功备份：${DatabaseBackup.getLastBackupText(applicationContext)}\n自动备份时间：每天凌晨 03:00"
        refreshStoragePaths()
    }

    private fun refreshStoragePaths() {
        if (!::storagePathsView.isInitialized) return
        storagePathsView.text = "内置备份目录：${DatabaseBackup.getInternalBackupPathText(applicationContext)}\n备份目录无需额外授权；卸载 APP 或清除数据会删除备份。\n数据库文件：${getDatabasePath("zx-test-server.db").absolutePath}\n日志目录：${ServerLog.getDirectoryPath(applicationContext)}\n当前日志文件：${ServerLog.getCurrentFilePath(applicationContext)}"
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
                details.text = "本机地址：http://127.0.0.1:8787\n局域网地址：http://${localIp()}:8787\n锁屏后仍会尽量保持运行。"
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
            val paths = listOf("/health", "/api/version", "/api/zones", "/api/characters", "/api/database/status")
            val results = mutableListOf<String>()
            for (path in paths) {
                var connection: HttpURLConnection? = null
                val requestStartedAt = System.currentTimeMillis()
                try {
                    connection = (URL("http://127.0.0.1:8787$path").openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 3000
                        readTimeout = 3000
                    }
                    val code = connection.responseCode
                    val stream = if (code in 200..399) connection.inputStream else connection.errorStream
                    val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    val elapsed = System.currentTimeMillis() - requestStartedAt
                    results.add("${if (code in 200..299) "成功" else "失败"}  GET $path  HTTP $code  耗时 $elapsed ms\n响应内容：$body")
                    ServerLog.add(applicationContext, "接口测试 GET $path -> HTTP $code")
                } catch (e: Exception) {
                    results.add("失败  GET $path\n${e.javaClass.simpleName}: ${e.message ?: "连接错误"}")
                    ServerLog.add(applicationContext, "接口测试 GET $path 失败：${e.javaClass.simpleName}")
                } finally {
                    connection?.disconnect()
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
