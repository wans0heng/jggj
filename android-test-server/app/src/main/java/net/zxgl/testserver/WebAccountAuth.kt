package net.zxgl.testserver

import java.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic primitives for the separate web-account authentication flow.
 *
 * This deliberately does not alter the legacy UID-based game protocol. A ticket
 * is only useful after its digest and account binding are persisted by the caller.
 */
internal object WebAccountAuth {
    const val PBKDF2_ITERATIONS = 160_000
    const val HASH_BITS = 256
    const val SALT_BYTES = 16
    const val TICKET_BYTES = 32
    const val DEFAULT_TICKET_TTL_MS = 5 * 60 * 1000L

    data class IssuedTicket(
        val rawToken: String,
        val tokenDigest: String,
        val expiresAtMillis: Long
    )

    fun verifyPassword(password: CharArray, saltBase64: String?, expectedHashBase64: String?): Boolean {
        var salt: ByteArray? = null
        var expected: ByteArray? = null
        var actual: ByteArray? = null
        var spec: PBEKeySpec? = null
        return try {
            if (saltBase64.isNullOrBlank() || expectedHashBase64.isNullOrBlank()) return false
            salt = Base64.getDecoder().decode(saltBase64)
            expected = Base64.getDecoder().decode(expectedHashBase64)
            if (salt.size != SALT_BYTES || expected.size != HASH_BITS / 8) return false
            spec = PBEKeySpec(password, salt, PBKDF2_ITERATIONS, HASH_BITS)
            actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).encoded
            MessageDigest.isEqual(expected, actual)
        } catch (_: IllegalArgumentException) {
            false
        } finally {
            spec?.clearPassword()
            password.fill(0.toChar())
            salt?.fill(0)
            expected?.fill(0)
            actual?.fill(0)
        }
    }

    /** Performs PBKDF2 work for unknown usernames to reduce timing-based account enumeration. */
    fun burnPassword(password: CharArray) {
        val salt = ByteArray(SALT_BYTES) { (it + 17).toByte() }
        var spec: PBEKeySpec? = null
        var derived: ByteArray? = null
        try {
            spec = PBEKeySpec(password, salt, PBKDF2_ITERATIONS, HASH_BITS)
            derived = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec?.clearPassword()
            password.fill(0.toChar())
            salt.fill(0)
            derived?.fill(0)
        }
    }

    fun issueTicket(nowMillis: Long, ttlMillis: Long = DEFAULT_TICKET_TTL_MS): IssuedTicket {
        require(ttlMillis in 1..(60 * 60 * 1000L)) { "ticket lifetime out of range" }
        val tokenBytes = ByteArray(TICKET_BYTES).also { SecureRandom().nextBytes(it) }
        return try {
            val token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes)
            val digest = MessageDigest.getInstance("SHA-256").digest(tokenBytes)
            try {
                IssuedTicket(
                    rawToken = token,
                    tokenDigest = Base64.getEncoder().encodeToString(digest),
                    expiresAtMillis = Math.addExact(nowMillis, ttlMillis)
                )
            } finally {
                digest.fill(0)
            }
        } finally {
            tokenBytes.fill(0)
        }
    }

    fun digestPresentedTicket(rawToken: String): String? {
        if (rawToken.length !in 40..64) return null
        val decoded = try {
            Base64.getUrlDecoder().decode(rawToken)
        } catch (_: IllegalArgumentException) {
            return null
        }
        if (decoded.size != TICKET_BYTES) {
            decoded.fill(0)
            return null
        }
        return try {
            val digest = MessageDigest.getInstance("SHA-256").digest(decoded)
            try {
                Base64.getEncoder().encodeToString(digest)
            } finally {
                digest.fill(0)
            }
        } finally {
            decoded.fill(0)
        }
    }

    fun isUnexpired(expiresAtMillis: Long, nowMillis: Long): Boolean =
        expiresAtMillis > nowMillis
}
