package net.zxgl.testserver

import android.content.Context
import fi.iki.elonen.NanoHTTPD
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Local HTTP gateway shim. The client patch redirects selected API calls to
 * 127.0.0.1:19011 using short paths (for example /login), while the bundled
 * SERVER_LIST_HOST path can still reach game-prefixed API aliases on port 8787.
 * Passwordless local test login uses an installation-bound guest identity; optional bearer tickets remain supported for other flows.
 */
object ClientGatewayProtocol {
    private const val TEST_SERVER_ID = 1

    private val endpointPaths = setOf(
        "/getVersion", "/login", "/roleList", "/getARecommendServer",
        "/recommendServerList", "/selectServerList", "/serverMaintenanceInfo"
    )

    private fun endpoint(path: String): String {
        // The stock client combines SERVER_LIST_HOST (/game/) and SERVER_FOLDER (test).
        // Accept both /game/test/<api> and the patched short /game/<api> aliases.
        val normalized = path.removePrefix("/game")
        return when {
            normalized.startsWith("/test/") -> normalized.removePrefix("/test")
            normalized == "/test" -> "/"
            else -> normalized
        }
    }

    fun handles(path: String): Boolean = endpoint(path) in endpointPaths

    fun serve(context: Context, session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response {
        val path = endpoint(session.uri)
        if (path == "/login") {
            if (session.method == NanoHTTPD.Method.GET) {
                ServerLog.add(context, "拒绝 GET 免密登录；必须使用账号密码 POST")
                return json(NanoHTTPD.Response.Status.METHOD_NOT_ALLOWED,
                    JSONObject().put("ret", 405).put("errMsg", "请使用账号密码登录"))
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
                    PasswordLoginGrant.authorize(credentials.account.uid)
                    ServerLog.add(context, "网关账号密码认证成功，已建立一次性 TCP 登录授权 accountId=" + credentials.account.id)
                    json(NanoHTTPD.Response.Status.OK, loginResponse(credentials.account.uid, context))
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
                    // The password login response supplies the account UID. Resolve it
                    // server-side; the client does not need to hold or resend a bearer ticket.
                    val uid = parseUidOnlyRoleListParameters(session.parameters)
                    val account = db.findActiveAccountByUid(uid)
                        ?: return json(NanoHTTPD.Response.Status.UNAUTHORIZED, authenticationRequired())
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
                    ServerLog.add(context, "网关角色查询成功 accountId=" + account.id + " roles=" + roles.length())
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
                "/getARecommendServer" -> recommendServer(context)
                "/recommendServerList" -> recommendServer(context)
                "/selectServerList" -> {
                    val (offset, pageSize) = parseServerPageParameters(params)
                    serverPage(context, offset, pageSize)
                }
                "/serverMaintenanceInfo" -> maintenanceInfo(context, params)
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

    internal fun validateLegacyGuestRoleListParameters(parameters: Map<String, List<String>>) {
        val allowed = setOf("uid", "serviceId", "version")
        require(parameters.keys.all { it in allowed } && parameters.keys.contains("uid")) {
            "角色列表参数无效"
        }
        for (key in allowed) require(parameters[key].orEmpty().size <= 1) { "角色列表参数重复" }
        require(parameters["uid"]?.singleOrNull().orEmpty().length <= 256) { "UID 参数过长" }
        require(parameters["serviceId"]?.singleOrNull().orEmpty().length <= 32) { "serviceId 参数过长" }
        require(parameters["version"]?.singleOrNull().orEmpty().length <= 32) { "version 参数过长" }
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

    private fun loginResponse(uid: String, context: Context): JSONObject {
        // The stock client passes this root object directly to
        // ServerDataMgr.SetSelectServerData before requesting the server list.
        // Reuse the first real entry from the deployed recommend.json; never
        // fabricate a localhost server record or return an empty serverNum.
        val catalog = recommendServer(context)
        val servers = catalog.optJSONArray("serverLists")
            ?: throw IllegalStateException("recommend.json 缺少 serverLists")
        val selected = catalog.optJSONObject("server")
            ?: throw IllegalStateException("recommend.json 没有可用的默认区服")
        require(servers.length() > 0) { "recommend.json 区服列表为空" }

        val response = JSONObject()
            .put("ret", 0).put("cdk", "").put("token", "").put("uid", uid)
            .put("ts", false).put("debug", false).put("serverNum", servers.length())
            .put("result", JSONObject().put("status", 1))

        // Mirror the selected ServerData fields at the exact JSON root consumed
        // by OnSCLoginGateway / SetSelectServerData. Keep every configured
        // alias as supplied by recommend.json for client-build compatibility.
        val keys = selected.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            response.put(key, selected.get(key))
        }
        val selectedId = when {
            selected.has("sid") -> selected.get("sid")
            selected.has("id") -> selected.get("id")
            selected.has("serverId") -> selected.get("serverId")
            else -> JSONObject.NULL
        }
        response.put("lastLoginServerSId", selectedId)
        response.put("serverStatus", selected.optInt("status", selected.optInt("serverStatus", 0)))
        response.put("serverName", selected.optString("name", selected.optString("serverName", "")))
        return response
    }

    private fun versionInfo(requestedVersion: String, context: Context): JSONObject {
        // Never echo the client's requested version: doing so suppresses resource updates.
        val version = ResourceCatalog.version(context)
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

    /** Uses only the deployed recommend.json; no synthetic localhost server is generated. */
    private fun parseServerCatalog(text: String): Pair<JSONObject, JSONArray> {
        require(text.toByteArray(Charsets.UTF_8).size in 1..2_097_152) {
            "recommend.json 文件为空或超过 2 MiB"
        }
        val parsed = text.trim()
        val catalog: JSONObject
        val servers: JSONArray
        if (parsed.startsWith("[")) {
            servers = JSONArray(parsed)
            catalog = JSONObject().put("ret", 0).put("serverLists", servers)
        } else {
            catalog = JSONObject(parsed)
            servers = sequenceOf("serverLists", "serverList", "servers", "list", "data")
                .mapNotNull { key -> catalog.optJSONArray(key) }
                .firstOrNull()
                ?: catalog.optJSONObject("data")?.optJSONArray("serverLists")
                ?: throw IllegalArgumentException("recommend.json 缺少区服数组字段")
        }
        require(servers.length() in 1..10000) { "recommend.json 区服数量异常或为空" }
        return catalog to servers
    }

    /**
     * Load the real original-client server catalog. Prefer an operator-published copy,
     * then retrieve the exact CDN resource embedded in the stock APK. A VIP host is
     * only a fallback; no synthetic server records are ever created.
     */
    private fun loadServerCatalog(context: Context): Pair<JSONObject, JSONArray> {
        val local = ResourceCatalog.findFile(context, "recommend.json")
        if (local != null) {
            val localText = runCatching { local.readText(Charsets.UTF_8) }.getOrNull()
            if (localText != null) {
                val parsed = runCatching { parseServerCatalog(localText) }.getOrNull()
                if (parsed != null) return parsed
                ServerLog.add(context, "本地区服配置无效，将尝试同步原版 CDN")
            }
        }

        val sources = listOf(
            "https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ/recommend.json",
            "https://vip.123yx.com/4007151206/ZZ/recommend.json"
        )
        var lastError: Exception? = null
        for (source in sources) {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(source).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 10000
                    instanceFollowRedirects = true
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "ZXGL-TestServer/0.5")
                }
                val status = connection.responseCode
                require(status == HttpURLConnection.HTTP_OK) {
                    "原版区服 CDN HTTP $status"
                }
                val bytes = connection.inputStream.use { input ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= 2_097_152) { "原版 recommend.json 超过 2 MiB" }
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                }
                val text = bytes.toString(Charsets.UTF_8)
                val parsed = parseServerCatalog(text)

                // Cache atomically in the configured resource root so subsequent
                // login/list requests do not depend on CDN availability.
                val root = ResourceCatalog.root(context)
                    ?: throw IllegalStateException("无法访问服务端资源目录")
                val target = java.io.File(root, "recommend.json")
                val temp = java.io.File(root, ".recommend.json.download.tmp")
                temp.writeBytes(bytes)
                if (target.exists() && !target.delete()) {
                    temp.delete()
                    throw IllegalStateException("无法替换旧 recommend.json")
                }
                if (!temp.renameTo(target)) {
                    temp.delete()
                    throw IllegalStateException("无法缓存原版 recommend.json")
                }
                ServerLog.add(context,
                    "原版区服配置同步成功 source=" + URL(source).host +
                        " servers=" + parsed.second.length() + " bytes=" + bytes.size)
                return parsed
            } catch (e: Exception) {
                lastError = e
                ServerLog.add(context,
                    "原版区服配置同步失败 host=" + runCatching { URL(source).host }.getOrDefault("unknown") +
                        " type=" + e.javaClass.simpleName + " reason=" + (e.message ?: "unknown"))
            } finally {
                connection?.disconnect()
            }
        }

        if (local != null) {
            val text = runCatching { local.readText(Charsets.UTF_8) }.getOrNull()
            if (text != null) return parseServerCatalog(text)
        }
        throw IllegalStateException(
            "原版 recommend.json 尚未同步；CDN 获取失败：" + (lastError?.message ?: "unknown")
        )
    }

    private fun recommendServer(context: Context): JSONObject {
        val (catalog, servers) = loadServerCatalog(context)
        val response = JSONObject(catalog.toString())
        response.put("ret", catalog.optInt("ret", 0))
        response.put("serverLists", servers)
        if (!response.has("server") && servers.length() > 0) response.put("server", servers.optJSONObject(0))
        return response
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

    private fun serverPage(context: Context, offset: Int, pageSize: Int): JSONObject {
        val (catalog, allServers) = loadServerCatalog(context)
        val page = JSONArray()
        for (index in offset until minOf(offset + pageSize, allServers.length())) page.put(allServers.get(index))
        return JSONObject().put("ret", catalog.optInt("ret", 0))
            .put("offset", offset).put("pageSize", pageSize)
            .put("total", allServers.length()).put("serverLists", page)
    }

    private fun maintenanceInfo(context: Context, parameters: Map<String, List<String>>): JSONObject {
        val requestedId = parameters["serverId"]?.singleOrNull()?.takeIf { it.isNotBlank() }
            ?: return JSONObject().put("ret", 400).put("errMsg", "serverId 参数缺失")
        val (_, servers) = loadServerCatalog(context)
        val selected = (0 until servers.length()).asSequence()
            .mapNotNull { servers.optJSONObject(it) }
            .firstOrNull { server ->
                sequenceOf("id", "serverId", "sid", "serverSId").any { key ->
                    server.opt(key)?.toString() == requestedId
                }
            } ?: return JSONObject().put("ret", 404).put("errMsg", "区服不在当前 recommend.json 配置中")
        val status = when {
            selected.has("serverStatus") -> selected.optInt("serverStatus", 0)
            selected.has("status") -> selected.optInt("status", 0)
            else -> 0
        }
        val info = JSONObject().put("serverStatus", status)
        if (selected.has("maintenanceNotice")) info.put("maintenanceNotice", selected.optString("maintenanceNotice"))
        return JSONObject().put("ret", 0).put("inWhiteList", false).put("serverInfo", info)
    }

    private fun json(status: NanoHTTPD.Response.IStatus, body: JSONObject): NanoHTTPD.Response =
        NanoHTTPD.newFixedLengthResponse(status, "application/json; charset=utf-8", body.toString()).apply {
            addHeader("Cache-Control", "no-store")
            addHeader("Pragma", "no-cache")
            addHeader("X-Content-Type-Options", "nosniff")
        }
}
