package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class MagicWeaponAttributeCatalogTest {
    @Test fun levelOneMagicTreasureAttributesUseBasePlusOneLevelIncrement() {
        val defaults = MagicWeaponEnergyCatalog.WeaponDefaults(
            baseAttributes = listOf(1f, 3f, 3f, 3f, 1f, 1f, 1f, 1f, 1f),
            levelAttributes = listOf(2f, 5f, 10f, 8f, 3f, 2f, 2f, 2f, 2f),
            bloodRefine = List(9) { 0f },
            firstExSkill = 10012,
            createSn = 1
        )
        val result = MagicWeaponAttributeCatalog.bonusFor(defaults, 1)
        assertEquals(mapOf(
            130 to 3f, 140 to 8f, 10 to 13f, 710 to 11f,
            1260 to 4f, 1280 to 3f, 1300 to 3f, 1270 to 3f, 1290 to 3f
        ), result)
    }

    @Test fun magicTreasureLevelGrowthIsAppliedToAllAttributes() {
        val defaults = MagicWeaponEnergyCatalog.WeaponDefaults(
            baseAttributes = listOf(1f, 3f, 3f, 3f, 1f, 1f, 1f, 1f, 1f),
            levelAttributes = listOf(2f, 5f, 10f, 8f, 3f, 2f, 2f, 2f, 2f),
            bloodRefine = listOf(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f),
            firstExSkill = 10012,
            createSn = 1
        )
        val levelOne = MagicWeaponAttributeCatalog.bonusFor(defaults, 1)
        val levelTen = MagicWeaponAttributeCatalog.bonusFor(defaults, 10)
        assertEquals(20f, levelTen.getValue(130) - levelOne.getValue(130), 0.001f)
        assertEquals(50f, levelTen.getValue(140) - levelOne.getValue(140), 0.001f)
        assertEquals(100f, levelTen.getValue(10) - levelOne.getValue(10), 0.001f)
        assertEquals(80f, levelTen.getValue(710) - levelOne.getValue(710), 0.001f)
    }

    @Test fun invalidLevelIsClampedToOriginalRange() {
        val defaults = MagicWeaponEnergyCatalog.WeaponDefaults(
            List(9) { 1f }, List(9) { 2f }, List(9) { 0f }, 10012, 1
        )
        assertEquals(
            MagicWeaponAttributeCatalog.bonusFor(defaults, 31),
            MagicWeaponAttributeCatalog.bonusFor(defaults, 999)
        )
    }
}
