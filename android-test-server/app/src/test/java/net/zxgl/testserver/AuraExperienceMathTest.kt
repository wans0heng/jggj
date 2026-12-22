package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class AuraExperienceMathTest {
    private fun expAura(auraSn: Int, bonus: Int) = AuraConsumableCatalog.Rule(
        203657 + (auraSn - 344), auraSn, 3_600_000L, 11, auraSn - 343,
        true, false, false, 652, bonus, 0, 0
    )

    @Test fun sourceConfiguredExperienceAurasApplyOneHundredThroughFiveHundredPercentBonus() {
        val cases = listOf(
            344 to 10_000,
            345 to 20_000,
            346 to 30_000,
            347 to 40_000,
            348 to 50_000
        )
        cases.forEach { (auraSn, bonus) ->
            assertEquals(
                "Aura $auraSn",
                200,
                AuraExperienceMath.applyToMonsterKill(100, listOf(expAura(auraSn, bonus)))
            )
            assertEquals(
                600,
                AuraExperienceMath.applyToMonsterKill(100, listOf(expAura(348, 50_000)))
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
        val aura = expAura(344, 10_000)
        assertEquals(3, AuraExperienceMath.applyToMonsterKill(1, listOf(aura)))
    }
}
