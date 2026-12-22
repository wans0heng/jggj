package net.zxgl.testserver

import org.junit.Assert.*
import org.junit.Test

class EquipmentTakeOffRequestTest {
    @Test fun preservesRequestedSlotOrder() {
        assertEquals(listOf(3, 7), EquipmentTakeOffRequest.parse(listOf(3, 7)))
    }

    @Test fun rejectsEmptyInvalidDuplicateAndOversizedSlotLists() {
        assertNull(EquipmentTakeOffRequest.parse(emptyList()))
        assertNull(EquipmentTakeOffRequest.parse(listOf(0)))
        assertNull(EquipmentTakeOffRequest.parse(listOf(-1)))
        assertNull(EquipmentTakeOffRequest.parse(listOf(3, 3)))
        assertNull(EquipmentTakeOffRequest.parse((1..33).toList()))
    }
}
