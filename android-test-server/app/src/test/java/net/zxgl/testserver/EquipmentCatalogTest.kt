package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EquipmentCatalogTest {
    @Test fun parsesOriginalConfEquipmentColumnsAndAttributeRanges() {
        val text = "# sn\tname\tpos\tweaponType\ttier\tuseLevel\tprofession\tsex\tchangeToModelPartSn\tbaseAttr\tbaseAttrSectionMin\tbaseAttrSectionMax\tquality\n" +
            "302\t鬼煞刀\t1\t1\t2\t105\t1\t0\t[950000211]\t[1321,131,141]\t[4,798,865]\t[4,798,865]\t4\n" +
            "303\t屠龙刀\t1\t1\t2\t120\t1\t0\t[950000215]\t[1321,131,141]\t[4,1030,1116]\t[4,1030,1116]\t4\n"
        val parsed = EquipmentCatalog.parseSourceEquipmentConfig(text)
        assertEquals(2, parsed.size)
        assertEquals(EquipmentDef(302, 1, 105, 1, 4, 0, 2, listOf(1321, 131, 141), listOf(4f, 798f, 865f), listOf(4f, 798f, 865f)), parsed[302])
        assertEquals(EquipmentDef(303, 1, 120, 1, 4, 0, 2, listOf(1321, 131, 141), listOf(4f, 1030f, 1116f), listOf(4f, 1030f, 1116f)), parsed[303])
    }

    @Test fun skipsRowsWithoutValidEquipmentPosition() {
        val text = "# sn\tname\tpos\tuseLevel\tprofession\tquality\tsex\ttier\n" +
            "1001\tvalid\t2\t10\t1\t3\t0\t1\n" +
            "1002\tno-position\t0\t10\t1\t3\t0\t1\n"
        val parsed = EquipmentCatalog.parseSourceEquipmentConfig(text)
        assertEquals(1, parsed.size)
        assertNull(parsed[1002])
    }

    @Test fun parsesBundledFallbackFormat() {
        val text = "# sn\tpos\tuse_level\tprofession\tquality\tsex\ttier\n" +
            "1001\t2\t10\t1\t3\t0\t1\n"
        assertEquals(
            mapOf(1001 to EquipmentDef(1001, 2, 10, 1, 3, 0, 1)),
            EquipmentCatalog.parseBundledEquipmentTsv(text)
        )
    }

    @Test fun rejectsMisalignedAttributeArraysInsteadOfSilentlyPairingWrongStats() {
        val text = "# sn\tname\tpos\tuseLevel\tprofession\tquality\tsex\ttier\tbaseAttr\tbaseAttrSectionMin\tbaseAttrSectionMax\n" +
            "1001\tbroken\t2\t10\t1\t3\t0\t1\t[131,141]\t[10]\t[10,20]\n"
        try {
            EquipmentCatalog.parseSourceEquipmentConfig(text)
            throw AssertionError("Expected attribute array mismatch to be rejected")
        } catch (expected: IllegalArgumentException) {
            assertEquals(true, expected.message?.contains("attribute array length mismatch") == true)
        }
    }
    @Test fun rejectsDuplicateEquipmentSnInsteadOfOverwritingEarlierResourceRow() {
        val text = "# sn\\tname\\tpos\\tuseLevel\\tprofession\\tquality\\tsex\\ttier\\n" +
            "1001\\tfirst\\t2\\t10\\t1\\t3\\t0\\t1\\n" +
            "1001\\tsecond\\t3\\t10\\t1\\t3\\t0\\t1\\n"
        try {
            EquipmentCatalog.parseSourceEquipmentConfig(text)
            throw AssertionError("Expected duplicate equipment SN to be rejected")
        } catch (expected: IllegalArgumentException) {
            assertEquals(true, expected.message?.contains("Duplicate conf_Equipment SN") == true)
        }
    }

    @Test fun rejectsMalformedOrNonFiniteAttributeValues() {
        val malformed = "# sn\\tname\\tpos\\tuseLevel\\tprofession\\tquality\\tsex\\ttier\\tbaseAttr\\tbaseAttrSectionMin\\tbaseAttrSectionMax\\n" +
            "1001\\tbroken\\t2\\t10\\t1\\t3\\t0\\t1\\t[131,141]\\t[10,x]\\t[10,20]\\n"
        val nonFinite = malformed.replace("[10,x]", "[10,NaN]")
        for (text in listOf(malformed, nonFinite)) {
            try {
                EquipmentCatalog.parseSourceEquipmentConfig(text)
                throw AssertionError("Expected malformed attribute values to be rejected")
            } catch (expected: IllegalStateException) {
                assertEquals(true, expected.message?.contains("Invalid equipment") == true ||
                    expected.message?.contains("Non-finite") == true)
            }
        }
    }

}
