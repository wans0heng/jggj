package net.zxgl.testserver

import kotlin.math.round

/**
 * Reproduces the numeric composition visible in the original client's AuraEffectDot.Trigger.
 *
 * Param1's resolved CombatDamageCalculator result is supplied as formulaDamage.
 * Param3 * AuraBuff.Overlap is a separate contribution; Param4 selects its interpretation.
 * This is deliberately a pure calculation helper. It does not schedule Aura ticks, choose
 * targets, mutate HP/MP, or emit combat/death packets.
 */
internal object AuraDotDamageMath {
    internal fun totalDamage(
        formulaDamage: Double,
        param3: Double,
        overlap: Int,
        param4: Int,
        targetMaxResource: Double,
        targetCurrentResource: Double
    ): Double? {
        if (!formulaDamage.isFinite() || formulaDamage < 0.0 ||
            !param3.isFinite() || overlap < 0 ||
            !targetMaxResource.isFinite() || targetMaxResource < 0.0 ||
            !targetCurrentResource.isFinite() || targetCurrentResource < 0.0
        ) return null

        val scaledParam = param3 * overlap.toDouble()
        if (!scaledParam.isFinite()) return null

        val additional = when (param4) {
            // DOT_VALUE: Param3 * AuraBuff.Overlap as a flat amount.
            1 -> scaledParam
            // DOT_MAX_PERCENT / DOT_CUR_PERCENT use 1/10000 scaling and client rounding.
            2 -> round(scaledParam / 10000.0 * targetMaxResource)
            3 -> round(scaledParam / 10000.0 * targetCurrentResource)
            // Param4=0 is present on the verified Tower rows; with Param3=0 it adds nothing.
            0 -> if (scaledParam == 0.0) 0.0 else return null
            else -> return null
        }
        val total = formulaDamage + additional
        return total.takeIf { it.isFinite() && it >= 0.0 }
    }
}
