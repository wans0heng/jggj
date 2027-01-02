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

    data class AuraResourceDrain(val hpDrain: Int, val mpDrain: Int) {
        init {
            require(hpDrain >= 0 && mpDrain >= 0)
            require(hpDrain > 0 || mpDrain > 0)
        }
    }

    data class AuraResourceDeltaFormula(val perTickDelta: Int, val finalTickBonus: Int, val expectedTickCount: Int) {
        /** For the verified Tower chain: positive deltas drain HP; negative deltas drain MP. */
        fun drainAt(tickCount: Int, maxTickCount: Int): AuraResourceDrain? {
            val delta = valueAt(tickCount, maxTickCount) ?: return null
            if (delta == Int.MIN_VALUE) return null
            return when {
                delta > 0 -> AuraResourceDrain(hpDrain = delta, mpDrain = 0)
                delta < 0 -> AuraResourceDrain(hpDrain = 0, mpDrain = -delta)
                else -> null
            }
        }

        fun valueAt(tickCount: Int, maxTickCount: Int): Int? {
            if (tickCount <= 0 || maxTickCount <= 0 || tickCount > maxTickCount) return null
            val result = perTickDelta.toLong() + if (tickCount == maxTickCount) finalTickBonus.toLong() else 0L
            if (result !in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) return null
            return result.toInt()
        }
    }

    private val auraResourceDeltaPattern = Regex(
        """^\s*([+-]?\d+(?:\.\d+)?)\s*/\s*([+-]?\d+(?:\.\d+)?)\s*\+\s*\(\s*calc\.tickCnt\s*==\s*calc\.maxTickCnt\s*\?\s*([+-]?\d+(?:\.\d+)?)\s*:\s*0(?:\.0+)?\s*\)\s*$"""
    )

    /** Parses only the verified constant-per-tick plus final-tick-bonus Aura formula shape. */
    internal fun parseAuraResourceDeltaFormula(formula: String): AuraResourceDeltaFormula? {
        val match = auraResourceDeltaPattern.matchEntire(formula) ?: return null
        val numerator = match.groupValues[1].toDoubleOrNull() ?: return null
        val denominator = match.groupValues[2].toDoubleOrNull()?.takeIf { it != 0.0 } ?: return null
        val bonus = match.groupValues[3].toDoubleOrNull() ?: return null
        val perTick = numerator / denominator
        if (!perTick.isFinite() || !bonus.isFinite()) return null
        if (perTick % 1.0 != 0.0 || bonus % 1.0 != 0.0) return null
        if (perTick !in Int.MIN_VALUE.toDouble()..Int.MAX_VALUE.toDouble() ||
            bonus !in Int.MIN_VALUE.toDouble()..Int.MAX_VALUE.toDouble()) return null
        val tickCount = denominator.toInt()
        if (tickCount <= 0 || tickCount.toDouble() != denominator) return null
        return AuraResourceDeltaFormula(perTick.toInt(), bonus.toInt(), tickCount)
    }


    /**
     * A source-verified periodic resource formula schedule. Tick count comes from the
     * formula denominator; Aura duration is only a bound, never used to invent extra ticks.
     * Client IL proves triggerStage=2 is AURA_EFFECT_TICK; only the confirmed Dot type is executable.
     */
    data class AuraResourceTickSchedule(
        val formula: AuraResourceDeltaFormula,
        val tickIntervalMs: Int,
        val auraDurationMs: Long
    ) {
        val tickCount: Int get() = formula.expectedTickCount
        val finalTickAtMs: Long get() = tickIntervalMs.toLong() * tickCount

        fun deltaAt(tick: Int): Int? = formula.valueAt(tick, tickCount)

        companion object {
            fun create(
                formula: AuraResourceDeltaFormula,
                tickIntervalMs: Int,
                auraDurationMs: Long
            ): AuraResourceTickSchedule? {
                if (tickIntervalMs <= 0 || auraDurationMs <= 0L) return null
                val finalTickAt = tickIntervalMs.toLong() * formula.expectedTickCount
                if (finalTickAt <= 0L || finalTickAt > auraDurationMs) return null
                return AuraResourceTickSchedule(formula, tickIntervalMs, auraDurationMs)
            }
        }
    }

    /**
     * Typed, fail-closed execution plan for the two verified Treasure Tower resource effects.
     * Type 8 is accepted only with a positive HP-drain formula and maps to the original client's
     * AuraBuffEffectType.Dot. Type 42 has no client AuraBuffEffectType mapping and stays fail-closed.
     */
    data class AuraResourceEffectSchedule(
        val effectType: Int,
        val schedule: AuraResourceTickSchedule
    ) {
        fun drainAt(tick: Int): AuraResourceDrain? {
            val delta = schedule.deltaAt(tick) ?: return null
            return when (effectType) {
                8 -> if (delta > 0) AuraResourceDrain(delta, 0) else null
                else -> null
            }
        }

        companion object {
            fun create(
                effect: AuraEffectDefinition,
                aura: AuraDefinition
            ): AuraResourceEffectSchedule? {
                if (effect.tickTimeMs != 1000 || aura.durationMs != 30500L ||
                    effect.param1EffectCommon == null
                ) return null

                // Lock this executor to the exact six-level Treasure Tower source chain.
                // The Aura SN, direct effect SN, EffectCommon SN and Formula SN must agree
                // with the original SQLite mapping; a coincidental type/sign match is not enough.
                val levelIndex: Int
                val expectedCommonSn: Int
                val expectedFormulaSn: Int
                when (effect.type) {
                    8 -> {
                        levelIndex = aura.auraSn - 10000621
                        if (levelIndex !in 0..5) return null
                        expectedCommonSn = 10000641 + levelIndex
                        expectedFormulaSn = 10000621 + levelIndex
                    }
                    // Original client IL has no AuraBuffEffectType value 42; do not execute it.
                    else -> return null
                }
                val commonSn = (effect.param1EffectCommon["sn"] as? Number)?.toInt()
                    ?: return null
                if (effect.effectSn != aura.auraSn ||
                    effect.params.firstOrNull() != expectedCommonSn ||
                    commonSn != expectedCommonSn ||
                    effect.param1DamageFormulaId != expectedFormulaSn ||
                    effect.triggerStage != 2 ||
                    effect.tickTimeMs != 1000
                ) return null

                val formula = parseAuraResourceDeltaFormula(effect.param1Formula ?: return null)
                    ?: return null
                if (formula.expectedTickCount != 30) return null
                val signMatches = effect.type == 8 &&
                    formula.perTickDelta > 0 && formula.finalTickBonus >= 0
                if (!signMatches) return null
                val schedule = AuraResourceTickSchedule.create(
                    formula, effect.tickTimeMs, aura.durationMs
                ) ?: return null
                return AuraResourceEffectSchedule(effect.type, schedule)
            }
        }
    }

    /**
     * Exact, source-locked executor for 万毒噬天's six level-specific HP DOT Auras.
     * The client evaluates the formula as floating point, then converts positive damage
     * to Int with conv.i4 (truncate toward zero) before applying it. Four 1-second ticks
     * are formula-defined; the 4.5-second Aura duration is only the lifecycle bound.
     */
    data class AuraLevelScaledDotSchedule(
        val auraSn: Int,
        val levelMultiplier: Double,
        val tickIntervalMs: Int = 1000,
        val auraDurationMs: Long = 4500L,
        val tickCount: Int = 4
    ) {
        val finalTickAtMs: Long get() = tickIntervalMs.toLong() * tickCount

        fun damageAt(targetLevel: Int, tick: Int): Int? {
            if (targetLevel <= 0 || tick !in 1..tickCount) return null
            val raw = levelMultiplier * targetLevel.toDouble() / 4.0
            if (!raw.isFinite() || raw < 0.0 || raw > Int.MAX_VALUE.toDouble()) return null
            // Mirrors the client's conv.r4/conv.i4 positive-damage path: truncate, don't round.
            return raw.toInt()
        }

        companion object {
            private val exactFormulas = listOf(
                "2.5 * defender.attr(1000) / 4.0",
                "5.0 * defender.attr(1000) / 4.0",
                "7.5 * defender.attr(1000) / 4.0",
                "10.0 * defender.attr(1000) / 4.0",
                "12.5 * defender.attr(1000) / 4.0",
                "15.0 * defender.attr(1000) / 4.0"
            )

            fun create(effect: AuraEffectDefinition, aura: AuraDefinition): AuraLevelScaledDotSchedule? {
                val levelIndex = aura.auraSn - 10000441
                if (levelIndex !in 0..5 || aura.durationMs != 4500L ||
                    effect.type != 8 || effect.effectSn != aura.auraSn ||
                    effect.tickTimeMs != 1000 || effect.triggerStage != 2
                ) return null
                val expectedCommon = 10000461 + levelIndex
                val expectedFormula = 10000421 + levelIndex
                if (effect.params.getOrNull(0) != expectedCommon ||
                    effect.params.getOrNull(1) != 1 ||
                    effect.params.getOrNull(2) != 0 ||
                    effect.params.getOrNull(3) != 0 ||
                    (effect.param1EffectCommon?.get("sn") as? Number)?.toInt() != expectedCommon ||
                    effect.param1DamageFormulaId != expectedFormula ||
                    effect.param1Formula?.trim() != exactFormulas[levelIndex]
                ) return null
                val multiplier = (levelIndex + 1) * 2.5
                return AuraLevelScaledDotSchedule(aura.auraSn, multiplier)
            }
        }
    }

    /** Unified runtime contract for the two source-verified type-8 treasure DOT families. */
    data class AuraDotExecutionSchedule private constructor(
        val tickCount: Int,
        val tickIntervalMs: Int,
        val auraDurationMs: Long,
        val finalTickAtMs: Long,
        val auraLevel: Int,
        private val towerPlan: AuraResourceEffectSchedule?,
        private val wanDuPlan: AuraLevelScaledDotSchedule?,
        val effectType: Int = 8
    ) {
        /** Returns null for unsupported inputs; zero is a valid no-damage client tick. */
        fun hpDamageAt(tick: Int, targetLevel: Int): Int? =
            towerPlan?.drainAt(tick)?.hpDrain ?: wanDuPlan?.damageAt(targetLevel, tick)

        companion object {
            fun create(effect: AuraEffectDefinition, aura: AuraDefinition): AuraDotExecutionSchedule? {
                val tower = AuraResourceEffectSchedule.create(effect, aura)
                if (tower != null) {
                    val schedule = tower.schedule
                    val level = aura.auraSn - 10000620
                    return AuraDotExecutionSchedule(
                        schedule.tickCount, schedule.tickIntervalMs, schedule.auraDurationMs,
                        schedule.finalTickAtMs, level, tower, null
                    )
                }
                val wanDu = AuraLevelScaledDotSchedule.create(effect, aura) ?: return null
                return AuraDotExecutionSchedule(
                    wanDu.tickCount, wanDu.tickIntervalMs, wanDu.auraDurationMs,
                    wanDu.finalTickAtMs, wanDu.auraSn - 10000440, null, wanDu
                )
            }
        }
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
        val sourceRow: Map<String, Any?>,
        /** param1 is retained as a candidate reference and resolved only when the exact EffectCommon row exists. */
        val param1EffectCommon: Map<String, Any?>? = null,
        val param1DamageFormulaId: Int = 0,
        val param1Formula: String? = null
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

    internal fun parseAuraEffectDefinition(
        effectSn: Int,
        row: Map<String, Any?>,
        param1EffectCommon: Map<String, Any?>?,
        param1Formula: String?
    ): AuraEffectDefinition {
        val param1 = (row["param1"] as? Number)?.toInt() ?: 0
        val formulaId = (param1EffectCommon?.get("damageFormula") as? Number)?.toInt() ?: 0
        return AuraEffectDefinition(
            effectSn = effectSn,
            description = row["desc"] as? String ?: "",
            type = (row["type"] as? Number)?.toInt() ?: 0,
            tickTimeMs = (row["tickTime"] as? Number)?.toInt() ?: 0,
            levelModifier = (row["lvMod"] as? Number)?.toFloat() ?: 0f,
            triggerStage = (row["triggerStage"] as? Number)?.toInt() ?: 0,
            params = (1..12).map { n -> (row["param$n"] as? Number)?.toInt() ?: 0 },
            nonNumericParams = extractNonNumericParams(row),
            sourceRow = row,
            param1EffectCommon = param1EffectCommon.takeIf { param1 > 0 },
            param1DamageFormulaId = formulaId,
            param1Formula = param1Formula.takeIf { formulaId > 0 }
        )
    }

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
                val param1 = (effect["param1"] as? Number)?.toInt() ?: 0
                val nestedCommon = if (param1 > 0) OriginalClientConfigCatalog.row(
                    context, "conf_EffectCommon", "sn=?", arrayOf(param1.toString())
                ) else null
                val nestedFormulaId = (nestedCommon?.get("damageFormula") as? Number)?.toInt() ?: 0
                val nestedFormula = if (nestedFormulaId > 0) {
                    OriginalClientConfigCatalog.row(
                        context, "conf_Formula", "sn=?", arrayOf(nestedFormulaId.toString())
                    )?.get("formula") as? String
                } else null
                parseAuraEffectDefinition(effectSn, effect, nestedCommon, nestedFormula)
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
            val damage = parseNumericFormula(formula) ?: return@mapNotNull null
            DelayedNumericDamage(slot, effectId, delayMs, formulaId, damage)
        }
    }
}
