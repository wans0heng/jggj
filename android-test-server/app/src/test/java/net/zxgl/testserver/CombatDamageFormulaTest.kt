package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class CombatDamageFormulaTest {
    @Test fun rollsBetweenEquipmentAttackMinimumAndMaximum() {
        assertEquals(798f, CombatDamageFormula.rollAttackRange(798f, 865f, 0f))
        assertEquals(831.5f, CombatDamageFormula.rollAttackRange(798f, 865f, 0.5f))
        assertEquals(865f, CombatDamageFormula.rollAttackRange(798f, 865f, 1f))
    }

    @Test fun attackRangeChangesDamageAcrossRolls() {
        val low = CombatDamageFormula.calculate(
            attack = 15f, attackMin = 10f, attackMax = 20f,
            defense = 0f, damageAddition = 0f, injuryRelief = 0f,
            skillAttack = 0f, damageMultiplier = 1f, minDamage = 1, randomUnit = 0f
        )
        val high = CombatDamageFormula.calculate(
            attack = 15f, attackMin = 10f, attackMax = 20f,
            defense = 0f, damageAddition = 0f, injuryRelief = 0f,
            skillAttack = 0f, damageMultiplier = 1f, minDamage = 1, randomUnit = 1f
        )
        assertEquals(25, low)
        assertEquals(35, high)
    }

    @Test fun includesFixedDamageBonusDefenseAndSkillAttack() {
        val damage = CombatDamageFormula.calculate(
            attack = 15f, attackMin = 10f, attackMax = 20f,
            defense = 3f, damageAddition = 7f, injuryRelief = 2f,
            skillAttack = 4f, damageMultiplier = 1f, minDamage = 1, randomUnit = 0.5f
        )
        assertEquals(36, damage)
    }

    @Test fun appliesDamageMultiplierAndMinimumDamageAfterTheFormula() {
        val scaled = CombatDamageFormula.calculate(
            attack = 10f, attackMin = 0f, attackMax = 0f,
            defense = 0f, damageAddition = 0f, injuryRelief = 0f,
            skillAttack = 0f, damageMultiplier = 1.5f, minDamage = 1, randomUnit = 0f
        )
        val minimum = CombatDamageFormula.calculate(
            attack = 0f, attackMin = 0f, attackMax = 0f,
            defense = 100f, damageAddition = 0f, injuryRelief = 0f,
            skillAttack = 0f, damageMultiplier = 1f, minDamage = 20, randomUnit = 0f
        )
        assertEquals(15, scaled)
        assertEquals(20, minimum)
    }
}
