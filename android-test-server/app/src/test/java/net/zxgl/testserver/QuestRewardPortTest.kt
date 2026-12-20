package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class QuestRewardPortTest {
    @Test
    fun missingOrNonPositiveConfiguredExpUsesOriginalFallback() {
        assertEquals(50, questExperienceReward(null, 1))
        assertEquals(50, questExperienceReward(0, 1))
        assertEquals(50, questExperienceReward(-1, 1))
        assertEquals(90, questExperienceReward(0, 3))
    }

    @Test
    fun positiveConfiguredExpIsPreserved() {
        assertEquals(100, questExperienceReward(100, 1))
        assertEquals(1, questExperienceReward(1, 20))
    }
}
