package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class MagicWeaponAttributeCatalogTest {
    private val originalLevelAttributeIds = intArrayOf(
        131, 141, 11, 711, 91, 1261, 1271, 1281, 1291, 1301
    )
    private val originalLevelAttributeAdds = intArrayOf(
        2, 5, 10, 8, 3, 2, 2, 2, 2, 2
    )

    private fun defaults() = MagicWeaponEnergyCatalog.WeaponDefaults(
        baseAttributes = listOf(1f, 3f, 3f, 3f, 1f, 1f, 1f, 1f, 1f),
        // This legacy vector is deliberately not used for runtime alignment.
        levelAttributes = List(9) { 0f },
        bloodRefine = List(9) { 0f },
        firstExSkill = 100001,
        firstExSkillLevel = 1,
        createSn = 1
    )

    @Test fun levelAttributeDefaultsMustMatchClientGrowthMinimums() {
        val defaults = MagicWeaponEnergyCatalog.WeaponDefaults(
            baseAttributes = listOf(1f, 3f, 3f, 3f, 1f, 1f, 1f, 1f, 1f),
            levelAttributes = listOf(2f, 5f, 10f, 8f, 2f, 2f, 2f, 2f, 2f),
            bloodRefine = List(9) { 0f },
            firstExSkill = 100001,
            firstExSkillLevel = 1,
            createSn = 1
        )
        MagicWeaponAttributeCatalog.validateLevelAttributeDefaults(
            defaults, listOf(2f, 5f, 10f, 8f, 2f, 2f, 2f, 2f, 2f), 70013111
        )
    }

    @Test(expected = IllegalStateException::class)
    fun mismatchedLevelAttributeDefaultsAreRejected() {
        val defaults = MagicWeaponEnergyCatalog.WeaponDefaults(
            baseAttributes = listOf(1f, 3f, 3f, 3f, 1f, 1f, 1f, 1f, 1f),
            levelAttributes = listOf(9f, 5f, 10f, 8f, 3f, 2f, 2f, 2f, 2f),
            bloodRefine = List(9) { 0f },
            firstExSkill = 100001,
            firstExSkillLevel = 1,
            createSn = 1
        )
        MagicWeaponAttributeCatalog.validateLevelAttributeDefaults(
            defaults, listOf(2f, 5f, 10f, 8f, 2f, 2f, 2f, 2f, 2f), 70013111
        )
    }

    @Test fun baseAttributeBoundsAreMatchedByClientAttributeIdOrder() {
        val bounds = MagicWeaponAttributeCatalog.projectBaseAttributeBounds(
            intArrayOf(131, 141, 11, 711, 1261, 1281, 1301, 1271, 1291),
            intArrayOf(1, 3, 3, 3, 1, 1, 1, 1, 1),
            intArrayOf(1, 3, 3, 3, 1, 1, 1, 1, 1)
        )
        assertEquals(listOf(131, 141, 11, 711, 1261, 1281, 1301, 1271, 1291), bounds.attributeIds)
        assertEquals(listOf(1, 3, 3, 3, 1, 1, 1, 1, 1), bounds.minimum)
        assertEquals(bounds.minimum, bounds.maximum)
    }

    @Test fun baseAttributeMinimumAndMaximumRemainDistinct() {
        val bounds = MagicWeaponAttributeCatalog.projectBaseAttributeBounds(
            intArrayOf(131, 141, 11, 711, 1261, 1281, 1301, 1271, 1291),
            intArrayOf(3, 11, 10, 9, 2, 2, 2, 2, 2),
            intArrayOf(4, 13, 13, 13, 5, 5, 5, 5, 5)
        )
        assertEquals(3, bounds.minimum[0])
        assertEquals(4, bounds.maximum[0])
        assertEquals(11, bounds.minimum[1])
        assertEquals(13, bounds.maximum[1])
    }

    @Test(expected = IllegalArgumentException::class)
    fun baseAttributeOrderMismatchIsRejected() {
        MagicWeaponAttributeCatalog.projectBaseAttributeBounds(
            intArrayOf(141, 131, 11, 711, 1261, 1281, 1301, 1271, 1291),
            intArrayOf(1, 3, 3, 3, 1, 1, 1, 1, 1),
            intArrayOf(1, 3, 3, 3, 1, 1, 1, 1, 1)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invertedBaseAttributeRangeIsRejected() {
        MagicWeaponAttributeCatalog.projectBaseAttributeBounds(
            intArrayOf(131, 141, 11, 711, 1261, 1281, 1301, 1271, 1291),
            intArrayOf(1, 3, 3, 3, 1, 1, 1, 1, 1),
            intArrayOf(1, 2, 3, 3, 1, 1, 1, 1, 1)
        )
    }

    @Test fun levelGrowthIsMatchedByAttributeIdAndSkipsDefenseOnlyEntry() {
        val projected = MagicWeaponAttributeCatalog.projectLevelGrowth(
            originalLevelAttributeIds, originalLevelAttributeAdds
        )
        assertEquals(listOf(2f, 5f, 10f, 8f, 2f, 2f, 2f, 2f, 2f), projected)
        assertEquals(9, projected.size)
    }

    @Test fun allThirtyOneLevelRowsMustAgreeOnAttributeIdsAndGrowthBounds() {
        val levels = IntArray(31) { it + 1 }
        val ids = originalLevelAttributeIds
        val minimum = originalLevelAttributeAdds
        val maximum = intArrayOf(3, 6, 13, 10, 4, 3, 3, 3, 3, 3)
        val projected = MagicWeaponAttributeCatalog.projectLevelGrowthRows(
            levels,
            List(31) { ids.copyOf() },
            List(31) { minimum.copyOf() },
            List(31) { maximum.copyOf() }
        )
        assertEquals(listOf(2f, 5f, 10f, 8f, 2f, 2f, 2f, 2f, 2f), projected)
    }

    @Test(expected = IllegalArgumentException::class)
    fun missingMagicTreasureLevelRowIsRejected() {
        MagicWeaponAttributeCatalog.projectLevelGrowthRows(
            IntArray(30) { it + 1 },
            List(30) { originalLevelAttributeIds.copyOf() },
            List(30) { originalLevelAttributeAdds.copyOf() },
            List(30) { intArrayOf(3, 6, 13, 10, 4, 3, 3, 3, 3, 3) }
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun changingAttributeIdsAcrossMagicTreasureLevelsIsRejected() {
        val ids = List(31) { originalLevelAttributeIds.copyOf() }.toMutableList()
        ids[30] = ids[30].also { it[0] = 132 }
        MagicWeaponAttributeCatalog.projectLevelGrowthRows(
            IntArray(31) { it + 1 }, ids,
            List(31) { originalLevelAttributeAdds.copyOf() },
            List(31) { intArrayOf(3, 6, 13, 10, 4, 3, 3, 3, 3, 3) }
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun changingGrowthBoundsAcrossMagicTreasureLevelsIsRejected() {
        val minimum = List(31) { originalLevelAttributeAdds.copyOf() }.toMutableList()
        minimum[30] = minimum[30].also { it[0]++ }
        MagicWeaponAttributeCatalog.projectLevelGrowthRows(
            IntArray(31) { it + 1 },
            List(31) { originalLevelAttributeIds.copyOf() },
            minimum,
            List(31) { intArrayOf(3, 6, 13, 10, 4, 3, 3, 3, 3, 3) }
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invertedGrowthBoundsAreRejected() {
        MagicWeaponAttributeCatalog.projectLevelGrowthRows(
            IntArray(31) { it + 1 },
            List(31) { originalLevelAttributeIds.copyOf() },
            List(31) { originalLevelAttributeAdds.copyOf() },
            List(31) { intArrayOf(1, 6, 13, 10, 4, 3, 3, 3, 3, 3) }
        )
    }

    @Test fun levelOneMagicTreasureAttributesUseOriginalClientEPropKeys() {
        val growth = MagicWeaponAttributeCatalog.projectLevelGrowth(
            originalLevelAttributeIds, originalLevelAttributeAdds
        )
        val result = MagicWeaponAttributeCatalog.bonusFor(defaults(), 1, growth)
        assertEquals(mapOf(
            130 to 3f, 140 to 8f, 10 to 13f, 710 to 11f,
            1260 to 3f, 1280 to 3f, 1300 to 3f, 1270 to 3f, 1290 to 3f
        ), result)
    }

    @Test fun persistedBloodRefineIsAddedToTheSameClientAndCombatAttributeKeys() {
        val growth = MagicWeaponAttributeCatalog.projectLevelGrowth(
            originalLevelAttributeIds, originalLevelAttributeAdds
        )
        val bloodRefine = listOf(0.5f, 1f, 1.5f, 2f, 2.5f, 3f, 3.5f, 4f, 4.5f)
        val result = MagicWeaponAttributeCatalog.bonusFor(defaults(), 1, growth, bloodRefine)
        assertEquals(3.5f, result.getValue(130), 0.001f)
        assertEquals(9f, result.getValue(140), 0.001f)
        assertEquals(14.5f, result.getValue(10), 0.001f)
        assertEquals(13f, result.getValue(710), 0.001f)
        assertEquals(5.5f, result.getValue(1260), 0.001f)
        assertEquals(6f, result.getValue(1280), 0.001f)
        assertEquals(6.5f, result.getValue(1300), 0.001f)
        assertEquals(7f, result.getValue(1270), 0.001f)
        assertEquals(7.5f, result.getValue(1290), 0.001f)
    }

    @Test fun levelGrowthIsAppliedToEachMatchingAttribute() {
        val growth = MagicWeaponAttributeCatalog.projectLevelGrowth(
            originalLevelAttributeIds, originalLevelAttributeAdds
        )
        val levelOne = MagicWeaponAttributeCatalog.bonusFor(defaults(), 1, growth)
        val levelTen = MagicWeaponAttributeCatalog.bonusFor(defaults(), 10, growth)
        assertEquals(18f, levelTen.getValue(130) - levelOne.getValue(130), 0.001f)
        assertEquals(45f, levelTen.getValue(140) - levelOne.getValue(140), 0.001f)
        assertEquals(90f, levelTen.getValue(10) - levelOne.getValue(10), 0.001f)
        assertEquals(72f, levelTen.getValue(710) - levelOne.getValue(710), 0.001f)
        assertEquals(18f, levelTen.getValue(1260) - levelOne.getValue(1260), 0.001f)
    }

    @Test fun invalidLevelIsClampedToOriginalRange() {
        val growth = MagicWeaponAttributeCatalog.projectLevelGrowth(
            originalLevelAttributeIds, originalLevelAttributeAdds
        )
        assertEquals(
            MagicWeaponAttributeCatalog.bonusFor(defaults(), 31, growth),
            MagicWeaponAttributeCatalog.bonusFor(defaults(), 999, growth)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun missingOriginalAttributeMappingIsRejected() {
        MagicWeaponAttributeCatalog.projectLevelGrowth(
            intArrayOf(131, 141, 11, 711, 91, 1261, 1271, 1281, 1291),
            intArrayOf(2, 5, 10, 8, 3, 2, 2, 2, 2)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateOriginalAttributeMappingIsRejected() {
        MagicWeaponAttributeCatalog.projectLevelGrowth(
            intArrayOf(131, 141, 11, 711, 91, 1261, 1271, 1281, 1291, 1291),
            intArrayOf(2, 5, 10, 8, 3, 2, 2, 2, 2, 2)
        )
    }
}
