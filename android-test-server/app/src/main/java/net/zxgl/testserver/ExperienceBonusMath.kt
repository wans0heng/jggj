package net.zxgl.testserver

import kotlin.math.roundToInt

/** Applies summed source-configured experience percentage bonuses (1/10000 scale). */
internal object ExperienceBonusMath {
    const val EXPERIENCE_ATTRIBUTE_KEY = 650
    const val PERCENT_SCALE = 10_000.0

    fun apply(baseExperience: Int, vararg percentBonuses: Float): Int {
        if (baseExperience <= 0) return baseExperience.coerceAtLeast(0)
        val bonus = percentBonuses.sumOf { it.toDouble() }
        if (!bonus.isFinite() || bonus <= 0.0) return baseExperience
        val result = baseExperience.toDouble() * (1.0 + bonus / PERCENT_SCALE)
        return result.coerceAtMost(Int.MAX_VALUE.toDouble()).roundToInt().coerceAtLeast(baseExperience)
    }
}
