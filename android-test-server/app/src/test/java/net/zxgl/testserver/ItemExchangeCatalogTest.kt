package net.zxgl.testserver

import org.junit.Assert.*
import org.junit.Test

class ItemExchangeCatalogTest {
    @Test fun parsesExchangeMaterialsAndMergesDuplicates() {
        val src = "# sn\texchangeGroup\titemSn\titemNum\tawardSn\tgameType\tgameNum\n" +
            "1\t5400001\t[2001,2001]\t[2,3]\t2013101\t2\t4"
        val row = ItemExchangeCatalog.parseExchanges(src, 1).getValue(1)
        assertEquals(5, row.materialCounts.getValue(2001))
        assertEquals(4, row.maxTimes)
    }

    @Test fun parsesDirectBuyTierArraysWithoutTreatingGiftAsPayment() {
        val src = "# sn\tday\tname\tdayGroupNum\tawardSn\tGiftSn\tlimitNum\tawardNameSn\ttitleIcon\ttitleText\tbuyType\n" +
            "10000\t-1\t441032\t100\t[2007401,2007402]\t[0,4001]\t[1,2]\t[441039,441040]\t\t441036\t441019"
        val row = ItemExchangeCatalog.parseDirectBuys(src, 1).getValue(10000)
        assertEquals(listOf(2007401, 2007402), row.awardSns)
        assertEquals(listOf(0, 4001), row.giftSns)
        assertEquals(listOf(1, 2), row.limitNums)
    }

    @Test fun rejectsMismatchedExchangeMaterialArrays() {
        val src = "# sn\texchangeGroup\titemSn\titemNum\tawardSn\tgameType\tgameNum\n" +
            "1\t5400001\t[2001,2002]\t[2]\t2013101\t2\t4"
        try {
            ItemExchangeCatalog.parseExchanges(src, 1)
            fail("mismatched material arrays must be rejected")
        } catch (_: IllegalArgumentException) { }
    }

    @Test fun groupsOnlyValidAwardFixRows() {
        val src = "# sn\tgroupId\titemid\tnum\tformula\tshow\titemEffType\n" +
            "1\t2013101\t-2001\t2\t\t3\t0\n" +
            "2\t2013101\t1103\t5\t\t3\t0\n" +
            "3\t2013102\t0\t0\t\t3\t0"
        val rows = ItemExchangeCatalog.parseAwards(src, 3)
        assertEquals(2, rows.getValue(2013101).size)
        assertEquals(2001, rows.getValue(2013101)[0].itemSn)
        assertFalse(rows.containsKey(2013102))
    }
}
