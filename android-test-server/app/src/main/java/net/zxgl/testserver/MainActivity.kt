package net.zxgl.testserver

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {
    private lateinit var statusView: TextView
    private lateinit var logView: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val refreshTask = object : Runnable {
        override fun run() {
            refreshStatus()
            refreshLog()
            handler.postDelayed(this, 1500)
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
        content.addView(TextView(this).apply {
            text = "诛仙归来 · 原版资源服务端"
            textSize = 23f
        })
        content.addView(TextView(this).apply {
            text = "纯资源更新服务｜HTTP 端口 8787｜无数据库、无角色系统"
            textSize = 13f
            setPadding(0, 8, 0, 18)
        })
        statusView = TextView(this).apply {
            textSize = 16f
            setPadding(12, 14, 12, 14)
        }
        content.addView(statusView)
        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(Button(this@MainActivity).apply {
                text = "启动服务"
                setOnClickListener { startServer() }
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(Button(this@MainActivity).apply {
                text = "停止服务"
                setOnClickListener { stopServer() }
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        })
        content.addView(Button(this).apply {
            text = "设置资源目录 / 管理资源文件"
            setOnClickListener { startActivity(Intent(this@MainActivity, ResourceManagerActivity::class.java)) }
        })
        content.addView(Button(this).apply {
            text = "授予手机文件访问权限"
            setOnClickListener { requestStorageAccess() }
        })
        content.addView(Button(this).apply {
            text = "测试本机更新接口"
            setOnClickListener { testEndpoints() }
        })
        content.addView(TextView(this).apply {
            text = "运行日志"
            textSize = 18f
            setPadding(0, 20, 0, 8)
        })
        logView = TextView(this).apply {
            textSize = 12f
            typeface = android.graphics.Typeface.MONOSPACE
            setTextIsSelectable(true)
            setPadding(10, 10, 10, 10)
        }
        content.addView(ScrollView(this).apply { addView(logView) },
            LinearLayout.LayoutParams(-1, (260 * resources.displayMetrics.density).toInt()))
        content.addView(Button(this).apply {
            text = "清空日志"
            setOnClickListener { ServerLog.clear(applicationContext); refreshLog() }
        })
        setContentView(ScrollView(this).apply { addView(content) })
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
    }

    private fun requestStorageAccess() {
        if (Build.VERSION.SDK_INT >= 30 && !Settings.canDrawOverlays(this) &&
            !android.os.Environment.isExternalStorageManager()) {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:$packageName")))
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
                    val connection = (URL("http://127.0.0.1:8787$path").openConnection() as HttpURLConnection)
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
        statusView.text = if (running) {
            "状态：运行中\n地址：http://127.0.0.1:8787/\n资源目录：${ResourceCatalog.rootPath(this)?.absolutePath ?: "尚未设置"}"
        } else {
            "状态：未运行\n请先设置资源目录，再启动服务。\n资源目录：${ResourceCatalog.rootPath(this)?.absolutePath ?: "尚未设置"}"
        }
    }

    private fun refreshLog() {
        if (::logView.isInitialized) logView.text = ServerLog.getText(applicationContext)
    }
}