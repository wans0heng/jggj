package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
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
    fun fixed32AndFixed64UseLittleEndianWireEncoding() {
        val writer = ProtoWireRuntime.Writer()
        writer.float(1, 1.5f)
        writer.double(2, -2.25)

        val reader = ProtoWireRuntime.Reader(writer.toByteArray())
        assertEquals(13L, reader.readTag())
        assertEquals(1.5f, reader.readFloat())
        assertEquals(17L, reader.readTag())
        assertEquals(-2.25, reader.readDouble(), 0.0)
        assertTrue(reader.isAtEnd)
    }

    @Test
    fun packedAndUnpackedRepeatedInt32BothDecode() {
        val writer = ProtoWireRuntime.Writer()
        writer.int32Array(4, listOf(1, 150, -1))
        writer.packedInt32(4, listOf(2, 300))

        val reader = ProtoWireRuntime.Reader(writer.toByteArray())
        val values = mutableListOf<Int>()
        while (!reader.isAtEnd) {
            val tag = reader.readTag() ?: break
            values.addAll(reader.readInt32Array(tag))
        }
        assertEquals(listOf(1, 150, -1, 2, 300), values)
    }

    @Test
    fun truncatedAndOverlongVarintsAreRejected() {
        assertThrows(ProtoWireRuntime.ParseException::class.java) {
            ProtoWireRuntime.Reader(byteArrayOf(0x80.toByte())).readRawVarint64()
        }
        assertThrows(ProtoWireRuntime.ParseException::class.java) {
            ProtoWireRuntime.Reader(ByteArray(10) { 0x80.toByte() }).readRawVarint64()
        }
    }

    @Test
    fun fieldNumberUpperBoundIsAcceptedAndZeroIsRejected() {
        val maxFieldTag = (0x1fffffffL shl 3)
        val encoded = byteArrayOf(
            0xf8.toByte(), 0xff.toByte(), 0xff.toByte(), 0xff.toByte(), 0x0f
        )
        val reader = ProtoWireRuntime.Reader(encoded)
        assertEquals(maxFieldTag, reader.readTag())

        assertNull(ProtoWireRuntime.Reader(byteArrayOf(0)).readTag())
    }

    @Test
    fun sizeCalculationsMatchWriterForAllScalarKinds() {
        val writer = ProtoWireRuntime.Writer()
        writer.bool(1, true)
        writer.bytes(2, byteArrayOf(1, 2, 3))
        writer.double(3, 2.0)
        writer.enum(4, -1)
        writer.float(5, 1.0f)
        writer.int32(6, Int.MIN_VALUE)
        writer.int64(7, Long.MIN_VALUE)
        writer.string(8, "测试")

        val expected =
            ProtoWireRuntime.computeBoolSize(1, true) +
            ProtoWireRuntime.computeBytesSize(2, byteArrayOf(1, 2, 3)) +
            ProtoWireRuntime.computeDoubleSize(3, 2.0) +
            ProtoWireRuntime.computeEnumSize(4, -1) +
            ProtoWireRuntime.computeFloatSize(5, 1.0f) +
            ProtoWireRuntime.computeInt32Size(6, Int.MIN_VALUE) +
            ProtoWireRuntime.computeInt64Size(7, Long.MIN_VALUE) +
            ProtoWireRuntime.computeStringSize(8, "测试")
        assertEquals(expected, writer.position)
    }

    @Test
    fun computeTagSizeMatchesActualHighFieldTag() {
        val writer = ProtoWireRuntime.Writer()
        writer.int32(0x1fffffff, 1)
        assertEquals(
            ProtoWireRuntime.computeTagSize(0x1fffffff) + 1,
            writer.position
        )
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
    @Test
    fun nestedLimitCanBePoppedAndOuterReaderContinues() {
        val reader = ProtoWireRuntime.Reader(byteArrayOf(7, 9))
        val oldLimit = reader.pushLimit(1)
        assertEquals(7L, reader.readRawVarint32())
        assertTrue(reader.isAtEnd)
        reader.popLimit(oldLimit)
        assertEquals(9L, reader.readRawVarint32())
        assertTrue(reader.isAtEnd)
    }

    @Test
    fun lengthDelimitedValueCannotCrossNestedLimit() {
        val reader = ProtoWireRuntime.Reader(byteArrayOf(3, 1, 2, 3))
        val oldLimit = reader.pushLimit(2)
        assertThrows(ProtoWireRuntime.ParseException::class.java) { reader.readBytes() }
        reader.popLimit(oldLimit)
    }

    @Test
    fun readerHonorsOffsetAndLengthWindow() {
        val reader = ProtoWireRuntime.Reader(byteArrayOf(99, 7, 8, 88), 1, 2)
        assertEquals(7L, reader.readRawVarint32())
        assertEquals(8L, reader.readRawVarint32())
        assertTrue(reader.isAtEnd)
        assertThrows(IllegalArgumentException::class.java) { ProtoWireRuntime.Reader(byteArrayOf(1, 2), 1, 2) }
    }

    @Test
    fun repeatedVarintReaderMatchesSourceForNonPackedNonZeroWireType() {
        val reader = ProtoWireRuntime.Reader(byteArrayOf(7))
        assertEquals(listOf(7), reader.readInt32Array(13L))
        assertTrue(reader.isAtEnd)
    }

    @Test
    fun negativeNestedLimitIsRejected() {
        val reader = ProtoWireRuntime.Reader(byteArrayOf(1))
        assertThrows(ProtoWireRuntime.ParseException::class.java) { reader.pushLimit(-1) }
    }
    @Test
    fun malformedUtf8UsesReplacementCharacterLikeDotNetDecoder() {
        val reader = ProtoWireRuntime.Reader(byteArrayOf(2, 0xc3.toByte(), 0x28))
        assertEquals(String(charArrayOf(0xfffd.toChar(), '(')), reader.readString())
        assertTrue(reader.isAtEnd)
    }
}
