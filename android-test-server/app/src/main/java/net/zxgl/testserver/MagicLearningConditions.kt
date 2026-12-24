package net.zxgl.testserver

/**
 * Source-faithful non-limit predicates from HeroMod.IsMeetUpGradeCondition.
 * The caller supplies learned wrapper snapshots as client config rows with
 * their persisted current level copied into MagicDefinition.level.
 */
internal object MagicLearningConditions {
    /** HeroMod.IsLevelUpLimit: (DMagic.Level - DMagic.AddLevel) < current wrapper maxLevel. */
    fun canAdvance(currentLevel: Int, additionLevel: Int, maxLevel: Int): Boolean =
        currentLevel - additionLevel < maxLevel

    enum class Result {
        ALLOWED,
        TARGET_LEVEL_UNAVAILABLE,
        ROLE_LEVEL_TOO_LOW,
        PREREQUISITE_MISSING,
        STAGE_POINTS_INSUFFICIENT,
        TRANSFER_JOB_TOO_LOW,
        INVALID_SKILL_TYPE,
        NO_AVAILABLE_POINTS
    }

    fun evaluate(
        target: MagicDefinition,
        requestedTargetLevel: Int,
        roleLevel: Int,
        transJobNum: Int,
        learned: Collection<MagicDefinition>,
        definitionsBySn: Map<Int, MagicDefinition>,
        additionLevelsBySkillId: Map<Int, Int>
    ): Result {
        if (target.level <= 0) return Result.TARGET_LEVEL_UNAVAILABLE
        // This endpoint handles ordinary skill/book learning only; treasure, init, equip and union wrappers are separate systems.
        if (target.skillType != 1 && target.skillType != 2) return Result.INVALID_SKILL_TYPE
        // HeroMod.IsLevelCond: target.requireLevel <= HeroMod.Level.
        if (target.requireLevel > roleLevel) return Result.ROLE_LEVEL_TOO_LOW

        // HeroMod.IsMagicCond: prerequisite SN -> prerequisite skillId -> learned slot.
        if (target.requireSkill != 0) {
            val prerequisiteConfig = definitionsBySn[target.requireSkill]
                ?: return Result.PREREQUISITE_MISSING
            val prerequisite = learned.firstOrNull { it.skillId == prerequisiteConfig.skillId }
                ?: return Result.PREREQUISITE_MISSING
            val addition = additionLevelsBySkillId[prerequisiteConfig.skillId] ?: 0
            // Client IL: prerequisite.Level - prerequisiteConfig.requireLevel
            // - AdditionLevel + requestedTargetLevel >= target.requireLevel.
            // The request's target level is part of the prerequisite calculation.
            if (prerequisite.level - prerequisiteConfig.requireLevel - addition + requestedTargetLevel < target.requireLevel) {
                return Result.PREREQUISITE_MISSING
            }
        }

        // HeroMod.IsPointCond calls GetMagicUpPoint(skillType, jobLevel - 1)
        // and compares the target's required prior-stage investment with its
        // stage-invested output (not the remaining available point balance).
        if (target.needLastJobLevelTotalPoint != 0) {
            if (target.skillType != 1 && target.skillType != 2) return Result.INVALID_SKILL_TYPE
            val invested = MagicProgressionCatalog.clientInvestedPoints(
                target.skillType,
                target.jobLevel - 1,
                learned,
                additionLevelsBySkillId
            )
            if (target.needLastJobLevelTotalPoint > invested.stage) {
                return Result.STAGE_POINTS_INSUFFICIENT
            }
        }

        // HeroMod.IsMeetUpGradeCondition's final transfer-stage check.
        if (target.jobLevel > transJobNum) return Result.TRANSFER_JOB_TOO_LOW
        return Result.ALLOWED
    }
}
