package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EquipmentPositionCatalogTest {
    private val source = """# sn	equipType	profession	pic	nameText
11	1	0	weapon	1
21	2	0	hat	2
31	3	0	coat	3
41	4	0	shoes	4
51	5	0	necklace	5
61	6	0	ring1	6
62	6	0	ring2	6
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
        EquipmentPositionCatalog.parse(source + "41	4	0	duplicate	4
")
    }
}
