package net.zxgl.testserver

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EquipmentAttributeCatalogTest {
    private val header = "# sn\tname\tbaseAttr\tbaseAttrSectionMin\tbaseAttrSectionMax"
    private fun row(sn: Int, keys: String, values: String) = "$sn\titem\t$keys\t$values\t$values"

    @Test fun mapsOnlySourceConfirmedAttributeKeysToPanelKeys() {
        val parsed = EquipmentAttributeCatalog.parseEquipmentConfig(
            header + "\n" + row(
                1001,
                "[11,711,71,91,111,121,131,141,151,761,771,1161,1171,1261,1271,1281,1291,1301,1321]",
                "[100,80,2,57,10,9,999,888,777,666,555,444,333,222,111,100,90,80,70]"
            )
        )
        assertEquals(
            mapOf(
                10 to 100f, 710 to 80f, 70 to 2f, 90 to 57f, 110 to 10f, 120 to 9f,
                130 to 999f, 140 to 888f, 150 to 777f, 760 to 666f, 770 to 555f,
                1160 to 444f, 1170 to 333f, 1260 to 222f, 1270 to 111f,
                1280 to 100f, 1290 to 90f, 1300 to 80f, 1320 to 70f
            ),
            parsed[1001]
        )
    }

    @Test fun sumsRepeatedMappedKeys() {
        val parsed = EquipmentAttributeCatalog.parseEquipmentConfig(header + "\n" + row(1002, "[91,91,11]", "[10,20,30]"))
        assertEquals(mapOf(90 to 30f, 10 to 30f), parsed[1002])
    }

    @Test fun mirrorsLegacyMinimumArrayLengthAndSkipsEmptyArrays() {
        val parsed = EquipmentAttributeCatalog.parseEquipmentConfig(
            header + "\n" +
                row(1003, "[11,71,91]", "[50,7]") + "\n" +
                row(1004, "[]", "[]")
        )
        assertEquals(mapOf(10 to 50f, 70 to 7f), parsed[1003])
        org.junit.Assert.assertFalse(parsed.containsKey(1004))
    }

    @Test fun aggregatesEquippedItemsByItemSn() {
        val catalog = mapOf(1 to mapOf(70 to 5f, 90 to 10f), 2 to mapOf(70 to 7f))
        assertEquals(mapOf(70 to 12f, 90 to 10f), EquipmentAttributeCatalog.bonusFor(listOf(1, 2), catalog))
    }

    @Test fun uncompressedTsvCatalogLoadsKnownEquipmentAttributes() {
        val file = File("build/generated/equipment-attributes/assets/data/equipment_attributes.tsv")
        assertTrue("Generated complete equipment attribute TSV missing: " + file.absolutePath, file.isFile)
        val content = file.readText()
        val parsed = EquipmentAttributeCatalog.parseFlatEquipmentAttributes(content)
        assertEquals(mapOf(70 to 2f), parsed[10000004])
        assertEquals(mapOf(90 to 2f), parsed[10000006])
        assertTrue("Expected a plain-text TSV", content.startsWith("# item_sn\tpanel_key\tbonus"))
    }

    @Test fun bundledCatalogValidationRejectsIncompleteResource() {
        val error = org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            EquipmentAttributeCatalog.validateBundledCatalog(mapOf(1001 to mapOf(90 to 1f)))
        }
        assertTrue(error.message!!.contains("expected " + EquipmentAttributeCatalog.EXPECTED_BUNDLED_EQUIPMENT_COUNT))
    }

    @Test fun bundledCatalogValidationAcceptsExactEquipmentCoverage() {
        val catalog = (1..EquipmentAttributeCatalog.EXPECTED_BUNDLED_EQUIPMENT_COUNT)
            .associateWith { sn -> if (sn <= 1_063) mapOf(90 to 1f, 70 to 2f) else mapOf(90 to 1f) }
        assertEquals(EquipmentAttributeCatalog.EXPECTED_BUNDLED_ATTRIBUTE_ROWS, catalog.values.sumOf { it.size })
        EquipmentAttributeCatalog.validateBundledCatalog(catalog)
    }

    @Test fun uncompressedTsvParserRejectsDuplicateEquipmentPanelPairs() {
        val error = org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            EquipmentAttributeCatalog.parseFlatEquipmentAttributes(
                "# item_sn\tpanel_key\tbonus\n1001\t90\t10\n1001\t90\t20\n"
            )
        }
        assertTrue(error.message!!.contains("Duplicate equipment attribute pair"))
    }

    @Test fun uncompressedTsvParserAllowsDifferentPanelKeysForOneEquipment() {
        val parsed = EquipmentAttributeCatalog.parseFlatEquipmentAttributes(
            "# item_sn\tpanel_key\tbonus\n1001\t90\t10\n1001\t70\t5\n"
        )
        assertEquals(mapOf(90 to 10f, 70 to 5f), parsed[1001])
    }
}
