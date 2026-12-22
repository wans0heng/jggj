package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class TitleAttributeMathTest {
    @Test fun appliesTitlePercentageAttributesToTheirBaseStats() {
        // Original conf_TitleContent title 2038 carries attack% and defense% values of 200.
        val result = TitleAttributeMath.applyPercent(
            base = listOf(70 to 100f, 90 to 50f, 10 to 200f),
            percent = mapOf(70 to 200f, 90 to 200f)
        ).toMap()

        assertEquals(102f, result[70]!!)
        assertEquals(51f, result[90]!!)
        assertEquals(200f, result[10]!!)
    }

    @Test fun appliesTitlePercentageToEquippedBaseThenAddsFixedTitleBonus() {
        val equipped = listOf(70 to 100f, 10 to 200f)
        val scaled = TitleAttributeMath.applyPercent(equipped, mapOf(70 to 200f))
        val result = EquipmentAttributeCatalog.merge(
            scaled, mapOf(70 to 10f, 10 to 6f)
        ).toMap()

        assertEquals(112f, result[70]!!)
        assertEquals(206f, result[10]!!)
    }

    @Test fun zeroPercentDoesNotChangeBaseStats() {
        val result = TitleAttributeMath.applyPercent(
            base = listOf(70 to 15f, 90 to 5f),
            percent = mapOf(70 to 0f, 90 to 0f)
        ).toMap()

        assertEquals(15f, result[70]!!)
        assertEquals(5f, result[90]!!)
    }
}
