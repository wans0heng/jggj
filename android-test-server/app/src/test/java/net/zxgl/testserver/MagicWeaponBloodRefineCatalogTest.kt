package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MagicWeaponBloodRefineCatalogTest {
    @Test fun everyBloodRefineRuleMatchesPinnedOriginalClientSqliteRows() {
        assertTrue(MagicWeaponBloodRefineCatalog.matchesOriginalClientSource(
            org.robolectric.RuntimeEnvironment.getApplication()
        ))
    }

    @Test fun containsAllNineOriginalBloodRefineMaterialsAndAttributeIds() {
        val expected = mapOf(
            203826 to 131, 203827 to 141, 203828 to 11,
            203829 to 711, 203830 to 1261, 203831 to 1281,
            203832 to 1301, 203833 to 1271, 203834 to 1291
        )
        assertEquals(9, MagicWeaponBloodRefineCatalog.all().size)
        expected.forEach { (materialSn, attributeId) ->
            assertEquals(attributeId, MagicWeaponBloodRefineCatalog.get(materialSn)?.attributeId)
        }
    }

    @Test fun sourceCostsRatesAndCountBandsArePreserved() {
        MagicWeaponBloodRefineCatalog.all().forEach { rule ->
            assertEquals(1, rule.costItemCount)
            assertEquals(1103, rule.currencySn)
            assertEquals(10000, rule.currencyAmount)
            assertEquals(5000, rule.successRate)
            assertEquals(listOf(1, 10, 50, 100, 200), rule.bloodRefCount)
            assertEquals(listOf(5000, 1000, 500, 100, 0), rule.bloodRefCountAddRate)
        }
        assertEquals(0.032f, MagicWeaponBloodRefineCatalog.get(203826)!!.attributeRateAddMin)
        assertEquals(0.095f, MagicWeaponBloodRefineCatalog.get(203826)!!.attributeRateAddMax)
        assertEquals(0.148f, MagicWeaponBloodRefineCatalog.get(203828)!!.attributeRateAddMin)
        assertEquals(0.445f, MagicWeaponBloodRefineCatalog.get(203828)!!.attributeRateAddMax)
    }

    @Test fun resolvesTreasureBloodRefineCapBySourceAttributeIdNotArrayGuess() {
        val ids = listOf(131, 141, 11, 711, 1261, 1281, 1301, 1271, 1291)
        val caps = listOf(2.25f, 5.7f, 10.95f, 8.03f, 1.5f, 1.5f, 1.5f, 1.5f, 1.5f)
        assertEquals(2.25f, MagicWeaponBloodRefineCatalog.capFor(ids, caps, 131))
        assertEquals(10.95f, MagicWeaponBloodRefineCatalog.capFor(ids, caps, 11))
        assertEquals(1.5f, MagicWeaponBloodRefineCatalog.capFor(ids, caps, 1291))
        assertNull(MagicWeaponBloodRefineCatalog.capFor(ids, caps, 91))
        assertNull(MagicWeaponBloodRefineCatalog.capFor(ids, caps.dropLast(1), 131))
    }

    @Test fun unknownMaterialsAreRejectedAndCatalogShapeIsValid() {
        assertNull(MagicWeaponBloodRefineCatalog.get(203825))
        assertNull(MagicWeaponBloodRefineCatalog.get(203835))
        assertNotNull(MagicWeaponBloodRefineCatalog.get(203834))
        assertTrue(MagicWeaponBloodRefineCatalog.isValidRuleSet())
    }
}
