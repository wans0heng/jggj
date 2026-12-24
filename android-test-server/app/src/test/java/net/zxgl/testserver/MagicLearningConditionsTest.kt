package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class MagicLearningConditionsTest {
    private fun definition(
        sn: Int,
        skillId: Int,
        level: Int = 1,
        requireLevel: Int = 1,
        requireSkill: Int = 0,
        lastStagePoints: Int = 0,
        jobLevel: Int = 1,
        skillType: Int = 1
    ) = MagicDefinition(
        sn, skillId, level, 5, requireLevel, requireSkill,
        lastStagePoints, 0, jobLevel, false, skillType
    )

    @Test
    fun roleLevelAndTransferStageAreBothRequired() {
        val target = definition(20, 200, requireLevel = 30, jobLevel = 2)
        assertEquals(
            MagicLearningConditions.Result.ROLE_LEVEL_TOO_LOW,
            MagicLearningConditions.evaluate(
                target, 1, 29, 2, emptyList(), emptyMap(), emptyMap(), mapOf(1 to 0, 2 to 0)
            )
        )
        assertEquals(
            MagicLearningConditions.Result.TRANSFER_JOB_TOO_LOW,
            MagicLearningConditions.evaluate(
                target, 1, 30, 1, emptyList(), emptyMap(), emptyMap(), mapOf(1 to 0, 2 to 0)
            )
        )
    }

    @Test
    fun prerequisiteUsesItsConfiguredSkillIdAndAdditionLevel() {
        val target = definition(20, 200, requireLevel = 4, requireSkill = 10)
        val prerequisiteConfig = definition(10, 100)
        val learnedPrerequisite = definition(11, 100, level = 3)
        assertEquals(
            MagicLearningConditions.Result.ALLOWED,
            MagicLearningConditions.evaluate(
                target, 2, 30, 2, listOf(learnedPrerequisite),
                mapOf(10 to prerequisiteConfig),
                mapOf(100 to 1),
                mapOf(1 to 0, 2 to 0)
            )
        )
        assertEquals(
            MagicLearningConditions.Result.PREREQUISITE_MISSING,
            MagicLearningConditions.evaluate(
                target, 1, 30, 2, listOf(learnedPrerequisite),
                mapOf(10 to prerequisiteConfig),
                mapOf(100 to 1),
                mapOf(1 to 0, 2 to 0)
            )
        )
    }

    @Test
    fun priorStagePointConditionUsesInvestedPointsNotRemainingBalance() {
        val target = definition(30, 300, lastStagePoints = 4, jobLevel = 2)
        val learned = listOf(
            definition(11, 100, level = 3, jobLevel = 1, skillType = 1),
            definition(12, 200, level = 2, jobLevel = 2, skillType = 1),
            definition(13, 400, level = 9, jobLevel = 1, skillType = 2)
        )
        assertEquals(
            MagicLearningConditions.Result.ALLOWED,
            MagicLearningConditions.evaluate(
                target, 1, 50, 2, learned, emptyMap(), emptyMap(), mapOf(1 to 0, 2 to 0)
            )
        )
        val insufficient = target.copy(needLastJobLevelTotalPoint = 5)
        assertEquals(
            MagicLearningConditions.Result.STAGE_POINTS_INSUFFICIENT,
            MagicLearningConditions.evaluate(
                insufficient, 1, 50, 2, learned, emptyMap(), emptyMap(), mapOf(1 to 0, 2 to 0)
            )
        )
    }
}
