package net.zxgl.testserver

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InventorySnapshotSemanticsTest {
    @Test fun sameItemSnMayExistAsSeparateBagRows() {
        val rows = listOf(
            GameDatabase.InventoryItem(101L, 203480, 5, 1, 0, 0),
            GameDatabase.InventoryItem(102L, 203480, 7, 1, 0, 0)
        )
        assertTrue(GameDatabase.hasUniqueInventoryItemIds(rows))
    }

    @Test fun duplicateInstanceIdsCannotBeReplaced() {
        val row = GameDatabase.InventoryItem(101L, 203480, 5, 1, 0, 0)
        assertFalse(GameDatabase.hasUniqueInventoryItemIds(listOf(row, row)))
    }
}
