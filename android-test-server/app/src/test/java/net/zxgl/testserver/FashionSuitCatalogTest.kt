package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FashionSuitCatalogTest {
    @Test fun resolvesOriginalClientMaterialAlternatives() {
        assertEquals(FashionSuitCatalog.Definition(null, FashionSuitCatalog.Cost(310404, 1)),
            FashionSuitCatalog.resolve(100001))
        assertEquals(FashionSuitCatalog.Definition(
            FashionSuitCatalog.Cost(203326, 20), FashionSuitCatalog.Cost(310302, 1)),
            FashionSuitCatalog.resolve(100004))
        assertEquals(FashionSuitCatalog.Definition(
            FashionSuitCatalog.Cost(203326, 200), FashionSuitCatalog.Cost(310202, 1)),
            FashionSuitCatalog.resolve(210015))
        assertEquals(FashionSuitCatalog.Definition(
            FashionSuitCatalog.Cost(203326, 100), FashionSuitCatalog.Cost(310101, 1)),
            FashionSuitCatalog.resolve(510020))
    }

    @Test fun mapsSuitSNToConcreteOriginalExteriorParts() {
        assertEquals(listOf(1000011, 1000012), FashionSuitCatalog.suitParts(100001))
        assertEquals(listOf(1000031, 1000032, 1000035), FashionSuitCatalog.suitParts(100003))
        assertEquals(listOf(1000141, 1000142), FashionSuitCatalog.suitParts(100006))
        assertEquals(listOf(11000311, 11000312), FashionSuitCatalog.suitParts(100055))
        assertEquals(listOf(11000021, 11000022), FashionSuitCatalog.suitParts(100056))
        assertEquals(listOf(1000361, 1000362), FashionSuitCatalog.suitParts(100060))
        assertEquals(listOf(15100311, 15100312), FashionSuitCatalog.suitParts(510055))
        assertEquals(emptyList<Int>(), FashionSuitCatalog.suitParts(1100054))
        assertEquals(emptyList<Int>(), FashionSuitCatalog.suitParts(1100055))
        assertEquals(emptyList<Int>(), FashionSuitCatalog.suitParts(1100056))
        assertEquals(emptyList<Int>(), FashionSuitCatalog.suitParts(999999))
    }

    @Test fun neverExpandsAnyOriginalSinglePieceFashionAsSuit() {
        val singlePieceSns = FashionDataCatalog.allExteriorSns()
        assertEquals(165, singlePieceSns.size)
        singlePieceSns.forEach { fashionSn ->
            assertEquals("single-piece fashion $fashionSn must not expand as a suit", emptyList<Int>(),
                FashionSuitCatalog.suitParts(fashionSn))
        }
    }

    @Test fun acceptsOnlyTheMaterialSelectedByClient() {
        assertEquals(FashionSuitCatalog.Cost(310302, 1), FashionSuitCatalog.selectedCost(100004, 310302))
        assertEquals(FashionSuitCatalog.Cost(203326, 20), FashionSuitCatalog.selectedCost(100004, 203326))
        assertNull(FashionSuitCatalog.selectedCost(100004, 310303))
        assertNull(FashionSuitCatalog.selectedCost(100001, 203326))
        assertNull(FashionSuitCatalog.resolve(999999))
    }
}
