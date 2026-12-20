package net.zxgl.testserver

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoleSnapshotSemanticsTest {
    @Test fun equipmentSnapshotAllowsSameItemIdAcrossDifferentRoles() {
        val rows = listOf(
            GameDatabase.EquippedItem(77L, 1L, 1, 203480, 0, 0),
            GameDatabase.EquippedItem(77L, 2L, 1, 203480, 0, 0)
        )
        assertTrue(GameDatabase.hasValidEquipmentSnapshot(1L, rows.take(1)))
        assertTrue(GameDatabase.hasValidEquipmentSnapshot(2L, rows.drop(1)))
    }

    @Test fun equipmentSnapshotRejectsDuplicateSlots() {
        val rows = listOf(
            GameDatabase.EquippedItem(77L, 1L, 1, 203480, 0, 0),
            GameDatabase.EquippedItem(78L, 1L, 1, 203481, 0, 0)
        )
        assertFalse(GameDatabase.hasUniqueEquipmentSlots(rows))
        assertFalse(GameDatabase.hasValidEquipmentSnapshot(1L, rows))
    }

    @Test fun equipmentSnapshotMustBelongToTargetRole() {
        val row = GameDatabase.EquippedItem(77L, 2L, 1, 203480, 0, 0)
        assertFalse(GameDatabase.hasValidEquipmentSnapshot(1L, listOf(row)))
    }
}
