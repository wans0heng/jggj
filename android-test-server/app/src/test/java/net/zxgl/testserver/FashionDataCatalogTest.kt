package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FashionDataCatalogTest {
    @Test fun containsAllOriginalFashionDataRowsAndUsesFashionSnAsExteriorSn() {
        assertEquals(165, FashionDataCatalog.size())
        assertEquals(1100054, FashionDataCatalog.entry(1100054)?.exteriorSn)
        assertEquals(1100055, FashionDataCatalog.entry(1100055)?.exteriorSn)
        assertEquals(1100056, FashionDataCatalog.entry(1100056)?.exteriorSn)
        assertNull(FashionDataCatalog.entry(9999999))
    }

    @Test fun resolvesOriginalSelectedMaterialForKnownSingleFashionRows() {
        assertEquals(FashionSuitCatalog.Cost(3010006, 1), FashionDataCatalog.entry(1100054)?.selectedCost(3010006))
        assertEquals(FashionSuitCatalog.Cost(3010007, 1), FashionDataCatalog.entry(1100055)?.selectedCost(3010007))
        assertEquals(FashionSuitCatalog.Cost(3010008, 1), FashionDataCatalog.entry(1100056)?.selectedCost(3010008))
        assertNull(FashionDataCatalog.entry(1100054)?.selectedCost(3010007))
    }
}
