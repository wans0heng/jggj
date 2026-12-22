package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MagicWeaponEnchantCatalogTest {
    @Test fun allSixOriginalEnchantItemsHaveExactCostAndRule() {
        val expectedRules = listOf(-1, 0, 1, 2, 3, 4)
        val catalog = MagicWeaponEnchantCatalog.all()
        assertEquals(6, catalog.size)
        catalog.forEachIndexed { index, rule ->
            assertEquals(203680 + index, rule.itemSn)
            assertEquals(1, rule.costNumber)
            assertEquals(1103, rule.currencySn)
            assertEquals(100_000L, rule.currencyAmount)
            assertEquals(expectedRules[index], rule.skillRandomRule)
            assertEquals(rule, MagicWeaponEnchantCatalog.get(rule.itemSn))
        }
    }

    @Test fun unrelatedItemsAreNotAcceptedAsEnchantMaterials() {
        assertNull(MagicWeaponEnchantCatalog.get(203679))
        assertNull(MagicWeaponEnchantCatalog.get(203686))
        assertNull(MagicWeaponEnchantCatalog.get(203661))
    }
}
