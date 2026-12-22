package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.FileNotFoundException

@RunWith(RobolectricTestRunner::class)
class ItemRecoveryCatalogTest {
    @Test fun missingOptionalFullCatalogPreservesFileNotFoundForFallback() {
        val context = RuntimeEnvironment.getApplication()
        try {
            ItemRecoveryCatalog.readCompressedAsset(context, "data/optional_missing_items_full.tsv.gz.b64")
            fail("missing optional asset must remain FileNotFoundException")
        } catch (_: FileNotFoundException) {
            // Expected: loadConfigs can now continue to items_functional.tsv.gz.b64.
        }
    }

    @Test fun parsesFullSourceItemRules() {
        val rows = ItemRecoveryCatalog.parse(
            "itemSn\toverlap\trecoverKey\trecoverValue\tquality\n" +
                "203479\t999\t1103\t1\t0\n" +
                "203480\t20\t1103\t0\t3\n" +
                "203481\t1\t1103\t0\t0\n" +
                "invalid\t5\t1103\t5\t2\n"
        )
        assertEquals(ItemRecoveryConfig(999, 1103, 1L, 0), rows[203479])
        assertEquals(ItemRecoveryConfig(20, 1103, 0L, 3), rows[203480])
        assertEquals(ItemRecoveryConfig(1, 1103, 0L, 0), rows[203481])
        assertEquals(3, rows.size)
    }

    @Test fun sourceSalePriceUsesRecoverValueThenQualityFallback() {
        val rows = ItemRecoveryCatalog.parse(
            "itemSn\toverlap\trecoverKey\trecoverValue\tquality\n" +
                "203479\t999\t1103\t7\t1\n" +
                "203480\t20\t1103\t0\t3\n" +
                "203481\t1\t1103\t0\t0\n"
        )
        assertEquals(7L, rows.getValue(203479).recoverValue)
        assertEquals(3L, rows.getValue(203480).quality.toLong())
        assertEquals(1L, rows.getValue(203481).quality.coerceAtLeast(1).toLong())
        assertTrue(rows.getValue(203480).overlap == 20)
    }

    @Test fun parsesHpHealColumnWithoutBreakingFiveColumnCompatibility() {
        val rows = ItemRecoveryCatalog.parse(
            "sn\toverlap\trecover_key\trecover_value\tquality\thp_heal\n" +
                "203479\t999\t1103\t1\t0\t250\n" +
                "203480\t20\t1103\t0\t3\t0\n"
        )
        assertEquals(250, rows.getValue(203479).hpHeal)
        assertEquals(0, rows.getValue(203480).hpHeal)
    }

    @Test fun rejectsDuplicateItemSnInsteadOfSilentlyOverwriting() {
        try {
            ItemRecoveryCatalog.parse(
                "sn\toverlap\trecover_key\trecover_value\tquality\n" +
                    "203479\t999\t1103\t1\t0\n" +
                    "203479\t20\t1103\t0\t3\n"
            )
            throw AssertionError("duplicate item SN must be rejected")
        } catch (_: IllegalArgumentException) {
        }
    }

    @Test fun validatesTheCompleteFunctionalItemCatalogSize() {
        val source = buildString {
            append(listOf("sn", "overlap", "recover_key", "recover_value", "quality", "hp_heal").joinToString("\t"))
            append('\n')
            repeat(2991) { index ->
                append(listOf((100000 + index).toString(), "999", "1103", "1", "0", "250").joinToString("\t"))
                append('\n')
            }
        }
        val parsed = ItemRecoveryCatalog.parseFunctionalItems(source)
        assertEquals(2991, parsed.size)
        assertEquals(250, parsed.getValue(100000).hpHeal)
        assertEquals(250, parsed.getValue(102990).hpHeal)
    }

    @Test fun rejectsIncompleteFunctionalItemCatalog() {
        val source = "sn\toverlap\trecover_key\trecover_value\tquality\thp_heal\n" +
            "100000\t999\t1103\t1\t0\t250\n"
        try {
            ItemRecoveryCatalog.parseFunctionalItems(source)
            throw AssertionError("incomplete catalog must be rejected")
        } catch (_: IllegalArgumentException) {
        }
    }

    @Test fun rejectsIncompleteFullSourceItemCatalog() {
        val source = "# sn\\tname\\toverlap\\trecover_key\\trecover_value\\ttype\\tquality\\thp_heal\\tdirect_use\\n" +
            "100000\\titem\\t999\\t1103\\t1\\t1\\t0\\t0\\t0\\n"
        try {
            ItemRecoveryCatalog.parseFullSourceItems(source)
            throw AssertionError("incomplete full source catalog must be rejected")
        } catch (_: IllegalArgumentException) {
        }
    }

    @Test fun rejectsDuplicateFullSourceItemSn() {
        val header = "# sn\\tname\\toverlap\\trecover_key\\trecover_value\\ttype\\tquality\\thp_heal\\tdirect_use\\n"
        val row = "100000\\titem\\t999\\t1103\\t1\\t1\\t0\\t0\\t0\\n"
        try {
            ItemRecoveryCatalog.parseFullSourceItems(header + row + row)
            throw AssertionError("duplicate full source item SN must be rejected")
        } catch (_: IllegalArgumentException) {
        }
    }

    @Test fun qualityLookupRestoresOnlyPositiveConfiguredQuality() {
        val rows = ItemRecoveryCatalog.parse(
            "sn\toverlap\trecover_key\trecover_value\tquality\n" +
                "203479\t999\t1103\t1\t0\n" +
                "203480\t20\t1103\t0\t3\n" +
                "203481\t1\t1103\t0\t5\n"
        )
        assertEquals(mapOf(203480 to 3, 203481 to 5), ItemRecoveryCatalog.qualityValues(rows))
    }

    @Test fun sourceFullRestoreItemsAreMappedToCorrectVitalType() {
        val context = RuntimeEnvironment.getApplication()
        val hpItems = listOf(203463, 203464, 203465, 203466, 203930, 203970)
        val mpItems = listOf(203467, 203468, 203931, 203971)
        hpItems.forEach { sn ->
            assertTrue("HP full item $sn", ItemEffectCatalog.restoresFullHp(context, sn))
            assertEquals("HP item must not be classified as MP: $sn", false,
                ItemEffectCatalog.restoresFullMp(context, sn))
        }
        mpItems.forEach { sn ->
            assertTrue("MP full item $sn", ItemEffectCatalog.restoresFullMp(context, sn))
            assertEquals("MP item must not be classified as HP: $sn", false,
                ItemEffectCatalog.restoresFullHp(context, sn))
        }
        assertEquals(6, hpItems.size)
        assertEquals(4, mpItems.size)
    }

    @Test fun onlySourceVerifiedDeterministicFixedGiftAwardsAreEnabled() {
        val context = RuntimeEnvironment.getApplication()
        val starterPack = ItemEffectCatalog.fixedAward(context, 203393)
        assertEquals(
            listOf(3010000, 3010001, 3010002),
            starterPack.map { it.itemSn }
        )
        assertEquals(listOf(1, 1, 1), starterPack.map { it.count })
        assertEquals(2, ItemEffectCatalog.fixedAward(context, 203396).size)
        assertTrue(ItemEffectCatalog.fixedAward(context, 203388).isEmpty())
        assertTrue(ItemEffectCatalog.fixedAward(context, 203726).isEmpty())
    }

    @Test fun sourceTitleItemMapsOnlyToTitle1001() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(1001, ItemEffectCatalog.unlockTitle(context, 310601))
        assertEquals(0, ItemEffectCatalog.unlockTitle(context, 310600))
        assertEquals(0, ItemEffectCatalog.unlockTitle(context, 310602))
    }

    @Test fun sourceAuraRecoveryValuesUseExecutableEffectParameters() {
        val context = RuntimeEnvironment.getApplication()
        val hp = ItemEffectCatalog.timedRecovery(context, 203479)
        assertEquals("hp", hp?.resource)
        assertEquals(60, hp?.instant)
        assertEquals(20, hp?.tick)
        assertEquals(2_000L, hp?.intervalMs)
        assertEquals(6_000L, hp?.durationMs)

        val hpMiddle1 = ItemEffectCatalog.timedRecovery(context, 203485)
        assertEquals(800, hpMiddle1?.instant)
        assertEquals(226, hpMiddle1?.tick)
        val hpMiddle2 = ItemEffectCatalog.timedRecovery(context, 203486)
        assertEquals(1_100, hpMiddle2?.instant)
        assertEquals(336, hpMiddle2?.tick)

        val hpTop = ItemEffectCatalog.timedRecovery(context, 203490)
        assertEquals(2_100, hpTop?.instant)
        assertEquals(700, hpTop?.tick)
        val mp = ItemEffectCatalog.timedRecovery(context, 203491)
        assertEquals("mp", mp?.resource)
        assertEquals(45, mp?.instant)
        assertEquals(15, mp?.tick)
        val mpTop = ItemEffectCatalog.timedRecovery(context, 203502)
        assertEquals(667, mpTop?.instant)
        assertEquals(222, mpTop?.tick)

        assertEquals(null, ItemEffectCatalog.timedRecovery(context, 203478))
        assertEquals(null, ItemEffectCatalog.timedRecovery(context, 203503))
    }
}
