package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ItemRecoveryCatalogTest {
    @Test fun loadsAllOriginalClientItemRowsFromVerifiedSqlite() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(4562L, OriginalClientConfigCatalog.count(context, "conf_Item"))
        val rows = ItemRecoveryCatalog.load(context)
        assertTrue(rows.isNotEmpty())
        assertTrue(rows.keys.all { it > 0 })
        assertNotNull(OriginalClientConfigCatalog.item(context, 203644))
    }

    @Test fun originalTeleportScrollEffectIsReadFromSourceData() {
        val context = RuntimeEnvironment.getApplication()
        val item = OriginalClientConfigCatalog.item(context, 203644)
        assertNotNull(item)
        val effect = ItemRecoveryCatalog.decodeStringArray(item!!["useEffect"] as? ByteArray)
        assertEquals(listOf("*gotomap", "301"), effect)
    }

    @Test fun hpAndMpConsumableAmountsDecodeFromSeparateOriginalEffectEntries() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(60, ItemRecoveryCatalog.hpHeal(context, 203479))
        assertEquals(800, ItemRecoveryCatalog.hpHeal(context, 203485))
        assertEquals(45, ItemRecoveryCatalog.mpHeal(context, 203491))
        val hpAura = ItemRecoveryCatalog.recoveryAura(context, 203479)
        assertEquals(427, hpAura?.auraSn)
        assertEquals(6_000L, hpAura?.durationMs)
        assertEquals(60, hpAura?.immediateAmount)
        assertEquals(20, hpAura?.tickAmount)
        assertEquals(2_000, hpAura?.tickIntervalMs)
        val mpAura = ItemRecoveryCatalog.recoveryAura(context, 203491)
        assertEquals(439, mpAura?.auraSn)
        assertEquals(45, mpAura?.immediateAmount)
        assertEquals(15, mpAura?.tickAmount)
        assertEquals(0, ItemRecoveryCatalog.mpHeal(context, 203479))
    }
    @Test fun allTwentyFourOriginalHpAndMpConsumablesResolveToAuraNotNumericIds() {
        val context = RuntimeEnvironment.getApplication()
        val hp = listOf(
            60 to 20, 140 to 46, 240 to 80, 300 to 100,
            380 to 126, 530 to 176, 800 to 226, 1100 to 336,
            1350 to 450, 1750 to 583, 2100 to 700, 2100 to 700
        )
        val mp = listOf(
            45 to 15, 80 to 27, 132 to 44, 159 to 53,
            194 to 65, 260 to 87, 343 to 114, 423 to 141,
            516 to 172, 607 to 202, 667 to 222, 667 to 222
        )
        hp.forEachIndexed { index, amounts ->
            val itemSn = 203479 + index
            val aura = ItemRecoveryCatalog.recoveryAura(context, itemSn)
            assertNotNull("Missing HP recovery Aura for item $itemSn", aura)
            assertEquals(427 + index, aura?.auraSn)
            assertEquals(6_000L, aura?.durationMs)
            assertEquals(amounts.first, aura?.immediateAmount)
            assertEquals(amounts.second, aura?.tickAmount)
            assertEquals(2_000, aura?.tickIntervalMs)
            assertTrue(aura?.isHp == true)
            assertEquals(amounts.first, ItemRecoveryCatalog.hpHeal(context, itemSn))
            assertEquals(0, ItemRecoveryCatalog.mpHeal(context, itemSn))
        }
        mp.forEachIndexed { index, amounts ->
            val itemSn = 203491 + index
            val aura = ItemRecoveryCatalog.recoveryAura(context, itemSn)
            assertNotNull("Missing MP recovery Aura for item $itemSn", aura)
            assertEquals(439 + index, aura?.auraSn)
            assertEquals(6_000L, aura?.durationMs)
            assertEquals(amounts.first, aura?.immediateAmount)
            assertEquals(amounts.second, aura?.tickAmount)
            assertEquals(2_000, aura?.tickIntervalMs)
            assertTrue(aura?.isHp == false)
            assertEquals(amounts.first, ItemRecoveryCatalog.mpHeal(context, itemSn))
            assertEquals(0, ItemRecoveryCatalog.hpHeal(context, itemSn))
        }
    }

    @Test fun originalItemDirectUseFlagIsPreserved() {
        val context = RuntimeEnvironment.getApplication()
        val item = OriginalClientConfigCatalog.item(context, 203310)
        assertNotNull(item)
        assertEquals(0L, item!!["itemDirectlyUse"])
    }

    @Test fun unknownItemHasNoInventedRecoveryOrStackDefinition() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(0, ItemRecoveryCatalog.hpHeal(context, -1))
        assertNull(ItemRecoveryCatalog.decomposeValue(context, -1))
        assertNull(ItemRecoveryCatalog.overlapOrNull(context, -1))
    }

    @Test fun qualityLookupRestoresOnlyPositiveConfiguredQuality() {
        val context = RuntimeEnvironment.getApplication()
        val qualities = ItemRecoveryCatalog.qualityValues(context)
        assertTrue(qualities.values.all { it > 0 })
    }

    @Test fun sourceTitleItemMapsOnlyToTitle1001() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(1001, ItemEffectCatalog.unlockTitle(context, 310601))
        assertEquals(0, ItemEffectCatalog.unlockTitle(context, 310600))
        assertEquals(0, ItemEffectCatalog.unlockTitle(context, 310602))
    }

    @Test fun fullRestoreEffectsComeFromOriginalSqliteUseEffect() {
        val context = RuntimeEnvironment.getApplication()
        assertTrue(ItemEffectCatalog.restoresFullHp(context, 203463))
        assertTrue(ItemEffectCatalog.restoresFullHp(context, 203466))
        assertTrue(ItemEffectCatalog.restoresFullMp(context, 203467))
        assertTrue(ItemEffectCatalog.restoresFullMp(context, 203468))
        assertTrue(!ItemEffectCatalog.restoresFullHp(context, 203467))
        assertTrue(!ItemEffectCatalog.restoresFullMp(context, 203463))
    }

    @Test fun hpAndMpRecoveryUseOriginalSqliteValuesInsteadOfLegacyOverrides() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(60, ItemRecoveryCatalog.hpHeal(context, 203479))
        assertEquals(800, ItemRecoveryCatalog.hpHeal(context, 203485))
        assertEquals(2100, ItemRecoveryCatalog.hpHeal(context, 203490))
        assertEquals(45, ItemRecoveryCatalog.mpHeal(context, 203491))
    }

    @Test fun fixedAwardUsesOriginalConfAwardAndRejectsRandomOrSpecialRewards() {
        val context = RuntimeEnvironment.getApplication()
        val beginner = ItemEffectCatalog.fixedAward(context, 203393)
        assertEquals(3, beginner.size)
        assertEquals(listOf(3010000, 3010001, 3010002), beginner.map { it.itemSn })
        assertTrue(beginner.all { it.count == 1 && it.quality == 0 && it.overlap == 1 })

        val bundle = ItemEffectCatalog.fixedAward(context, 203396)
        assertEquals(listOf(203562, 203551), bundle.map { it.itemSn })
        assertEquals(listOf(30, 1), bundle.map { it.count })
        assertTrue(ItemEffectCatalog.fixedAward(context, 203917).isEmpty())
        assertTrue(ItemEffectCatalog.fixedAward(context, 203388).isEmpty())
    }
}
