package net.zxgl.testserver

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import org.json.JSONObject

class EquipmentRefineHistoryTest {
    @Test fun readsLegacyPascalCaseRoleDataAndKeepsLatestTwentyLevels() {
        val history = (1..25).toList().joinToString(",")
        val json = """{"Slots":{"3":{"Refine":25,"Gems":[],"History":[$history]}}}"""
        assertEquals((6..25).toList(), EquipmentRefineHistory.read(json, 3))
    }

    @Test fun readsAndroidLowerCaseRoleData() {
        val json = """{"slots":{"4":{"refine":2,"gems":[203343],"history":[1,2,1]}}}"""
        assertEquals(listOf(1, 2, 1), EquipmentRefineHistory.read(json, 4))
    }

    @Test fun missingMalformedOrInvalidPositionReturnsEmptyHistory() {
        assertEquals(emptyList<Int>(), EquipmentRefineHistory.read(null, 1))
        assertEquals(emptyList<Int>(), EquipmentRefineHistory.read("{", 1))
        assertEquals(emptyList<Int>(), EquipmentRefineHistory.read("""{"Slots":{"1":{"History":[1]}}}""", -1))
        assertEquals(emptyList<Int>(), EquipmentRefineHistory.read("""{"Slots":{"2":{"History":[-1,101,"x"]}}}""", 2))
    }

    @Test fun readsRefineLevelFromLegacyAndLowercaseRoleData() {
        assertEquals(7, EquipmentRefineHistory.refineLevel(
            """{"Slots":{"3":{"Refine":7,"History":[1,2,7]}}}""", 3))
        assertEquals(4, EquipmentRefineHistory.refineLevel(
            """{"slots":{"2":{"refine":4}}}""", 2))
        assertEquals(0, EquipmentRefineHistory.refineLevel("{", 2))
    }

    @Test fun responseMatchesLegacy37407WireContract() {
        val expected = byteArrayOf(0x08, 0x02, 0x12, 0x08, 0x08, 0x01, 0x10, 0x03, 0x18, 0x00, 0x20, 0x00)
        assertArrayEquals(expected, EquipmentRefineHistory.response(2, listOf(3)))
    }

    @Test fun emptyResponseContainsRequestedPositionOnly() {
        assertArrayEquals(byteArrayOf(0x08, 0x02), EquipmentRefineHistory.response(2, emptyList()))
    }
}
