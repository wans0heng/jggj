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

    data class AuraEffectDefinition(
        val effectSn: Int,
        val type: Int,
        val tickTimeMs: Int,
        val levelModifier: Float,
        val triggerStage: Int,
        val params: List<Int>
    )
    data class AuraDefinition(
        val auraSn: Int,
        val durationMs: Long,
        val conflictGroup: Int,
        val groupPriority: Int,
        val finishWhenDead: Boolean,
        val finishWhenOffline: Boolean,
        val auraTarget: Int,
        val isNegative: Boolean,
        val effects: List<AuraEffectDefinition>
    )
    data class TreasureEffectDefinition(
        val slot: Int,
        val effectType: Int,
        val effectId: Int,
        val delayMs: Long,
        val damageFormulaId: Int,
        val formula: String?,
        val hitAuras: List<AuraDefinition>,
        val casterAuras: List<AuraDefinition>
    )

    /** Resolve every source-configured effect and its hit/caster Aura chains for one treasure level. */
    fun allEffects(context: Context, magicSn: Int): List<TreasureEffectDefinition> {
        val wrapper = OriginalClientConfigCatalog.row(context, "conf_MagicWrapper", "sn=?", arrayOf(magicSn.toString()))
            ?: return emptyList()
        if ((wrapper["skillType"] as? Number)?.toInt() != 5) return emptyList()
        val magic = OriginalClientConfigCatalog.row(context, "conf_Magic", "sn=?", arrayOf(magicSn.toString()))
            ?: return emptyList()

        fun intArray(value: Any?): List<Int> = when (value) {
            is ByteArray -> ItemRecoveryCatalog.decodeIntArray(value)
            else -> emptyList()
        }
        fun aura(auraSn: Int): AuraDefinition? {
            if (auraSn <= 0) return null
            val row = OriginalClientConfigCatalog.row(context, "conf_Aura", "sn=?", arrayOf(auraSn.toString()))
                ?: return null
            val auraEffects = (1..6).mapNotNull { index ->
                val effectSn = (row["effectId$index"] as? Number)?.toInt() ?: 0
                if (effectSn <= 0) return@mapNotNull null
                val effect = OriginalClientConfigCatalog.row(
                    context, "conf_AuraEffect", "sn=?", arrayOf(effectSn.toString())
                ) ?: return@mapNotNull null
                AuraEffectDefinition(
                    effectSn = effectSn,
                    type = (effect["type"] as? Number)?.toInt() ?: 0,
                    tickTimeMs = (effect["tickTime"] as? Number)?.toInt() ?: 0,
                    levelModifier = (effect["lvMod"] as? Number)?.toFloat() ?: 0f,
                    triggerStage = (effect["triggerStage"] as? Number)?.toInt() ?: 0,
                    params = (1..12).map { n -> (effect["param$n"] as? Number)?.toInt() ?: 0 }
                )
            }
            return AuraDefinition(
                auraSn = auraSn,
                durationMs = (row["duration"] as? Number)?.toLong() ?: 0L,
                conflictGroup = (row["conflictGroup"] as? Number)?.toInt() ?: 0,
                groupPriority = (row["groupPriority"] as? Number)?.toInt() ?: 0,
                finishWhenDead = (row["finishWhenDead"] as? Number)?.toInt() == 1,
                finishWhenOffline = (row["finishWhenOffline"] as? Number)?.toInt() == 1,
                auraTarget = (row["auraTarget"] as? Number)?.toInt() ?: 0,
                isNegative = (row["isNegative"] as? Number)?.toInt() == 1,
                effects = auraEffects
            )
        }

        return (1..14).mapNotNull { slot ->
            val effectType = (magic["effectType$slot"] as? Number)?.toInt() ?: 0
            val effectId = (magic["effectId$slot"] as? Number)?.toInt() ?: 0
            if (effectType <= 0 || effectId <= 0) return@mapNotNull null
            val common = OriginalClientConfigCatalog.row(
                context, "conf_EffectCommon", "sn=?", arrayOf(effectId.toString())
            )
            val formulaId = (common?.get("damageFormula") as? Number)?.toInt() ?: 0
            val formula = if (formulaId > 0) {
                OriginalClientConfigCatalog.row(context, "conf_Formula", "sn=?", arrayOf(formulaId.toString()))
                    ?.get("formula") as? String
            } else null
            val hitAuras = intArray(common?.get("hitAura")).mapNotNull(::aura)
            val casterAuras = intArray(common?.get("casterAura")).mapNotNull(::aura)
            TreasureEffectDefinition(
                slot, effectType, effectId,
                (magic["effectDelay$slot"] as? Number)?.toLong() ?: 0L,
                formulaId, formula, hitAuras, casterAuras
            )
        }
    }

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
