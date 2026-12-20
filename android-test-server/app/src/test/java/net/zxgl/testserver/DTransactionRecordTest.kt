package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DTransactionRecordTest {
    @Test
    fun allSourceFieldsRoundTripInFieldOrder() {
        val message = DTransactionRecord().apply {
            setType(2)
            setTimestamp(-1)
            setItem(ProtoByteString.copyFrom(byteArrayOf(0, 1, 255.toByte())))
            setNum(300)
            setPrice(-2)
        }
        val writer = ProtoWireRuntime.Writer()
        message.writeTo(writer)
        assertEquals(writer.position, message.serializedSize)

        val decoded = DTransactionRecord.parseFrom(writer.toByteArray())
        assertTrue(decoded.isInitialized)
        assertTrue(decoded.hasType)
        assertEquals(2, decoded.type)
        assertTrue(decoded.hasTimestamp)
        assertEquals(-1, decoded.timestamp)
        assertTrue(decoded.hasItem)
        assertEquals(ProtoByteString.copyFrom(byteArrayOf(0, 1, 255.toByte())), decoded.item)
        assertTrue(decoded.hasNum)
        assertEquals(300, decoded.num)
        assertTrue(decoded.hasPrice)
        assertEquals(-2, decoded.price)
        assertEquals(message.serializedSize, decoded.serializedSize)
    }

    @Test
    fun emptyMessageUsesSourceDefaultsAndNoPresence() {
        val message = DTransactionRecord.parseFrom(byteArrayOf())
        assertFalse(message.hasType)
        assertFalse(message.hasTimestamp)
        assertFalse(message.hasItem)
        assertFalse(message.hasNum)
        assertFalse(message.hasPrice)
        assertEquals(0, message.type)
        assertEquals(0, message.timestamp)
        assertTrue(message.item === ProtoByteString.Empty)
        assertEquals(0, message.num)
        assertEquals(0, message.price)
        assertEquals(0, message.serializedSize)
    }

    @Test
    fun resetClearsPresenceButRetainsBackingValues() {
        val message = DTransactionRecord().apply {
            setType(7)
            setTimestamp(8)
            setItem(ProtoByteString.copyFrom(byteArrayOf(9)))
            setNum(10)
            setPrice(11)
        }
        message.reset()
        assertFalse(message.hasType)
        assertFalse(message.hasTimestamp)
        assertFalse(message.hasItem)
        assertFalse(message.hasNum)
        assertFalse(message.hasPrice)
        assertEquals(7, message.type)
        assertEquals(8, message.timestamp)
        assertEquals(ProtoByteString.copyFrom(byteArrayOf(9)), message.item)
        assertEquals(10, message.num)
        assertEquals(11, message.price)
        assertEquals(0, message.serializedSize)
    }

    @Test
    fun duplicateScalarTagsUseLastValueAndClearSizeRemainsConsistent() {
        val writer = ProtoWireRuntime.Writer()
        writer.int32(1, 1)
        writer.int32(1, 2)
        writer.int32(2, -3)
        writer.int32(4, Int.MIN_VALUE)
        writer.int32(5, Int.MAX_VALUE)

        val decoded = DTransactionRecord.parseFrom(writer.toByteArray())
        assertEquals(2, decoded.type)
        assertEquals(-3, decoded.timestamp)
        assertEquals(Int.MIN_VALUE, decoded.num)
        assertEquals(Int.MAX_VALUE, decoded.price)
        decoded.clearSerializedSize()
        val canonicalWriter = ProtoWireRuntime.Writer()
        decoded.writeTo(canonicalWriter)
        assertEquals(canonicalWriter.position, decoded.serializedSize)
    }

    @Test
    fun emptyItemStillHasPresenceAndSerializesAsLengthZero() {
        val message = DTransactionRecord().apply { setItem(ProtoByteString.Empty) }
        assertTrue(message.hasItem)
        val writer = ProtoWireRuntime.Writer()
        message.writeTo(writer)
        assertEquals(2, writer.position)
        val decoded = DTransactionRecord.parseFrom(writer.toByteArray())
        assertTrue(decoded.hasItem)
        assertTrue(decoded.item === ProtoByteString.Empty)
    }
}
