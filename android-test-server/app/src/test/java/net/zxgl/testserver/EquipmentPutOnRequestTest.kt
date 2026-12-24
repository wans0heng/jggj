package net.zxgl.testserver

import org.junit.Assert.*
import org.junit.Test

class EquipmentPutOnRequestTest {
    @Test fun acceptsOriginalClientMagicTreasureEquipTypeAndCanonicalSlot() {
        assertTrue(EquipmentPutOnRequest.isMagicWeaponSlotCompatible(null))
        assertTrue(EquipmentPutOnRequest.isMagicWeaponSlotCompatible(31))
        assertTrue(EquipmentPutOnRequest.isMagicWeaponSlotCompatible(311))
        assertFalse(EquipmentPutOnRequest.isMagicWeaponSlotCompatible(11))
        assertFalse(EquipmentPutOnRequest.isMagicWeaponSlotCompatible(321))
    }

    @Test fun keepsItemIdsPairedWithTheirOriginalRequestedSlots() {
        val parsed = EquipmentPutOnRequest.parse(
            itemIds = listOf(101L, 202L),
            requestedSlots = listOf(3, 7)
        )
        assertEquals(
            listOf(
                EquipmentPutOnRequestEntry(101L, 3),
                EquipmentPutOnRequestEntry(202L, 7)
            ),
            parsed
        )
    }

    @Test fun omittedSlotFieldKeepsNullForEachItem() {
        assertEquals(
            listOf(EquipmentPutOnRequestEntry(101L, null)),
            EquipmentPutOnRequest.parse(listOf(101L), emptyList())
        )
    }

    @Test fun zeroClientSlotMeansResolveFromItemMetadata() {
        assertEquals(
            listOf(EquipmentPutOnRequestEntry(101L, null)),
            EquipmentPutOnRequest.parse(listOf(101L), listOf(0))
        )
        assertEquals(
            listOf(
                EquipmentPutOnRequestEntry(101L, null),
                EquipmentPutOnRequestEntry(202L, 311),
                EquipmentPutOnRequestEntry(303L, null)
            ),
            EquipmentPutOnRequest.parse(listOf(101L, 202L, 303L), listOf(0, 311, 0))
        )
    }

    @Test fun rejectsMismatchedParallelFieldLengths() {
        assertNull(EquipmentPutOnRequest.parse(listOf(101L, 202L), listOf(3)))
        assertNull(EquipmentPutOnRequest.parse(listOf(101L), listOf(3, 7)))
    }

    @Test fun rejectsInvalidOrDuplicateRequestedSlots() {
        assertNull(EquipmentPutOnRequest.parse(listOf(101L), listOf(-1)))
        assertNull(EquipmentPutOnRequest.parse(listOf(101L, 202L), listOf(3, 3)))
    }

    @Test fun rejectsInvalidDuplicateOrOversizedItemLists() {
        assertNull(EquipmentPutOnRequest.parse(emptyList(), emptyList()))
        assertNull(EquipmentPutOnRequest.parse(listOf(0L), emptyList()))
        assertNull(EquipmentPutOnRequest.parse(listOf(-1L), emptyList()))
        assertNull(EquipmentPutOnRequest.parse(listOf(101L, 101L), listOf(3, 7)))
        assertNull(EquipmentPutOnRequest.parse((1L..33L).toList(), emptyList()))
    }
}
