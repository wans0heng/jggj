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

    @Test fun acceptsOnlyTheMaterialSelectedByClient() {
        assertEquals(FashionSuitCatalog.Cost(310302, 1), FashionSuitCatalog.selectedCost(100004, 310302))
        assertEquals(FashionSuitCatalog.Cost(203326, 20), FashionSuitCatalog.selectedCost(100004, 203326))
        assertNull(FashionSuitCatalog.selectedCost(100004, 310303))
        assertNull(FashionSuitCatalog.selectedCost(100001, 203326))
        assertNull(FashionSuitCatalog.resolve(999999))
    }
}
