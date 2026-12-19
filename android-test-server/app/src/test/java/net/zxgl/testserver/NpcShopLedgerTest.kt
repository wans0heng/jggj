package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NpcShopLedgerTest {
    @Test fun sourceRecoveryPriceWinsAndQualityIsFallback() {
        assertEquals(12L, NpcShopRules.unitPrice(12L, 4))
        assertEquals(4L, NpcShopRules.unitPrice(0L, 4))
        assertEquals(1L, NpcShopRules.unitPrice(0L, 0))
    }

    @Test fun saleRowsMergeByPersistentItemIdAndSurviveJsonRoundTrip() {
        val first = NpcShopRules.mergeSale(NpcShopLedger(), 77L, 203479, 2, 5L, 100L)
        val second = NpcShopRules.mergeSale(first, 77L, 203479, 3, 5L, 101L)
        assertEquals(1, second.sold.size)
        assertEquals(5, second.sold.single().count)
        assertEquals(2, second.saleCount)
        assertEquals(second, NpcShopLedger.decode(second.encode()))
    }

    @Test fun restoreRequiresAnExistingRowAndCannotExceedSoldCount() {
        val ledger = NpcShopRules.mergeSale(NpcShopLedger(), 77L, 203479, 3, 5L, 100L)
        assertNull(NpcShopRules.restore(ledger, 77L, 4, 200L))
        val restored = NpcShopRules.restore(ledger, 77L, 2, 200L)!!
        assertEquals(10L, restored.second.second)
        assertEquals(1, restored.first.sold.single().count)
        assertEquals(1, restored.first.restoreCount)
    }
}
