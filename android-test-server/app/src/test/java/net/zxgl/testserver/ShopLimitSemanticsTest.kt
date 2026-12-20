package net.zxgl.testserver

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopLimitSemanticsTest {
    @Test fun validRoleAndNonNegativePurchaseCountsAreAccepted() {
        assertTrue(GameDatabase.isValidShopLimitSnapshot(1L, mapOf(30001 to 0, 30002 to 5)))
    }

    @Test fun invalidRoleGoodsOrNegativeCountAreRejected() {
        assertFalse(GameDatabase.isValidShopLimitSnapshot(0L, mapOf(30001 to 1)))
        assertFalse(GameDatabase.isValidShopLimitSnapshot(1L, mapOf(0 to 1)))
        assertFalse(GameDatabase.isValidShopLimitSnapshot(1L, mapOf(30001 to -1)))
    }

    @Test fun emptySnapshotIsValidAndCanClearPurchaseLedger() {
        assertTrue(GameDatabase.isValidShopLimitSnapshot(1L, emptyMap()))
    }
}
