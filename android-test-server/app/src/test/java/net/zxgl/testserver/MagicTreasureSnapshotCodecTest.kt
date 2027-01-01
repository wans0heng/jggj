package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MagicTreasureSnapshotCodecTest {
    @Test
    fun unequipSnapshotCarriesAllNineLocsWithoutMagicPayloads() {
        val slots = (0..8).map { index ->
            MagicTreasureSnapshotCodec.Slot(200 + index)
        }
        val fields = ProtoWireRuntime.decode(MagicTreasureSnapshotCodec.encode(0, 5, slots))
        assertEquals(0L, ProtoWireRuntime.varint(fields, 1))
        assertEquals(5L, ProtoWireRuntime.varint(fields, 3))

        val repeated = fields.filter { it.number == 2 }
        assertEquals("All nine cells must be explicit so the client clears stale icons", 9, repeated.size)
        repeated.forEachIndexed { index, field ->
            val bytes = (field.value as ProtoWireRuntime.Value.Bytes).value
            val slot = ProtoWireRuntime.decode(bytes)
            assertEquals((200 + index).toLong(), ProtoWireRuntime.varint(slot, 1))
            assertNull("Empty cell must omit DMagic payload", ProtoWireRuntime.bytes(slot, 2))
        }
    }

    @Test
    fun equippedSnapshotCarriesIntrinsicSkillInFirstSystemSlot() {
        val magic = ProtoWireRuntime.Writer().apply {
            int32(1, 100001)
            int32(2, 1)
            bool(3, true)
            int32(4, 10000101)
            bool(5, false)
        }.toByteArray()
        val slots = (0..8).map { index ->
            MagicTreasureSnapshotCodec.Slot(209 + index, if (index == 0) magic else null)
        }
        val fields = ProtoWireRuntime.decode(MagicTreasureSnapshotCodec.encode(0, 6, slots))
        val repeated = fields.filter { it.number == 2 }
        assertEquals(9, repeated.size)

        val firstSlot = ProtoWireRuntime.decode(
            (repeated.first().value as ProtoWireRuntime.Value.Bytes).value
        )
        assertEquals(209L, ProtoWireRuntime.varint(firstSlot, 1))
        val decodedMagic = ProtoWireRuntime.bytes(firstSlot, 2)
        assertNotNull(decodedMagic)
        val skill = ProtoWireRuntime.decode(decodedMagic!!)
        assertEquals(100001L, ProtoWireRuntime.varint(skill, 1))
        assertEquals(1L, ProtoWireRuntime.varint(skill, 2))

        val secondSlot = ProtoWireRuntime.decode(
            (repeated[1].value as ProtoWireRuntime.Value.Bytes).value
        )
        assertEquals(210L, ProtoWireRuntime.varint(secondSlot, 1))
        assertNull(ProtoWireRuntime.bytes(secondSlot, 2))
    }
}
