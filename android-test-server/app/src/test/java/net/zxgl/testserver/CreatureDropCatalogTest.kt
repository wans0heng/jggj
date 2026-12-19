package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreatureDropCatalogTest {
    private fun catalog() = CreatureDropCatalog.fromTsv(
        """
# creatureSn dropType awardSn dropWeight dropBagFull expDrop expReward probability totalProbability randomType awardType
21001	2	2003042	10000	0	0	0	37600	1000000	0	1
21101	2	2004002	10000	0	0	0	10000	10000	1	1
        """.trimIndent(),
        """
# awardSn slot groupId dropRate itemCount
2003042	1	5001001	38	1
2003042	2	5001051	145087	1
2004002	1	5011002	10000	1
2004002	2	5011002	10000	1
2004002	3	5011002	10000	1
2004002	4	5011002	10000	1
2004002	5	5011002	5000	1
2004002	6	5011002	5000	1
        """.trimIndent(),
        """
# groupId itemSn itemCount baseWeight
5001001	23030111	1	2
5001001	24030111	1	2
5011002	203702	1	357
5011002	203707	1	357
        """.trimIndent()
    )

    @Test
    fun randomTypeZeroUsesAwardProbabilityThenWeightedGroupAndItem() {
        val result = catalog().rollWith(21001, 100) { 0L }
        assertEquals(listOf(CreatureDropItem(23030111, 1)), result)
    }

    @Test
    fun randomTypeOneRollsRepeatedSlotsIndependently() {
        val result = catalog().rollWith(21101, 100) { 0L }
        assertEquals(6, result.size)
        assertTrue(result.all { it == CreatureDropItem(203702, 1) })
    }

    @Test
    fun configuredItemQualityAndOverlapAreAppliedToRolledDrops() {
        val result = CreatureDropCatalog.fromTsv(
            "21001\t2\t2003042\t10000\t0\t0\t0\t10000\t10000\t0\t1",
            "2003042\t1\t5001001\t10000\t1",
            "5001001\t24030111\t1\t10",
            "24030111\t1\t4"
        ).rollWith(21001, 100) { 0L }
        assertEquals(listOf(CreatureDropItem(24030111, 1, quality = 4, overlap = 1)), result)
    }

    @Test
    fun globalDropRateZeroDisablesDrops() {
        assertTrue(catalog().rollWith(21001, 0) { 0L }.isEmpty())
    }

    @Test
    fun failedAwardProbabilityProducesNoDrop() {
        val result = catalog().rollWith(21001, 100) { bound -> bound - 1L }
        assertTrue(result.isEmpty())
    }
}
