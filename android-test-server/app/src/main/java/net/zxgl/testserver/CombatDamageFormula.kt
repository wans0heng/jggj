package net.zxgl.testserver

import kotlin.math.round

/**
 * Mirrors ZxGame/Combat.cs: max(minDamage, max(0, Round(attack + skillAttack))).
 * Kotlin round and .NET MathF.Round both use midpoint-to-even semantics.
 */
internal object CombatDamageFormula {
    fun calculate(attack: Float, skillAttack: Float, minDamage: Int): Int {
        val rounded = round(attack + skillAttack).toInt()
        return maxOf(minDamage.coerceAtLeast(1), maxOf(0, rounded))
    }
}
