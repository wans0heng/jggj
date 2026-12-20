package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TcpLoginTicketTest {
    @Test
    fun acceptsOnlyTicketBoundToTheUidInCsLogin() {
        val issued = WebAccountAuth.issueTicket(1_000L)
        val expected = GameDatabase.Account(42L, "web:alice")
        var consumed = false
        val resolved = TcpLoginTicket.authenticate(
            CSLoginIdentity("web:alice", issued.rawToken),
            2_000L
        ) { digest, uid, now ->
            assertEquals(issued.tokenDigest, digest)
            assertEquals("web:alice", uid)
            assertEquals(2_000L, now)
            consumed = true
            expected
        }
        assertTrue(consumed)
        assertEquals(expected, resolved)
    }

    @Test
    fun rejectsMissingMalformedAndGuestIdentityWithoutConsuming() {
        var consumeCalls = 0
        val consume: (String, String, Long) -> GameDatabase.Account? = { _, _, _ ->
            consumeCalls++
            GameDatabase.Account(42L, "web:alice")
        }
        assertNull(TcpLoginTicket.authenticate(CSLoginIdentity("web:alice", ""), 1L, consume))
        assertNull(TcpLoginTicket.authenticate(CSLoginIdentity("guest", "not-a-ticket"), 1L, consume))
        assertNull(TcpLoginTicket.authenticate(CSLoginIdentity("web:alice", "not-a-ticket"), 1L, consume))
        assertEquals(0, consumeCalls)
    }

    @Test
    fun mismatchedAccountReturnedByResolverIsRejected() {
        val issued = WebAccountAuth.issueTicket(1_000L)
        val resolved = TcpLoginTicket.authenticate(
            CSLoginIdentity("web:mallory", issued.rawToken),
            2_000L
        ) { _, _, _ -> GameDatabase.Account(42L, "web:alice") }
        assertNull(resolved)
    }
}
