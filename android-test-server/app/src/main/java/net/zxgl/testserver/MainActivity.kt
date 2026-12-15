package net.zxgl.testserver

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.net.NetworkInterface

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var details: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 28)
        }
        root.addView(TextView(this).apply { text = "诛仙归来 · 手机测试服务端"; textSize = 23f })
        root.addView(TextView(this).apply { text = "APP 版本：${BuildConfig.VERSION_NAME}    协议版本：1"; textSize = 14f })
        status = TextView(this).apply { textSize = 18f; setPadding(0, 28, 0, 12) }
        details = TextView(this).apply {
            textSize = 15f
            text = "启动后可测试本机接口。当前是模拟服务端，不会连接或修改官方服务器。"
            setPadding(0, 8, 0, 20)
        }
        root.addView(status)
        root.addView(details)
        root.addView(Button(this).apply { text = "启动测试服务端"; setOnClickListener { startServer() } })
        root.addView(Button(this).apply { text = "停止测试服务端"; setOnClickListener { stopServer() } })
        root.addView(Button(this).apply { text = "测试接口"; setOnClickListener { testEndpoints() } })
        setContentView(root)
        refreshStatus()
    }

    override fun onResume() { super.onResume(); refreshStatus() }

    private fun startServer() {
        val intent = Intent(this, TestServerService::class.java).setAction(TestServerService.ACTION_START)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
        status.text = "状态：正在启动后台服务…"
        details.text = "服务启动后会在通知栏显示常驻通知。锁屏或切换应用后仍会尽量保持运行。"
        status.postDelayed({ refreshStatus() }, 700)
    }

    private fun stopServer() {
        startService(Intent(this, TestServerService::class.java).setAction(TestServerService.ACTION_STOP))
        status.text = "状态：正在停止…"
        details.text = "测试服务端已请求停止。"
        status.postDelayed({ refreshStatus() }, 300)
    }

    private fun refreshStatus() {
        if (TestServerService.isRunning) {
            status.text = "状态：后台运行中"
            details.text = "本机地址：http://127.0.0.1:8787\n局域网地址：http://${localIp()}:8787\n可切换应用或锁屏；请勿在系统设置中强行停止本 APP。"
        } else {
            status.text = "状态：尚未启动"
        }
    }

    private fun testEndpoints() {
        if (!TestServerService.isRunning) { details.text = "请先启动服务端，再测试接口。"; return }
        details.text = "接口已就绪：\nGET /health\nGET /api/version\nGET /api/zones\nGET /api/characters\nPOST /api/login\n\n服务端运行在手机本机 8787 端口。"
    }

    private fun localIp(): String = try {
        NetworkInterface.getNetworkInterfaces().toList()
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { !it.isLoopbackAddress && it.hostAddress?.contains(':') == false }
            ?.hostAddress ?: "未获取"
    } catch (_: Exception) { "未获取" }
}