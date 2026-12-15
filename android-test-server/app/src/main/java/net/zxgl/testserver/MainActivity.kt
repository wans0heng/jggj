package net.zxgl.testserver

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import fi.iki.elonen.NanoHTTPD
import org.json.JSONArray
import org.json.JSONObject
import java.net.NetworkInterface

class MainActivity : Activity() {
    private var server: TestServer? = null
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
        status = TextView(this).apply { text = "状态：尚未启动"; textSize = 18f; setPadding(0, 28, 0, 12) }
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
    }

    private fun startServer() {
        if (server != null) { status.text = "状态：已经启动"; return }
        try {
            server = TestServer().also { it.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false) }
            status.text = "状态：运行中"
            details.text = "本机地址：http://127.0.0.1:8787\n局域网地址：http://${localIp()}:8787\n请保持本 APP 在前台运行。"
        } catch (e: Exception) {
            server = null
            status.text = "启动失败：${e.message}"
        }
    }

    private fun stopServer() {
        server?.stop()
        server = null
        status.text = "状态：已停止"
        details.text = "点击“启动测试服务端”即可重新启动。"
    }

    private fun testEndpoints() {
        if (server == null) { details.text = "请先启动服务端，再测试接口。"; return }
        details.text = "接口已就绪：\nGET /health\nGET /api/version\nGET /api/zones\nGET /api/characters\nPOST /api/login\n\n服务端运行在手机本机 8787 端口。"
    }

    private fun localIp(): String = try {
        NetworkInterface.getNetworkInterfaces().toList()
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { !it.isLoopbackAddress && it.hostAddress?.contains(':') == false }
            ?.hostAddress ?: "未获取"
    } catch (_: Exception) { "未获取" }

    override fun onDestroy() { stopServer(); super.onDestroy() }

    private class TestServer : NanoHTTPD("0.0.0.0", 8787) {
        override fun serve(session: IHTTPSession): Response {
            val path = session.uri
            val body = when (path) {
                "/health" -> JSONObject().put("ok", true).put("service", "zx-local-test-server").put("appVersion", BuildConfig.VERSION_NAME).put("protocolVersion", 1)
                "/version", "/api/version" -> JSONObject().put("ok", true).put("appVersion", BuildConfig.VERSION_NAME).put("latestVersion", BuildConfig.VERSION_NAME).put("protocolVersion", 1).put("updateAvailable", false).put("releaseNotes", "首版加入版本信息与版本检查接口。")
                "/api/zones" -> JSONObject().put("ok", true).put("zones", JSONArray().put(
                    JSONObject().put("id", 1).put("name", "本地测试区").put("status", "online")))
                "/api/characters" -> JSONObject().put("ok", true).put("characters", JSONArray())
                "/api/login" -> JSONObject().put("ok", false).put("code", "MOCK_ONLY")
                    .put("message", "模拟接口已收到请求；正式登录协议尚未实现。")
                else -> JSONObject().put("ok", false).put("message", "接口不存在")
            }
            val known = path in listOf("/health", "/version", "/api/version", "/api/zones", "/api/characters", "/api/login")
            return newFixedLengthResponse(if (known) Response.Status.OK else Response.Status.NOT_FOUND,
                "application/json; charset=utf-8", body.toString())
        }
    }
}
