package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import fi.iki.elonen.NanoHTTPD
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Local game gateway. Password login is deliberately separate from the legacy
 * GET /login contract: the old UID-only request cannot authenticate an account.
 * The issued opaque ticket is shared with CSLogin.field4 and stored by digest only.
 */

/**
 * Client contract recovered from UI_LoginServerList.ParseMyServerConfig.
 * Keep the role object nested separately from the server connection record.
 */
internal fun buildClientRoleListEntry(role: GameDatabase.Role): JSONObject {
    val roleData = JSONObject()
        .put("id", role.id)
        .put("accountId", role.accountId)
        .put("profession", role.profession)
        .put("name", role.name)
        .put("level", role.level)
        .put("headIcon", role.faceId)
        .put("isForbid", false)
        .put("lastLoginTime", role.lastLoginAt)
        .put("forbidTime", 0)
        .put("forbidReason", "")
    return JSONObject()
        .put("serverId", 1)
        .put("serverName", "诛仙归来首区")
        .put("serverIp", "127.0.0.1")
        .put("serverPort", GameTcpProtocolServer.DEFAULT_PORT)
        .put("serverStatus", 1)
        .put("status", 1)
        .put("role", roleData)
}

object ClientGatewayProtocol {
    private const val SERVER_ID = 1
    private const val TICKET_TTL_MS = 5 * 60 * 1000L
    private val random = SecureRandom()
    private val dummySalt = ByteArray(16) { (it * 13 + 7).toByte() }

    fun handles(path: String): Boolean {
        val normalized = if (path.startsWith("/game/")) path.removePrefix("/game") else path
        return normalized == "/login" || normalized == "/api/auth/login" || normalized == "/api/auth/register" || normalized == "/roleList" ||
            normalized == "/getVersion" || normalized == "/getARecommendServer" ||
            normalized == "/recommendServerList" || normalized == "/selectServerList" ||
            normalized == "/serverMaintenanceInfo"
    }

    fun serve(context: Context, session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response {
        val path = session.uri.removePrefix("/game").ifEmpty { "/" }
        return when {
            path == "/api/auth/register" && session.method == NanoHTTPD.Method.POST ->
                registerAccount(context, session)
            path == "/api/auth/login" && session.method == NanoHTTPD.Method.POST ->
                passwordLogin(context, session)
            path == "/login" && session.method == NanoHTTPD.Method.GET ->
                legacyUidLogin(context, session)
            path == "/roleList" && session.method == NanoHTTPD.Method.GET ->
                roleList(context, session)
            path == "/getVersion" && session.method == NanoHTTPD.Method.GET ->
                json(NanoHTTPD.Response.Status.OK, JSONObject().put("ret", 0)
                    .put("ts", false).put("version", ResourceCatalog.version(context)))
            path == "/getARecommendServer" || path == "/recommendServerList" ->
                json(NanoHTTPD.Response.Status.OK, serverList())
            path == "/selectServerList" ->
                json(NanoHTTPD.Response.Status.OK, JSONObject().put("ret", 0)
                    .put("serverLists", JSONArray().put(serverEntry())))
            path == "/serverMaintenanceInfo" ->
                json(NanoHTTPD.Response.Status.OK, JSONObject().put("ret", 0)
                    .put("inWhiteList", true).put("serverInfo", JSONObject().put("serverStatus", 1)))
            else -> json(NanoHTTPD.Response.Status.METHOD_NOT_ALLOWED,
                JSONObject().put("ret", 405).put("errMsg", "method not allowed"))
        }
    }

    private fun registerAccount(context: Context, session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response {
        val body = readJsonBody(session)
        val username = body.optString("username", "")
        val password = body.optString("password", "")
        if (!username.matches(Regex("[A-Za-z0-9_]{3,16}")) || password.length !in 6..32) {
            burnPasswordCheck(password.toCharArray())
            return json(NanoHTTPD.Response.Status.BAD_REQUEST,
                JSONObject().put("ret", 400).put("errMsg", "账号需为3-16位字母数字下划线，密码需为6-32位"))
        }
        val database = GameDatabase(context)
        return try {
            val uid = database.registerWebAccountWithUid(username, password.toCharArray())
                ?: return json(NanoHTTPD.Response.Status.CONFLICT,
                    JSONObject().put("ret", 409).put("errMsg", "账号名已被使用"))
            ServerLog.add(context, "网关账号注册成功 uidLength=" + uid.length)
            json(NanoHTTPD.Response.Status.CREATED,
                JSONObject().put("ret", 0).put("uid", uid).put("message", "注册成功"))
        } finally {
            database.close()
        }
    }

    private fun passwordLogin(context: Context, session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response {
        val body = readJsonBody(session)
        val username = body.optString("username", "")
        val password = body.optString("password", "")
        if (!username.matches(Regex("[A-Za-z0-9_]{3,16}")) || password.length !in 6..32) {
            burnPasswordCheck(password.toCharArray())
            return authFailure()
        }

        val database = GameDatabase(context)
        try {
            val credentials = database.findWebCredentials(username)
            val passwordChars = password.toCharArray()
            val verified = try {
                verifyPassword(passwordChars, credentials?.saltBase64, credentials?.hashBase64)
            } finally {
                passwordChars.fill(Char.MIN_VALUE)
            }
            if (credentials == null || !credentials.enabled || !verified) return authFailure()

            val rawTicket = ByteArray(32).also { random.nextBytes(it) }
            val ticket = Base64.encodeToString(
                rawTicket, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
            )
            rawTicket.fill(0)
            val digest = sha256Hex(ticket.toByteArray(Charsets.UTF_8))
            val now = System.currentTimeMillis()
            if (!database.storeAuthTicket(credentials.account.id, digest, now, now + TICKET_TTL_MS)) {
                return json(NanoHTTPD.Response.Status.INTERNAL_ERROR,
                    JSONObject().put("ret", 500).put("errMsg", "无法创建登录会话"))
            }
            ServerLog.add(context, "网关账号认证成功 uidLength=${credentials.account.uid.length}")
            return json(NanoHTTPD.Response.Status.OK, JSONObject()
                .put("ret", 0).put("uid", credentials.account.uid)
                .put("token", ticket).put("expiresAt", now + TICKET_TTL_MS)
                .put("serverNum", 1).put("lastLoginServerSId", SERVER_ID.toString())
                .put("serverStatus", 1).put("serverName", "诛仙归来首区")
                .put("debug", false).put("result", JSONObject().put("status", 1)))
        } finally {
            database.close()
        }
    }

    private fun verifyPassword(password: CharArray, saltText: String?, hashText: String?): Boolean {
        val hasStoredVerifier = !saltText.isNullOrBlank() && !hashText.isNullOrBlank()
        val salt = if (hasStoredVerifier) {
            try { Base64.decode(saltText, Base64.DEFAULT) } catch (_: Exception) { dummySalt }
        } else dummySalt
        val expected = if (hasStoredVerifier) {
            try { Base64.decode(hashText, Base64.DEFAULT) } catch (_: Exception) { ByteArray(32) }
        } else ByteArray(32)
        val spec = PBEKeySpec(password, salt, 160_000, 256)
        val actual = try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
        val matches = MessageDigest.isEqual(actual, expected)
        actual.fill(0)
        expected.fill(0)
        return hasStoredVerifier && matches
    }

    private fun burnPasswordCheck(password: CharArray) {
        val spec = PBEKeySpec(password, dummySalt, 160_000, 256)
        try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded.fill(0)
        } finally {
            spec.clearPassword()
            password.fill(Char.MIN_VALUE)
        }
    }

    /**
     * Local-only compatibility login for the original client.
     * GatewayHttpServer binds to 127.0.0.1 and /game traffic on the management
     * listener is separately restricted to loopback, so this endpoint uses
     * the client's existing six-digit UID without creating a bearer ticket.
     */
    private fun legacyUidLogin(context: Context, session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response {
        val uid = session.parameters["uid"]?.firstOrNull().orEmpty()
        val database = GameDatabase(context)
        return try {
            val account = database.findActiveAccountByUid(uid) ?: return authFailure()
            json(NanoHTTPD.Response.Status.OK, JSONObject()
                .put("ret", 0).put("uid", account.uid)
                .put("serverNum", 1).put("lastLoginServerSId", SERVER_ID.toString())
                .put("serverStatus", 1).put("serverName", "诛仙归来首区")
                .put("debug", false).put("result", JSONObject().put("status", 1)))
        } finally {
            database.close()
        }
    }

    /** Local-only role lookup uses the same UID already supplied by the client. */
    private fun roleList(context: Context, session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response {
        val uid = session.parameters["uid"]?.firstOrNull().orEmpty()
        val database = GameDatabase(context)
        return try {
            val owner = database.findActiveAccountByUid(uid) ?: return authFailure()
            val roles = JSONArray()
            database.listRoles(owner.id, SERVER_ID).forEach { role ->
                roles.put(buildClientRoleListEntry(role))
            }
            json(NanoHTTPD.Response.Status.OK, JSONObject().put("ret", 0)
                .put("errMsg", "").put("serverNum", 1).put("roleList", roles))
        } finally {
            database.close()
        }
    }

    private fun serverList(): JSONObject =
        JSONObject().put("ret", 0).put("serverLists", JSONArray().put(serverEntry()))
            .put("server", serverEntry())

    private fun serverEntry(): JSONObject = JSONObject()
        .put("id", SERVER_ID).put("serverId", SERVER_ID).put("sid", SERVER_ID)
        .put("name", "诛仙归来首区").put("ip", "127.0.0.1").put("port", GameTcpProtocolServer.DEFAULT_PORT)
        .put("status", 1).put("serverStatus", 1).put("serverLoadStatus", 1)
        .put("areaCode", "intl").put("whitelistStatus", 1)
        .put("maintenanceNotice", "").put("type", 0).put("debug", false)
        .put("recommend", 1)

    private fun authFailure(): NanoHTTPD.Response =
        json(NanoHTTPD.Response.Status.UNAUTHORIZED,
            JSONObject().put("ret", 401).put("code", "AUTH_FAILED").put("errMsg", "账号或密码错误"))

    private fun readJsonBody(session: NanoHTTPD.IHTTPSession): JSONObject {
        val files = HashMap<String, String>()
        session.parseBody(files)
        return JSONObject(files["postData"] ?: "{}")
    }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun json(status: NanoHTTPD.Response.IStatus, body: JSONObject): NanoHTTPD.Response =
        NanoHTTPD.newFixedLengthResponse(status, "application/json; charset=utf-8", body.toString())
}
