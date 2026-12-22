package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class AuraAttributeMathTest {
    private val attackAura = AuraConsumableCatalog.Rule(
        203534, 423, 3_600_000L, 52, 10, true, false, false,
        72, 1000, 71, 100
    )
    private val defenseAura = AuraConsumableCatalog.Rule(
        203535, 424, 3_600_000L, 53, 11, true, false, false,
        92, 500, 91, 70
    )

    @Test fun attackAuraMapsPercentAndFixedEffectsToAttackAttribute() {
        val result = AuraAttributeMath.apply(listOf(70 to 15f), listOf(attackAura)).toMap()
        assertEquals(116.5f, result[70]!!, 0.0001f)
        assertEquals(116.5f, AuraAttributeMath.applyToValue(15f, 70, listOf(attackAura)), 0.0001f)
    }

    @Test fun defenseAuraMapsPercentAndFixedEffectsToDefenseAttribute() {
        val result = AuraAttributeMath.apply(listOf(90 to 5f), listOf(defenseAura)).toMap()
        assertEquals(75.25f, result[90]!!, 0.0001f)
        assertEquals(75.25f, AuraAttributeMath.applyToValue(5f, 90, listOf(defenseAura)), 0.0001f)
    }

    @Test fun independentAttackAndDefenseAuraEffectsCanCoexist() {
        val result = AuraAttributeMath.apply(
            listOf(70 to 15f, 90 to 5f), listOf(attackAura, defenseAura)
        ).toMap()
        assertEquals(116.5f, result[70]!!, 0.0001f)
        assertEquals(75.25f, result[90]!!, 0.0001f)
    }

    @Test fun noActiveAuraLeavesBaseAttributesUnchanged() {
        val base = listOf(70 to 15f, 90 to 5f)
        assertEquals(base, AuraAttributeMath.apply(base, emptyList()))
        assertEquals(15f, AuraAttributeMath.applyToValue(15f, 70, emptyList()), 0f)
    }
}
