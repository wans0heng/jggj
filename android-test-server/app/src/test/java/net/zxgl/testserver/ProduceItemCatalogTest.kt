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
}
