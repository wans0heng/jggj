package net.zxgl.testserver

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordLoginGrantTest {
    @Test
    fun grantIsBoundToUidAndCanBeConsumedOnlyOnce() {
        PasswordLoginGrant.authorize("123456", nowMillis = 1_000L)
        assertFalse(PasswordLoginGrant.consume("654321", nowMillis = 2_000L))
        assertTrue(PasswordLoginGrant.consume("123456", nowMillis = 2_000L))
        assertFalse(PasswordLoginGrant.consume("123456", nowMillis = 2_001L))
    }

    @Test
    fun expiredGrantCannotAuthorizeTcpLogin() {
        PasswordLoginGrant.authorize("234567", nowMillis = 1_000L)
        assertFalse(PasswordLoginGrant.consume("234567", nowMillis = 601_001L))
        assertFalse(PasswordLoginGrant.consume("234567", nowMillis = 601_002L))
    }
}
