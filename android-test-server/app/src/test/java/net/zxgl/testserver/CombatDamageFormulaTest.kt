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
}
