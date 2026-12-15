package net.zxgl.testserver

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import fi.iki.elonen.NanoHTTPD
import org.json.JSONArray
import org.json.JSONObject

class TestServerService : Service() {
    companion object {
        const val ACTION_START = "net.zxgl.testserver.START"
        const val ACTION_STOP = "net.zxgl.testserver.STOP"
        @Volatile var isRunning: Boolean = false
            private set
        private const val CHANNEL_ID = "zx_test_server"
        private const val NOTIFICATION_ID = 8787
    }

    private var server: TestServer? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopServer()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        startForeground(NOTIFICATION_ID, buildNotification())
        if (server == null) {
            try {
                server = TestServer().also { it.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false) }
                isRunning = true
                acquireWakeLock()
                updateNotification("服务端正在运行 · 端口 8787")
            } catch (_: Exception) {
                isRunning = false
                server = null
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ZxTestServer:CpuLock").apply {
                setReferenceCounted(false)
                acquire()
            }
        } catch (_: Exception) { }
    }

    private fun stopServer() {
        try { server?.stop() } catch (_: Exception) { }
        server = null
        isRunning = false
        try { if (wakeLock?.isHeld == true) wakeLock?.release() } catch (_: Exception) { }
        wakeLock = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "测试服务端运行状态", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(this, 1, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stopIntent = PendingIntent.getService(this, 2, Intent(this, TestServerService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return builder.setSmallIcon(android.R.drawable.stat_sys_upload)
            .setContentTitle("诛仙归来测试服务端")
            .setContentText("正在启动…")
            .setContentIntent(openIntent)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "停止服务", stopIntent)
            .build()
    }

    private fun updateNotification(message: String) {
        val n = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val builder = Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_upload)
                .setContentTitle("诛仙归来测试服务端")
                .setContentText(message).setOngoing(true)
            val openIntent = PendingIntent.getActivity(this, 1, Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val stopIntent = PendingIntent.getService(this, 2, Intent(this, TestServerService::class.java).setAction(ACTION_STOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            builder.setContentIntent(openIntent).addAction(android.R.drawable.ic_media_pause, "停止服务", stopIntent)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIFICATION_ID, builder.build())
        } else {
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIFICATION_ID, n)
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // START_STICKY lets Android recreate the service if the process is reclaimed.
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        stopServer()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private class TestServer : NanoHTTPD("0.0.0.0", 8787) {
        override fun serve(session: IHTTPSession): Response {
            val path = session.uri
            val body = when (path) {
                "/health" -> JSONObject().put("ok", true).put("service", "zx-local-test-server").put("appVersion", BuildConfig.VERSION_NAME).put("protocolVersion", 1)
                "/version", "/api/version" -> JSONObject().put("ok", true).put("appVersion", BuildConfig.VERSION_NAME).put("latestVersion", BuildConfig.VERSION_NAME).put("protocolVersion", 1).put("updateAvailable", false).put("releaseNotes", "加入前台服务与后台运行支持。")
                "/api/zones" -> JSONObject().put("ok", true).put("zones", JSONArray().put(JSONObject().put("id", 1).put("name", "本地测试区").put("status", "online")))
                "/api/characters" -> JSONObject().put("ok", true).put("characters", JSONArray())
                "/api/login" -> JSONObject().put("ok", false).put("code", "MOCK_ONLY").put("message", "模拟接口已收到请求；正式登录协议尚未实现。")
                else -> JSONObject().put("ok", false).put("message", "接口不存在")
            }
            val known = path in listOf("/health", "/version", "/api/version", "/api/zones", "/api/characters", "/api/login")
            return newFixedLengthResponse(if (known) Response.Status.OK else Response.Status.NOT_FOUND,
                "application/json; charset=utf-8", body.toString())
        }
    }
}