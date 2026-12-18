package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.Assert.assertThrows

class ProtoWireRuntimeTest {
    @Test
    fun immutableByteStringCopiesInputAndOutputArrays() {
        val source = byteArrayOf(1, 2, 3)
        val value = ProtoByteString.copyFrom(source, 1, 2)
        source[1] = 99
        val exported = value.toByteArray()
        exported[0] = 88

        assertEquals(2, value.length)
        assertEquals(2.toByte(), value[0])
        assertEquals(3.toByte(), value[1])
        assertEquals(value, ProtoByteString.copyFrom(byteArrayOf(2, 3)))
        assertEquals(value.hashCode(), ProtoByteString.copyFrom(byteArrayOf(2, 3)).hashCode())
    }

    @Test
    fun immutableByteStringUsesSharedEmptyValue() {
        assertTrue(ProtoByteString.Empty === ProtoByteString.copyFrom(null))
        assertTrue(ProtoByteString.Empty === ProtoByteString.copyFrom(byteArrayOf()))
        assertTrue(ProtoByteString.Empty === ProtoByteString.copyFrom(byteArrayOf(1), 0, 0))
    }

    @Test
    fun rawVarint64CannotCrossNestedLimit() {
        val reader = ProtoWireRuntime.Reader(byteArrayOf(0x80.toByte(), 0x01))
        reader.pushLimit(1)
        assertThrows(ProtoWireRuntime.ParseException::class.java) {
            reader.readRawVarint64()
        }
    }

    @Test
    fun rawVarint32CannotCrossNestedLimit() {
        val reader = ProtoWireRuntime.Reader(byteArrayOf(0x80.toByte(), 0x01))
        reader.pushLimit(1)
        assertThrows(ProtoWireRuntime.ParseException::class.java) {
            reader.readRawVarint32()
        }
    }

    @Test
    fun rawVarintCanBeReadWhenEntireValueIsInsideNestedLimit() {
        val reader = ProtoWireRuntime.Reader(byteArrayOf(0x80.toByte(), 0x01))
        val oldLimit = reader.pushLimit(2)
        assertEquals(128L, reader.readRawVarint64())
        assertTrue(reader.isAtEnd)
        reader.popLimit(oldLimit)
    }

    @Test
    fun negativeInt32RoundTripsAsTenByteSignedExtendedVarint() {
        val writer = ProtoWireRuntime.Writer()
        writer.int32(1, -1)

        val reader = ProtoWireRuntime.Reader(writer.toByteArray())
        assertEquals(8L, reader.readTag())
        assertEquals(-1, reader.readInt32())
        assertTrue(reader.isAtEnd)
    }

    @Test
    fun repeatedInt32WriterUsesUnpackedFields() {
        val writer = ProtoWireRuntime.Writer()
        writer.int32Array(3, listOf(1, 2, 300))

        val reader = ProtoWireRuntime.Reader(writer.toByteArray())
        val actual = mutableListOf<Int>()
        while (!reader.isAtEnd) {
            val tag = reader.readTag() ?: break
            actual.addAll(reader.readInt32Array(tag))
        }
        assertEquals(listOf(1, 2, 300), actual)
    }

    @Test
    fun writerMapsNullStringAndBytesToEmptyLengthDelimitedValues() {
        val writer = ProtoWireRuntime.Writer()
        writer.string(1, null)
        writer.bytes(2, null)

        val reader = ProtoWireRuntime.Reader(writer.toByteArray())
        assertEquals(10L, reader.readTag())
        assertEquals("", reader.readString())
        assertEquals(18L, reader.readTag())
        assertEquals(0, reader.readBytes().size)
        assertTrue(reader.isAtEnd)
    }

    @Test
    fun computedInt32SizeMatchesEncodedNegativeValue() {
        val writer = ProtoWireRuntime.Writer()
        writer.int32(1, Int.MIN_VALUE)
        assertEquals(
            ProtoWireRuntime.computeInt32Size(1, Int.MIN_VALUE),
            writer.position
        )
    }
}
