package net.zxgl.testserver

import org.junit.Assert.*
import org.junit.Test

class HumanDetailProtocolTest {
    @Test fun requestReadsOnlyPositiveTargetRoleIdFromFieldOne() {
        val request = ProtoWireRuntime.Writer().apply { int64(1, 987654321L) }.toByteArray()
        assertEquals(987654321L, HumanDetailProtocol.decodeRequest(request))
        assertNull(HumanDetailProtocol.decodeRequest(byteArrayOf()))
        assertNull(HumanDetailProtocol.decodeRequest(ProtoWireRuntime.Writer().apply { int64(1, 0L) }.toByteArray()))
    }

    @Test fun responseNestsEquippedDItemAndMagicTreasureVectorsAtOriginalFieldNumbers() {
        val view = HumanDetailProtocol.MagicTreasureView(
            itemId = 123456L, itemSn = 70013111, level = 7, exp = 1200L, energy = 88L,
            ownerName = "持有人", createSn = 70013111, ownerRoleId = 99L, firstExSkill = 1201,
            baseAttributes = List(9) { it + 1f },
            levelAttributes = List(9) { (it + 1) * 2f },
            bloodRefine = List(9) { (it + 1) / 10f }
        )
        val response = ProtoWireRuntime.decode(HumanDetailProtocol.encodeEquipmentDetail(listOf(view)))
        val roleEquip = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(response, 4)!!)
        val dItem = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(roleEquip, 1)!!)
        assertEquals(123456L, ProtoWireRuntime.varint(dItem, 1))
        assertEquals(70013111L, ProtoWireRuntime.varint(dItem, 2))
        assertEquals(3L, ProtoWireRuntime.varint(dItem, 7))
        val magic = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(dItem, 19)!!)
        assertEquals(7L, ProtoWireRuntime.varint(magic, 1))
        assertEquals(1200L, ProtoWireRuntime.varint(magic, 2))
        assertEquals(88L, ProtoWireRuntime.varint(magic, 3))
        assertEquals("持有人", ProtoWireRuntime.string(magic, 4))
        assertEquals(70013111L, ProtoWireRuntime.varint(magic, 5))
        assertEquals(9, magic.count { it.number == 6 && it.wireType == 5 })
        assertEquals(9, magic.count { it.number == 7 && it.wireType == 5 })
        assertEquals(9, magic.count { it.number == 8 && it.wireType == 5 })
        assertEquals(99L, ProtoWireRuntime.varint(magic, 12))
        val exSkill = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(magic, 9)!!)
        assertEquals(1201L, ProtoWireRuntime.varint(exSkill, 1))
    }

    @Test fun rejectsMalformedOrUnverifiedMagicTreasurePayloads() {
        val invalid = HumanDetailProtocol.MagicTreasureView(
            1L, 70013111, 1, 0L, 0L, "owner", 70013111, 99L, 1201,
            List(8) { 0f }, List(9) { 0f }, List(9) { 0f }
        )
        try {
            HumanDetailProtocol.encodeEquipmentDetail(listOf(invalid))
            fail("expected invalid vector rejection")
        } catch (_: IllegalArgumentException) { }
    }
}
