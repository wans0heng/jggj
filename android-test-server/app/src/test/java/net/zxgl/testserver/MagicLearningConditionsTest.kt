package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class MagicLearningConditionsTest {
    @Test
    fun wrapperLevelLimitSubtractsAdditionLevelBeforeComparingMax() {
        assertEquals(true, MagicLearningConditions.canAdvance(5, 2, 4))
        assertEquals(false, MagicLearningConditions.canAdvance(5, 1, 4))
    }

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
    fun treasureWrapperTypeIsNotAcceptedByOrdinaryLearningEndpoint() {
        val treasure = definition(10000101, 100001, skillType = 5)
        assertEquals(
            MagicLearningConditions.Result.INVALID_SKILL_TYPE,
            MagicLearningConditions.evaluate(
                treasure, 1, 100, 10, emptyList(), emptyMap(), emptyMap()
            )
        )
    }

    @Test
    fun roleLevelAndTransferStageAreBothRequired() {
        val target = definition(20, 200, requireLevel = 30, jobLevel = 2)
        assertEquals(
            MagicLearningConditions.Result.ROLE_LEVEL_TOO_LOW,
            MagicLearningConditions.evaluate(
                target, 1, 29, 2, emptyList(), emptyMap(), emptyMap()
            )
        )
        assertEquals(
            MagicLearningConditions.Result.TRANSFER_JOB_TOO_LOW,
            MagicLearningConditions.evaluate(
                target, 1, 30, 1, emptyList(), emptyMap(), emptyMap()
            )
        )
    }

    @Test
    fun prerequisiteUsesItsConfiguredSkillIdAndAdditionLevel() {
        val target = definition(20, 200, requireLevel = 4, requireSkill = 10)
        val prerequisiteConfig = definition(10, 100, requireLevel = 5)
        val learnedPrerequisite = definition(11, 100, level = 5)
        assertEquals(
            MagicLearningConditions.Result.ALLOWED,
            MagicLearningConditions.evaluate(
                target, 2, 30, 2, listOf(learnedPrerequisite),
                mapOf(10 to prerequisiteConfig),
                mapOf(100 to 1),
            )
        )
        val underLevelPrerequisite = learnedPrerequisite.copy(level = 3)
        assertEquals(
            MagicLearningConditions.Result.PREREQUISITE_MISSING,
            MagicLearningConditions.evaluate(
                target, 2, 30, 2, listOf(underLevelPrerequisite),
                mapOf(10 to prerequisiteConfig),
                mapOf(100 to 1),
            )
        )
    }

    @Test
    fun prerequisiteUsesConfiguredBaseLevelAndRequestedTargetLevel() {
        val target = definition(20, 200, level = 1, requireLevel = 3, requireSkill = 10)
        val prerequisiteConfig = definition(10, 100, level = 1, requireLevel = 5)
        val learnedPrerequisite = definition(11, 100, level = 3)
        // Client IL: learned prerequisite level + requested target level must meet
        // the prerequisite wrapper's configured requireLevel: 3 + 2 = 5.
        assertEquals(
            MagicLearningConditions.Result.ALLOWED,
            MagicLearningConditions.evaluate(
                target, 2, 30, 2, listOf(learnedPrerequisite),
                mapOf(10 to prerequisiteConfig), emptyMap()
            )
        )
        // 2 + 2 = 4, below the prerequisite wrapper's requireLevel 5.
        assertEquals(
            MagicLearningConditions.Result.PREREQUISITE_MISSING,
            MagicLearningConditions.evaluate(
                target, 2, 30, 2, listOf(learnedPrerequisite.copy(level = 2)),
                mapOf(10 to prerequisiteConfig), emptyMap()
            )
        )
        // Stored addition levels are subtracted from the learned prerequisite level.
        assertEquals(
            MagicLearningConditions.Result.PREREQUISITE_MISSING,
            MagicLearningConditions.evaluate(
                target, 2, 30, 2, listOf(learnedPrerequisite),
                mapOf(10 to prerequisiteConfig), mapOf(100 to 1)
            )
        )
    }

    @Test
    fun priorStagePointConditionUsesInvestedPointsNotRemainingBalance() {
        val target = definition(30, 300, lastStagePoints = 4, jobLevel = 2)
        val learned = listOf(
            definition(11, 100, level = 5, jobLevel = 1, skillType = 1),
            definition(12, 200, level = 2, jobLevel = 2, skillType = 1),
            definition(13, 400, level = 9, jobLevel = 1, skillType = 2)
        )
        assertEquals(
            MagicLearningConditions.Result.ALLOWED,
            MagicLearningConditions.evaluate(
                target, 1, 50, 2, learned, emptyMap(), emptyMap()
            )
        )
        val insufficient = target.copy(needLastJobLevelTotalPoint = 6)
        assertEquals(
            MagicLearningConditions.Result.STAGE_POINTS_INSUFFICIENT,
            MagicLearningConditions.evaluate(
                insufficient, 1, 50, 2, learned, emptyMap(), emptyMap()
            )
        )
    }
}
