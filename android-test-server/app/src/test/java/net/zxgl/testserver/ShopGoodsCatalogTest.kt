package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopGoodsCatalogTest {
    @Test fun parsesSourceGoodsColumnsAndDefaultsPurchaseUnitToOne() {
        val rows = ShopGoodsCatalog.parse(
            "goodsSn\\titemSn\\tcurrency\\tonePointNum\\tprice\\tbind\\tbiggestNumber\\tminLevel\\n" +
                "11001\\t203388\\t1101\\t0\\t600\\t1\\t3\\t5\\n"
        )
        val goods = rows.getValue(11001)
        assertEquals(203388, goods.itemSn)
        assertEquals(1101, goods.currency)
        assertEquals(1, goods.onePointNum)
        assertEquals(600, goods.price)
        assertEquals(3, goods.biggestNumber)
        assertEquals(5, goods.minLevel)
    }

    @Test fun ignoresMalformedAndInvalidRows() {
        val rows = ShopGoodsCatalog.parse(
            "header\\nnot-a-row\\n0\\t203388\\t1101\\t1\\t600\\t0\\t0\\t1\\n"
        )
        assertTrue(rows.isEmpty())
    }
}
