package net.zxgl.testserver

import android.app.Activity
import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.net.HttpURLConnection
import java.net.URL
import java.net.NetworkInterface
import java.net.Inet4Address
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Home screen refreshed for the manual-start, resource-only server.
class MainActivity : Activity() {
    private lateinit var statusView: TextView
    private lateinit var logView: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private val handler = Handler(Looper.getMainLooper())
    private val refreshTask = object : Runnable {
        override fun run() {
            refreshStatus()
            refreshLog()
            handler.postDelayed(this, 1500)
        }
    }

    private val ink = Color.rgb(35, 42, 54)
    private val muted = Color.rgb(112, 120, 132)
    private val page = Color.rgb(246, 247, 250)
    private val panel = Color.WHITE
    private val accent = Color.rgb(42, 145, 132)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ServerLog.init(applicationContext)
        window.statusBarColor = page
        window.navigationBarColor = page
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(26))
            setBackgroundColor(page)
        }

        content.addView(TextView(this).apply {
            text = "诛仙归来本地服务端"
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ink)
        })
        content.addView(TextView(this).apply {
            text = "诛仙归来 · 本地登录与协议测试服务"
            textSize = 14f
            setTextColor(muted)
            setPadding(0, dp(5), 0, dp(20))
        })

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = rounded(panel, 16)
        }
        statusCard.addView(TextView(this).apply {
            text = "服务状态"
            textSize = 13f
            setTextColor(muted)
        })
        statusView = TextView(this).apply {
            textSize = 15f
            setTextColor(ink)
            setPadding(0, dp(8), 0, 0)
        }
        statusCard.addView(statusView)
        content.addView(statusCard, matchWrap())
        addGap(content, 16)

        startButton = actionButton("启动服务", accent, Color.WHITE) { startServer() }
        stopButton = actionButton("停止服务", Color.rgb(232, 235, 239), muted) { stopServer() }
        content.addView(startButton, matchWrap())
        addGap(content, 10)
        content.addView(stopButton, matchWrap())
        addGap(content, 18)

        sectionLabel(content, "资源与连接")
        content.addView(actionButton("更新文件设置", Color.rgb(220, 224, 223), ink) {
            startActivity(Intent(this, ResourceManagerActivity::class.java))
        }, matchWrap())
        addGap(content, 10)
        content.addView(actionButton("🎁  礼包码管理", Color.rgb(226, 242, 238), accent) {
            startActivity(Intent(this, GiftCodeManagerActivity::class.java))
        }, matchWrap())
        addGap(content, 10)
        content.addView(actionButton("🗄  数据库管理", Color.rgb(232, 238, 247), ink) {
            startActivity(Intent(this, DatabaseManagerActivity::class.java))
        }, matchWrap())
        addGap(content, 10)
        content.addView(actionButton("👤  账号与角色管理", Color.rgb(235, 239, 248), ink) {
            startActivity(Intent(this, AccountRoleManagerActivity::class.java))
        }, matchWrap())
        addGap(content, 10)
        content.addView(actionButton("🌐  玩家账号注册网页", Color.rgb(226, 242, 238), accent) {
            if (!TestServerService.isRunning) {
                Toast.makeText(this, "请先启动服务，再打开注册网页", Toast.LENGTH_LONG).show()
            } else {
                val host = localIpv4Address() ?: "127.0.0.1"
                val registerUrl = "http://$host:8787/register"
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("玩家账号注册地址", registerUrl))
                Toast.makeText(this, "注册网页地址已复制：$registerUrl", Toast.LENGTH_LONG).show()
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(registerUrl)))
            }
        }, matchWrap())
        addGap(content, 14)
        val note = TextView(this).apply {
            text = "HTTP 资源服务  http://127.0.0.1:8787\n登录网关端口 19011（适配客户端本地 /login 等路径）\nTCP 游戏协议测试端口 19012（登录与角色初始化测试）\n尚未实现完整场景与游戏逻辑。手机重启后需手动启动服务。"
            textSize = 12f
            setTextColor(muted)
            setPadding(dp(4), dp(4), dp(4), dp(8))
        }
        content.addView(note)

        val logHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        logHeader.addView(TextView(this).apply {
            text = "运行日志"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ink)
        }, LinearLayout.LayoutParams(0, dp(42), 1f))
        logHeader.addView(TextView(this).apply {
            text = "复制日志"
            textSize = 13f
            setTextColor(accent)
            setPadding(dp(12), dp(8), dp(4), dp(8))
            setOnClickListener { copyLogs() }
        })
        logHeader.addView(TextView(this).apply {
            text = "导出完整日志"
            textSize = 13f
            setTextColor(accent)
            setPadding(dp(10), dp(8), dp(4), dp(8))
            setOnClickListener { exportLogs() }
        })
        logHeader.addView(TextView(this).apply {
            text = "清空"
            textSize = 13f
            setTextColor(accent)
            setPadding(dp(12), dp(8), dp(4), dp(8))
            setOnClickListener { ServerLog.clear(applicationContext); refreshLog() }
        })
        content.addView(logHeader)
        logView = TextView(this).apply {
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.rgb(66, 74, 86))
            setTextIsSelectable(true)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = rounded(panel, 12)
            minHeight = dp(110)
        }
        content.addView(logView, matchWrap())

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(page)
            addView(content)
        })
        refreshStatus()
        refreshLog()
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(refreshTask)
        handler.post(refreshTask)
    }

    override fun onPause() {
        handler.removeCallbacks(refreshTask)
        super.onPause()
    }

    private fun startServer() {
        val intent = Intent(this, TestServerService::class.java).setAction(TestServerService.ACTION_START)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
            Toast.makeText(this, "已发送启动命令", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "启动失败：${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun stopServer() {
        startService(Intent(this, TestServerService::class.java).setAction(TestServerService.ACTION_STOP))
        Toast.makeText(this, "已发送停止命令", Toast.LENGTH_SHORT).show()
    }

    private fun requestStorageAccess() {
        if (Build.VERSION.SDK_INT >= 30 && !android.os.Environment.isExternalStorageManager()) {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:$packageName")))
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        } else {
            Toast.makeText(this, "文件访问权限已具备或无需额外授权", Toast.LENGTH_SHORT).show()
        }
    }

    private fun testEndpoints() {
        Thread {
            val paths = listOf("/", "/health", "/game/getVersion")
            val results = paths.map { path ->
                try {
                    val connection = URL("http://127.0.0.1:8787$path").openConnection() as HttpURLConnection
                    connection.connectTimeout = 3000
                    connection.readTimeout = 3000
                    val code = connection.responseCode
                    val body = (if (code < 400) connection.inputStream else connection.errorStream)
                        ?.bufferedReader()?.use { it.readText() }.orEmpty()
                    connection.disconnect()
                    "$path -> $code $body"
                } catch (e: Exception) {
                    "$path -> 失败：${e.message}"
                }
            }
            ServerLog.add(applicationContext, "接口测试：${results.joinToString(" ; ")}")
            runOnUiThread {
                Toast.makeText(this, results.joinToString("\n"), Toast.LENGTH_LONG).show()
                refreshLog()
            }
        }.start()
    }

    private fun refreshStatus() {
        val running = TestServerService.isRunning
        val root = ResourceCatalog.rootPath(this)?.absolutePath ?: "尚未设置"
        val systemTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val startedAt = TestServerService.startedAtEpochMs
        val runningFor = if (running && startedAt > 0L) formatDuration(System.currentTimeMillis() - startedAt) else "--"
        statusView.text = if (running) {
            "● 运行中\n运行时间：" + runningFor + "\n系统时间：" + systemTime + "\nhttp://127.0.0.1:8787/\n资源目录：" + root
        } else {
            "○ 未启动\n运行时间：--\n系统时间：" + systemTime + "\n设置好资源目录后，点击下方“启动服务”。\n资源目录：" + root
        }
        statusView.setTextColor(if (running) accent else ink)
        startButton.isEnabled = !running
        startButton.alpha = if (running) 0.55f else 1f
        stopButton.isEnabled = running
        stopButton.alpha = if (running) 1f else 0.65f
    }

    private fun localIpv4Address(): String? {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
            while (interfaces.hasMoreElements()) {
                val network = interfaces.nextElement()
                val addresses = network.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (address is Inet4Address && !address.isLoopbackAddress && address.isSiteLocalAddress) {
                        return address.hostAddress
                    }
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun exportLogs() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/plain"
            putExtra(Intent.EXTRA_TITLE, "server-runtime-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date()) + ".log")
        }
        try {
            startActivityForResult(intent, 7401)
        } catch (e: Exception) {
            Toast.makeText(this, "无法创建日志文件：" + e.message, Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Handled for Android document export compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 7401 || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        Thread {
            val result = runCatching {
                val bytes = ServerLog.getExportText(applicationContext).toByteArray(Charsets.UTF_8)
                contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    ?: error("无法写入所选文件")
                bytes.size
            }
            runOnUiThread {
                result.onSuccess { size ->
                    Toast.makeText(this, "完整日志已导出：" + size + " 字节", Toast.LENGTH_LONG).show()
                }.onFailure { error ->
                    Toast.makeText(this, "日志导出失败：" + error.message, Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun copyLogs() {
        val logs = ServerLog.getExportText(applicationContext)
        if (logs.isBlank()) {
            Toast.makeText(this, "暂无可复制的日志", Toast.LENGTH_SHORT).show()
            return
        }
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ZX Test Server Logs", logs))
        Toast.makeText(this, "已复制全部保留的服务端日志（含历史分段）", Toast.LENGTH_SHORT).show()
    }

    private fun refreshLog() {
        if (::logView.isInitialized) logView.text = ServerLog.getText(applicationContext).ifBlank { "暂无日志" }
    }

    private fun formatDuration(durationMs: Long): String {
        val totalSeconds = durationMs.coerceAtLeast(0L) / 1000L
        val days = totalSeconds / 86400
        val hours = (totalSeconds % 86400) / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (days > 0) days.toString() + "天 " + hours + "小时 " + minutes + "分 " + seconds + "秒"
        else if (hours > 0) hours.toString() + "小时 " + minutes + "分 " + seconds + "秒"
        else minutes.toString() + "分 " + seconds + "秒"
    }

    private fun sectionLabel(parent: LinearLayout, label: String) {
        parent.addView(TextView(this).apply {
            text = label
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ink)
            setPadding(dp(2), 0, 0, dp(10))
        })
    }

    private fun actionButton(label: String, color: Int, textColor: Int, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = 16f
            isAllCaps = false
            setTextColor(textColor)
            background = rounded(color, 10)
            minHeight = dp(58)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            stateListAnimator = null
            elevation = dp(1).toFloat()
            setOnClickListener { action() }
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun addGap(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
