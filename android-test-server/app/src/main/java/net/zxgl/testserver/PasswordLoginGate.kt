package net.zxgl.testserver

import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory authorization created only after successful local account/password login.
 * The client receives no bearer ticket: it carries its normal UID in CSLogin.field3.
 * The grant is short-lived and consumed by the first TCP CSLogin for that UID.
 */
internal class PasswordLoginGate(
    private val ttlMillis: Long = DEFAULT_TTL_MILLIS,
    private val clock: () -> Long = System::currentTimeMillis
) {
    private data class Grant(val accountId: Long, val expiresAt: Long)

    private val grants = ConcurrentHashMap<String, Grant>()

    fun authorize(uid: String, accountId: Long) {
        require(uid.isNotBlank())
        require(accountId > 0L)
        grants[uid] = Grant(accountId, clock() + ttlMillis)
    }

    fun authorizedAccountId(uid: String): Long? {
        if (uid.isBlank()) return null
        val grant = grants[uid] ?: return null
        if (grant.expiresAt <= clock()) {
            grants.remove(uid, grant)
            return null
        }
        return grant.accountId
    }

    fun consume(uid: String): Long? {
        if (uid.isBlank()) return null
        val grant = grants.remove(uid) ?: return null
        return grant.accountId.takeIf { grant.expiresAt > clock() }
    }

    fun clear() = grants.clear()

    companion object {
        const val DEFAULT_TTL_MILLIS = 5 * 60 * 1000L
    }
}

internal object LocalPasswordLoginGate {
    private val gate = PasswordLoginGate()

    fun authorize(uid: String, accountId: Long) = gate.authorize(uid, accountId)
    fun authorizedAccountId(uid: String): Long? = gate.authorizedAccountId(uid)
    fun consume(uid: String): Long? = gate.consume(uid)
    fun clear() = gate.clear()
}
