package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MagicWeaponEnergyCatalogTest {
    @Test fun sixSourceItemsMapToExactOriginalEnergyAmounts() {
        val catalog = MagicWeaponEnergyCatalog.parse(
            "itemSn\tenergy\n" +
                "203661\t100000\n203662\t240000\n203663\t5000\n" +
                "203664\t500\n203665\t1000\n203666\t10000\n"
        )
        assertEquals(6, catalog.size)
        assertEquals(100_000L, catalog.getValue(203661).energy)
        assertEquals(240_000L, catalog.getValue(203662).energy)
        assertEquals(5_000L, catalog.getValue(203663).energy)
        assertEquals(500L, catalog.getValue(203664).energy)
        assertEquals(1_000L, catalog.getValue(203665).energy)
        assertEquals(10_000L, catalog.getValue(203666).energy)
    }

    @Test fun unknownItemDoesNotMapToMagicWeaponEnergy() {
        assertNull(MagicWeaponEnergyCatalog.parse(
            "itemSn\tenergy\n203661\t100000\n203662\t240000\n203663\t5000\n" +
                "203664\t500\n203665\t1000\n203666\t10000\n"
        )[203660])
    }

    @Test fun originalMagicWeaponIdsAreRecognizedAndOrdinaryItemsAreNot() {
        val expected = setOf(
            70013111, 70093111, 70153111, 70153112, 70153113, 70153114,
            70273111, 70273112, 70273113, 70273114, 71033111, 71153111,
            72033111, 72153111, 73033111, 73153111, 74033111, 74153111
        )
        expected.forEach { assertEquals(true, MagicWeaponEnergyCatalog.isMagicWeapon(it)) }
        assertEquals(false, MagicWeaponEnergyCatalog.isMagicWeapon(203661))
    }

    @Test fun sourceWeaponDefaultsCoverAll18WeaponsAndKeepClientArraysInitialized() {
        val rows = """
            itemSn\tbaseAttr\tlevelAttr\tbloodRefine\tfirstExSkill\tcreateSn
            70013111\t1,3,3,3,1,1,1,1,1\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            70093111\t3,11,10,9,2,2,2,2,2\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            70153111\t3,11,14,14,3,3,3,3,3\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            70153112\t3,11,14,14,3,3,3,3,3\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            70153113\t3,11,14,14,3,3,3,3,3\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            70153114\t3,11,14,14,3,3,3,3,3\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            70273111\t7,21,35,35,2,2,2,2,2\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            70273112\t7,21,35,35,2,2,2,2,2\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            70273113\t7,21,35,35,2,2,2,2,2\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            70273114\t7,21,35,35,2,2,2,2,2\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            71033111\t2,8,6,8,2,2,2,2,2\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            71153111\t3,11,14,14,3,3,3,3,3\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            72033111\t2,8,6,8,2,2,2,2,2\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            72153111\t3,11,14,14,3,3,3,3,3\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            73033111\t2,8,6,8,2,2,2,2,2\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            73153111\t3,11,14,14,3,3,3,3,3\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            74033111\t2,8,6,8,2,2,2,2,2\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
            74153111\t3,11,14,14,3,3,3,3,3\t2,5,10,8,3,2,2,2,2\t0,0,0,0,0,0,0,0,0\t10012\t1
        """.trimIndent().replace("\\t", "\t")
        val parsed = MagicWeaponEnergyCatalog.parseWeaponDefaults(rows)
        assertEquals(18, parsed.size)
        assertEquals(listOf(1f, 3f, 3f, 3f, 1f, 1f, 1f, 1f, 1f),
            parsed.getValue(70013111).baseAttributes)
        assertEquals(9, parsed.getValue(70013111).levelAttributes.size)
        assertEquals(9, parsed.getValue(70013111).bloodRefine.size)
        assertEquals(10012, parsed.getValue(70013111).firstExSkill)
        assertEquals(1, parsed.getValue(70013111).createSn)
    }

    @Test fun originalLevelTableHasExactCapacityForAll31Levels() {
        val rows = listOf(
            240, 260, 280, 300, 320, 340, 360, 380, 400, 420,
            445, 470, 495, 520, 545, 570, 595, 620, 645, 670,
            700, 730, 760, 790, 820, 850, 880, 910, 940, 970, 970
        )
        val text = "level\tmaxEnergy\n" + rows.mapIndexed { index, energy ->
            "${index + 1}\t$energy\n"
        }.joinToString("")
        val parsed = MagicWeaponEnergyCatalog.parseLevels(text)
        assertEquals(31, parsed.size)
        rows.forEachIndexed { index, energy -> assertEquals(energy.toLong(), parsed.getValue(index + 1)) }
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateMagicWeaponLevelRowsAreRejected() {
        MagicWeaponEnergyCatalog.parseLevels("level\tmaxEnergy\n1\t240\n1\t240\n")
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateItemRowsAreRejected() {
        MagicWeaponEnergyCatalog.parse("itemSn\tenergy\n203661\t100000\n203661\t100000\n")
    }

    @Test(expected = IllegalArgumentException::class)
    fun incompleteSourceCatalogIsRejected() {
        MagicWeaponEnergyCatalog.parse("itemSn\tenergy\n203661\t100000\n")
    }
}
