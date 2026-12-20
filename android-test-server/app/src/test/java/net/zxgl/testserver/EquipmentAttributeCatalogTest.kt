package net.zxgl.testserver

import java.io.ByteArrayInputStream
import java.io.File
import java.util.Base64
import java.util.zip.GZIPInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EquipmentAttributeCatalogTest {
    private val header = "# sn\tname\tbaseAttr\tbaseAttrSectionMin\tbaseAttrSectionMax"
    private fun row(sn: Int, keys: String, values: String) = "$sn\titem\t$keys\t$values\t$values"

    @Test fun mapsOnlySourceConfirmedAttributeKeysToPanelKeys() {
        val parsed = EquipmentAttributeCatalog.parseEquipmentConfig(header + "\n" + row(1001, "[11,711,71,91,111,121,131]", "[100,80,2,57,10,9,999]"))
        assertEquals(mapOf(10 to 100f, 710 to 80f, 70 to 2f, 90 to 57f, 110 to 10f, 120 to 9f), parsed[1001])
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

    @Test fun bundledCompressedCatalogContainsAllSourceMappedEquipmentRows() {
        val file = File("src/main/assets/data/equipment_attributes.bin.gz.b64")
        assertTrue("Bundled equipment attribute asset missing: ${file.absolutePath}", file.isFile)
        val compressed = Base64.getDecoder().decode(file.readText().trim())
        val payload = GZIPInputStream(ByteArrayInputStream(compressed)).use { it.readBytes() }
        val parsed = EquipmentAttributeCatalog.parseBundledEquipmentAttributes(payload)
        assertEquals(16693, parsed.size)
        assertEquals(mapOf(90 to 57f), parsed[342])
        assertEquals(mapOf(90 to 51f), parsed[201719119])
    }
}