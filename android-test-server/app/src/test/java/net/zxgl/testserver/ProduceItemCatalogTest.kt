package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ProduceItemCatalogTest {
    private val header = "# sn\titemSn\titemNum\toptionalItem\tawardSn\tLV\tvocationNum\tgender\ttype\tpartNum"

    @Test fun parsesRecipeAndAggregatesRepeatedMaterials() {
        val source = header + "\n" +
            "7\t[203717,203702,203717]\t[5,2,3]\t[]\t23030111\t15\t1\t1\t1\t1\n"
        val recipe = ProduceItemCatalog.parse(source, expectedRows = 1).getValue(7)
        assertEquals(mapOf(203717 to 8, 203702 to 2), recipe.materialCounts)
        assertEquals(23030111, recipe.awardSn)
        assertEquals(15, recipe.minimumLevel)
    }

    @Test fun rejectsMismatchedMaterialArrays() {
        val source = header + "\n" +
            "7\t[203717,203702]\t[5]\t[]\t23030111\t15\t1\t1\t1\t1\n"
        assertThrows(IllegalArgumentException::class.java) {
            ProduceItemCatalog.parse(source, expectedRows = 1)
        }
    }

    @Test fun rejectsDuplicateRecipeSn() {
        val row = "7\t[203717]\t[5]\t[]\t23030111\t15\t1\t1\t1\t1"
        assertThrows(IllegalArgumentException::class.java) {
            ProduceItemCatalog.parse(header + "\n" + row + "\n" + row + "\n", expectedRows = 2)
        }
    }

    @Test fun rejectsIncompleteCanonicalCatalog() {
        val source = header + "\n" +
            "7\t[203717]\t[5]\t[]\t23030111\t15\t1\t1\t1\t1\n"
        assertThrows(IllegalArgumentException::class.java) {
            ProduceItemCatalog.parse(source)
        }
    }
}
