package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EquipmentInheritanceCatalogTest {
    @Test fun resolvesEverySourceTypeOneCostRow() {
        val expected = listOf(4, 6, 10, 14, 22, 35, 40, 55, 60, 65, 70, 75, 80)
        expected.forEachIndexed { index, count ->
            val level = index + 8
            val row = EquipmentInheritanceCatalog.resolve(level)
            assertEquals(200086, row?.materialSn)
            assertEquals(count, row?.materialCount)
            assertEquals(level, row?.refineLevel)
        }
    }

    @Test fun sourceMinimumAndCopperCostArePreserved() {
        assertEquals(8, EquipmentInheritanceCatalog.minimumRefineLevel)
        assertEquals(100_000_000L, EquipmentInheritanceCatalog.resolve(8)?.copper)
        assertEquals(200_000_000L, EquipmentInheritanceCatalog.resolve(9)?.copper)
        assertEquals(500_000_000L, EquipmentInheritanceCatalog.resolve(12)?.copper)
        assertEquals(500_000_000L, EquipmentInheritanceCatalog.resolve(20)?.copper)
    }

    @Test fun doesNotInventCostsOutsideTheSourceTable() {
        assertNull(EquipmentInheritanceCatalog.resolve(7))
        assertNull(EquipmentInheritanceCatalog.resolve(21))
        assertNull(EquipmentInheritanceCatalog.resolve(0))
    }
}
