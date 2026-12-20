package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.util.Base64
import java.util.zip.GZIPInputStream

class EquipmentSlotCatalogTest {
    private val header = "# sn\tslotSn\tuseLevel\tlevel\tsuccessRate\tclientRate\tcostItemType\tcostMoney\tluckItem\tluckNumber\tluckResult\tluckShow\tremoveCost\tremoveCostNum\tremoveCostType"
    private fun row(sn: Int = 10000101, slot: Int = 0, level: Int = 1, rate: Int = 10000,
                    money: String = "[1103,5000]", luckItems: String = "[203343,203155]",
                    luckCounts: String = "[1,1]", luckResults: String = "[500,500]",
                    removeCosts: String = "[203160,203356]", removeCounts: String = "[1,1]") =
        listOf(sn, slot, 1, level, rate, 10000, "[1]", money, luckItems, luckCounts,
            luckResults, "[0,1]", removeCosts, removeCounts, "[1,2]").joinToString("\t")

    private fun bundled(name: String): String {
        val encoded = File("src/main/assets/data/$name").readText().trim()
        return GZIPInputStream(ByteArrayInputStream(Base64.getDecoder().decode(encoded)))
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    @Test fun bundledCompleteSlotConfigAndRemovalCostsParse() {
        val raw = bundled("conf_EquipmentSlotN.tsv.gz.b64")
        val parsed = EquipmentSlotCatalog.parse(raw)
        assertEquals(56, parsed.size)
        assertEquals(10000, parsed[0 to 1]?.successRate)
        assertEquals(mapOf(203160 to 1, 203356 to 1), EquipmentSlotCatalog.parseRemovalCosts(raw))
    }

    @Test fun parsesInlayRateMoneyLuckAndRemovalCosts() {
        val parsed = EquipmentSlotCatalog.parse(header + "\n" + row())
        val config = parsed.getValue(0 to 1)
        assertEquals(10000, config.successRate)
        assertEquals(1103, config.currencyKey)
        assertEquals(5000L, config.currencyAmount)
        assertEquals(listOf(203343, 203155), config.luckItems)
        assertEquals(1, config.removalCount(203160))
        assertEquals(1, config.removalCount(203356))
        assertNull(config.removalCount(999999))
    }

    @Test fun removalCostLookupUsesFirstRawSourceRow() {
        val parsed = EquipmentSlotCatalog.parse(header + "\n" +
            row(slot = 0, level = 1, removeCosts = "[203160,203356]", removeCounts = "[2,1]") + "\n" +
            row(sn = 10000102, slot = 3, level = 2, removeCosts = "[203160]", removeCounts = "[4]"))
        assertEquals(2, EquipmentSlotCatalog.parseRemovalCosts(header + "\n" +
            row(slot = 0, level = 1, removeCosts = "[203160,203356]", removeCounts = "[2,1]") + "\n" +
            row(sn = 10000102, slot = 3, level = 2, removeCosts = "[203160]", removeCounts = "[4]"))[203160])
    }

    @Test fun indexesByEquipmentSlotAndGemIndex() {
        val parsed = EquipmentSlotCatalog.parse(header + "\n" + row(slot = 3, level = 4, rate = 500))
        assertEquals(500, parsed[3 to 4]?.successRate)
        assertNull(parsed[0 to 4])
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidProbability() {
        EquipmentSlotCatalog.parse(header + "\n" + row(rate = 10001))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMismatchedRemovalCostArrays() {
        EquipmentSlotCatalog.parse(header + "\n" + row(removeCosts = "[203160,203356]", removeCounts = "[1]"))
    }

    @Test fun duplicateSlotLevelKeysUseLastSourceRowLikeLegacyGameConf() {
        val first = row()
        val second = first.replace("[1103,5000]", "[1103,3000]")
        val parsed = EquipmentSlotCatalog.parse(header + "\n" + first + "\n" + second)
        assertEquals(3000L, parsed[0 to 1]?.currencyAmount)
    }
}
