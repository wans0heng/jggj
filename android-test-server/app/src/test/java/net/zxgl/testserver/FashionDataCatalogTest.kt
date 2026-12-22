package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FashionDataCatalogTest {
    @Test fun resolvesOriginalSingleFashionMaterialAndExteriorParts() {
        assertEquals(FashionDataCatalog.Entry(11000244, FashionSuitCatalog.Cost(3010006, 1)), FashionDataCatalog.entry(1100054))
        assertEquals(FashionDataCatalog.Entry(11000245, FashionSuitCatalog.Cost(3010007, 1)), FashionDataCatalog.entry(1100055))
        assertEquals(FashionDataCatalog.Entry(11000246, FashionSuitCatalog.Cost(3010008, 1)), FashionDataCatalog.entry(1100056))
        assertNull(FashionDataCatalog.entry(9999999))
    }
}
