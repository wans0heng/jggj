package net.zxgl.testserver

import android.content.Context
import fi.iki.elonen.NanoHTTPD
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local HTTP gateway shim. The client patch redirects selected API calls to
 * 127.0.0.1:19011 using short paths (for example /login), while the bundled
 * SERVER_LIST_HOST path can still reach game-prefixed API aliases on port 8787.
 * This is a test gateway only; it does not authenticate platform accounts.
 */
object ClientGatewayProtocol {
    private const val TEST_SERVER_ID = 1
    private const val TEST_SERVER_NAME = "本机协议测试服"
    private const val TEST_SERVER_HOST = "127.0.0.1"
    private const val TEST_SERVER_PORT = 19012

    private val endpointPaths = setOf(
        "/getVersion", "/login", "/roleList", "/getARecommendServer",
        "/recommendServerList", "/selectServerList", "/serverMaintenanceInfo"
    )

    private fun endpoint(path: String): String =
        if (path.startsWith("/game/")) path.removePrefix("/game") else path

    fun handles(path: String): Boolean = endpoint(path) in endpointPaths

    fun serve(context: Context, session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response {
        if (session.method != NanoHTTPD.Method.GET && session.method != NanoHTTPD.Method.HEAD) {
            return json(NanoHTTPD.Response.Status.METHOD_NOT_ALLOWED, JSONObject().put("ret", 405).put("errMsg", "method not allowed"))
        }
        val params = session.parameters
        val body = try {
            when (endpoint(session.uri)) {
                "/getVersion" -> versionInfo(params["version"]?.firstOrNull().orEmpty(), context)
                "/login", "/roleList" -> authenticationRequired()
                "/getARecommendServer" -> recommendServer()
                "/recommendServerList" -> recommendServer()
                "/selectServerList" -> serverPage(params["offset"]?.firstOrNull()?.toIntOrNull() ?: 0)
                "/serverMaintenanceInfo" -> maintenanceInfo()
                else -> JSONObject().put("ret", 404).put("errMsg", "not found")
            }
        } catch (e: IllegalArgumentException) {
            ServerLog.add(context, "网关参数拒绝：${endpoint(session.uri)} reason=${e.message}")
            return json(NanoHTTPD.Response.Status.BAD_REQUEST,
                JSONObject().put("ret", 400).put("errMsg", e.message ?: "invalid request"))
        } catch (e: Exception) {
            ServerLog.add(context, "网关接口异常：${endpoint(session.uri)} type=${e.javaClass.simpleName}")
            return json(NanoHTTPD.Response.Status.INTERNAL_ERROR,
                JSONObject().put("ret", 500).put("errMsg", "gateway internal error"))
        }
        val safeServiceId = params["serviceId"]?.firstOrNull().orEmpty()
        val safeVersion = params["version"]?.firstOrNull().orEmpty()
        ServerLog.add(context,
            "网关 ${session.method} ${endpoint(session.uri)} -> ret=${body.optInt("ret", -1)}" +
                " serviceId=$safeServiceId version=$safeVersion responseKeys=${body.keys().asSequence().toList().joinToString(",")}")
        return json(NanoHTTPD.Response.Status.OK, body)
    }


    private fun versionInfo(requestedVersion: String, context: Context): JSONObject {
        val version = requestedVersion.takeIf { it.matches(Regex("[0-9]+(\\.[0-9]+){1,3}")) }
            ?: ResourceCatalog.version(context)
        return JSONObject()
            .put("ret", 0)
            .put("ts", false)
            .put("updateUrl", "http://127.0.0.1:8787")
            .put("version", version)
    }

    /** UID-only login and role-list requests are deliberately disabled. */
    private fun authenticationRequired(): JSONObject = JSONObject()
        .put("ret", 401)
        .put("errMsg", "账号密码认证后才能登录")

    private fun recommendServer(): JSONObject {
        val server = serverEntry()
        return JSONObject()
            .put("ret", 0)
            .put("serverLists", JSONArray().put(server))
            .put("server", server)
    }

    private fun serverPage(offset: Int): JSONObject = JSONObject()
        .put("ret", 0)
        .put("offset", offset)
        .put("serverLists", JSONArray().put(serverEntry()))

    private fun serverEntry(): JSONObject = JSONObject()
        // Include common identifier aliases while the exact JSON-to-id parameter
        // mapping in ParseServerConfig is still being verified from native code.
        .put("id", TEST_SERVER_ID)
        .put("serverId", TEST_SERVER_ID)
        .put("sid", TEST_SERVER_ID)
        .put("name", TEST_SERVER_NAME)
        .put("ip", TEST_SERVER_HOST)
        .put("port", TEST_SERVER_PORT)
        // Exact endpoint key spellings recovered from current APK IL2CPP string literals.
        .put("serverIp", TEST_SERVER_HOST)
        .put("serverPort", TEST_SERVER_PORT)
        .put("recommend", 1)
        .put("status", 1)
        .put("serverStatus", 1)
        .put("serverLoadStatus", 1)
        .put("platform", "android")
        .put("areaCode", "intl")
        .put("whiteliststatus", 0)
        .put("whitelistStatus", 0)
        .put("maintenanceNotice", "")
        .put("type", 0)
        .put("debug", false)
        .put("isDebug", false)

    private fun maintenanceInfo(): JSONObject = JSONObject()
        .put("ret", 0)
        .put("inWhiteList", true)
        .put("serverInfo", JSONObject()
            .put("serverStatus", 1)
            .put("maintenanceNotice", ""))

    private fun json(status: NanoHTTPD.Response.IStatus, body: JSONObject): NanoHTTPD.Response =
        NanoHTTPD.newFixedLengthResponse(status, "application/json; charset=utf-8", body.toString())
}
