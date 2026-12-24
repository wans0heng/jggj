package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class MagicCostSemanticsTest {
    @Test fun configuredPositiveCostsAreSummedByCurrencyKey() {
        val rows = listOf(
            MagicCostRow(1, 10, 2, 101, 1103, 30),
            MagicCostRow(2, 10, 2, 101, 1103, 20),
            MagicCostRow(3, 10, 2, 101, 1101, 7),
            MagicCostRow(4, 10, 3, 101, 1103, 90)
        )
        assertEquals(mapOf(1103 to 50L, 1101 to 7L), MagicCostCatalog.costsForLevel(rows, 2))
    }

    @Test fun explicitZeroCostLevelRemainsFree() {
        val rows = listOf(
            MagicCostRow(1, 10, 1, 101, 1103, 100),
            MagicCostRow(2, 10, 2, 101, 1103, 0),
            MagicCostRow(3, 10, 2, 101, 1101, 0)
        )
        assertEquals(emptyMap<Int, Long>(), MagicCostCatalog.costsForLevel(rows, 2))
    }

    @Test fun absentLevelDoesNotInventCopperCost() {
        val rows = listOf(MagicCostRow(1, 10, 1, 101, 1103, 100))
        assertEquals(emptyMap<Int, Long>(), MagicCostCatalog.costsForLevel(rows, 3))
    }

    @Test fun decodesOriginalCountPrefixedCostPairs() {
        val blob = ByteBuffer.allocate(20).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(4).putInt(1103).putInt(1000).putInt(1146).putInt(1000).array()
        assertEquals(listOf(1103 to 1000L, 1146 to 1000L), MagicCostCatalog.decodeLvCost(blob, 10001001))
    }


    @Test fun upgradeGroupAcceptsClientConfiguredEmptyInitialCostVector() {
        assertEquals(emptyList<Int>(), MagicUpgradeGroupCatalog.decodeCostArray(
            byteArrayOf(0, 0, 0, 0), "conf_MagicUpgradeGroup.lvCost SN=15001001"
        ))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMalformedOriginalCostBlob() {
        MagicCostCatalog.decodeLvCost(byteArrayOf(4, 0, 0, 0, 1, 0, 0, 0), 1)
    }
}
