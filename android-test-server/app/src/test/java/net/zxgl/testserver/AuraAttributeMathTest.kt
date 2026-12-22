package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class AuraAttributeMathTest {
    private val mappings = AuraAttributeMath.SourceMappings(
        fixed = mapOf(71 to 70, 91 to 90),
        percent = mapOf(72 to 70, 92 to 90)
    )
    private val attackAura = AuraConsumableCatalog.Rule(
        203534, 423, 3_600_000L, 52, 10, true, false, false,
        72, 1000, 71, 100
    )
    private val defenseAura = AuraConsumableCatalog.Rule(
        203535, 424, 3_600_000L, 53, 11, true, false, false,
        92, 500, 91, 70
    )

    @Test fun attackAuraMapsPercentAndFixedEffectsToClientAttribute() {
        val result = AuraAttributeMath.apply(listOf(70 to 15f), listOf(attackAura), mappings).toMap()
        assertEquals(116.5f, result[70]!!, 0.0001f)
        assertEquals(116.5f, AuraAttributeMath.applyToValue(15f, 70, listOf(attackAura), mappings), 0.0001f)
    }

    @Test fun defenseAuraMapsPercentAndFixedEffectsToClientAttribute() {
        val result = AuraAttributeMath.apply(listOf(90 to 5f), listOf(defenseAura), mappings).toMap()
        assertEquals(75.25f, result[90]!!, 0.0001f)
        assertEquals(75.25f, AuraAttributeMath.applyToValue(5f, 90, listOf(defenseAura), mappings), 0.0001f)
    }

    @Test fun independentAttackAndDefenseAuraEffectsCanCoexist() {
        val result = AuraAttributeMath.apply(
            listOf(70 to 15f, 90 to 5f), listOf(attackAura, defenseAura), mappings
        ).toMap()
        assertEquals(116.5f, result[70]!!, 0.0001f)
        assertEquals(75.25f, result[90]!!, 0.0001f)
    }

    @Test fun unmappedSourceAttributesAreIgnoredRatherThanGuessed() {
        val unknown = attackAura.copy(effectAttribute1 = 652, effectAttribute2 = 0, effectValue2 = 0)
        val result = AuraAttributeMath.apply(listOf(70 to 15f, 650 to 1f), listOf(unknown), mappings).toMap()
        assertEquals(15f, result[70]!!, 0f)
        assertEquals(1f, result[650]!!, 0f)
    }

    @Test fun noActiveAuraLeavesBaseAttributesUnchanged() {
        val base = listOf(70 to 15f, 90 to 5f)
        assertEquals(base, AuraAttributeMath.apply(base, emptyList(), mappings))
        assertEquals(15f, AuraAttributeMath.applyToValue(15f, 70, emptyList(), mappings), 0f)
    }
}
