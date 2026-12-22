package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class LevelAttributeCatalogTest {
    @Test fun projectsOriginalLevel145CharacterOneGrowthAttributes() {
        val result = LevelAttributeCatalog.project(
            ids = intArrayOf(11, 711, 71, 91, 111, 121),
            values = floatArrayOf(10488f, 1674f, 671f, 444f, 432f, 288f)
        )

        assertEquals(10488f, result[10]!!)
        assertEquals(1674f, result[710]!!)
        assertEquals(671f, result[70]!!)
        assertEquals(444f, result[90]!!)
        assertEquals(432f, result[110]!!)
        assertEquals(288f, result[120]!!)
    }

    @Test fun ignoresUnknownAttributesAndRejectsMismatchedArrays() {
        assertEquals(
            mapOf(70 to 671f),
            LevelAttributeCatalog.project(
                ids = intArrayOf(71, 999999),
                values = floatArrayOf(671f, 100f)
            )
        )
        assertEquals(
            emptyMap<Int, Float>(),
            LevelAttributeCatalog.project(intArrayOf(71), floatArrayOf())
        )
    }
}
