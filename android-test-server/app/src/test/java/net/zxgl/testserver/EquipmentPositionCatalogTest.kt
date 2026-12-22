package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EquipmentPositionCatalogTest {
    private val source = """# sn	equipType	profession	pic	nameText
11	1	0	icon_equip_bm_wuqi	1000001983
21	2	0	icon_equip_bm_maozi	1000001984
31	3	0	icon_equip_bm_yifu	1000001985
41	4	0	icon_equip_bm_xiezi	1000001986
51	5	0	icon_equip_bm_xianglian	1000001987
61	6	0	icon_equip_bm_jiezhi1	1000001988
62	6	0	icon_equip_bm_jiezhi2	1000001988
211	21	0	icon_equip_bm_szmianshi	1000001989
221	22	0	icon_equip_bm_sztoushi	1000001990
231	23	0	icon_equip_bm_szshangyi	1000001991
241	24	0	icon_equip_bm_szxiezi	1000001992
251	25	0	icon_equip_bm_szkuzi	1000001993
311	31	0	icon_equip_bm_fabao	1000001994
321	32	0	icon_equip_bm_fabaofujian	1000001995
331	33	0	icon_equip_bm_fabaofujian	1000001996
411	41	0	icon_equip_bm_fashen	1000001997
421	42	0	icon_equip_bm_suo	2602193
431	43	0	icon_equip_bm_hufu	1000001999
441	44	0	icon_equip_bm_xishou	1000002000
451	45	0	icon_equip_bm_jinnang	1000002001
461	46	0	icon_equip_bm_feijian	1000002002
511	51	0	icon_equip_bm_biaoqing	1000002003
"""

    @Test fun bundledFallbackMapsAllOriginalClientSlotsWithoutExternalResources() {
        val map = EquipmentPositionCatalog.fallbackForTest()
        assertEquals(22, map.size)
        assertEquals(1, map[11])
        assertEquals(6, map[61])
        assertEquals(6, map[62])
        assertEquals(21, map[211])
        assertEquals(43, map[431])
        assertEquals(51, map[511])
        assertNull(map[99])
    }

    @Test fun mapsAllOriginalClientSlotsToEquipmentTypes() {
        val map = EquipmentPositionCatalog.parse(source)
        assertEquals(22, map.size)
        val expected = mapOf(
            11 to 1, 21 to 2, 31 to 3, 41 to 4, 51 to 5, 61 to 6, 62 to 6,
            211 to 21, 221 to 22, 231 to 23, 241 to 24, 251 to 25,
            311 to 31, 321 to 32, 331 to 33, 411 to 41, 421 to 42,
            431 to 43, 441 to 44, 451 to 45, 461 to 46, 511 to 51
        )
        assertEquals(expected, map)
    }

    @Test fun preservesIndependentSlotsWithSameEquipmentType() {
        val map = EquipmentPositionCatalog.parse(source)
        assertEquals(map[61], map[62])
        assertEquals(map[321], 32)
        assertEquals(map[331], 33)
        assertEquals(61, map.entries.single { it.key == 61 }.key)
        assertEquals(62, map.entries.single { it.key == 62 }.key)
    }

    @Test fun omittedSlotResolvesOnlyWhenEquipmentTypeHasOneClientSlot() {
        val map = EquipmentPositionCatalog.parse(source)
        assertEquals(11, EquipmentPositionCatalog.uniqueClientSlotForType(map, 1))
        // Type 6 has two ring slots; never silently choose ring 1 over ring 2.
        assertNull(EquipmentPositionCatalog.uniqueClientSlotForType(map, 6))
        assertNull(EquipmentPositionCatalog.uniqueClientSlotForType(map, 999))
    }

    @Test fun unknownSlotDoesNotProduceType() {
        assertNull(EquipmentPositionCatalog.parse(source)[99])
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicateClientSlotIds() {
        EquipmentPositionCatalog.parse(source + "41	4	0	duplicate	4\n")
    }
}
