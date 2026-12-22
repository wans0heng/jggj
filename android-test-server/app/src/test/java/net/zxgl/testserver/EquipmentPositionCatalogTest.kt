package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EquipmentPositionCatalogTest {
    private val source = """# sn\tequipType\tprofession\tpic\tnameText
11\t1\t0\tweapon\t1
21\t2\t0\that\t2
31\t3\t0\tcoat\t3
41\t4\t0\tshoes\t4
51\t5\t0\tnecklace\t5
61\t6\t0\tring1\t6
62\t6\t0\tring2\t6
"""

    @Test fun mapsClientSlotsToEquipmentTypes() {
        val map = EquipmentPositionCatalog.parse(source)
        assertEquals(1, map[11])
        assertEquals(4, map[41])
        assertEquals(6, map[61])
        assertEquals(6, map[62])
    }

    @Test fun acceptsSlotOnlyWhenMappedTypeMatchesEquipmentPos() {
        val map = EquipmentPositionCatalog.parse(source)
        assertEquals(true, map[41] == 4)
        assertEquals(false, map[41] == 3)
        assertEquals(false, map[62] == 4)
    }

    @Test fun unknownSlotDoesNotProduceType() {
        assertNull(EquipmentPositionCatalog.parse(source)[99])
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicateClientSlotIds() {
        EquipmentPositionCatalog.parse(source + "41\t4\t0\tduplicate\t4\n")
    }
}
