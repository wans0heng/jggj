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
        assertEquals(427, ItemRecoveryCatalog.hpHeal(context, 203479))
        assertEquals(433, ItemRecoveryCatalog.hpHeal(context, 203485))
        assertEquals(439, ItemRecoveryCatalog.mpHeal(context, 203491))
        assertEquals(0, ItemRecoveryCatalog.mpHeal(context, 203479))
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

    @Test fun sourceAuraRecoveryValuesUseExecutableEffectParameters() {
        val context = RuntimeEnvironment.getApplication()
        val hp = ItemEffectCatalog.timedRecovery(context, 203479)
        assertEquals("hp", hp?.resource)
        assertEquals(60, hp?.instant)
        assertEquals(20, hp?.tick)
        assertEquals(2000L, hp?.intervalMs)
        assertEquals(6000L, hp?.durationMs)

        val hpMiddle1 = ItemEffectCatalog.timedRecovery(context, 203485)
        assertEquals(800, hpMiddle1?.instant)
        assertEquals(226, hpMiddle1?.tick)
        val hpMiddle2 = ItemEffectCatalog.timedRecovery(context, 203486)
        assertEquals(1100, hpMiddle2?.instant)
        assertEquals(336, hpMiddle2?.tick)

        val hpTop = ItemEffectCatalog.timedRecovery(context, 203490)
        assertEquals(2100, hpTop?.instant)
        assertEquals(700, hpTop?.tick)
        val mp = ItemEffectCatalog.timedRecovery(context, 203491)
        assertEquals("mp", mp?.resource)
        assertEquals(45, mp?.instant)
        assertEquals(15, mp?.tick)
        val mpTop = ItemEffectCatalog.timedRecovery(context, 203502)
        assertEquals(667, mpTop?.instant)
        assertEquals(222, mpTop?.tick)

        assertNull(ItemEffectCatalog.timedRecovery(context, 203478))
        assertNull(ItemEffectCatalog.timedRecovery(context, 203503))
    }
}
