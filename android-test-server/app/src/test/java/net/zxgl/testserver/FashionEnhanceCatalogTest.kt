package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FashionEnhanceCatalogTest {
    @Test fun resolvesFirstLevelOneMaterialByFashionGroup() {
        val t="# sn\tenhanceGroup\tlevel\tenhanceAttrID\tenhanceAttrValue\tenhanceItemSn\tenhanceItemNum\n"+
            "100001001\t100001\t1\t[71]\t[6]\t[310404]\t[1]\n"+
            "100001002\t100001\t2\t[71]\t[12]\t[310404]\t[1]\n"+
            "100002001\t100002\t1\t[71]\t[6]\t[310405]\t[2]\n"
        assertEquals(FashionEnhanceCatalog.MaterialCost(310404,1),FashionEnhanceCatalog.parseLevelOneMaterial(t,100001))
        assertEquals(FashionEnhanceCatalog.MaterialCost(310405,2),FashionEnhanceCatalog.parseLevelOneMaterial(t,100002))
        assertNull(FashionEnhanceCatalog.parseLevelOneMaterial(t,100003))
    }
}
