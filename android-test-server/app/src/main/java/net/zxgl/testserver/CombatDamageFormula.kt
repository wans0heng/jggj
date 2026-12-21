package net.zxgl.testserver

import kotlin.math.round

/**
 * Mirrors conf_Formula 1003: attack + random(attackMin, attackMax) - defense
 * + fixed damage + skill attack, then applies the minimum-damage floor.
 * randomUnit is injected so tests can cover the full range deterministically.
 */
internal object CombatDamageFormula {
    fun calculate(
        attack: Float,
        skillAttack: Float,
        minDamage: Int,
        attackMin: Float = 0f,
        attackMax: Float = attackMin,
        defense: Float = 0f,
        fixedDamage: Float = 0f,
        damageReduction: Float = 0f,
        damageMultiplier: Float = 1f,
        randomUnit: Float = 0.5f
    ): Int {
        val low = minOf(attackMin, attackMax)
        val high = maxOf(attackMin, attackMax)
        val attackRoll = low + (high - low) * randomUnit.coerceIn(0f, 1f)
        val rawDamage = (attack + attackRoll - defense + fixedDamage - damageReduction + skillAttack) * damageMultiplier
        val rounded = round(maxOf(0f, rawDamage)).toInt()
        return maxOf(minDamage.coerceAtLeast(1), rounded)
    }
}
