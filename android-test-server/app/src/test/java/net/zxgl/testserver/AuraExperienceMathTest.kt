package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class AuraExperienceMathTest {
    private fun expAura(auraSn: Int, bonus: Int) = AuraConsumableCatalog.Rule(
        mapOf(344 to 203657, 345 to 203658, 346 to 203792, 347 to 203793, 348 to 203794).getValue(auraSn),
        auraSn, 3_600_000L, 11, auraSn - 343, true, false, false, 652, bonus, 0, 0
    )

    @Test fun sourceConfiguredExperienceAurasApplyOneHundredThroughFiveHundredPercentBonus() {
        val cases = listOf(
            Triple(344, 10_000, 200),
            Triple(345, 20_000, 300),
            Triple(346, 30_000, 400),
            Triple(347, 40_000, 500),
            Triple(348, 50_000, 600)
        )
        cases.forEach { (auraSn, bonus, expected) ->
            assertEquals(
                "Aura $auraSn",
                expected,
                AuraExperienceMath.applyToMonsterKill(100, listOf(expAura(auraSn, bonus)))
            )
        }
    }

    @Test fun nonExperienceAurasDoNotChangeMonsterKillExperience() {
        val attack = AuraConsumableCatalog.Rule(
            203534, 423, 3_600_000L, 52, 10, true, false, false,
            72, 1000, 71, 100
        )
        assertEquals(125, AuraExperienceMath.applyToMonsterKill(125, listOf(attack)))
    }

    @Test fun noAuraAndNonPositiveExperienceAreSafe() {
        assertEquals(125, AuraExperienceMath.applyToMonsterKill(125, emptyList()))
        assertEquals(0, AuraExperienceMath.applyToMonsterKill(0, listOf(expAura(344, 10_000))))
        assertEquals(0, AuraExperienceMath.applyToMonsterKill(-5, emptyList()))
    }

    @Test fun fractionalBonusRoundsToNearestWholeExperiencePoint() {
        val aura = expAura(344, 15_000)
        assertEquals(3, AuraExperienceMath.applyToMonsterKill(1, listOf(aura)))
    }
}
