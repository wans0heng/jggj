package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.util.Base64
import java.util.zip.GZIPInputStream

class EquipmentRefineCatalogTest {
    private val header = "# sn\tslotSn\tuseLevel\ttier\tlevel\tsuccessRate\tclientRate\treduceLevel\tupgradeMateriaId\tupgradeMateriaMoney"
    private fun row(sn: Int = 1010010101, slot: Int = 1, useLevel: Int = 1, tier: Int = 1,
                    level: Int = 1, rate: Int = 6000, reduce: Int = 0,
                    material: String = "[203562,1]", money: String = "[1103,2]") =
        listOf(sn, slot, useLevel, tier, level, rate, 10000, reduce, material, money).joinToString("\t")

    private fun bundled(name: String): String {
        val encoded = File("src/main/assets/data/$name").readText().trim()
        return GZIPInputStream(ByteArrayInputStream(Base64.getDecoder().decode(encoded)))
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    @Test fun bundledCompleteRefineConfigParsesAllLegacyKeys() {
        val parsed = EquipmentRefineCatalog.parse(bundled("conf_EquipmentRefineN.tsv.gz.b64"))
        assertEquals(680, parsed.size)
        assertEquals(6000, parsed[Triple(1, 1, 1)]?.successRate)
        assertEquals(203562, parsed[Triple(1, 1, 1)]?.materialSn)
    }

    @Test fun resolvesLegacyFallbackOrder() {
        val a = EquipmentRefineDef(1, 2, 1, 1, 3, 100, 1, 200, 1, 1103, 5)
        val b = EquipmentRefineDef(2, 1, 1, 4, 3, 200, 1, 201, 1, 1103, 6)
        val c = EquipmentRefineDef(3, 3, 1, 7, 3, 300, 1, 202, 1, 1103, 7)
        val rows = linkedMapOf(
            Triple(2, 3, 1) to a,
            Triple(1, 3, 4) to b,
            Triple(3, 3, 7) to c
        )
        assertEquals(a, EquipmentRefineCatalog.resolve(rows, 2, 3, 9))
        assertEquals(b, EquipmentRefineCatalog.resolve(rows, 8, 3, 4))
        assertEquals(a, EquipmentRefineCatalog.resolve(rows, 8, 3, 8))
    }

    @Test fun parsesSourceFieldsWithoutInventingValues() {
        val parsed = EquipmentRefineCatalog.parse(header + "\n" + row())
        val config = parsed.getValue(Triple(1, 1, 1))
        assertEquals(1010010101, config.sn)
        assertEquals(6000, config.successRate)
        assertEquals(203562, config.materialSn)
        assertEquals(1, config.materialCount)
        assertEquals(1103, config.currencyKey)
        assertEquals(2L, config.currencyAmount)
    }

    @Test fun indexesBySlotLevelAndTierAndPreservesFailureReduction() {
        val parsed = EquipmentRefineCatalog.parse(
            header + "\n" + row(level = 2, tier = 4, rate = 1200, reduce = 1, material = "[203563,8]", money = "[1103,30000]")
        )
        val config = parsed[Triple(1, 2, 4)]
        assertEquals(1200, config?.successRate)
        assertEquals(1, config?.reduceLevel)
        assertEquals(203563, config?.materialSn)
        assertEquals(8, config?.materialCount)
        assertNull(parsed[Triple(1, 2, 1)])
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsRatesOutsideTheTenThousandBasisPointRange() {
        EquipmentRefineCatalog.parse(header + "\n" + row(rate = 10001))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMalformedMaterialPair() {
        EquipmentRefineCatalog.parse(header + "\n" + row(material = "[203562]"))
    }

    @Test fun duplicateKeysUseLastSourceRowLikeLegacyGameConf() {
        val first = row()
        val second = first.replace("6000", "1200")
        val parsed = EquipmentRefineCatalog.parse(header + "\n" + first + "\n" + second)
        assertEquals(1200, parsed[Triple(1, 1, 1)]?.successRate)
    }
}
