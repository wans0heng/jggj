package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MagicTreasureEffectCatalogTest {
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
}
