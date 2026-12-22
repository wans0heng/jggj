package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class AuraConsumableCatalogTest {
    @Test fun sourceAuraConsumablesPreserveItemDurationAndEffectParameters() {
        val context = RuntimeEnvironment.getApplication()
        val tiger = AuraConsumableCatalog.get(context, 203534)
        assertNotNull(tiger)
        assertEquals(423, tiger?.auraSn)
        assertEquals(3_600_000L, tiger?.durationMs)
        assertEquals(52, tiger?.conflictGroup)
        assertEquals(10, tiger?.groupPriority)
        assertEquals(72, tiger?.effectAttribute1)
        assertEquals(1_000, tiger?.effectValue1)
        assertEquals(71, tiger?.effectAttribute2)
        assertEquals(100, tiger?.effectValue2)

        val turtle = AuraConsumableCatalog.get(context, 203535)
        assertEquals(424, turtle?.auraSn)
        assertEquals(53, turtle?.conflictGroup)
        assertEquals(92, turtle?.effectAttribute1)
        assertEquals(500, turtle?.effectValue1)
        assertEquals(91, turtle?.effectAttribute2)
        assertEquals(70, turtle?.effectValue2)

        assertEquals(28_800_000L, AuraConsumableCatalog.get(context, 203536)?.durationMs)
        assertEquals(28_800_000L, AuraConsumableCatalog.get(context, 203537)?.durationMs)
    }

    @Test fun sourceExperienceAurasUseOneConflictGroupAndAscendingPriority() {
        val context = RuntimeEnvironment.getApplication()
        val items = listOf(203657, 203658, 203792, 203793, 203794)
        val expectedAura = listOf(344, 345, 346, 347, 348)
        val expectedPriority = listOf(1, 2, 3, 4, 5)
        val expectedValue = listOf(10_000, 20_000, 30_000, 40_000, 50_000)
        val rows = items.map { AuraConsumableCatalog.get(context, it) }
        assertEquals(expectedAura, rows.map { it?.auraSn })
        assertEquals(listOf(11, 11, 11, 11, 11), rows.map { it?.conflictGroup })
        assertEquals(expectedPriority, rows.map { it?.groupPriority })
        assertEquals(expectedValue, rows.map { it?.effectValue1 })
        assertTrue(rows.all { it?.effectAttribute1 == 652 })
        assertTrue(rows.all { it?.durationMs == 3_600_000L })
    }

    @Test fun auraConsumableOfflineAndDeathFlagsMatchOriginalAuraRows() {
        val context = RuntimeEnvironment.getApplication()
        val rows = (203534..203537).mapNotNull { AuraConsumableCatalog.get(context, it) } +
            listOf(203657, 203658, 203792, 203793, 203794).mapNotNull {
                AuraConsumableCatalog.get(context, it)
            }
        assertEquals(9, rows.size)
        assertTrue(rows.all { it.timeWhenOffline })
        assertFalse(rows.any { it.finishWhenOffline })
        assertFalse(rows.any { it.finishWhenDead })
    }

    @Test fun rejectsDuplicateAuraItemMappingsAndMalformedFlags() {
        val header = "itemSn\tauraSn\tdurationMs\tconflictGroup\tgroupPriority\ttimeWhenOffline\tfinishWhenOffline\tfinishWhenDead\teffectAttribute1\teffectValue1\teffectAttribute2\teffectValue2\n"
        val row = "203534\t423\t3600000\t52\t10\t1\t0\t0\t72\t1000\t71\t100\n"
        try {
            AuraConsumableCatalog.parse(header + row + row + row.replace("203534", "203535"))
            throw AssertionError("duplicate Aura item mapping must be rejected")
        } catch (_: IllegalArgumentException) {
        }
        try {
            AuraConsumableCatalog.parse(header + row.replace("\t1\t0\t0\t", "\t2\t0\t0\t") +
                (1..8).joinToString("") { index ->
                    row.replace("203534", (203534 + index).toString())
                })
            throw AssertionError("invalid boolean flag must be rejected")
        } catch (_: IllegalArgumentException) {
        }
    }

    @Test fun unknownItemsAreNotClassifiedAsAuraConsumables() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(null, AuraConsumableCatalog.get(context, 203533))
        assertEquals(null, AuraConsumableCatalog.get(context, 203795))
    }
}
