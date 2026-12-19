package net.zxgl.testserver

import android.content.Context
import android.provider.Settings
import java.util.UUID
import fi.iki.elonen.NanoHTTPD
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local HTTP gateway shim. The client patch redirects selected API calls to
 * 127.0.0.1:19011 using short paths (for example /login), while the bundled
 * SERVER_LIST_HOST path can still reach game-prefixed API aliases on port 8787.
 * Web-account password login is handled here; game TCP sessions still require a separate ticket handshake.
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
        val path = endpoint(session.uri)
        if (path == "/login") {
            if (session.method == NanoHTTPD.Method.GET) {
                // The stock client uses a GET UID handoff. Log only parameter names,
                // UID length and token presence; never write UID or SDK token values.
                val rawUid = session.parameters["uid"]?.singleOrNull()
                val queryKeys = session.parameters.keys.sorted().joinToString(",")
                val tokenPresent = !session.parameters["token"].orEmpty().singleOrNull().isNullOrBlank()
                ServerLog.add(
                    context,
                    "网关 GET 登录请求 queryKeys=$queryKeys uidLength=${rawUid?.length ?: 0} tokenPresent=$tokenPresent"
                )
                return try {
                    validateLegacyAutoLoginParameters(session.parameters)
                    val db = GameDatabase(context)
                    try {
                        // The legacy client may send a platform UID/token. Passwordless
                        // test identity is server-assigned and bound to this server-app
                        // installation; client-supplied identity values are never trusted.
                        val account = db.findOrCreateGuestAccount(guestDeviceIdentity(context))
                        ServerLog.add(context, "网关 GET 自动免密登录成功 ret=0 accountId=" + account.id)
                        json(NanoHTTPD.Response.Status.OK, loginResponse(account.uid))
                    } finally {
                        db.close()
                    }
                } catch (e: IllegalArgumentException) {
                    ServerLog.add(
                        context,
                        "网关 GET 登录参数拒绝 ret=400 uidLength=${rawUid?.length ?: 0} reason=${e.message ?: "invalid"}"
                    )
                    json(NanoHTTPD.Response.Status.BAD_REQUEST,
                        JSONObject().put("ret", 400).put("errMsg", e.message ?: "登录请求无效"))
                } catch (e: Exception) {
                    ServerLog.add(context, "网关 UID 登录异常：" + e.javaClass.simpleName)
                    json(NanoHTTPD.Response.Status.INTERNAL_ERROR,
                        JSONObject().put("ret", 500).put("errMsg", "gateway internal error"))
                }
            }
            if (session.method != NanoHTTPD.Method.POST) return json(
                NanoHTTPD.Response.Status.METHOD_NOT_ALLOWED,
                JSONObject().put("ret", 405).put("errMsg", "method not allowed")
            )
            return try {
                val contentType = session.headers["content-type"]?.substringBefore(';')?.trim()?.lowercase()
                if (contentType != "application/x-www-form-urlencoded") return json(
                    NanoHTTPD.Response.Status.UNSUPPORTED_MEDIA_TYPE,
                    JSONObject().put("ret", 415).put("errMsg", "登录请求格式错误")
                )
                require(session.queryParameterString.isNullOrBlank()) { "登录请求不能包含 URL 参数" }
                val files = HashMap<String, String>()
                session.parseBody(files)
                val form = parseLoginParameters(session.parameters)
                val username = form.getValue("username")
                // The original client login screen only supplies username/password.
                // UID is assigned at registration and is always read from the account row.
                val requestedUid = form["uid"]
                val password = form.getValue("password").toCharArray()
                val db = GameDatabase(context)
                try {
                    val credentials = db.findWebCredentials(username)
                    val passwordOk = if (credentials == null) {
                        WebAccountAuth.burnPassword(password)
                        false
                    } else {
                        WebAccountAuth.verifyPassword(password, credentials.saltBase64, credentials.hashBase64)
                    }
                    // Never trust a client-supplied UID as the identity source.
                    // For older patched clients that still send it, require an exact match;
                    // for the stock username/password form, resolve UID from the account row.
                    val uidMatches = requestedUid == null || credentials?.account?.uid == requestedUid
                    if (credentials == null || !credentials.enabled || !passwordOk || !uidMatches) {
                        ServerLog.add(context, "网关账号密码认证失败")
                        return json(NanoHTTPD.Response.Status.OK, authenticationFailed())
                    }
                    ServerLog.add(context, "网关账号密码认证成功（免票据） accountId=" + credentials.account.id)
                    json(NanoHTTPD.Response.Status.OK, loginResponse(credentials.account.uid))
                } finally {
                    db.close()
                }
            } catch (e: IllegalArgumentException) {
                json(NanoHTTPD.Response.Status.BAD_REQUEST,
                    JSONObject().put("ret", 400).put("errMsg", e.message ?: "登录请求无效"))
            } catch (e: Exception) {
                ServerLog.add(context, "网关登录异常：" + e.javaClass.simpleName)
                json(NanoHTTPD.Response.Status.INTERNAL_ERROR,
                    JSONObject().put("ret", 500).put("errMsg", "gateway internal error"))
            }
        }
        if (path == "/roleList") {
            if (session.method != NanoHTTPD.Method.GET && session.method != NanoHTTPD.Method.HEAD) return json(
                NanoHTTPD.Response.Status.METHOD_NOT_ALLOWED,
                JSONObject().put("ret", 405).put("errMsg", "method not allowed")
            )
            return try {
                val db = GameDatabase(context)
                try {
                    // Legacy client compatibility: allow a six-digit UID query on the isolated test server.
                    // If a Bearer ticket is present, it takes precedence and remains account-bound.
                    val token = bearerToken(session.headers["authorization"])
                    val account = if (token != null) {
                        val digest = WebAccountAuth.digestPresentedTicket(token)
                            ?: return json(NanoHTTPD.Response.Status.UNAUTHORIZED, authenticationRequired())
                        db.resolveAuthTicket(digest, System.currentTimeMillis())
                    } else {
                        val uid = parseUidOnlyRoleListParameters(session.parameters)
                        db.findActiveAccountByUid(uid)
                    } ?: return json(NanoHTTPD.Response.Status.UNAUTHORIZED, authenticationRequired())
                    val roles = JSONArray()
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
                    ServerLog.add(context, "网关 UID 角色查询成功 accountId=" + account.id + " roles=" + roles.length())
                    json(NanoHTTPD.Response.Status.OK,
                        JSONObject().put("ret", 0).put("errMsg", "").put("serverNum", 1).put("roleList", roles))
                } finally {
                    db.close()
                }
            } catch (e: Exception) {
                ServerLog.add(context, "网关角色查询异常：" + e.javaClass.simpleName)
                json(NanoHTTPD.Response.Status.INTERNAL_ERROR,
                    JSONObject().put("ret", 500).put("errMsg", "gateway internal error"))
            }
        }
        if (session.method != NanoHTTPD.Method.GET && session.method != NanoHTTPD.Method.HEAD) return json(
            NanoHTTPD.Response.Status.METHOD_NOT_ALLOWED,
            JSONObject().put("ret", 405).put("errMsg", "method not allowed")
        )
        val params = session.parameters
        val body = try {
            when (path) {
                "/getVersion" -> versionInfo(params["version"]?.firstOrNull().orEmpty(), context)
                "/getARecommendServer" -> recommendServer()
                "/recommendServerList" -> recommendServer()
                "/selectServerList" -> {
                    val (offset, pageSize) = parseServerPageParameters(params)
                    serverPage(offset, pageSize)
                }
                "/serverMaintenanceInfo" -> maintenanceInfo()
                else -> JSONObject().put("ret", 404).put("errMsg", "not found")
            }
        } catch (e: IllegalArgumentException) {
            ServerLog.add(context, "网关参数拒绝：" + path + " reason=" + e.message)
            return json(NanoHTTPD.Response.Status.BAD_REQUEST,
                JSONObject().put("ret", 400).put("errMsg", e.message ?: "invalid request"))
        } catch (e: Exception) {
            ServerLog.add(context, "网关接口异常：" + path + " type=" + e.javaClass.simpleName)
            return json(NanoHTTPD.Response.Status.INTERNAL_ERROR,
                JSONObject().put("ret", 500).put("errMsg", "gateway internal error"))
        }
        ServerLog.add(context,
            "网关 " + session.method + " " + path + " -> ret=" + body.optInt("ret", -1) +
                " serviceId=" + params["serviceId"]?.firstOrNull().orEmpty() +
                " version=" + params["version"]?.firstOrNull().orEmpty() +
                " responseKeys=" + body.keys().asSequence().toList().joinToString(","))
        return json(NanoHTTPD.Response.Status.OK, body)
    }

    internal fun validateLegacyAutoLoginParameters(parameters: Map<String, List<String>>) {
        val allowed = setOf("uid", "serviceId", "version", "token")
        require(parameters.keys.all { it in allowed }) { "登录参数无效" }
        for (key in allowed) require(parameters[key].orEmpty().size <= 1) { "登录请求字段重复" }
        require(parameters["uid"]?.singleOrNull().orEmpty().length <= 256) { "UID 参数过长" }
        require(parameters["token"]?.singleOrNull().orEmpty().length <= 2048) { "Token 参数过长" }
        require(parameters["serviceId"]?.singleOrNull().orEmpty().length <= 32) { "serviceId 参数过长" }
        require(parameters["version"]?.singleOrNull().orEmpty().length <= 32) { "version 参数过长" }
    }

    private fun guestDeviceIdentity(context: Context): String {
        val androidId = Settings.Secure.getString(
            context.contentResolver, Settings.Secure.ANDROID_ID
        )?.takeIf { it.isNotBlank() && it != "9774d56d682e549c" }
        if (androidId != null) return "android-id:$androidId"

        val prefs = context.getSharedPreferences("guest_login_identity", Context.MODE_PRIVATE)
        val saved = prefs.getString("install_id", null)
        if (!saved.isNullOrBlank()) return "install-id:$saved"
        val generated = UUID.randomUUID().toString()
        check(prefs.edit().putString("install_id", generated).commit()) {
            "无法保存本机测试身份"
        }
        return "install-id:$generated"
    }

    internal fun parseUidOnlyLoginParameters(parameters: Map<String, List<String>>): String {
        val allowed = setOf("uid", "serviceId", "version", "token")
        require(parameters.keys.all { it in allowed } && parameters.keys.contains("uid")) {
            "UID 登录参数无效"
        }
        for (key in allowed) require(parameters[key].orEmpty().size <= 1) { "登录请求字段重复" }
        val uid = parameters["uid"]?.singleOrNull().orEmpty()
        require(uid.matches(Regex("[0-9]{6}"))) { "UID 必须为六位数字" }
        return uid
    }

    internal fun parseUidOnlyRoleListParameters(parameters: Map<String, List<String>>): String {
        val allowed = setOf("uid", "serviceId", "version")
        require(parameters.keys.all { it in allowed } && parameters.keys.contains("uid")) {
            "角色列表 UID 参数无效"
        }
        for (key in allowed) require(parameters[key].orEmpty().size <= 1) { "角色列表参数重复" }
        val uid = parameters["uid"]?.singleOrNull().orEmpty()
        require(uid.matches(Regex("[0-9]{6}"))) { "UID 必须为六位数字" }
        return uid
    }

    internal fun parseLoginParameters(parameters: Map<String, List<String>>): Map<String, String> {
        val required = setOf("username", "password")
        val allowed = required + "uid"
        require(parameters.keys.containsAll(required) && parameters.keys.all { it in allowed }) {
            "账号或密码不能为空"
        }
        val values = LinkedHashMap<String, String>()
        for (key in parameters.keys) {
            val entries = parameters[key].orEmpty()
            require(entries.size == 1) { "登录请求字段重复" }
            values[key] = entries.single()
        }
        val encodedSize = values.entries.sumOf {
            it.key.toByteArray(Charsets.UTF_8).size + it.value.toByteArray(Charsets.UTF_8).size
        }
        require(encodedSize in 1..4096) { "登录请求内容为空或过大" }
        require(values.getValue("username").matches(Regex("[A-Za-z0-9_]{3,16}"))) { "账号或密码错误" }
        require(values.getValue("password").length in 6..32) { "账号或密码错误" }
        values["uid"]?.let { require(it.matches(Regex("[0-9]{6}"))) { "UID 必须为六位数字" } }
        return values
    }

    private fun parseLoginBody(rawBody: String): Map<String, String> {
        require(rawBody.toByteArray(Charsets.UTF_8).size in 1..4096) { "登录请求内容为空或过大" }
        val values = LinkedHashMap<String, String>()
        rawBody.split('&').forEach { part ->
            if (part.isEmpty()) return@forEach
            val separator = part.indexOf('=')
            val key = java.net.URLDecoder.decode(if (separator >= 0) part.substring(0, separator) else part, "UTF-8")
            val value = java.net.URLDecoder.decode(if (separator >= 0) part.substring(separator + 1) else "", "UTF-8")
            require(key in setOf("username", "password", "uid")) { "登录请求包含未知字段" }
            require(!values.containsKey(key)) { "登录请求字段重复" }
            values[key] = value
        }
        require(values.keys.containsAll(setOf("username", "password"))) { "账号或密码不能为空" }
        require(values.getValue("username").matches(Regex("[A-Za-z0-9_]{3,16}"))) { "账号或密码错误" }
        require(values.getValue("password").length in 6..32) { "账号或密码错误" }
        values["uid"]?.let { require(it.matches(Regex("[0-9]{6}"))) { "UID 必须为六位数字" } }
        return values
    }

    private fun bearerToken(header: String?): String? {
        if (header.isNullOrBlank() || header.length > 128) return null
        val match = Regex("(?i)^Bearer ([A-Za-z0-9_-]{40,64})$").matchEntire(header.trim()) ?: return null
        return match.groupValues[1]
    }

    private fun authenticationFailed(): JSONObject =
        JSONObject().put("ret", 1).put("errMsg", "账号或密码错误")

    private fun loginResponse(uid: String): JSONObject {
        val response = JSONObject()
            .put("ret", 0)
            .put("cdk", "")
            .put("token", "")
            .put("uid", uid)
            .put("ts", false)
            .put("lastLoginServerSId", TEST_SERVER_ID.toString())
            .put("serverStatus", 1)
            .put("serverName", TEST_SERVER_NAME)
            .put("debug", false)
            .put("serverNum", 1)
            .put("result", JSONObject().put("status", 1))
        val selectedServer = serverEntry()
        val keys = selectedServer.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            response.put(key, selectedServer.get(key))
        }
        return response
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

    /** Requests without a valid account-bound bearer ticket are rejected. */
    private fun authenticationRequired(): JSONObject = JSONObject()
        .put("ret", 401)
        .put("errMsg", "登录凭证无效或已过期，请重新登录")

    private fun recommendServer(): JSONObject {
        val server = serverEntry()
        return JSONObject()
            .put("ret", 0)
            .put("serverLists", JSONArray().put(server))
            .put("server", server)
    }

    internal fun parseServerPageParameters(parameters: Map<String, List<String>>): Pair<Int, Int> {
        fun singleInt(name: String): Int {
            val values = parameters[name].orEmpty()
            require(values.size == 1) { "服务器列表分页参数无效" }
            return values.single().toIntOrNull()
                ?: throw IllegalArgumentException("服务器列表分页参数无效")
        }
        val offset = singleInt("offset")
        val pageSize = singleInt("pageSize")
        require(offset >= 0) { "服务器列表分页参数无效" }
        require(pageSize in 1..100) { "服务器列表分页参数无效" }
        return offset to pageSize
    }

    private fun serverPage(offset: Int, pageSize: Int): JSONObject {
        val servers = listOf(serverEntry()).drop(offset).take(pageSize)
        val serverList = JSONArray()
        servers.forEach(serverList::put)
        return JSONObject()
            .put("ret", 0)
            .put("offset", offset)
            .put("serverLists", serverList)
    }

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
        NanoHTTPD.newFixedLengthResponse(status, "application/json; charset=utf-8", body.toString()).apply {
            addHeader("Cache-Control", "no-store")
            addHeader("Pragma", "no-cache")
            addHeader("X-Content-Type-Options", "nosniff")
        }
}
