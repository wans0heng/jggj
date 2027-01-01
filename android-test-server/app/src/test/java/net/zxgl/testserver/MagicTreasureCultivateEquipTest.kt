package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MagicTreasureCultivateEquipTest {
    @Test
    fun clientCultivateSlotLocsRemainThePersistentGroupLocs() {
        val expected = mapOf(5 to 200, 6 to 209, 7 to 218)
        for ((group, firstLoc) in expected) {
            for (index in 0..8) {
                assertEquals(firstLoc + index, MagicTreasureCultivateEquip.locForGroupSlot(group, index))
            }
        }
    }

    @Test
    fun rejectsManualSkillInEitherIntrinsicCellBeforeLookup() {
        val noLookup: (Int, Int) -> MagicDefinition? = { _, _ -> null }
        assertNull(MagicTreasureCultivateEquip.resolve(
            70013111, 5, listOf(13, -1, -1, -1, -1, -1, -1, -1, -1), noLookup
        ))
        assertNull(MagicTreasureCultivateEquip.resolve(
            70013111, 5, listOf(-1, 13, -1, -1, -1, -1, -1, -1, -1), noLookup
        ))
    }

    @Test
    fun rejectsInvalidCultivateGroupAndCell() {
        assertNull(MagicTreasureCultivateEquip.locForGroupSlot(4, 0))
        assertNull(MagicTreasureCultivateEquip.locForGroupSlot(8, 0))
        assertNull(MagicTreasureCultivateEquip.locForGroupSlot(5, -1))
        assertNull(MagicTreasureCultivateEquip.locForGroupSlot(7, 9))
    }
}
