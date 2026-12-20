package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecuritiesTradeLedgerTest {
    private val params = SecuritiesTradeParams()

    @Test
    fun depositAndWithdrawMoveBothCurrenciesWithValidation() {
        val ledger = SecuritiesTradeLedger()
        val balances = mapOf(1101 to 500L, 1103 to 2_000L)
        val deposit = ledger.deposit(7, 1, listOf(
            SecuritiesFundsRequest(1101, 100), SecuritiesFundsRequest(1103, 700)
        ), balances, params)
        assertEquals(0, deposit.errorCode)
        assertEquals(100L, deposit.silverIngots)
        assertEquals(700L, deposit.copperAmount)
        assertEquals(100L, deposit.spend[1101])
        assertEquals(700L, deposit.spend[1103])

        val withdraw = ledger.withdraw(7, 1, listOf(SecuritiesFundsRequest(1101, 40)), params)
        assertEquals(0, withdraw.errorCode)
        assertEquals(60L, withdraw.silverIngots)
        assertEquals(40L, withdraw.grant[1101])

        val insufficient = ledger.withdraw(7, 1, listOf(SecuritiesFundsRequest(1103, 701)), params)
        assertEquals(1, insufficient.errorCode)
        assertEquals(700L, insufficient.copperAmount)
    }

    @Test
    fun passwordMustBeSetAndUnlockedBeforeFundsAndOrders() {
        val ledger = SecuritiesTradeLedger()
        assertEquals(1, ledger.setPassword(3, "", params))
        assertEquals(0, ledger.setPassword(3, "123456", params))
        assertFalse(ledger.account(3).pwdUnlocked)
        assertEquals(1, ledger.deposit(3, 1, listOf(SecuritiesFundsRequest(1101, 1)),
            mapOf(1101 to 10L), params).errorCode)
        assertEquals(1, ledger.unlock(3, "wrong", false).second)
        assertEquals(0, ledger.unlock(3, "123456", true).second)
        assertTrue(ledger.account(3).pwdUnlocked)
        assertTrue(ledger.account(3).noPasswordThisLogin)
    }

    @Test
    fun sellAndBuyOrdersFreezeCorrectCurrencyAndCancelRefunds() {
        val ledger = SecuritiesTradeLedger()
        ledger.deposit(1, 1, listOf(SecuritiesFundsRequest(1101, 1_000),
            SecuritiesFundsRequest(1103, 5_000)), mapOf(1101 to 1_000L, 1103 to 5_000L), params)

        val sell = ledger.placeOrder(1, 100, 20, 1, 1000, params)
        assertEquals(0, sell.errorCode)
        assertEquals(900L, sell.silverIngots)
        val buy = ledger.placeOrder(1, 10, 30, 2, 1001, params)
        assertEquals(0, buy.errorCode)
        assertEquals(4_700L, buy.copperAmount)

        assertEquals(listOf(SecuritiesDepth(20, 100)), ledger.depth(1, 8))
        assertEquals(listOf(SecuritiesDepth(30, 10)), ledger.depth(2, 8))

        val canceled = ledger.cancelOrder(1, sell.order!!.orderId)
        assertEquals(0, canceled.errorCode)
        assertEquals(1_000L, canceled.silverIngots)
        assertEquals(3, canceled.order!!.status)
        assertEquals(1, ledger.cancelOrder(1, sell.order.orderId).errorCode)
    }

    @Test
    fun ledgerRoundTripsAndDoesNotInventTradeMatchesOrTimeouts() {
        val ledger = SecuritiesTradeLedger()
        ledger.deposit(9, 1, listOf(SecuritiesFundsRequest(1101, 500)),
            mapOf(1101 to 500L), params)
        val placed = ledger.placeOrder(9, 100, 25, 1, 10_000, params).order!!
        val restored = SecuritiesTradeLedger.decode(ledger.encode())
        assertEquals(400L, restored.account(9).silverIngots)
        assertEquals(placed.orderId, restored.operationRecords(9, 10_001, 86_400).single().orderId)
        assertEquals(100, restored.depth(1, 8).single().amount)
        assertTrue(restored.dealRecords(9).isEmpty())
        val canceled = restored.cancelOrder(9, placed.orderId)
        assertEquals(0, canceled.errorCode)
        assertEquals(500L, canceled.silverIngots)
    }

    @Test
    fun rejectsInvalidAmountsTypesAndLimits() {
        val ledger = SecuritiesTradeLedger()
        assertEquals(1, ledger.deposit(2, 1, emptyList(), emptyMap(), params).errorCode)
        assertEquals(1, ledger.deposit(2, 1, listOf(SecuritiesFundsRequest(999, 1)),
            mapOf(999 to 10L), params).errorCode)
        assertEquals(1, ledger.placeOrder(2, 0, 10, 1, 1, params).errorCode)
        assertEquals(1, ledger.placeOrder(2, 1, 10, 3, 1, params).errorCode)
        assertEquals(1, ledger.placeOrder(2, 100_001, 10, 1, 1, params).errorCode)
    }
}
