package net.zxgl.testserver

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.Button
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
    private val handler = Handler(Looper.getMainLooper())
    private val logRefresh = object : Runnable {
        override fun run() {
            refreshLogs()
            handler.postDelayed(this, 1500)
        }
    }
    private val clockRefresh = object : Runnable {
        override fun run() {
            refreshClockAndUptime()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ServerLog.init(applicationContext)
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
        content.addView(Button(this).apply { text = "启动测试服务端"; setOnClickListener { startServer() } })
        content.addView(Button(this).apply { text = "停止测试服务端"; setOnClickListener { stopServer() } })
        content.addView(Button(this).apply { text = "测试接口"; setOnClickListener { testEndpoints() } })
        content.addView(TextView(this).apply {
            text = "本地数据库"
            textSize = 18f
            setPadding(0, 20, 0, 6)
        })
        databaseSummary = TextView(this).apply {
            textSize = 14f
            setPadding(0, 4, 0, 8)
        }
        content.addView(databaseSummary)
        content.addView(Button(this).apply {
            text = "刷新数据库状态"
            setOnClickListener { refreshDatabaseSummary() }
        })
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
                    ServerLog.clear(applicationContext)
                    refreshLogs()
                }
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(Button(this@MainActivity).apply {
                text = "复制日志"
                setOnClickListener {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("运行日志", ServerLog.getText(applicationContext)))
                }
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        })
        setContentView(ScrollView(this).apply { addView(content) })
        refreshStatus()
        refreshClockAndUptime()
        refreshDatabaseSummary()
        refreshLogs()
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
        val intent = Intent(this, TestServerService::class.java).setAction(TestServerService.ACTION_START)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
        ServerLog.add(applicationContext, "已发送启动服务请求")
        status.text = "状态：正在启动后台服务…"
        details.text = "服务启动后会在通知栏显示常驻通知。"
        refreshLogs()
        status.postDelayed({ refreshStatus(); refreshClockAndUptime() }, 700)
    }

    private fun stopServer() {
        startService(Intent(this, TestServerService::class.java).setAction(TestServerService.ACTION_STOP))
        ServerLog.add(applicationContext, "已发送停止服务请求")
        status.text = "状态：正在停止…"
        details.text = "正在停止测试服务端。"
        refreshLogs()
        status.postDelayed({ refreshStatus(); refreshClockAndUptime() }, 300)
    }

    private fun refreshStatus() {
        if (TestServerService.isRunning) {
            status.text = "状态：后台运行中"
            details.text = "本机地址：http://127.0.0.1:8787\n局域网地址：http://${localIp()}:8787\n锁屏后仍会尽量保持运行。"
        } else {
            status.text = "状态：尚未启动"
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
        try {
            val database = TestDatabase(applicationContext)
            databaseSummary.text = database.getStatsText()
            database.close()
        } catch (e: Exception) {
            databaseSummary.text = "数据库读取失败：${e.javaClass.simpleName}"
        }
    }

    private fun refreshLogs() {
        if (::logView.isInitialized) logView.text = ServerLog.getText(applicationContext)
    }

    private fun testEndpoints() {
        if (!TestServerService.isRunning) {
            details.text = "请先启动服务端，再测试接口。"
            ServerLog.add(applicationContext, "接口测试未执行：服务端尚未启动")
            refreshLogs()
            return
        }
        details.text = "接口已就绪：\nGET /health\nGET /api/version\nGET /api/zones\nGET /api/characters\nPOST /api/characters\nPUT/DELETE /api/characters/{id}\nGET /api/database/status\nPOST /api/login\n\n服务端运行在手机本机 8787 端口。"
        ServerLog.add(applicationContext, "接口列表检查完成（尚未发起真实 HTTP 请求）")
        refreshLogs()
    }

    private fun localIp(): String = try {
        NetworkInterface.getNetworkInterfaces().toList()
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { !it.isLoopbackAddress && it.hostAddress?.contains(':') == false }
            ?.hostAddress ?: "未获取"
    } catch (_: Exception) { "未获取" }
}
