package net.zxgl.testserver

import org.junit.Assert.*
import org.junit.Test

class ProduceProductCatalogTest {
    @Test fun parsesCanonicalShapeAndProductLimits() {
        val source = """
            # sn\toverlapNum\titemQuality
            1001\t99\t3
            1002\t1\t0
        """.trimIndent().replace("\\t", "\t")
        val parsed = ProduceProductCatalog.parse(source, expectedRows = 2)
        assertEquals(2, parsed.size)
        assertEquals(99, parsed.getValue(1001).overlap)
        assertEquals(3, parsed.getValue(1001).quality)
        assertEquals(1, parsed.getValue(1002).overlap)
    }

    @Test fun rejectsDuplicateProductSn() {
        val source = "# sn\toverlapNum\titemQuality\n1001\t99\t3\n1001\t1\t0"
        try {
            ProduceProductCatalog.parse(source, expectedRows = 2)
            fail("duplicate product SN must be rejected")
        } catch (_: IllegalArgumentException) { }
    }

    @Test fun rejectsInvalidOverlap() {
        val source = "# sn\toverlapNum\titemQuality\n1001\t0\t3"
        try {
            ProduceProductCatalog.parse(source, expectedRows = 1)
            fail("zero overlap must be rejected")
        } catch (_: IllegalArgumentException) { }
    }

    @Test fun parsesRecipeAndAggregatesRepeatedMaterials() {
        val source = """
            # sn\titemSn\titemNum\toptionalItem\tawardSn\tLV\tvocationNum\tgender\ttype\tpartNum
            1001\t[200,200]\t[2,3]\t[201]\t3001\t5\t1\t2\t0\t0
        """.trimIndent().replace("\\t", "\t")
        val parsed = ProduceItemCatalog.parse(source, expectedRows = 1)
        val recipe = parsed.getValue(1001)
        assertEquals(mapOf(200 to 5), recipe.materialCounts)
        assertEquals(listOf(201), recipe.optionalItems)
        assertEquals(3001, recipe.awardSn)
        assertEquals(5, recipe.minimumLevel)
        assertEquals(1, recipe.vocationNum)
        assertEquals(2, recipe.gender)
    }

    @Test fun rejectsMismatchedRecipeMaterialArrays() {
        val source = "# sn\titemSn\titemNum\toptionalItem\tawardSn\tLV\tvocationNum\tgender\ttype\tpartNum\n1001\t[200,201]\t[2]\t[]\t3001\t5\t0\t0\t0\t0"
        try {
            ProduceItemCatalog.parse(source, expectedRows = 1)
            fail("mismatched material arrays must be rejected")
        } catch (_: IllegalArgumentException) { }
    }

    @Test fun rejectsDuplicateRecipeSn() {
        val row = "1001\t[200]\t[1]\t[]\t3001\t5\t0\t0\t0\t0"
        val source = "# sn\titemSn\titemNum\toptionalItem\tawardSn\tLV\tvocationNum\tgender\ttype\tpartNum\n$row\n$row"
        try {
            ProduceItemCatalog.parse(source, expectedRows = 2)
            fail("duplicate recipe SN must be rejected")
        } catch (_: IllegalArgumentException) { }
    }
}
