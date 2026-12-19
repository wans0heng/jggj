package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnionAuctionLedgerTest {
    private val params = UnionAuctionParams()

    @Test
    fun bidUsesClientMarkupAndRefundsPreviousLeader() {
        val ledger = UnionAuctionLedger()
        val lot = ledger.addItem(7, 9001, 2, 3, 100, 1_000L)!!
        val first = ledger.bid(7, 11, lot.itemId, 110, 0, 1_000, 2_000L, params)
        assertEquals(0, first.errorCode)
        assertEquals(110L, first.spendAmount)
        val second = ledger.bid(7, 12, lot.itemId, 132, 11, 1_000, 3_000L, params)
        assertEquals(0, second.errorCode)
        assertEquals(11L, second.refundRoleId)
        assertEquals(110L, second.refundAmount)
        assertEquals(132, second.item?.price)
    }

    @Test
    fun legacyLotUsesConfiguredItemBasePriceWhenNoBidExists() {
        val legacy = """{"Items":[{"ItemId":5,"UnionId":7,"Sn":9001,"Num":1,"Quality":0,"InTime":1000}]}"""
        val ledger = UnionAuctionLedger.decode(legacy)
        val paramsWithConfig = params.copy(basePriceByItemSn = mapOf(9001 to 200))
        assertEquals(0, ledger.bid(7, 11, 5, 220, 0, 500, 2_000L, paramsWithConfig).errorCode)
    }

    @Test
    fun staleBidderReturnsSevenAndSelfOutbiddingReturnsSix() {
        val ledger = UnionAuctionLedger()
        val lot = ledger.addItem(7, 9001, 1, 0, 100, 1_000L)!!
        ledger.bid(7, 11, lot.itemId, 110, 0, 1_000, 2_000L, params)
        assertEquals(7, ledger.bid(7, 12, lot.itemId, 120, 0, 1_000, 3_000L, params).errorCode)
        assertEquals(6, ledger.bid(7, 11, lot.itemId, 120, 11, 1_000, 3_000L, params).errorCode)
    }

    @Test
    fun enforcesContributionBalanceAndMaximumTwoActiveLots() {
        val ledger = UnionAuctionLedger()
        val a = ledger.addItem(7, 1, 1, 0, 100, 1_000L)!!
        val b = ledger.addItem(7, 2, 1, 0, 100, 1_000L)!!
        val c = ledger.addItem(7, 3, 1, 0, 100, 1_000L)!!
        assertEquals(3, ledger.bid(7, 11, a.itemId, 110, 0, 109, 2_000L, params).errorCode)
        ledger.bid(7, 11, a.itemId, 110, 0, 1_000, 2_000L, params)
        ledger.bid(7, 11, b.itemId, 110, 0, 1_000, 2_000L, params)
        assertEquals(5, ledger.bid(7, 11, c.itemId, 110, 0, 1_000, 2_000L, params).errorCode)
    }

    @Test
    fun bidResetsDeadlineAndSettlementRemovesLots() {
        val ledger = UnionAuctionLedger()
        val lot = ledger.addItem(7, 9001, 1, 0, 100, 1_000L)!!
        ledger.bid(7, 11, lot.itemId, 110, 0, 1_000, 2_000L, params)
        assertTrue(ledger.activeItems(7, 2_000L + 20 * 60_000L, params).isNotEmpty())
        assertTrue(ledger.settleDue(2_000L + 20 * 60_000L, params).isEmpty())
        val due = ledger.settleDue(2_001L + 20 * 60_000L, params)
        assertEquals(1, due.size)
        assertEquals(11L, due.first().winnerRoleId)
        assertEquals(110L, due.first().paidAmount)
        assertEquals(lot.itemId, due.first().item.itemId)
        assertEquals(9001, due.first().item.sn)
        assertEquals(1, due.first().item.num)
        assertTrue(ledger.activeItems(7, 10_000_000L, params).isEmpty())
    }

    @Test
    fun emptyLotsExpireWithoutSettlementAndStateRoundTrips() {
        val ledger = UnionAuctionLedger()
        val lot = ledger.addItem(8, 123, 4, 2, 50, 1_000L)!!
        val restored = UnionAuctionLedger.decode(ledger.encode())
        assertEquals(lot.itemId, restored.activeItems(8, 2_000L, params).single().itemId)
        assertNull(restored.settleDue(1_000L + 4_320L * 60_000L, params).firstOrNull())
        assertNotNull(restored.activeItems(8, 2_000L, params).singleOrNull())
        assertTrue(restored.settleDue(1_001L + 4_320L * 60_000L, params).isEmpty())
    }
}
