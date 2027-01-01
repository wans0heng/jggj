package net.zxgl.testserver

import kotlin.math.round

/**
 * Implements the common structure in conf_Formula 1002/1003:
 * max(minDamage, max(0, attack + random(attackMin, attackMax) - defense
 *   + damageAddition - injuryRelief + skillAttack) * damageMultiplier).
 *
 * randomUnit is injected so range boundaries and damage can be tested deterministically.
 * Production callers pass Random.nextFloat() (uniform in [0, 1)).
 */
internal object CombatDamageFormula {
    fun rollAttackRange(attackMin: Float, attackMax: Float, randomUnit: Float): Float {
        val low = attackMin.coerceAtLeast(0f)
        val high = attackMax.coerceAtLeast(low)
        val unit = randomUnit.coerceIn(0f, 1f)
        return low + (high - low) * unit
    }

    fun damageMultiplier(
        attackerDamageBonus: Float,
        skillDamageBonus: Float,
        targetDamageReduction: Float,
        targetSufferMoreDamage: Float,
        isBasicAttack: Boolean
    ): Float {
        val skillBonus = if (isBasicAttack) 0f else skillDamageBonus
        return 1f + (
            attackerDamageBonus + skillBonus - targetDamageReduction + targetSufferMoreDamage
        ) / 10000f
    }

    /** Original conf_Formula 10000101: 八卦神掌. */
    fun calculateEightTrigramPalm(
        attack: Float, attackMin: Float, attackMax: Float, defense: Float,
        damageAddition: Float, injuryRelief: Float, skillAttack: Float,
        insightLevel: Float, roleLevel: Float, damageMultiplier: Float,
        minDamage: Int, randomUnit: Float,
        baseRate: Float = 0.01f, roleLevelDivisor: Int = 12
    ): Int {
        require(baseRate.isFinite() && baseRate >= 0f)
        require(roleLevelDivisor > 0)
        val rolledAttack = rollAttackRange(attackMin, attackMax, randomUnit)
        val roleScale = kotlin.math.floor(roleLevel.coerceAtLeast(0f) / roleLevelDivisor) * 0.01f
        val insightScale = insightLevel.coerceAtLeast(0f) * 0.03f
        val specialBonus = (attack + (attackMin + attackMax) * 0.5f) *
            (baseRate + insightScale + roleScale)
        val base = maxOf(0f, attack + rolledAttack - defense + damageAddition -
            injuryRelief + skillAttack + specialBonus)
        return maxOf(minDamage.coerceAtLeast(1), round(base * damageMultiplier).toInt())
    }

    fun calculate(
        attack: Float,
        attackMin: Float,
        attackMax: Float,
        defense: Float,
        damageAddition: Float,
        injuryRelief: Float,
        skillAttack: Float,
        damageMultiplier: Float,
        minDamage: Int,
        randomUnit: Float
    ): Int {
        val rolledAttack = rollAttackRange(attackMin, attackMax, randomUnit)
        val beforeMultiplier = maxOf(
            0f,
            attack + rolledAttack - defense + damageAddition - injuryRelief + skillAttack
        )
        val rounded = round(beforeMultiplier * damageMultiplier).toInt()
        return maxOf(minDamage.coerceAtLeast(1), rounded)
    }
}
