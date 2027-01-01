package net.zxgl.testserver

import android.content.Context
import java.util.concurrent.ConcurrentHashMap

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

    private val allEffectsCache = ConcurrentHashMap<Int, List<TreasureEffectDefinition>>()

    private val baguaFormulaPattern = Regex(
        """\* \((0\.\d+) \+ attacker\.attr\(3160\) \* 0\.03 \+ Math\.floor\(attacker\.attr\(1000\) /\s*(\d+)\) \* 0\.01\)"""
    )

    internal fun isBaguaWrapper(skillType: Int, skillId: Int): Boolean =
        skillType == 5 && skillId == 100001

    internal fun isTreasureSkillType(skillType: Int): Boolean = skillType == 5

    internal fun isTreasureSkill(context: Context, magicSn: Int): Boolean {
        if (magicSn <= 0) return false
        val wrapper = OriginalClientConfigCatalog.row(
            context, "conf_MagicWrapper", "sn=?", arrayOf(magicSn.toString())
        ) ?: return false
        return isTreasureSkillType((wrapper["skillType"] as? Number)?.toInt() ?: 0)
    }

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

    /** Parse one level-specific delayed effect from its own original conf_Formula row. */
    internal fun parseDelayedNumericDamage(
        slot: Int,
        effectId: Int,
        delayMs: Long,
        formulaId: Int,
        formula: String
    ): DelayedNumericDamage? {
        if (slot !in 1..14 || effectId <= 0 || delayMs <= 0L || formulaId <= 0) return null
        val damage = parseNumericFormula(formula) ?: return null
        return DelayedNumericDamage(slot, effectId, delayMs, formulaId, damage)
    }

    data class AuraEffectDefinition(
        val effectSn: Int,
        val description: String,
        val type: Int,
        val tickTimeMs: Int,
        val levelModifier: Float,
        val triggerStage: Int,
        val params: List<Int>,
        val nonNumericParams: List<ByteArray>,
        val sourceRow: Map<String, Any?>
    )
    data class AuraDefinition(
        val auraSn: Int,
        val visibleType: Int,
        val name: String,
        val description: String,
        val icon: String,
        val friendlyLevel: Int,
        val durationMs: Long,
        val durationLevelModifier: Float,
        val conflictGroup: Int,
        val groupPriority: Int,
        val finishWhenDead: Boolean,
        val finishWhenOffline: Boolean,
        val finishWhenSwitch: Boolean,
        val timeWhenOffline: Int,
        val manageByMagic: Boolean,
        val auraTarget: Int,
        val isNegative: Boolean,
        val negativeRate: Float,
        val sameLiveStyle: Boolean,
        val overlapNum: Int,
        val overlapMax: Int,
        val reduceOverlap: Int,
        val flags: Int,
        val radius: Float,
        val refreshTimeMs: Int,
        val targetNumber: Int,
        val signGroup: Int,
        val shieldImmune: Boolean,
        val debuffImmunity: Boolean,
        val effects: List<AuraEffectDefinition>,
        val sourceRow: Map<String, Any?>
    )

    /** Preserve every opaque binary field from the source row without guessing column names. */
    internal fun extractNonNumericParams(row: Map<String, Any?>): List<ByteArray> =
        row.entries.sortedBy { it.key }.mapNotNull { it.value as? ByteArray }

    /** Maps exact original conf_Aura/conf_AuraEffect column names; no guessed aliases. */
    internal fun parseAuraDefinition(
        auraSn: Int,
        row: Map<String, Any?>,
        auraEffects: List<AuraEffectDefinition>
    ): AuraDefinition {
        fun int(name: String) = (row[name] as? Number)?.toInt() ?: 0
        fun long(name: String) = (row[name] as? Number)?.toLong() ?: 0L
        fun float(name: String) = (row[name] as? Number)?.toFloat() ?: 0f
        fun bool(name: String) = int(name) == 1
        return AuraDefinition(
            auraSn = auraSn,
            visibleType = int("visableType"),
            name = row["name"] as? String ?: "",
            description = row["desc"] as? String ?: "",
            icon = row["icon"] as? String ?: "",
            friendlyLevel = int("friendlyLevel"),
            durationMs = long("duration"),
            durationLevelModifier = float("durationLvMod"),
            conflictGroup = int("conflictGroup"),
            groupPriority = int("groupPriority"),
            finishWhenDead = bool("finishWhenDead"),
            finishWhenOffline = bool("finishWhenOffline"),
            finishWhenSwitch = bool("finishWhenSwitch"),
            timeWhenOffline = int("timeWhenOffline"),
            manageByMagic = bool("manageByMagic"),
            auraTarget = int("auraTarget"),
            isNegative = bool("isNegative"),
            negativeRate = float("negativeRate"),
            sameLiveStyle = bool("sameLiveStyle"),
            overlapNum = int("overlapNum"),
            overlapMax = int("overlapMax"),
            reduceOverlap = int("reduceOverlap"),
            flags = int("flags"),
            radius = float("radius"),
            refreshTimeMs = int("refreshTime"),
            targetNumber = int("targetNumber"),
            signGroup = int("signGroup"),
            shieldImmune = bool("shieldImmune"),
            debuffImmunity = bool("isDebuffImmunity"),
            effects = auraEffects,
            sourceRow = row
        )
    }
    data class TreasureEffectDefinition(
        val slot: Int,
        val effectType: Int,
        val effectId: Int,
        val delayMs: Long,
        val damageFormulaId: Int,
        val formula: String?,
        val hitAuras: List<AuraDefinition>,
        val casterAuras: List<AuraDefinition>,
        val sourceMagicConfig: Map<String, Any?>,
        val sourceWrapperConfig: Map<String, Any?>,
        val sourceEffectCommonConfig: Map<String, Any?>?
    )

    /** Resolve every source-configured effect and its hit/caster Aura chains for one treasure level. */
    fun allEffects(context: Context, magicSn: Int): List<TreasureEffectDefinition> {
        if (magicSn <= 0) return emptyList()
        return allEffectsCache.getOrPut(magicSn) { loadAllEffects(context.applicationContext, magicSn) }
    }

    private fun loadAllEffects(context: Context, magicSn: Int): List<TreasureEffectDefinition> {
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
                    description = effect["desc"] as? String ?: "",
                    type = (effect["type"] as? Number)?.toInt() ?: 0,
                    tickTimeMs = (effect["tickTime"] as? Number)?.toInt() ?: 0,
                    levelModifier = (effect["lvMod"] as? Number)?.toFloat() ?: 0f,
                    triggerStage = (effect["triggerStage"] as? Number)?.toInt() ?: 0,
                    params = (1..12).map { n -> (effect["param$n"] as? Number)?.toInt() ?: 0 },
                    nonNumericParams = extractNonNumericParams(effect),
                    sourceRow = effect
                )
            }
            return parseAuraDefinition(auraSn, row, auraEffects)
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
                formulaId, formula, hitAuras, casterAuras,
                magic, wrapper, common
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
            parseDelayedNumericDamage(slot, effectId, delayMs, formulaId, formula)
        }
    }
}
