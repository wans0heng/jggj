package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MagicTreasureSnapshotCodecTest {
    @Test
    fun oneIntrinsicSkillClearsExactlyOneCellInEachOfThreeGroups() {
        val allGroups = (5..7).flatMap { group ->
            listOf(MagicTreasureSnapshotCodec.Slot(200 + (group - 5) * 9))
        }
        assertEquals(3, allGroups.size)
        allGroups.forEachIndexed { index, slot ->
            val group = index + 5
            val fields = ProtoWireRuntime.decode(
                MagicTreasureSnapshotCodec.encode(0, group, listOf(slot))
            )
            assertEquals(group.toLong(), ProtoWireRuntime.varint(fields, 3))
            val repeated = fields.filter { it.number == 2 }
            assertEquals(1, repeated.size)
            val decoded = ProtoWireRuntime.decode(
                (repeated.single().value as ProtoWireRuntime.Value.Bytes).value
            )
            assertEquals((200 + index * 9).toLong(), ProtoWireRuntime.varint(decoded, 1))
            assertNull(ProtoWireRuntime.bytes(decoded, 2))
        }
    }

    @Test
    fun twoIntrinsicSkillsClearExactlySixCellsAcrossThreeGroups() {
        var total = 0
        (5..7).forEach { group ->
            val slots = (0..1).map { index ->
                MagicTreasureSnapshotCodec.Slot(200 + (group - 5) * 9 + index)
            }
            total += slots.size
            val fields = ProtoWireRuntime.decode(MagicTreasureSnapshotCodec.encode(0, group, slots))
            val repeated = fields.filter { it.number == 2 }
            assertEquals(2, repeated.size)
            repeated.forEachIndexed { index, field ->
                val decoded = ProtoWireRuntime.decode((field.value as ProtoWireRuntime.Value.Bytes).value)
                assertEquals((200 + (group - 5) * 9 + index).toLong(), ProtoWireRuntime.varint(decoded, 1))
                assertNull(ProtoWireRuntime.bytes(decoded, 2))
            }
        }
        assertEquals(6, total)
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
