package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InventoryStackPlannerTest {
    @Test fun nonStackableDropsAreNotTruncated() {
        assertEquals(listOf(1, 1, 1, 1, 1), splitInventoryCount(5, 1))
    }

    @Test fun stackableDropsSplitOnlyTheRemainder() {
        assertEquals(listOf(999, 1), splitInventoryCount(1000, 999))
        assertEquals(listOf(10), splitInventoryCount(10, 999))
    }

    @Test fun invalidCountsProduceNoStacks() {
        assertTrue(splitInventoryCount(0, 999).isEmpty())
        assertTrue(splitInventoryCount(5, 0).isEmpty())
    }
}
