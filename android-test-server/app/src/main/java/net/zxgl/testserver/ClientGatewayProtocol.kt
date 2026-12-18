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
        val uid = params["uid"]?.firstOrNull().orEmpty()
        val body = try {
            when (endpoint(session.uri)) {
                "/getVersion" -> versionInfo(params["version"]?.firstOrNull().orEmpty(), context)
                "/login" -> gatewayLogin(context, uid)
                "/roleList" -> roleList(context, uid)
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
        val tokenLength = body.optString("token").length
        ServerLog.add(context,
            "网关 ${session.method} ${endpoint(session.uri)} -> ret=${body.optInt("ret", -1)}" +
                " uidLength=${uid.length} serviceId=$safeServiceId version=$safeVersion" +
                " tokenLength=$tokenLength responseKeys=${body.keys().asSequence().toList().joinToString(",")}")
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

    private fun gatewayLogin(context: Context, uid: String): JSONObject {
        val database = GameDatabase(context)
        val account = try {
            database.loginOrCreateAccount(uid)
        } finally {
            database.close()
        }
        val response = JSONObject()
            .put("ret", 0)
            .put("cdk", "")
            .put("token", "zx-local-test-ticket")
            .put("uid", account.uid)
            .put("ts", false)
            .put("lastLoginServerSId", TEST_SERVER_ID.toString())
            .put("serverStatus", 1)
            .put("serverName", TEST_SERVER_NAME)
            .put("debug", false)
            .put("serverNum", 1)
            .put("result", JSONObject().put("status", 1))

        // OnSCLoginGateway passes the whole login JSON to
        // ServerDataMgr.SetSelectServerData(JsonData). That native parser
        // reads the selected server's "sid" and ServerData fields from
        // this same root object, not from the later server-list response.
        val selectedServer = serverEntry()
        val keys = selectedServer.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            response.put(key, selectedServer.get(key))
        }
        return response
    }

    private fun roleList(context: Context, uid: String): JSONObject {
        val db = GameDatabase(context)
        return try {
            val account = db.findAccount(uid)
            val roles = JSONArray()
            if (account != null) {
                db.listRoles(account.id, TEST_SERVER_ID).forEach { role ->
                    roles.put(JSONObject()
                        .put("roleId", role.id)
                        .put("id", role.id)
                        .put("name", role.name)
                        .put("characterSn", role.characterSn)
                        .put("profession", role.profession)
                        .put("level", role.level)
                        .put("sid", TEST_SERVER_ID))
                }
            }
            JSONObject()
                .put("ret", 0)
                .put("errMsg", "")
                .put("serverNum", 1)
                .put("roleList", roles)
        } finally {
            db.close()
        }
    }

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
