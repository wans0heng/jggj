package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class TitleAttributeMathTest {
    @Test fun appliesTitlePercentageAttributesToTheirBaseStats() {
        // Original conf_TitleContent title 2038 carries attack% and defense% values of 200.
        val result = TitleAttributeMath.apply(
            base = listOf(70 to 100f, 90 to 50f, 10 to 200f),
            fixed = emptyMap(),
            percent = mapOf(70 to 200f, 90 to 200f)
        ).toMap()

        assertEquals(102f, result[70]!!)
        assertEquals(51f, result[90]!!)
        assertEquals(200f, result[10]!!)
    }

    @Test fun appliesTitlePercentAfterFixedBonusAndKeepsFixedOnlyAttributes() {
        val result = TitleAttributeMath.apply(
            base = listOf(70 to 100f, 10 to 200f),
            fixed = mapOf(70 to 10f, 10 to 6f),
            percent = mapOf(70 to 200f)
        ).toMap()

        assertEquals(112.2f, result[70]!!, 0.0001f)
        assertEquals(206f, result[10]!!)
    }

    @Test fun zeroPercentDoesNotChangeBaseStats() {
        val result = TitleAttributeMath.apply(
            base = listOf(70 to 15f, 90 to 5f),
            fixed = emptyMap(),
            percent = mapOf(70 to 0f, 90 to 0f)
        ).toMap()

        assertEquals(15f, result[70]!!)
        assertEquals(5f, result[90]!!)
    }
}
