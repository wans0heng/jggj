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
            itemSn\tbaseAttr\tlevelAttr\tbloodRefine\tfirstExSkill\tfirstExSkillLevel\tcreateSn
            70013111\t1,3,3,3,1,1,1,1,1\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100001\t1\t1
            70093111\t3,11,10,9,2,2,2,2,2\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100002\t1\t1
            70153111\t3,11,14,14,3,3,3,3,3\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100003\t1\t1
            70153112\t3,11,14,14,3,3,3,3,3\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100004\t1\t1
            70153113\t3,11,14,14,3,3,3,3,3\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100005\t1\t1
            70153114\t3,11,14,14,3,3,3,3,3\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100006\t1\t1
            70273111\t7,21,35,35,2,2,2,2,2\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100015\t1\t1
            70273112\t7,21,35,35,2,2,2,2,2\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100016\t1\t1
            70273113\t7,21,35,35,2,2,2,2,2\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100017\t1\t1
            70273114\t7,21,35,35,2,2,2,2,2\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100018\t1\t1
            71033111\t2,8,6,8,2,2,2,2,2\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100007\t1\t1
            71153111\t3,11,14,14,3,3,3,3,3\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100008\t1\t1
            72033111\t2,8,6,8,2,2,2,2,2\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100009\t1\t1
            72153111\t3,11,14,14,3,3,3,3,3\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100010\t1\t1
            73033111\t2,8,6,8,2,2,2,2,2\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100011\t1\t1
            73153111\t3,11,14,14,3,3,3,3,3\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100012\t1\t1
            74033111\t2,8,6,8,2,2,2,2,2\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100013\t1\t1
            74153111\t3,11,14,14,3,3,3,3,3\t2,5,10,8,2,2,2,2,2\t0,0,0,0,0,0,0,0,0\t100014\t1\t1
        """.trimIndent().replace("\\t", "\t")
        val parsed = MagicWeaponEnergyCatalog.parseWeaponDefaults(rows)
        assertEquals(18, parsed.size)
        assertEquals(listOf(1f, 3f, 3f, 3f, 1f, 1f, 1f, 1f, 1f),
            parsed.getValue(70013111).baseAttributes)
        assertEquals(9, parsed.getValue(70013111).levelAttributes.size)
        assertEquals(9, parsed.getValue(70013111).bloodRefine.size)
        assertEquals(100001, parsed.getValue(70013111).firstExSkill)
        val sourceSkills = listOf(
            70013111 to 100001, 70093111 to 100002, 70153111 to 100003,
            70153112 to 100004, 70153113 to 100005, 70153114 to 100006,
            70273111 to 100015, 70273112 to 100016, 70273113 to 100017,
            70273114 to 100018, 71033111 to 100007, 71153111 to 100008,
            72033111 to 100009, 72153111 to 100010, 73033111 to 100011,
            73153111 to 100012, 74033111 to 100013, 74153111 to 100014
        )
        sourceSkills.forEach { (itemSn, skillSn) ->
            assertEquals("wrong source special skill for $itemSn", skillSn, parsed.getValue(itemSn).firstExSkill)
        }
        assertEquals(1, parsed.getValue(70013111).firstExSkillLevel)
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
