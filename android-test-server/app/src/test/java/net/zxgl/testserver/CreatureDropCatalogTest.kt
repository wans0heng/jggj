package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreatureDropCatalogTest {
    private fun catalog() = CreatureDropCatalog.fromTsv(
        """
# creatureSn dropType awardSn dropWeight dropBagFull expDrop expReward probability totalProbability randomType awardType
21001\t2\t2003042\t10000\t0\t0\t0\t37600\t1000000\t0\t1
21101\t2\t2004002\t10000\t0\t0\t0\t10000\t10000\t1\t1
        """.trimIndent(),
        """
# awardSn slot groupId dropRate itemCount
2003042\t1\t5001001\t38\t1
2003042\t2\t5001051\t145087\t1
2004002\t1\t5011002\t10000\t1
2004002\t2\t5011002\t10000\t1
2004002\t3\t5011002\t10000\t1
2004002\t4\t5011002\t10000\t1
2004002\t5\t5011002\t5000\t1
2004002\t6\t5011002\t5000\t1
        """.trimIndent(),
        """
# groupId itemSn itemCount baseWeight
5001001\t23030111\t1\t2
5001001\t24030111\t1\t2
5011002\t203702\t1\t357
5011002\t203707\t1\t357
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
    fun globalDropRateZeroDisablesDrops() {
        assertTrue(catalog().rollWith(21001, 0) { 0L }.isEmpty())
    }

    @Test
    fun failedAwardProbabilityProducesNoDrop() {
        val result = catalog().rollWith(21001, 100) { bound -> bound - 1L }
        assertTrue(result.isEmpty())
    }
}
