package net.zxgl.testserver

import kotlin.math.roundToInt

/** Applies source-configured Aura type 652 only to monster-kill experience. */
internal object AuraExperienceMath {
    private const val EXPERIENCE_BONUS_ATTRIBUTE = 652
    private const val BONUS_SCALE = 10_000.0

    fun applyToMonsterKill(baseExperience: Int, active: List<AuraConsumableCatalog.Rule>): Int {
        if (baseExperience <= 0 || active.isEmpty()) return baseExperience.coerceAtLeast(0)
        val bonus = active.asSequence()
            .filter { it.effectAttribute1 == EXPERIENCE_BONUS_ATTRIBUTE }
            .fold(0f) { total, rule -> total + rule.effectValue1.toFloat() }
        return ExperienceBonusMath.apply(baseExperience, bonus)
    }
}
