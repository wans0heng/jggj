package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubLineRequestPolicyTest {
    @Test
    fun sceneMatchDoesNotAllowLongToIntWraparound() {
        assertTrue(SubLineRequestPolicy.matchesActiveScene(301L, 301))
        assertFalse(SubLineRequestPolicy.matchesActiveScene(4_294_967_597L, 301))
        assertFalse(SubLineRequestPolicy.matchesActiveScene(-4_294_966_995L, 301))
    }

    @Test
    fun pageIsClampedBeforeNarrowingToInt() {
        assertEquals(0, SubLineRequestPolicy.page(-1L))
        assertEquals(301, SubLineRequestPolicy.page(301L))
        assertEquals(Int.MAX_VALUE, SubLineRequestPolicy.page(Long.MAX_VALUE))
    }

    @Test
    fun pageSizeRemainsWithinSupportedRange() {
        assertEquals(1, SubLineRequestPolicy.pageSize(Long.MIN_VALUE))
        assertEquals(10, SubLineRequestPolicy.pageSize(10L))
        assertEquals(50, SubLineRequestPolicy.pageSize(Long.MAX_VALUE))
    }
}
