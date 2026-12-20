package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class GiveItemSemanticsTest {
    @Test fun newStackReceivesRequestedCountWithoutPreClamping() {
        assertEquals(12, giveItemNextCount(null, grantCount = 12, overlap = 5))
    }

    @Test fun existingStackUsesOriginalGiveItemOverlapCap() {
        assertEquals(5, giveItemNextCount(existingCount = 4, grantCount = 3, overlap = 5))
    }

    @Test fun existingStackBelowCapAddsFullGrant() {
        assertEquals(4, giveItemNextCount(existingCount = 1, grantCount = 3, overlap = 5))
    }
}
