package net.zxgl.testserver

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import fi.iki.elonen.NanoHTTPD
import org.json.JSONObject
import android.database.sqlite.SQLiteConstraintException

class TestServerService : Service() {
    companion object {
        const val ACTION_START = "net.zxgl.testserver.START"
        const val ACTION_STOP = "net.zxgl.testserver.STOP"
        @Volatile var isRunning: Boolean = false
            private set
        @Volatile var serverState: String = "STOPPED"
            private set
        @Volatile var startedAtEpochMs: Long = 0L
            private set
        private const val CHANNEL_ID = "zx_test_server"
        private const val NOTIFICATION_ID = 8787
    }

    private var server: TestServer? = null
    private var gatewayServer: GatewayHttpServer? = null
    private var gameProtocolServer: GameTcpProtocolServer? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        ServerLog.init(applicationContext)
        createNotificationChannel()
        ServerLog.add(this, "后台服务组件已创建")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            serverState = "STOPPING"
            ServerLog.add(this, "收到停止命令")
            stopServer()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        serverState = "STARTING"
        startForeground(NOTIFICATION_ID, buildNotification())
        if (server == null) {
            try {
                ServerLog.add(this, "正在启动 HTTP 服务，监听 0.0.0.0:8787")
                server = TestServer(applicationContext).also { it.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false) }
                gatewayServer = GatewayHttpServer(applicationContext).also { it.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false) }
                gameProtocolServer = GameTcpProtocolServer(applicationContext).also { it.start() }
                isRunning = true
                serverState = "RUNNING"
                startedAtEpochMs = System.currentTimeMillis()
                ServerLog.add(this, "服务启动时间：$startedAtEpochMs")
                acquireWakeLock()
                updateNotification("HTTP 8787 · 登录网关 19011 · 游戏 TCP 19012")
                ServerLog.add(this, "HTTP 管理服务 8787、登录网关 19011、游戏 TCP 19012 启动成功")
            } catch (e: Exception) {
                isRunning = false
                serverState = "STOPPED"
                startedAtEpochMs = 0L
                server?.closeDatabase()
                server = null
                try { gatewayServer?.stop() } catch (_: Exception) { }
                gatewayServer = null
                try { gameProtocolServer?.stop() } catch (_: Exception) { }
                gameProtocolServer = null
                ServerLog.add(this, "启动失败：${e.javaClass.simpleName}: ${e.message ?: "未知错误"}")
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        } else {
            isRunning = true
            serverState = "RUNNING"
            ServerLog.add(this, "收到启动命令：服务已在运行")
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
            ServerLog.add(this, "已申请 CPU WakeLock")
        } catch (e: Exception) {
            ServerLog.add(this, "WakeLock 申请失败：${e.message ?: "未知错误"}")
        }
    }

    private fun stopServer() {
        try {
            server?.stop()
            if (server != null) ServerLog.add(this, "HTTP 服务已停止")
        } catch (e: Exception) {
            ServerLog.add(this, "停止服务时发生错误：${e.message ?: "未知错误"}")
        }
        server?.closeDatabase()
        server = null
        try { gatewayServer?.stop() } catch (_: Exception) { }
        gatewayServer = null
        try { gameProtocolServer?.stop() } catch (_: Exception) { }
        gameProtocolServer = null
        isRunning = false
        serverState = "STOPPED"
        startedAtEpochMs = 0L
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Exception) { }
        wakeLock = null
        ServerLog.add(this, "后台服务已关闭")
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
        val openIntent = PendingIntent.getActivity(this, 1, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stopIntent = PendingIntent.getService(this, 2, Intent(this, TestServerService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        builder.setSmallIcon(android.R.drawable.stat_sys_upload)
            .setContentTitle("诛仙归来测试服务端")
            .setContentText(message)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "停止服务", stopIntent)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIFICATION_ID, builder.build())
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        ServerLog.add(this, "APP 从最近任务列表移除，后台服务继续尝试运行")
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        serverState = "STOPPING"
        stopServer()
        ServerLog.add(this, "服务组件已销毁")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private class GatewayHttpServer(private val appContext: Context) : NanoHTTPD("127.0.0.1", 19011) {
        override fun serve(session: IHTTPSession): Response {
            val response = try {
                if (ClientGatewayProtocol.handles(session.uri)) ClientGatewayProtocol.serve(appContext, session)
                else newFixedLengthResponse(Response.Status.NOT_FOUND, "application/json; charset=utf-8",
                    JSONObject().put("ret", 404).put("errMsg", "gateway endpoint not found").toString())
            } catch (_: IllegalArgumentException) {
                newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json; charset=utf-8",
                    JSONObject().put("ret", 400).put("errMsg", "invalid request").toString())
            } catch (e: Exception) {
                ServerLog.add(appContext, "网关处理异常：" + e.javaClass.simpleName)
                newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "application/json; charset=utf-8",
                    JSONObject().put("ret", 500).put("errMsg", "gateway internal error").toString())
            }
            ServerLog.add(appContext, "GATEWAY " + session.method + " " + session.uri.substringBefore("?") + " -> " + response.status.requestStatus)
            return response
        }
    }

    private class TestServer(private val appContext: Context) : NanoHTTPD("0.0.0.0", 8787) {
        private val database = TestDatabase(appContext)

        fun closeDatabase() { database.close() }

        override fun serve(session: IHTTPSession): Response {
            val startedAt = System.currentTimeMillis()
            val path = session.uri
            val result = try {
                route(session)
            } catch (e: IllegalArgumentException) {
                json(Response.Status.BAD_REQUEST, JSONObject().put("ok", false).put("message", e.message ?: "参数错误"))
            } catch (e: SQLiteConstraintException) {
                json(Response.Status.CONFLICT, JSONObject().put("ok", false).put("message", "角色名称已存在或数据冲突"))
            } catch (e: Exception) {
                ServerLog.add(appContext, "接口处理异常：${e.javaClass.simpleName}")
                json(Response.Status.INTERNAL_ERROR, JSONObject().put("ok", false).put("message", "服务器内部错误"))
            }
            val elapsed = System.currentTimeMillis() - startedAt
            // Never log request bodies, passwords, tokens, or submitted character data.
            ServerLog.add(appContext, "HTTP ${session.method} $path -> ${result.status.requestStatus} (${elapsed}ms)")
            return result
        }

        private fun route(session: IHTTPSession): Response {
            val path = session.uri
            val method = session.method
            // The patched client uses http://127.0.0.1:8787/game/.
            // Keep credential/ticket-bearing gateway traffic loopback-only;
            // management/resource APIs remain available on the LAN as before.
            if (path.startsWith("/game/")) {
                val remote = session.remoteIpAddress
                val loopback = remote == "127.0.0.1" || remote == "::1" || remote == "0:0:0:0:0:0:0:1"
                if (!loopback) {
                    return json(Response.Status.FORBIDDEN,
                        JSONObject().put("ok", false).put("code", "LOOPBACK_ONLY"))
                }
                if (ClientGatewayProtocol.handles(path)) {
                    return ClientGatewayProtocol.serve(appContext, session)
                }
            }
            if (method == Method.GET && path == "/health") {
                return json(Response.Status.OK, JSONObject().put("ok", true).put("service", "zx-local-test-server")
                    .put("appVersion", BuildConfig.VERSION_NAME).put("protocolVersion", 1))
            }
            if (method == Method.GET && (path == "/version" || path == "/api/version")) {
                return json(Response.Status.OK, JSONObject().put("ok", true).put("appVersion", BuildConfig.VERSION_NAME)
                    .put("latestVersion", BuildConfig.VERSION_NAME).put("protocolVersion", 1)
                    .put("updateAvailable", false).put("releaseNotes", "区服名称统一为诛仙归来首区；数据库升级保留已有角色数据。"))
            }
            if (method == Method.GET && path == "/api/zones") {
                return json(Response.Status.OK, JSONObject().put("ok", true).put("zones", database.getZones()))
            }
            if (method == Method.GET && path == "/api/database/status") {
                return json(Response.Status.OK, JSONObject().put("ok", true).put("database", "SQLite")
                    .put("file", "zx-test-server.db").put("characters", database.getCharacters().length())
                    .put("zones", database.getZones().length()))
            }
            if (method == Method.GET && path == "/resource/version") {
                if (ResourceCatalog.root(appContext) == null) {
                    return json(Response.Status.SERVICE_UNAVAILABLE, JSONObject().put("ok", false).put("message", "资源目录尚未配置"))
                }
                return json(Response.Status.OK, JSONObject().put("ok", true)
                    .put("resourceVersion", ResourceCatalog.version(appContext))
                    .put("manifestUrl", "/resource/filelist.txt")
                    .put("downloadBase", "/resource/files/"))
            }
            if (method == Method.GET && path == "/resource/filelist.txt") {
                return try {
                    val manifestText = ResourceCatalog.manifestText(appContext)
                    newFixedLengthResponse(Response.Status.OK, "text/plain; charset=utf-8", manifestText)
                } catch (e: Exception) {
                    json(Response.Status.SERVICE_UNAVAILABLE, JSONObject().put("ok", false).put("message", e.message ?: "资源清单不可用"))
                }
            }
            val resourcePrefix = "/resource/files/"
            if (method == Method.GET && path.startsWith(resourcePrefix)) {
                return try {
                    val relativePath = path.removePrefix(resourcePrefix)
                    val file = ResourceCatalog.findFile(appContext, relativePath)
                        ?: return json(Response.Status.NOT_FOUND, JSONObject().put("ok", false).put("message", "资源文件不存在"))
                    newChunkedResponse(Response.Status.OK, "application/octet-stream", file.inputStream().buffered())
                } catch (e: Exception) {
                    json(Response.Status.INTERNAL_ERROR, JSONObject().put("ok", false).put("message", "资源读取失败"))
                }
            }
            if (path == "/api/characters" && method == Method.GET) {
                val accountId = session.parameters["accountId"]?.firstOrNull()
                return json(Response.Status.OK, JSONObject().put("ok", true).put("characters", database.getCharacters(accountId)))
            }
            if (path == "/api/characters" && method == Method.POST) {
                val created = database.createCharacter(readJsonBody(session))
                ServerLog.add(appContext, "API 创建角色成功")
                return json(Response.Status.CREATED, JSONObject().put("ok", true).put("character", created))
            }
            val prefix = "/api/characters/"
            if (path.startsWith(prefix)) {
                val id = path.removePrefix(prefix).trim()
                if (id.isBlank() || id.contains("/")) {
                    return json(Response.Status.NOT_FOUND, JSONObject().put("ok", false).put("message", "角色不存在"))
                }
                return when (method) {
                    Method.GET -> {
                        val character = database.getCharacter(id)
                        if (character == null) json(Response.Status.NOT_FOUND, JSONObject().put("ok", false).put("message", "角色不存在"))
                        else json(Response.Status.OK, JSONObject().put("ok", true).put("character", character))
                    }
                    Method.PUT -> {
                        val updated = database.updateCharacter(id, readJsonBody(session))
                        ServerLog.add(appContext, if (updated == null) "API 修改角色失败：角色不存在" else "API 修改角色成功")
                        if (updated == null) json(Response.Status.NOT_FOUND, JSONObject().put("ok", false).put("message", "角色不存在"))
                        else json(Response.Status.OK, JSONObject().put("ok", true).put("character", updated))
                    }
                    Method.DELETE -> {
                        val deleted = database.deleteCharacter(id)
                        ServerLog.add(appContext, if (deleted) "API 删除角色成功" else "API 删除角色失败：角色不存在")
                        if (deleted) json(Response.Status.OK, JSONObject().put("ok", true).put("deleted", true))
                        else json(Response.Status.NOT_FOUND, JSONObject().put("ok", false).put("message", "角色不存在"))
                    }
                    else -> json(Response.Status.METHOD_NOT_ALLOWED, JSONObject().put("ok", false).put("message", "请求方法不支持"))
                }
            }
            if (method == Method.POST && path == "/api/login") {
                ServerLog.add(appContext, "模拟登录接口被调用（未验证真实账号）")
                return json(Response.Status.OK, JSONObject().put("ok", false).put("code", "MOCK_ONLY")
                    .put("message", "模拟接口已收到请求；正式登录协议尚未实现。"))
            }
            return json(Response.Status.NOT_FOUND, JSONObject().put("ok", false).put("message", "接口不存在"))
        }

        private fun readJsonBody(session: IHTTPSession): JSONObject {
            val files = HashMap<String, String>()
            session.parseBody(files)
            val raw = files["postData"] ?: "{}"
            return try { JSONObject(raw) } catch (_: Exception) {
                throw IllegalArgumentException("请求正文必须是有效 JSON")
            }
        }

        private fun json(status: Response.IStatus, body: JSONObject): Response =
            newFixedLengthResponse(status, "application/json; charset=utf-8", body.toString())
    }
}
