package net.zxgl.testserver

import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class WebAccountAuthTest {
    private fun passwordRecord(password: CharArray): Pair<String, String> {
        val salt = ByteArray(WebAccountAuth.SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val spec = PBEKeySpec(password, salt, WebAccountAuth.PBKDF2_ITERATIONS, WebAccountAuth.HASH_BITS)
        return try {
            val hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            try {
                Base64.getEncoder().encodeToString(salt) to Base64.getEncoder().encodeToString(hash)
            } finally {
                hash.fill(0)
            }
        } finally {
            spec.clearPassword()
            salt.fill(0)
        }
    }

    @Test
    fun verifiesMatchingPasswordAndRejectsWrongPassword() {
        val record = passwordRecord("correct horse battery".toCharArray())
        assertTrue(WebAccountAuth.verifyPassword("correct horse battery".toCharArray(), record.first, record.second))
        assertFalse(WebAccountAuth.verifyPassword("incorrect password".toCharArray(), record.first, record.second))
    }

    @Test
    fun rejectsMissingMalformedAndWrongSizedCredentialRecords() {
        assertFalse(WebAccountAuth.verifyPassword("password".toCharArray(), null, null))
        assertFalse(WebAccountAuth.verifyPassword("password".toCharArray(), "!", "!!"))
        val shortSalt = Base64.getEncoder().encodeToString(byteArrayOf(1, 2, 3))
        val hash = Base64.getEncoder().encodeToString(ByteArray(32))
        assertFalse(WebAccountAuth.verifyPassword("password".toCharArray(), shortSalt, hash))
    }

    @Test
    fun issuesHighEntropyOpaqueTicketAndOnlyExposesDigestForStorage() {
        val first = WebAccountAuth.issueTicket(1_000L)
        val second = WebAccountAuth.issueTicket(1_000L)
        assertNotEquals(first.rawToken, second.rawToken)
        assertNotEquals(first.rawToken, first.tokenDigest)
        assertEquals(first.tokenDigest, WebAccountAuth.digestPresentedTicket(first.rawToken))
        assertNotEquals(first.tokenDigest, WebAccountAuth.digestPresentedTicket(second.rawToken))
        assertEquals(1_000L + WebAccountAuth.DEFAULT_TICKET_TTL_MS, first.expiresAtMillis)
    }

    @Test
    fun rejectsMalformedTicketAndChecksExpiryBoundary() {
        assertNull(WebAccountAuth.digestPresentedTicket("not-a-ticket"))
        assertNotNull(WebAccountAuth.digestPresentedTicket(WebAccountAuth.issueTicket(0).rawToken))
        assertFalse(WebAccountAuth.isUnexpired(100L, 100L))
        assertTrue(WebAccountAuth.isUnexpired(101L, 100L))
    }
}
