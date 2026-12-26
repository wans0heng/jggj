package net.zxgl.testserver

import java.util.concurrent.ConcurrentHashMap

/**
 * Short-lived, one-use bridge from successful HTTP username/password login
 * to the game's legacy UID-only CSLogin packet. No bearer ticket is sent by
 * or stored on the client.
 */
internal object PasswordLoginGrant {
    private const val TTL_MS = 10 * 60 * 1000L
    private val grants = ConcurrentHashMap<String, Long>()

    fun authorize(uid: String, nowMillis: Long = System.currentTimeMillis()) {
        require(uid.matches(Regex("[0-9]{6}"))) { "invalid account UID" }
        grants[uid] = nowMillis + TTL_MS
    }

    fun consume(uid: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!uid.matches(Regex("[0-9]{6}"))) return false
        val expiresAt = grants.remove(uid) ?: return false
        return expiresAt > nowMillis
    }
}
