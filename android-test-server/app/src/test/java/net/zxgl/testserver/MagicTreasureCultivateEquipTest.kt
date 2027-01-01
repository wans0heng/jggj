package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MagicTreasureCultivateEquipTest {
    @Test
    fun persistentLocMapsToNineClientCellsWithinEachGroup() {
        for (group in 5..7) {
            val firstDatabaseLoc = 200 + (group - 5) * 9
            for (index in 0..8) {
                assertEquals(
                    index,
                    MagicTreasureCultivateEquip.wireLocForDatabaseLoc(group, firstDatabaseLoc + index)
                )
            }
        }
    }

    @Test
    fun rejectsDatabaseLocOutsideSelectedGroup() {
        assertNull(MagicTreasureCultivateEquip.wireLocForDatabaseLoc(5, 209))
        assertNull(MagicTreasureCultivateEquip.wireLocForDatabaseLoc(6, 208))
        assertNull(MagicTreasureCultivateEquip.wireLocForDatabaseLoc(4, 200))
        assertNull(MagicTreasureCultivateEquip.wireLocForDatabaseLoc(8, 227))
    }
}
