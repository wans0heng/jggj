package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PasswordLoginGateTest {
    @Test
    fun passwordGrantAllowsRoleLookupThenIsConsumedByTcpLogin() {
        var now = 1_000L
        val gate = PasswordLoginGate(ttlMillis = 5_000L) { now }

        gate.authorize("web:tester", 42L)

        assertEquals(42L, gate.authorizedAccountId("web:tester"))
        assertEquals(42L, gate.consume("web:tester"))
        assertNull(gate.consume("web:tester"))
        assertNull(gate.authorizedAccountId("web:tester"))
    }

    @Test
    fun passwordGrantExpiresWithoutClientTicket() {
        var now = 1_000L
        val gate = PasswordLoginGate(ttlMillis = 5_000L) { now }

        gate.authorize("web:tester", 42L)
        now = 6_000L

        assertNull(gate.authorizedAccountId("web:tester"))
        assertNull(gate.consume("web:tester"))
    }

    @Test
    fun passwordGrantIsBoundToTheAuthenticatedUidAndAccount() {
        val gate = PasswordLoginGate(ttlMillis = 5_000L) { 1_000L }

        gate.authorize("web:tester", 42L)

        assertNull(gate.authorizedAccountId("web:other"))
        assertEquals(42L, gate.authorizedAccountId("web:tester"))
    }
}
