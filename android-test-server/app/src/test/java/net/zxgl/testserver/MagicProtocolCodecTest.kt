package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MagicProtocolCodecTest {
    @Test
    fun learnRequestReadsSkillIdAndNextLevelFromVerifiedFields() {
        val request = ProtoWireRuntime.Writer().apply {
            int32(1, 1201)
            int32(2, 2)
        }.toByteArray()
        assertEquals(MagicWrapperLearnRequest(1201, 2), decodeMagicWrapperLearnRequest(request))
    }

    @Test
    fun learnRequestRejectsMissingOrInvalidFields() {
        val missingLevel = ProtoWireRuntime.Writer().apply { int32(1, 1201) }.toByteArray()
        val invalidSkill = ProtoWireRuntime.Writer().apply {
            int32(1, 0)
            int32(2, 1)
        }.toByteArray()
        assertEquals(null, decodeMagicWrapperLearnRequest(missingLevel))
        assertEquals(null, decodeMagicWrapperLearnRequest(invalidSkill))
    }

    @Test
    fun learnResponseUsesMagicSlotAndRepeatedIndexAndAdditionFields() {
        val slot = ProtoWireRuntime.Writer().apply {
            int32(1, 0)
            bytes(2, ProtoWireRuntime.Writer().apply {
                int32(1, 12)
                int32(2, 2)
                bool(3, true)
                int32(4, 1202)
                bool(5, false)
            }.toByteArray())
        }.toByteArray()
        val response = ProtoWireRuntime.decode(encodeScMagicWrapperLearn(slot, listOf(0), listOf(0)))
        val decodedSlot = ProtoWireRuntime.bytes(response, 1)
        assertNotNull(decodedSlot)
        val slotFields = ProtoWireRuntime.decode(decodedSlot!!)
        assertEquals(0L, ProtoWireRuntime.varint(slotFields, 1))
        val decodedMagic = ProtoWireRuntime.bytes(slotFields, 2)
        assertNotNull(decodedMagic)
        val magicFields = ProtoWireRuntime.decode(decodedMagic!!)
        assertEquals(12L, ProtoWireRuntime.varint(magicFields, 1))
        assertEquals(2L, ProtoWireRuntime.varint(magicFields, 2))
        assertEquals(1202L, ProtoWireRuntime.varint(magicFields, 4))
        assertEquals(0L, ProtoWireRuntime.varint(response, 2))
        assertEquals(0L, ProtoWireRuntime.varint(response, 3))
    }

    @Test
    fun getMagicInfoWrapsSlotListInsideMagicInfo() {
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
            bytes(1, slot) // DMagicInfo.MagicSlotList
        }.toByteArray()

        val response = encodeScGetMagicInfo(slotList)
        val outer = ProtoWireRuntime.decode(response)
        val magicInfo = ProtoWireRuntime.bytes(outer, 1)
        assertNotNull("SCGetMagicInfo.field1 must be DMagicInfo", magicInfo)

        val infoFields = ProtoWireRuntime.decode(magicInfo!!)
        val decodedSlot = ProtoWireRuntime.bytes(infoFields, 1)
        assertNotNull("DMagicInfo.field1 must contain DMagicSlot", decodedSlot)
        val slotFields = ProtoWireRuntime.decode(decodedSlot!!)
        assertEquals(0L, ProtoWireRuntime.varint(slotFields, 1))
        val decodedMagic = ProtoWireRuntime.bytes(slotFields, 2)
        assertNotNull(decodedMagic)
        val magicFields = ProtoWireRuntime.decode(decodedMagic!!)
        assertEquals(12L, ProtoWireRuntime.varint(magicFields, 1))
        assertEquals(3L, ProtoWireRuntime.varint(magicFields, 2))
        assertEquals(1203L, ProtoWireRuntime.varint(magicFields, 4))
    }
}
