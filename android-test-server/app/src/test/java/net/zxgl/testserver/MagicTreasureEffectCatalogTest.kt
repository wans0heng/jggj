package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MagicTreasureEffectCatalogTest {
    @Test
    fun onlySkillTypeFiveWrappersAreTreasureSkills() {
        assertEquals(true, MagicTreasureEffectCatalog.isTreasureSkillType(5))
        assertEquals(false, MagicTreasureEffectCatalog.isTreasureSkillType(1))
        assertEquals(false, MagicTreasureEffectCatalog.isTreasureSkillType(2))
        assertEquals(false, MagicTreasureEffectCatalog.isTreasureSkillType(0))
    }

    @Test
    fun onlyVerifiedBaguaSkillUsesBaguaSpecificExecution() {
        assertEquals(true, MagicTreasureEffectCatalog.isBaguaWrapper(5, 100001))
        assertEquals(false, MagicTreasureEffectCatalog.isBaguaWrapper(5, 100002))
        assertEquals(false, MagicTreasureEffectCatalog.isBaguaWrapper(5, 100006))
        assertEquals(false, MagicTreasureEffectCatalog.isBaguaWrapper(1, 100001))
    }

    @Test
    fun parsesLevelSpecificBaguaMainFormulaFromOriginalExpression() {
        assertEquals(
            MagicTreasureEffectCatalog.BaguaMainFormula(0.01f, 12),
            MagicTreasureEffectCatalog.parseBaguaMainFormula(
                "max(attacker.minDamage, (attacker.attr(70)) * (0.01 + attacker.attr(3160) * 0.03 + Math.floor(attacker.attr(1000) / 12) * 0.01))"
            )
        )
        assertEquals(
            MagicTreasureEffectCatalog.BaguaMainFormula(0.06f, 7),
            MagicTreasureEffectCatalog.parseBaguaMainFormula(
                "max(attacker.minDamage, (attacker.attr(70)) * (0.06 + attacker.attr(3160) * 0.03 + Math.floor(attacker.attr(1000) /  7) * 0.01))"
            )
        )
    }

    @Test
    fun parsesOnlyPositiveConstantDamageFormulas() {
        assertEquals(10, MagicTreasureEffectCatalog.parseNumericFormula("10"))
        assertEquals(60, MagicTreasureEffectCatalog.parseNumericFormula(" 60 "))
        assertNull(MagicTreasureEffectCatalog.parseNumericFormula("attacker.attr(3160) * 10"))
        assertNull(MagicTreasureEffectCatalog.parseNumericFormula("0"))
        assertNull(MagicTreasureEffectCatalog.parseNumericFormula("-10"))
    }
    @Test
    fun parsesSignedAuraResourceDrainAndFinalTickBonus() {
        val hp = MagicTreasureEffectCatalog.parseAuraResourceDeltaFormula(
            "540.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? 80 : 0)"
        )
        assertEquals(18, hp?.perTickDelta)
        assertEquals(80, hp?.finalTickBonus)
        assertEquals(30, hp?.expectedTickCount)
        assertEquals(18, hp?.valueAt(1, 30))
        assertEquals(98, hp?.valueAt(30, 30))
        assertNull(hp?.valueAt(31, 30))

        val mp = MagicTreasureEffectCatalog.parseAuraResourceDeltaFormula(
            "-540.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? -80 : 0)"
        )
        assertEquals(-18, mp?.perTickDelta)
        assertEquals(-80, mp?.finalTickBonus)
        assertEquals(30, mp?.expectedTickCount)
        assertEquals(-18, mp?.valueAt(1, 30))
        assertEquals(-98, mp?.valueAt(30, 30))
    }

    @Test
    fun acceptsOnlyClientConfirmedDotAndRejectsUnmappedType42() {
        val hpEffect = MagicTreasureEffectCatalog.AuraEffectDefinition(
            effectSn = 10000621, description = "HP drain", type = 8,
            tickTimeMs = 1000, levelModifier = 0f, triggerStage = 2,
            params = listOf(10000641), nonNumericParams = emptyList(), sourceRow = emptyMap(),
            param1EffectCommon = mapOf("sn" to 10000641, "damageFormula" to 10000621),
            param1DamageFormulaId = 10000621,
            param1Formula = "540.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? 80 : 0)"
        )
        val mpEffect = hpEffect.copy(
            effectSn = 10000641, description = "MP drain", type = 42,
            params = listOf(10000661),
            param1EffectCommon = mapOf("sn" to 10000661, "damageFormula" to 10000641),
            param1DamageFormulaId = 10000641,
            param1Formula = "-540.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? -80 : 0)"
        )
        val aura = MagicTreasureEffectCatalog.AuraDefinition(
            auraSn = 10000621, visibleType = 0, name = "Tower", description = "",
            icon = "", friendlyLevel = 0, durationMs = 30500L,
            durationLevelModifier = 0f, conflictGroup = 0, groupPriority = 0,
            finishWhenDead = false, finishWhenOffline = false, finishWhenSwitch = false,
            timeWhenOffline = 0, manageByMagic = false, auraTarget = 0,
            isNegative = true, negativeRate = 0f, sameLiveStyle = false,
            overlapNum = 0, overlapMax = 0, reduceOverlap = 0, flags = 0,
            radius = 0f, refreshTimeMs = 0, targetNumber = 0, signGroup = 0,
            shieldImmune = false, debuffImmunity = false, effects = emptyList(),
            sourceRow = emptyMap()
        )
        val mpAura = aura.copy(auraSn = 10000641)
        val hpPlan = MagicTreasureEffectCatalog.AuraResourceEffectSchedule.create(hpEffect, aura)!!
        val mpPlan = MagicTreasureEffectCatalog.AuraResourceEffectSchedule.create(mpEffect, mpAura)
        assertEquals(MagicTreasureEffectCatalog.AuraResourceDrain(18, 0), hpPlan.drainAt(1))
        assertNull(mpPlan)
        assertNull(MagicTreasureEffectCatalog.AuraResourceEffectSchedule.create(
            hpEffect.copy(param1Formula = "-540.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? -80 : 0)"), aura
        ))
        assertNull(MagicTreasureEffectCatalog.AuraResourceEffectSchedule.create(
            mpEffect.copy(param1EffectCommon = null), mpAura
        ))
        assertNull(MagicTreasureEffectCatalog.AuraResourceEffectSchedule.create(hpEffect.copy(type = 3), aura))
        assertNull(MagicTreasureEffectCatalog.AuraResourceEffectSchedule.create(mpEffect, aura))
        assertNull(MagicTreasureEffectCatalog.AuraResourceEffectSchedule.create(
            hpEffect.copy(params = listOf(99999999)), aura
        ))
    }

    @Test
    fun rejectsAuraDrainIntegerOverflow() {
        val minimum = MagicTreasureEffectCatalog.AuraResourceDeltaFormula(
            perTickDelta = Int.MIN_VALUE, finalTickBonus = 0, expectedTickCount = 1
        )
        assertNull(minimum.drainAt(1, 1))
        val overflow = MagicTreasureEffectCatalog.AuraResourceDeltaFormula(
            perTickDelta = Int.MAX_VALUE, finalTickBonus = 1, expectedTickCount = 1
        )
        assertNull(overflow.valueAt(1, 1))
    }

    @Test
    fun mapsSignedTowerAuraTicksToPositiveHpAndMpDrainAmounts() {
        val hp = MagicTreasureEffectCatalog.parseAuraResourceDeltaFormula(
            "540.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? 80 : 0)"
        )!!
        val mp = MagicTreasureEffectCatalog.parseAuraResourceDeltaFormula(
            "-540.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? -80 : 0)"
        )!!
        assertEquals(MagicTreasureEffectCatalog.AuraResourceDrain(18, 0), hp.drainAt(1, 30))
        assertEquals(MagicTreasureEffectCatalog.AuraResourceDrain(98, 0), hp.drainAt(30, 30))
        assertEquals(MagicTreasureEffectCatalog.AuraResourceDrain(0, 18), mp.drainAt(1, 30))
        assertEquals(MagicTreasureEffectCatalog.AuraResourceDrain(0, 98), mp.drainAt(30, 30))
        assertNull(hp.drainAt(31, 30))
    }

    @Test
    fun schedulesExactlyThirtyTicksWithinTreasureTowerAuraDuration() {
        val formula = MagicTreasureEffectCatalog.parseAuraResourceDeltaFormula(
            "540.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? 80 : 0)"
        )!!
        val schedule = MagicTreasureEffectCatalog.AuraResourceTickSchedule.create(
            formula, tickIntervalMs = 1000, auraDurationMs = 30500L
        )!!
        assertEquals(30, schedule.tickCount)
        assertEquals(30000L, schedule.finalTickAtMs)
        assertEquals(18, schedule.deltaAt(29))
        assertEquals(98, schedule.deltaAt(30))
        assertNull(schedule.deltaAt(31))
        assertNull(MagicTreasureEffectCatalog.AuraResourceTickSchedule.create(formula, 0, 30500L))
        assertNull(MagicTreasureEffectCatalog.AuraResourceTickSchedule.create(formula, 1000, 29999L))
    }

    @Test
    fun parsesAllSixVerifiedTreasureTowerHpAndMpFormulaLevels() {
        val numerators = listOf(540, 900, 1260, 1620, 1980, 2340)
        val bonuses = listOf(80, 240, 480, 800, 1200, 1600)
        val perTick = listOf(18, 30, 42, 54, 66, 78)

        numerators.indices.forEach { index ->
            val hp = MagicTreasureEffectCatalog.parseAuraResourceDeltaFormula(
                "${numerators[index]}.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? ${bonuses[index]} : 0)"
            )
            assertEquals(perTick[index], hp?.perTickDelta)
            assertEquals(bonuses[index], hp?.finalTickBonus)
            assertEquals(30, hp?.expectedTickCount)
            assertEquals(perTick[index], hp?.valueAt(29, 30))
            assertEquals(perTick[index] + bonuses[index], hp?.valueAt(30, 30))

            val mp = MagicTreasureEffectCatalog.parseAuraResourceDeltaFormula(
                "-${numerators[index]}.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? -${bonuses[index]} : 0)"
            )
            assertEquals(-perTick[index], mp?.perTickDelta)
            assertEquals(-bonuses[index], mp?.finalTickBonus)
            assertEquals(30, mp?.expectedTickCount)
            assertEquals(-perTick[index], mp?.valueAt(29, 30))
            assertEquals(-(perTick[index] + bonuses[index]), mp?.valueAt(30, 30))
        }
    }

    @Test
    fun rejectsUnsupportedOrUnsafeAuraResourceFormulaShapes() {
        assertNull(MagicTreasureEffectCatalog.parseAuraResourceDeltaFormula("attacker.attr(3160) * 10"))
        assertNull(MagicTreasureEffectCatalog.parseAuraResourceDeltaFormula("10 / 0 + (calc.tickCnt == calc.maxTickCnt ? 2 : 0)"))
        assertNull(MagicTreasureEffectCatalog.parseAuraResourceDeltaFormula("10.5 / 2 + (calc.tickCnt == calc.maxTickCnt ? 2 : 0)"))
        assertNull(MagicTreasureEffectCatalog.parseAuraResourceDeltaFormula("10 / 2 + (calc.tickCnt == calc.maxTickCnt ? 2 : 1)"))
    }

    @Test
    fun resolvesAuraEffectParam1ThroughEffectCommonToOriginalFormula() {
        val effect = MagicTreasureEffectCatalog.parseAuraEffectDefinition(
            effectSn = 10000621,
            row = mapOf(
                "sn" to 10000621,
                "desc" to "宝塔镇河妖目标持续效果",
                "type" to 8,
                "tickTime" to 1000,
                "lvMod" to 0f,
                "triggerStage" to 2,
                "param1" to 10000641
            ),
            param1EffectCommon = mapOf("sn" to 10000641, "damageFormula" to 10000621),
            param1Formula = "540.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? 80 : 0)"
        )
        assertEquals(10000641, effect.params.first())
        assertEquals(10000641, effect.param1EffectCommon?.get("sn"))
        assertEquals(10000621, effect.param1DamageFormulaId)
        assertEquals(
            "540.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? 80 : 0)",
            effect.param1Formula
        )
    }

    @Test
    fun doesNotInventFormulaWhenParam1ReferenceCannotBeResolved() {
        val effect = MagicTreasureEffectCatalog.parseAuraEffectDefinition(
            effectSn = 10000621,
            row = mapOf("param1" to 10000641, "type" to 8),
            param1EffectCommon = null,
            param1Formula = null
        )
        assertEquals(10000641, effect.params.first())
        assertEquals(null, effect.param1EffectCommon)
        assertEquals(0, effect.param1DamageFormulaId)
        assertEquals(null, effect.param1Formula)
    }

    @Test
    fun preservesOpaqueBinaryColumnsWithoutAssumingTheirNames() {
        val first = byteArrayOf(1, 2)
        val second = byteArrayOf(3, 4, 5)
        val extracted = MagicTreasureEffectCatalog.extractNonNumericParams(
            mapOf("sn" to 7, "opaque_blob" to first, "client_payload" to second, "label" to "x")
        )
        assertEquals(2, extracted.size)
        assertEquals(true, extracted.any { it.contentEquals(first) })
        assertEquals(true, extracted.any { it.contentEquals(second) })
    }

    @Test
    fun mapsExactOriginalAuraColumnsWithoutLosingControlMetadata() {
        val aura = MagicTreasureEffectCatalog.parseAuraDefinition(
            auraSn = 10000201,
            row = mapOf(
                "visableType" to 2,
                "name" to "眩晕",
                "desc" to "眩晕期间无法战斗和移动",
                "icon" to "ui_icon_buff_xuanyun",
                "friendlyLevel" to 1,
                "duration" to 4000,
                "durationLvMod" to 0,
                "conflictGroup" to 9,
                "groupPriority" to 1,
                "finishWhenDead" to 1,
                "finishWhenOffline" to 1,
                "finishWhenSwitch" to 0,
                "timeWhenOffline" to 0,
                "manageByMagic" to 0,
                "auraTarget" to 1,
                "isNegative" to 0,
                "negativeRate" to 0.0,
                "sameLiveStyle" to 1,
                "overlapNum" to 1,
                "overlapMax" to 1,
                "reduceOverlap" to 0,
                "flags" to 0,
                "radius" to 0.0,
                "refreshTime" to 0,
                "targetNumber" to 0,
                "signGroup" to 0,
                "shieldImmune" to 0,
                "isDebuffImmunity" to 0
            ),
            auraEffects = listOf(
                MagicTreasureEffectCatalog.AuraEffectDefinition(
                    effectSn = 10000201,
                    description = "法宝-否极泰来-不利-眩晕",
                    type = 2,
                    tickTimeMs = 0,
                    levelModifier = 0f,
                    triggerStage = 1,
                    params = listOf(3) + List(11) { 0 },
                    nonNumericParams = listOf(byteArrayOf(1, 2), byteArrayOf(3), byteArrayOf(4, 5)),
                    sourceRow = mapOf("sn" to 10000201, "nnparam1" to byteArrayOf(1, 2))
                )
            )
        )
        assertEquals(10000201, aura.auraSn)
        assertEquals("眩晕", aura.name)
        assertEquals(4000L, aura.durationMs)
        assertEquals(1, aura.auraTarget)
        assertEquals(9, aura.conflictGroup)
        assertEquals(true, aura.finishWhenDead)
        assertEquals(2, aura.effects.single().type)
        assertEquals(3, aura.effects.single().params.first())
        assertEquals(3, aura.effects.single().nonNumericParams.size)
        assertEquals(10000201, aura.effects.single().sourceRow["sn"])
    }

    @Test
    fun parsesOnlyTheSixExactWanDuLevelScaledDotChainsAndTruncatesLikeClient() {
        val formulas = listOf(
            "2.5 * defender.attr(1000) / 4.0",
            "5.0 * defender.attr(1000) / 4.0",
            "7.5 * defender.attr(1000) / 4.0",
            "10.0 * defender.attr(1000) / 4.0",
            "12.5 * defender.attr(1000) / 4.0",
            "15.0 * defender.attr(1000) / 4.0"
        )
        formulas.forEachIndexed { index, formula ->
            val auraSn = 10000441 + index
            val commonSn = 10000461 + index
            val formulaSn = 10000421 + index
            val effect = MagicTreasureEffectCatalog.AuraEffectDefinition(
                effectSn = auraSn, description = "WanDu HP DOT", type = 8,
                tickTimeMs = 1000, levelModifier = 0f, triggerStage = 2,
                params = listOf(commonSn, 1, 0, 0), nonNumericParams = emptyList(), sourceRow = emptyMap(),
                param1EffectCommon = mapOf("sn" to commonSn, "damageFormula" to formulaSn),
                param1DamageFormulaId = formulaSn, param1Formula = formula
            )
            val aura = MagicTreasureEffectCatalog.AuraDefinition(
                auraSn = auraSn, visibleType = 2, name = "WanDu", description = "",
                icon = "", friendlyLevel = 0, durationMs = 4500L,
                durationLevelModifier = 0f, conflictGroup = 0, groupPriority = 0,
                finishWhenDead = false, finishWhenOffline = false, finishWhenSwitch = false,
                timeWhenOffline = 0, manageByMagic = false, auraTarget = 0,
                isNegative = true, negativeRate = 0f, sameLiveStyle = false,
                overlapNum = 1, overlapMax = 1, reduceOverlap = 0, flags = 0,
                radius = 0f, refreshTimeMs = 0, targetNumber = 0, signGroup = 0,
                shieldImmune = false, debuffImmunity = false, effects = listOf(effect),
                sourceRow = emptyMap()
            )
            val plan = MagicTreasureEffectCatalog.AuraLevelScaledDotSchedule.create(effect, aura)!!
            assertEquals(4, plan.tickCount)
            assertEquals(4000L, plan.finalTickAtMs)
            assertEquals(4500L, plan.auraDurationMs)
            assertEquals(((index + 1) * 2.5 / 4.0).toInt(), plan.damageAt(1, 1)) // client conv.i4 truncates each tick
            assertEquals(((index + 1) * 2.5 * 37.0 / 4.0).toInt(), plan.damageAt(37, 1))
            assertEquals(plan.damageAt(37, 1), plan.damageAt(37, 4))
            assertNull(plan.damageAt(0, 1))
            assertNull(plan.damageAt(37, 5))
            assertNull(MagicTreasureEffectCatalog.AuraLevelScaledDotSchedule.create(
                effect.copy(param1Formula = formula.replace("defender.attr(1000)", "attacker.attr(1000)")), aura
            ))
            assertNull(MagicTreasureEffectCatalog.AuraLevelScaledDotSchedule.create(
                effect.copy(type = 42), aura
            ))
            assertNull(MagicTreasureEffectCatalog.AuraLevelScaledDotSchedule.create(
                effect.copy(param1DamageFormulaId = formulaSn + 1), aura
            ))
            assertNull(MagicTreasureEffectCatalog.AuraLevelScaledDotSchedule.create(
                effect.copy(params = listOf(commonSn, 2, 0, 0)), aura
            ))
            assertNull(MagicTreasureEffectCatalog.AuraLevelScaledDotSchedule.create(
                effect.copy(params = listOf(commonSn, 1, 1, 0)), aura
            ))
        }
    }

    @Test
    fun unifiedRuntimeScheduleKeepsTowerAndWanDuChainsSeparatedAndRejectsType42() {
        fun aura(sn: Int, duration: Long, effect: MagicTreasureEffectCatalog.AuraEffectDefinition) =
            MagicTreasureEffectCatalog.AuraDefinition(
                auraSn = sn, visibleType = 2, name = "fixture", description = "",
                icon = "", friendlyLevel = 0, durationMs = duration,
                durationLevelModifier = 0f, conflictGroup = 0, groupPriority = 0,
                finishWhenDead = false, finishWhenOffline = false, finishWhenSwitch = false,
                timeWhenOffline = 0, manageByMagic = false, auraTarget = 0,
                isNegative = true, negativeRate = 0f, sameLiveStyle = false,
                overlapNum = 1, overlapMax = 1, reduceOverlap = 0, flags = 0,
                radius = 0f, refreshTimeMs = 0, targetNumber = 0, signGroup = 0,
                shieldImmune = false, debuffImmunity = false, effects = listOf(effect),
                sourceRow = emptyMap()
            )

        val towerEffect = MagicTreasureEffectCatalog.AuraEffectDefinition(
            effectSn = 10000623, description = "Tower HP DOT", type = 8,
            tickTimeMs = 1000, levelModifier = 0f, triggerStage = 2,
            params = listOf(10000643, 0, 0, 0), nonNumericParams = emptyList(), sourceRow = emptyMap(),
            param1EffectCommon = mapOf("sn" to 10000643, "damageFormula" to 10000623),
            param1DamageFormulaId = 10000623,
            param1Formula = "1260.0 / 30.0 + (calc.tickCnt == calc.maxTickCnt ? 480 : 0)"
        )
        val tower = MagicTreasureEffectCatalog.AuraDotExecutionSchedule.create(
            towerEffect, aura(10000623, 30500L, towerEffect)
        )!!
        assertEquals(3, tower.auraLevel)
        assertEquals(30, tower.tickCount)
        assertEquals(42, tower.hpDamageAt(1, 99))
        assertEquals(522, tower.hpDamageAt(30, 99))
        assertNull(tower.hpDamageAt(31, 99))

        val wanDuEffect = MagicTreasureEffectCatalog.AuraEffectDefinition(
            effectSn = 10000443, description = "WanDu HP DOT", type = 8,
            tickTimeMs = 1000, levelModifier = 0f, triggerStage = 2,
            params = listOf(10000463, 1, 0, 0), nonNumericParams = emptyList(), sourceRow = emptyMap(),
            param1EffectCommon = mapOf("sn" to 10000463, "damageFormula" to 10000423),
            param1DamageFormulaId = 10000423,
            param1Formula = "7.5 * defender.attr(1000) / 4.0"
        )
        val wanDu = MagicTreasureEffectCatalog.AuraDotExecutionSchedule.create(
            wanDuEffect, aura(10000443, 4500L, wanDuEffect)
        )!!
        assertEquals(3, wanDu.auraLevel)
        assertEquals(4, wanDu.tickCount)
        assertEquals(69, wanDu.hpDamageAt(1, 37))
        assertEquals(69, wanDu.hpDamageAt(4, 37))
        assertNull(wanDu.hpDamageAt(5, 37))

        val unsupported = towerEffect.copy(type = 42)
        assertNull(MagicTreasureEffectCatalog.AuraDotExecutionSchedule.create(
            unsupported, aura(10000623, 30500L, unsupported)
        ))
    }

}
