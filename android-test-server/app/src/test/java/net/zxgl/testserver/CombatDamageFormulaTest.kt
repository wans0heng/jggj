package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class CombatDamageFormulaTest {
    @Test fun matchesOriginalCombatHandlerRoundingAndMinimum() {
        assertEquals(15, CombatDamageFormula.calculate(15f, 0f, 1))
        assertEquals(18, CombatDamageFormula.calculate(15f, 2.5f, 1))
        assertEquals(17, CombatDamageFormula.calculate(15f, 2.4f, 1))
        assertEquals(1, CombatDamageFormula.calculate(0f, 0f, 1))
        assertEquals(20, CombatDamageFormula.calculate(15f, 0f, 20))
    }

    @Test fun addsWeaponAttackMinAndMaxUsingConfiguredRandomRange() {
        assertEquals(115, CombatDamageFormula.calculate(15f, 0f, 1, attackMin = 100f, attackMax = 200f, randomUnit = 0f))
        assertEquals(165, CombatDamageFormula.calculate(15f, 0f, 1, attackMin = 100f, attackMax = 200f, randomUnit = 0.5f))
        assertEquals(215, CombatDamageFormula.calculate(15f, 0f, 1, attackMin = 100f, attackMax = 200f, randomUnit = 1f))
    }

    @Test fun appliesDefenseAndFixedDamageBeforeMinimumFloor() {
        assertEquals(13, CombatDamageFormula.calculate(
            attack = 15f, skillAttack = 2f, minDamage = 1,
            attackMin = 10f, attackMax = 10f, defense = 20f, fixedDamage = 6f
        ))
        assertEquals(1, CombatDamageFormula.calculate(
            attack = 1f, skillAttack = 0f, minDamage = 1,
            attackMin = 0f, attackMax = 0f, defense = 50f
        ))
    }
}
