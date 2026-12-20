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

    @Test fun resolvesCurrencyRewardsAndUsesOriginalFallbackForUnknownItems() {
        val awards = mapOf(77 to listOf(
            AwardFixEntry(77, 1103, 50),
            AwardFixEntry(77, 2001, 3)
        ))
        val resolved = ItemExchangeCatalog.resolveGrants(
            77, awards, mapOf(2001 to 20), mapOf(2001 to 4)
        )!!
        assertEquals(GameDatabase.ItemExchangeGrant(1103, 50, 0, 1), resolved[0])
        assertEquals(GameDatabase.ItemExchangeGrant(2001, 3, 4, 20), resolved[1])
        assertEquals(listOf(
            GameDatabase.ItemExchangeGrant(1103, 50, 0, 1),
            GameDatabase.ItemExchangeGrant(2001, 3, 0, 999)
        ), ItemExchangeCatalog.resolveGrants(77, awards, emptyMap(), emptyMap()))
        assertEquals(listOf(
            GameDatabase.ItemExchangeGrant(1103, 50, 0, 1),
            GameDatabase.ItemExchangeGrant(2001, 3, 0, 20)
        ), ItemExchangeCatalog.resolveGrants(77, awards, mapOf(2001 to 20), emptyMap()))
        assertNull(ItemExchangeCatalog.resolveGrants(78, awards, mapOf(2001 to 20), emptyMap()))
    }

    @Test fun unknownAwardFixItemsUseTheOriginalGiveItemFallback() {
        val awards = mapOf(88 to listOf(AwardFixEntry(88, 209999, 2)))
        val resolved = ItemExchangeCatalog.resolveGrants(88, awards, emptyMap(), emptyMap())!!
        assertEquals(listOf(GameDatabase.ItemExchangeGrant(209999, 2, 0, 999)), resolved)
    }

    @Test fun configuredItemsKeepTheirExactOverlapAndQuality() {
        val awards = mapOf(89 to listOf(AwardFixEntry(89, 204221, 1)))
        val resolved = ItemExchangeCatalog.resolveGrants(
            89, awards, mapOf(204221 to 9999), mapOf(204221 to 2)
        )!!
        assertEquals(GameDatabase.ItemExchangeGrant(204221, 1, 2, 9999), resolved.single())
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
