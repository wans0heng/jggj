package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/** Wire-contract regression test for DItem.field19 -> DMagicWeaponInfo.field9. */
class MagicWeaponTreasureWireContractTest {
    @Test
    fun intrinsicTreasureSkillUsesCompositeClientWrapperSn() {
        assertEquals(10000101, MagicWeaponEnergyCatalog.skillWrapperSn(100001, 1))
    }

    @Test
    fun intrinsicSkillSurvivesNestedDItemSerialization() {
        val skill = ProtoWireRuntime.Writer().apply {
            int32(1, MagicWeaponEnergyCatalog.skillWrapperSn(100001, 1))
            int32(2, 1)
        }.toByteArray()

        val magicInfo = ProtoWireRuntime.Writer().apply {
            int32(1, 1) // level
            bytes(9, skill) // repeated DIntKeyIntValue ExSkillList
            int64(12, 1) // owner id
        }.toByteArray()

        val dItem = ProtoWireRuntime.Writer().apply {
            int64(1, 1001)
            int32(2, 70013111)
            int32(3, 1)
            int32(7, 3)
            bytes(19, magicInfo)
        }.toByteArray()

        val itemFields = ProtoWireRuntime.decode(dItem)
        val decodedMagicInfo = ProtoWireRuntime.bytes(itemFields, 19)
        assertNotNull("DItem.field19 must contain DMagicWeaponInfo", decodedMagicInfo)

        val magicFields = ProtoWireRuntime.decode(decodedMagicInfo!!)
        val skillFields = magicFields.filter {
            it.number == 9 && it.value is ProtoWireRuntime.Value.Bytes
        }
        assertEquals("Exactly one intrinsic skill must be serialized", 1, skillFields.size)

        val pair = (skillFields.single().value as ProtoWireRuntime.Value.Bytes).value
        val pairFields = ProtoWireRuntime.decode(pair)
        assertEquals(10000101L, ProtoWireRuntime.varint(pairFields, 1))
        assertEquals(1L, ProtoWireRuntime.varint(pairFields, 2))
        assertEquals(1L, ProtoWireRuntime.varint(magicFields, 1))
        assertEquals(1L, ProtoWireRuntime.varint(magicFields, 12))
    }

    @Test
    fun itemChangeAddAndModEnvelopesKeepDItemAsNestedPayload() {
        val skill = ProtoWireRuntime.Writer().apply {
            int32(1, MagicWeaponEnergyCatalog.skillWrapperSn(100001, 1))
            int32(2, 1)
        }.toByteArray()
        val magicInfo = ProtoWireRuntime.Writer().apply { bytes(9, skill) }.toByteArray()
        val dItem = ProtoWireRuntime.Writer().apply { bytes(19, magicInfo) }.toByteArray()

        val add = ProtoWireRuntime.Writer().apply { bytes(1, dItem); int32(4, 0) }.toByteArray()
        val mod = ProtoWireRuntime.Writer().apply { bytes(2, dItem); int32(4, 0) }.toByteArray()

        for ((envelope, listField) in listOf(add to 1, mod to 2)) {
            val envelopeFields = ProtoWireRuntime.decode(envelope)
            val nestedItem = ProtoWireRuntime.bytes(envelopeFields, listField)
            assertNotNull(nestedItem)
            val nestedInfo = ProtoWireRuntime.bytes(ProtoWireRuntime.decode(nestedItem!!), 19)
            assertNotNull(nestedInfo)
            val nestedSkill = ProtoWireRuntime.decode(nestedInfo!!)
                .filter { it.number == 9 && it.value is ProtoWireRuntime.Value.Bytes }
            assertEquals(1, nestedSkill.size)
        }
    }
}
