package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuraDotDamageMathTest {
    @Test
    fun towerFormulaDamageSurvivesZeroParam3AndParam4() {
        assertEquals(
            18.0,
            AuraDotDamageMath.totalDamage(18.0, 0.0, 1, 0, 1000.0, 800.0)!!,
            0.0
        )
        assertEquals(
            98.0,
            AuraDotDamageMath.totalDamage(98.0, 0.0, 30, 0, 1000.0, 800.0)!!,
            0.0
        )
    }

    @Test
    fun flatContributionMultipliesCurrentAuraOverlap() {
        assertEquals(
            26.0,
            AuraDotDamageMath.totalDamage(18.0, 2.0, 4, 1, 1000.0, 800.0)!!,
            0.0
        )
    }

    @Test
    fun maxAndCurrentResourceModesUseTenThousandDenominator() {
        assertEquals(
            28.0,
            AuraDotDamageMath.totalDamage(18.0, 100.0, 10, 2, 1000.0, 800.0)!!,
            0.0
        )
        assertEquals(
            26.0,
            AuraDotDamageMath.totalDamage(18.0, 100.0, 10, 3, 800.0, 800.0)!!,
            0.0
        )
    }

    @Test
    fun percentageModeUsesMidpointToEvenRounding() {
        assertEquals(
            18.0,
            AuraDotDamageMath.totalDamage(18.0, 5.0, 1, 2, 1000.0, 1000.0)!!,
            0.0
        )
        assertEquals(
            20.0,
            AuraDotDamageMath.totalDamage(18.0, 25.0, 1, 2, 1000.0, 1000.0)!!,
            0.0
        )
    }

    @Test
    fun rejectsUnsupportedModesAndInvalidNumbers() {
        assertNull(AuraDotDamageMath.totalDamage(10.0, 1.0, 1, 0, 100.0, 100.0))
        assertNull(AuraDotDamageMath.totalDamage(10.0, 1.0, 1, 42, 100.0, 100.0))
        assertNull(AuraDotDamageMath.totalDamage(Double.NaN, 0.0, 1, 0, 100.0, 100.0))
        assertNull(AuraDotDamageMath.totalDamage(10.0, 1.0, -1, 1, 100.0, 100.0))
    }
}
