package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MagicProtocolCodecTest {
    @Test
    fun getMagicInfoUsesDirectMagicSlotsAndFieldTwoAdditionLevels() {
        val magic = ProtoWireRuntime.Writer().apply {
            int32(1, 12) // DMagic.skillId
            int32(2, 3)  // DMagic.level
            bool(3, true)
            int32(4, 1203) // DMagic.realSn
            bool(5, false)
        }.toByteArray()
        val slot = ProtoWireRuntime.Writer().apply {
            int32(1, 0) // DMagicSlot.loc
            bytes(2, magic)
        }.toByteArray()
        val slotList = ProtoWireRuntime.Writer().apply {
            bytes(1, slot) // SCGetMagicInfo.field1 = repeated DMagicSlot
        }.toByteArray()

        val response = encodeScGetMagicInfo(slotList, mapOf(12 to 2, 15 to 1))
        val fields = ProtoWireRuntime.decode(response)
        val decodedSlot = ProtoWireRuntime.bytes(fields, 1)
        assertNotNull("SCGetMagicInfo.field1 must be DMagicSlot", decodedSlot)
        val slotFields = ProtoWireRuntime.decode(decodedSlot!!)
        assertEquals(0L, ProtoWireRuntime.varint(slotFields, 1))
        val decodedMagic = ProtoWireRuntime.bytes(slotFields, 2)
        assertNotNull(decodedMagic)
        val magicFields = ProtoWireRuntime.decode(decodedMagic!!)
        assertEquals(12L, ProtoWireRuntime.varint(magicFields, 1))
        assertEquals(3L, ProtoWireRuntime.varint(magicFields, 2))
        assertEquals(1203L, ProtoWireRuntime.varint(magicFields, 4))

        val additions = fields.filter { it.number == 2 }
        assertEquals(2, additions.size)
        val first = ProtoWireRuntime.decode((additions[0].value as ProtoWireRuntime.Value.Bytes).value)
        val second = ProtoWireRuntime.decode((additions[1].value as ProtoWireRuntime.Value.Bytes).value)
        assertEquals(12L, ProtoWireRuntime.varint(first, 1))
        assertEquals(2L, ProtoWireRuntime.varint(first, 2))
        assertEquals(15L, ProtoWireRuntime.varint(second, 1))
        assertEquals(1L, ProtoWireRuntime.varint(second, 2))
    }

    @Test
    fun learnedMagicSlotUsesRequiredMinusOneLocationWhenUnequipped() {
        val magic = ProtoWireRuntime.Writer().apply {
            int32(1, 12)
            int32(2, 3)
            int32(4, 1203)
        }.toByteArray()
        val slot = ProtoWireRuntime.decode(encodeDMagicSlot(magic, null))
        assertEquals(-1L, ProtoWireRuntime.varint(slot, 1))
        val decodedMagic = ProtoWireRuntime.bytes(slot, 2)
        assertNotNull(decodedMagic)
        val fields = ProtoWireRuntime.decode(decodedMagic!!)
        assertEquals(12L, ProtoWireRuntime.varint(fields, 1))
        assertEquals(3L, ProtoWireRuntime.varint(fields, 2))
        assertEquals(1203L, ProtoWireRuntime.varint(fields, 4))
    }

    @Test
    fun wrapperLearnCarriesOneDmagicSlotInFieldOne() {
        val magic = ProtoWireRuntime.Writer().apply {
            int32(1, 88001)
            int32(2, 2)
            bool(3, true)
            int32(4, 880102)
            bool(5, false)
        }.toByteArray()
        val slot = ProtoWireRuntime.Writer().apply {
            int32(1, 0)
            bytes(2, magic)
        }.toByteArray()
        val response = encodeScMagicWrapperLearn(slot, emptyList(), emptyMap())
        val fields = ProtoWireRuntime.decode(response)
        val decodedSlot = ProtoWireRuntime.bytes(fields, 1)
        assertNotNull(decodedSlot)
        val slotFields = ProtoWireRuntime.decode(decodedSlot!!)
        assertEquals(0L, ProtoWireRuntime.varint(slotFields, 1))
        val decodedMagic = ProtoWireRuntime.bytes(slotFields, 2)
        assertNotNull(decodedMagic)
        val magicFields = ProtoWireRuntime.decode(decodedMagic!!)
        assertEquals(88001L, ProtoWireRuntime.varint(magicFields, 1))
        assertEquals(2L, ProtoWireRuntime.varint(magicFields, 2))
        assertEquals(880102L, ProtoWireRuntime.varint(magicFields, 4))
    }

    @Test
    fun wrapperLearnRequestReadsSkillIdAndNextLevel() {
        val request = ProtoWireRuntime.Writer().apply {
            int32(1, 88001)
            int32(2, 2)
        }.toByteArray()
        assertEquals(MagicWrapperLearnRequest(88001, 2), decodeMagicWrapperLearnRequest(request))
        assertEquals(null, decodeMagicWrapperLearnRequest(byteArrayOf()))
    }

    @Test
    fun wrapperLearnAdditionLevelsAreRepeatedMapEntries() {
        val slot = byteArrayOf(0x08, 0x01)
        val response = encodeScMagicWrapperLearn(slot, listOf(2, 5), mapOf(1001 to 2, 1002 to 3))
        val fields = ProtoWireRuntime.decode(response)
        val additionFields = fields.filter { it.number == 3 }

        assertEquals(2, additionFields.size)
        assertTrue(additionFields.all { it.wireType == 2 && it.value is ProtoWireRuntime.Value.Bytes })
        val first = ProtoWireRuntime.decode((additionFields[0].value as ProtoWireRuntime.Value.Bytes).value)
        val second = ProtoWireRuntime.decode((additionFields[1].value as ProtoWireRuntime.Value.Bytes).value)
        assertEquals(1001L, ProtoWireRuntime.varint(first, 1))
        assertEquals(2L, ProtoWireRuntime.varint(first, 2))
        assertEquals(1002L, ProtoWireRuntime.varint(second, 1))
        assertEquals(3L, ProtoWireRuntime.varint(second, 2))
        assertEquals(listOf(2, 5), ProtoWireRuntime.repeatedInt32(fields, 2))
    }

    @Test
    fun magicQueryUsesBattleSlotsAndKeepsCooldownAndOverlayFieldsSeparate() {
        val equipped = encodeDMagicSlot(
            ProtoWireRuntime.Writer().apply {
                int32(1, 12)
                int32(2, 3)
                bool(3, true)
                int32(4, 1203)
                bool(5, false)
            }.toByteArray(),
            2
        )
        val slotList = ProtoWireRuntime.Writer().apply { bytes(1, equipped) }.toByteArray()
        val cooldown = byteArrayOf(0x08, 0x0c)
        val overlay = byteArrayOf(0x08, 0x0d)

        val response = encodeScMagicQuery(slotList, listOf(cooldown), listOf(overlay))
        val fields = ProtoWireRuntime.decode(response)
        assertEquals(3, fields.size)
        val slot = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(fields, 1)!!)
        assertEquals(2L, ProtoWireRuntime.varint(slot, 1))
        val magic = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(slot, 2)!!)
        assertEquals(12L, ProtoWireRuntime.varint(magic, 1))
        assertEquals(3L, ProtoWireRuntime.varint(magic, 2))
        assertEquals(1, fields.count { it.number == 2 })
        assertEquals(1, fields.count { it.number == 3 })
    }

    @Test
    fun magicQueryCanCarryAnUnequippedSentinelToClearStaleCombatSkills() {
        val emptyMagic = ProtoWireRuntime.Writer().apply {
            int32(1, 0)
            int32(2, 0)
            bool(3, true)
            int32(4, 0)
            bool(5, false)
        }.toByteArray()
        val emptySlot = encodeDMagicSlot(emptyMagic, -1)
        val slotList = ProtoWireRuntime.Writer().apply { bytes(1, emptySlot) }.toByteArray()
        val fields = ProtoWireRuntime.decode(encodeScMagicQuery(slotList))
        val slot = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(fields, 1)!!)
        assertEquals(-1L, ProtoWireRuntime.varint(slot, 1))
        assertNotNull(ProtoWireRuntime.bytes(slot, 2))
        assertEquals(1, fields.size)
    }
}


class MagicEquipAckRequiredFieldValidationTest {
    @Test
    fun validatesEveryNestedMagicSlotRequiredFieldAtPacketBoundary() {
        val magic = ProtoWireRuntime.Writer().apply {
            int32(1, 12); int32(2, 3); bool(3, true); int32(4, 1203); bool(5, false)
        }.toByteArray()
        val slot = encodeDMagicSlot(magic, 200)
        val ack = ProtoWireRuntime.Writer().apply {
            int32(1, 0); bytes(2, slot); int32(3, 5)
        }.toByteArray()
        assertEquals(1, validateScMagicEquipAckPayload(ack))
    }

    @Test
    fun rejectsMagicSlotWithoutRequiredMagicFieldBeforeSending() {
        val malformedSlot = ProtoWireRuntime.Writer().apply { int32(1, 200) }.toByteArray()
        val ack = ProtoWireRuntime.Writer().apply {
            int32(1, 0); bytes(2, malformedSlot); int32(3, 5)
        }.toByteArray()
        try {
            validateScMagicEquipAckPayload(ack)
            throw AssertionError("missing DMagicSlot.Magic must be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("Magic field 2 missing"))
        }
    }
}
