package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterLevelProgressionTest {
    @Test
    fun carriesRemainingExperienceAcrossMultipleLevels() {
        val result = calculateCharacterLevelProgression(
            startingLevel = 1,
            startingXp = 0f,
            expDelta = 350,
            maxLevel = 5,
            thresholdForLevel = { level -> mapOf(1 to 100L, 2 to 200L, 3 to 300L)[level] }
        )
        assertEquals(3, result.level)
        assertEquals(50f, result.remainingXp)
        assertEquals(listOf(2, 3), result.levelsGained)
    }

    @Test
    fun doesNotAdvanceWithoutEnoughExperienceOrAnAuthoritativeThreshold() {
        val below = calculateCharacterLevelProgression(4, 0f, 99, 10) { 100L }
        assertEquals(4, below.level)
        assertEquals(99f, below.remainingXp)
        assertEquals(emptyList<Int>(), below.levelsGained)

        val missing = calculateCharacterLevelProgression(4, 500f, 1, 10) { null }
        assertEquals(4, missing.level)
        assertEquals(501f, missing.remainingXp)
    }

    @Test
    fun stopsAtConfiguredLevelCapAndRetainsUnspentExperience() {
        val result = calculateCharacterLevelProgression(
            startingLevel = 148,
            startingXp = 0f,
            expDelta = 2_000_000_000,
            maxLevel = 150,
            thresholdForLevel = { level -> if (level == 148) 100L else 2_000_000_000L }
        )
        assertEquals(150, result.level)
        assertEquals(0f, result.remainingXp)
        assertEquals(listOf(149, 150), result.levelsGained)
    }

    @Test
    fun comparesLongThresholdsWithoutConvertingThemToFloat() {
        val result = calculateCharacterLevelProgression(
            startingLevel = 149,
            startingXp = 0f,
            expDelta = 2_000_000_000,
            maxLevel = 150,
            thresholdForLevel = { 2_000_000_000L }
        )
        assertEquals(150, result.level)
        assertEquals(0f, result.remainingXp)
    }
}
