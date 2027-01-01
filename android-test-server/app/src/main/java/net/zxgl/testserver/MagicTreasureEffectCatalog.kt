package net.zxgl.testserver

import android.content.Context

/**
 * Resolves treasure-skill effects directly from the original client SQLite.
 * A skill level is represented by its level-specific conf_MagicWrapper/conf_Magic SN.
 */
internal object MagicTreasureEffectCatalog {
    data class BaguaMainFormula(val baseRate: Float, val roleLevelDivisor: Int)
    data class DelayedNumericDamage(
        val slot: Int,
        val effectId: Int,
        val delayMs: Long,
        val formulaId: Int,
        val damage: Int
    )

    private val baguaFormulaPattern = Regex(
        """\* \((0\.\d+) \+ attacker\.attr\(3160\) \* 0\.03 \+ Math\.floor\(attacker\.attr\(1000\) /\s*(\d+)\) \* 0\.01\)"""
    )

    internal fun isBaguaWrapper(skillType: Int, skillId: Int): Boolean =
        skillType == 5 && skillId == 100001

    private fun isBaguaWrapper(wrapper: Map<String, Any?>): Boolean =
        isBaguaWrapper(
            (wrapper["skillType"] as? Number)?.toInt() ?: 0,
            (wrapper["skillId"] as? Number)?.toInt() ?: 0
        )

    internal fun parseBaguaMainFormula(formula: String): BaguaMainFormula? {
        val match = baguaFormulaPattern.find(formula) ?: return null
        val rate = match.groupValues[1].toFloatOrNull() ?: return null
        val divisor = match.groupValues[2].toIntOrNull()?.takeIf { it > 0 } ?: return null
        if (!rate.isFinite() || rate !in 0f..1f) return null
        return BaguaMainFormula(rate, divisor)
    }

    internal fun parseNumericFormula(formula: String): Int? =
        formula.trim().toIntOrNull()?.takeIf { it > 0 }

    fun baguaMainFormula(context: Context, magicSn: Int): BaguaMainFormula? {
        val wrapper = OriginalClientConfigCatalog.row(context, "conf_MagicWrapper", "sn=?", arrayOf(magicSn.toString()))
            ?: return null
        if (!isBaguaWrapper(wrapper)) return null
        val formula = OriginalClientConfigCatalog.row(context, "conf_Formula", "sn=?", arrayOf(magicSn.toString()))
            ?.get("formula") as? String ?: return null
        return parseBaguaMainFormula(formula)
    }

    fun delayedNumericDamage(context: Context, magicSn: Int): List<DelayedNumericDamage> {
        val wrapper = OriginalClientConfigCatalog.row(context, "conf_MagicWrapper", "sn=?", arrayOf(magicSn.toString()))
            ?: return emptyList()
        // Until each effect family has its own executor, do not replay arbitrary delayed
        // treasure effects as flat damage. The confirmed 100001 chain is numeric one-shot damage.
        if (!isBaguaWrapper(wrapper)) return emptyList()
        val magic = OriginalClientConfigCatalog.row(context, "conf_Magic", "sn=?", arrayOf(magicSn.toString()))
            ?: return emptyList()
        return (1..14).mapNotNull { slot ->
            val type = (magic["effectType$slot"] as? Number)?.toInt() ?: 0
            val effectId = (magic["effectId$slot"] as? Number)?.toInt() ?: 0
            val delayMs = (magic["effectDelay$slot"] as? Number)?.toLong() ?: 0L
            if (type != 1 || effectId <= 0 || delayMs <= 0L) return@mapNotNull null
            val common = OriginalClientConfigCatalog.row(
                context, "conf_EffectCommon", "sn=?", arrayOf(effectId.toString())
            ) ?: return@mapNotNull null
            val formulaId = (common["damageFormula"] as? Number)?.toInt() ?: 0
            if (formulaId <= 0) return@mapNotNull null
            val formula = OriginalClientConfigCatalog.row(
                context, "conf_Formula", "sn=?", arrayOf(formulaId.toString())
            )?.get("formula") as? String ?: return@mapNotNull null
            val damage = parseNumericFormula(formula) ?: return@mapNotNull null
            DelayedNumericDamage(slot, effectId, delayMs, formulaId, damage)
        }
    }
}
