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
        private const val CHANNEL_ID = "zx_original_resource_server"
        private const val NOTIFICATION_ID = 8787
        // Multiple updater workers can issue HEAD requests for the same bundle concurrently.
        // Serialize the first extraction so they never race on the shared temporary file.
        private val PATCH_BUNDLE_CACHE_LOCK = Any()
    }

    private var server: GameResourceHttpServer? = null
    private var gatewayServer: GatewayHttpServer? = null
    private var gameProtocolServer: GameTcpProtocolServer? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        ServerLog.init(applicationContext)
        createNotificationChannel()
        ServerLog.add(this, "服务端构建信息：version=${BuildConfig.VERSION_NAME}(${BuildConfig.VERSION_CODE}) package=$packageName")
        ServerLog.add(this, "原版资源 HTTP 服务组件已创建")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            serverState = "STOPPING"
            stopServer()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        serverState = "STARTING"
        startForeground(NOTIFICATION_ID, buildNotification("正在启动资源服务…"))
        if (server == null) {
            var startupStage = "创建原版资源 HTTP 服务"
            try {
                ServerLog.add(this, "启动阶段：$startupStage")
                val bundledManifest = ResourceCatalog.installBundledResources(applicationContext)
                ServerLog.add(this, "内置登录资源已自动安装：文件数=${bundledManifest.fileCount}，资源目录=${ResourceCatalog.root(applicationContext)?.absolutePath}")
                server = GameResourceHttpServer(applicationContext).also {
                    it.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false)
                }
                startupStage = "启动登录网关 HTTP 服务"
                ServerLog.add(this, "启动阶段：$startupStage")
                gatewayServer = GatewayHttpServer(applicationContext).also {
                    it.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false)
                }
                startupStage = "加载游戏协议配置并启动 TCP 服务"
                ServerLog.add(this, "启动阶段：$startupStage")
                gameProtocolServer = GameTcpProtocolServer(applicationContext).also { it.start() }
                isRunning = true
                serverState = "RUNNING"
                startedAtEpochMs = System.currentTimeMillis()
                acquireWakeLock()
                updateNotification("HTTP 8787 · 网关 19011 · TCP 19012 运行中")
                ServerLog.add(this, "HTTP 资源服务 8787、登录网关 19011、TCP 游戏协议测试 19012 启动成功")
            } catch (e: Exception) {
                server?.stop()
                server = null
                gatewayServer?.stop()
                gatewayServer = null
                gameProtocolServer?.stop()
                gameProtocolServer = null
                isRunning = false
                serverState = "STOPPED"
                startedAtEpochMs = 0L
                val rootCause = generateSequence(e as Throwable?) { it.cause }.lastOrNull()
                ServerLog.add(this, "服务启动失败（阶段：$startupStage）：${e.javaClass.simpleName}: ${e.message}" +
                    if (rootCause !== e) "；根因：${rootCause?.javaClass?.simpleName}: ${rootCause?.message}" else "")
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        } else {
            isRunning = true
            serverState = "RUNNING"
        }
        return START_STICKY
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ZxOriginalResourceServer:CpuLock").apply {
                setReferenceCounted(false)
                acquire()
            }
        } catch (e: Exception) {
            ServerLog.add(this, "WakeLock 申请失败：${e.message}")
        }
    }

    private fun stopServer() {
        try { server?.stop() } catch (e: Exception) {
            ServerLog.add(this, "停止 HTTP 服务时发生错误：${e.message}")
        }
        server = null
        try { gatewayServer?.stop() } catch (e: Exception) {
            ServerLog.add(this, "停止登录网关时发生错误：${e.message}")
        }
        gatewayServer = null
        try { gameProtocolServer?.stop() } catch (e: Exception) {
            ServerLog.add(this, "停止 TCP 游戏协议服务时发生错误：${e.message}")
        }
        gameProtocolServer = null
        isRunning = false
        serverState = "STOPPED"
        startedAtEpochMs = 0L
        try { if (wakeLock?.isHeld == true) wakeLock?.release() } catch (_: Exception) { }
        wakeLock = null
        ServerLog.add(this, "资源 HTTP 服务已关闭")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "原版资源服务运行状态", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(message: String): Notification {
        val openIntent = PendingIntent.getActivity(this, 1, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stopIntent = PendingIntent.getService(this, 2,
            Intent(this, TestServerService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return builder.setSmallIcon(android.R.drawable.stat_sys_upload)
            .setContentTitle("诛仙归来原版资源服务端")
            .setContentText(message).setContentIntent(openIntent).setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "停止服务", stopIntent).build()
    }

    private fun updateNotification(message: String) {
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
            .notify(NOTIFICATION_ID, buildNotification(message))
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        ServerLog.add(this, "APP 从最近任务移除；前台 HTTP 服务继续运行")
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        serverState = "STOPPING"
        stopServer()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private class GatewayHttpServer(private val appContext: Context) : NanoHTTPD("0.0.0.0", 19011) {
        override fun serve(session: IHTTPSession): Response {
            val path = session.uri
            val response = if (ClientGatewayProtocol.handles(path)) {
                ClientGatewayProtocol.serve(appContext, session)
            } else {
                newFixedLengthResponse(Response.Status.NOT_FOUND, "application/json; charset=utf-8",
                    JSONObject().put("ret", 404).put("errMsg", "gateway endpoint not found").toString())
            }
            ServerLog.add(appContext, "GATEWAY ${session.method} $path -> ${response.status.requestStatus}")
            return response
        }
    }

    // Logical script_lib.bundle requests are served from the embedded MD5-named patch bundle.
    private class GameResourceHttpServer(private val appContext: Context) : NanoHTTPD("0.0.0.0", 8787) {
        override fun serve(session: IHTTPSession): Response {
            val started = System.currentTimeMillis()
            val path = session.uri
            val response = try {
                route(session)
            } catch (e: IllegalArgumentException) {
                json(Response.Status.BAD_REQUEST, JSONObject().put("ok", false).put("message", e.message ?: "参数错误"))
            } catch (e: Exception) {
                ServerLog.add(appContext, "HTTP 接口异常：${e.javaClass.simpleName}: ${e.message}")
                json(Response.Status.INTERNAL_ERROR, JSONObject().put("ok", false).put("message", "服务器内部错误"))
            }
            ServerLog.add(appContext, "HTTP ${session.method} $path -> ${response.status.requestStatus} (${System.currentTimeMillis()-started}ms)")
            return response
        }

        private fun route(session: IHTTPSession): Response {
            val path = session.uri
            val method = session.method
            if (RegistrationWeb.handles(path)) return RegistrationWeb.serve(appContext, session)
            if (ClientGatewayProtocol.handles(path)) return ClientGatewayProtocol.serve(appContext, session)
            if (OriginalUpdateProtocol.handles(path)) return OriginalUpdateProtocol.serve(appContext, session)
            if (method == Method.GET && (path == "/" || path == "/game" || path == "/health")) {
                return json(Response.Status.OK, JSONObject().put("ok", true)
                    .put("service", "zx-original-resource-server").put("appVersion", BuildConfig.VERSION_NAME)
                    .put("port", 8787).put("resourceBase", "/test/"))
            }
            if (method == Method.GET && path == "/resource/version") {
                if (ResourceCatalog.root(appContext) == null) {
                    return json(Response.Status.SERVICE_UNAVAILABLE, JSONObject().put("ok", false).put("message", "资源目录尚未配置"))
                }
                return json(Response.Status.OK, JSONObject().put("ok", true)
                    .put("resourceVersion", ResourceCatalog.version(appContext))
                    .put("manifestUrl", "/resource/filelist.txt").put("downloadBase", "/resource/files/"))
            }
            if (method == Method.GET && path == "/resource/filelist.txt") {
                return try {
                    newFixedLengthResponse(Response.Status.OK, "text/plain; charset=utf-8", ResourceCatalog.manifestText(appContext))
                } catch (e: Exception) {
                    json(Response.Status.SERVICE_UNAVAILABLE, JSONObject().put("ok", false).put("message", e.message ?: "资源清单不可用"))
                }
            }
            val resourcePrefix = "/resource/files/"
            if (method == Method.GET && path.startsWith(resourcePrefix)) {
                val file = ResourceCatalog.findFile(appContext, path.removePrefix(resourcePrefix))
                    ?: return json(Response.Status.NOT_FOUND, JSONObject().put("ok", false).put("message", "资源文件不存在"))
                return OriginalUpdateProtocol.serveResourceFile(file, session)
            }
            if (method == Method.GET || method == Method.HEAD) {
                val updateRelative = ResourceCatalog.clientUpdateRequestRelativePath(
                    path, ResourceCatalog.version(appContext)
                )
                if (updateRelative != null) {
                    val bundledLoginPath = "android/${ResourceCatalog.CLIENT_RESOURCE_VERSION}/@@PATCH_BUNDLE_MD5@@.bundle"
                    if (updateRelative == bundledLoginPath ||
                        updateRelative == "android/${ResourceCatalog.CLIENT_RESOURCE_VERSION}/script_lib.bundle") {
                        // Serve the immutable APK asset from app-private cache. Do not depend on
                        // the operator-selected resource directory for this critical patch file.
                        val name = "@@PATCH_BUNDLE_MD5@@.bundle"
                        val expectedBytes = @@PATCH_BUNDLE_SIZE@@L
                        val cacheRoot = java.io.File(appContext.cacheDir, "zx-bundled-resources")
                        if (!cacheRoot.exists() && !cacheRoot.mkdirs()) {
                            throw IllegalStateException("无法创建内置登录补丁缓存目录")
                        }
                        val cached = java.io.File(cacheRoot, name)
                        val expectedMd5 = name.removeSuffix(".bundle")
                        fun md5(file: java.io.File): String {
                            val digest = java.security.MessageDigest.getInstance("MD5")
                            file.inputStream().buffered().use { input ->
                                val buffer = ByteArray(64 * 1024)
                                while (true) {
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    digest.update(buffer, 0, count)
                                }
                            }
                            return digest.digest().joinToString("") { "%02x".format(it) }
                        }
                        synchronized(PATCH_BUNDLE_CACHE_LOCK) {
                            if (!cached.isFile || cached.length() != expectedBytes || md5(cached) != expectedMd5) {
                                val temp = java.io.File(cacheRoot, ".$name.tmp")
                                temp.delete()
                                appContext.assets.open("bundled-resources/$name").buffered().use { input ->
                                    temp.outputStream().buffered().use { output -> input.copyTo(output) }
                                }
                                if (temp.length() != expectedBytes || md5(temp) != expectedMd5) {
                                    temp.delete()
                                    throw IllegalStateException("APK 内置登录补丁校验失败")
                                }
                                if (cached.exists() && !cached.delete()) {
                                    temp.delete()
                                    throw IllegalStateException("无法替换缓存中的登录补丁")
                                }
                                if (!temp.renameTo(cached)) {
                                    temp.delete()
                                    throw IllegalStateException("无法缓存 APK 内置登录补丁")
                                }
                            }
                        }
                        ServerLog.add(appContext, "登录补丁直接从APK内置资产提供：文件=" + cached.absolutePath + "，大小=" + cached.length() + "，MD5=" + md5(cached))
                        return OriginalUpdateProtocol.serveResourceFile(cached, session)
                    }
                    val file = ResourceCatalog.findFile(appContext, updateRelative)
                    if (file != null) {
                        ServerLog.add(appContext, "客户端更新资源命中：请求=" + path + "，文件=" + file.absolutePath + "，大小=" + file.length())
                        return OriginalUpdateProtocol.serveResourceFile(file, session)
                    }
                    val root = ResourceCatalog.root(appContext)
                    val expected = root?.let { java.io.File(it, updateRelative) }
                    ServerLog.add(appContext, "客户端更新资源未命中：请求=" + path + "，相对路径=" + updateRelative + "，资源根=" + root?.absolutePath + "，目标=" + expected?.absolutePath + "，目标存在=" + expected?.exists() + "，可读=" + expected?.canRead() + "，大小=" + expected?.length() + "，目录=" + expected?.parentFile?.exists())
                    return json(Response.Status.NOT_FOUND, JSONObject().put("ok", false)
                        .put("message", "客户端更新资源不存在").put("path", updateRelative))
                }
            }
            if (method == Method.GET && !path.startsWith("/api/")) {
                val relative = when {
                    path.startsWith("/test/") -> path.removePrefix("/test/")
                    path.startsWith("/game/") -> path.removePrefix("/game/")
                    else -> path.removePrefix("/")
                }
                val file = ResourceCatalog.findFile(appContext, relative)
                if (file != null) return OriginalUpdateProtocol.serveResourceFile(file, session)
            }
            return json(Response.Status.NOT_FOUND, JSONObject().put("ok", false).put("message", "接口不存在"))
        }

        private fun json(status: Response.IStatus, body: JSONObject): Response =
            newFixedLengthResponse(status, "application/json; charset=utf-8", body.toString())
    }
}