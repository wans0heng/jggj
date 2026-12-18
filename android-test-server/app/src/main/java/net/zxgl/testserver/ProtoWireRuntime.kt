package net.zxgl.testserver

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Standalone protobuf wire-format runtime migrated from ZxProtocol/ProtoRuntime.
 *
 * This module deliberately does not replace the currently exercised packet handlers.
 * It provides bounded wire parsing/encoding primitives for staged message migration.
 */
internal object ProtoWireRuntime {
    private const val MAX_FIELD_NUMBER = 0x1fffffff

    sealed class Value {
        data class Varint(val value: Long) : Value()
        data class Fixed64(val value: Long) : Value()
        data class Bytes(val value: ByteArray) : Value()
        data class Fixed32(val value: Int) : Value()
    }

    data class Field(val number: Int, val wireType: Int, val value: Value)

    class ParseException(message: String) : IllegalArgumentException(message)

    fun decode(data: ByteArray): List<Field> {
        val fields = ArrayList<Field>()
        var offset = 0
        while (offset < data.size) {
            val (tag, afterTag) = readVarint(data, offset)
            offset = afterTag
            val number = (tag ushr 3).toInt()
            val wire = (tag and 7L).toInt()
            if (number !in 1..MAX_FIELD_NUMBER) throw ParseException("protobuf field number 非法")
            val value: Value = when (wire) {
                0 -> {
                    val (v, end) = readVarint(data, offset)
                    offset = end
                    Value.Varint(v)
                }
                1 -> {
                    requireAvailable(data, offset, 8)
                    val v = ByteBuffer.wrap(data, offset, 8).order(ByteOrder.LITTLE_ENDIAN).long
                    offset += 8
                    Value.Fixed64(v)
                }
                2 -> {
                    val (length, afterLength) = readVarint(data, offset)
                    if (length < 0L || length > (data.size - afterLength).toLong())
                        throw ParseException("protobuf length-delimited 字段截断")
                    val end = afterLength + length.toInt()
                    val bytes = data.copyOfRange(afterLength, end)
                    offset = end
                    Value.Bytes(bytes)
                }
                5 -> {
                    requireAvailable(data, offset, 4)
                    val v = ByteBuffer.wrap(data, offset, 4).order(ByteOrder.LITTLE_ENDIAN).int
                    offset += 4
                    Value.Fixed32(v)
                }
                else -> throw ParseException("protobuf wire type 不支持：$wire")
            }
            fields.add(Field(number, wire, value))
        }
        return fields
    }

    fun varint(fields: List<Field>, number: Int): Long? =
        fields.firstOrNull { it.number == number && it.value is Value.Varint }
            ?.let { (it.value as Value.Varint).value }

    fun bytes(fields: List<Field>, number: Int): ByteArray? =
        fields.firstOrNull { it.number == number && it.value is Value.Bytes }
            ?.let { (it.value as Value.Bytes).value }

    fun string(fields: List<Field>, number: Int): String? =
        bytes(fields, number)?.toString(Charsets.UTF_8)

    fun float(fields: List<Field>, number: Int): Float? =
        fields.firstOrNull { it.number == number && it.value is Value.Fixed32 }
            ?.let { Float.fromBits((it.value as Value.Fixed32).value) }

    fun double(fields: List<Field>, number: Int): Double? =
        fields.firstOrNull { it.number == number && it.value is Value.Fixed64 }
            ?.let { Double.fromBits((it.value as Value.Fixed64).value) }

    fun repeatedInt64(fields: List<Field>, number: Int): List<Long> {
        val values = ArrayList<Long>()
        for (field in fields) {
            if (field.number != number) continue
            when (val value = field.value) {
                is Value.Varint -> values.add(value.value)
                is Value.Bytes -> {
                    var p = 0
                    while (p < value.value.size) {
                        val (v, next) = readVarint(value.value, p)
                        values.add(v)
                        p = next
                    }
                }
                else -> throw ParseException("重复整数的 wire type 不正确")
            }
        }
        return values
    }

    fun repeatedInt32(fields: List<Field>, number: Int): List<Int> =
        repeatedInt64(fields, number).map { it.toInt() }

    class Writer {
        private val output = ByteArrayOutputStream()

        fun int32(number: Int, value: Int) = varint(number, value.toLong())
        fun int64(number: Int, value: Long) = varint(number, value)
        fun bool(number: Int, value: Boolean) = varint(number, if (value) 1L else 0L)
        fun enum(number: Int, value: Int) = varint(number, value.toLong())

        fun string(number: Int, value: String) = bytes(number, value.toByteArray(Charsets.UTF_8))

        fun bytes(number: Int, value: ByteArray) {
            tag(number, 2)
            writeVarint(value.size.toLong())
            output.write(value)
        }

        fun float(number: Int, value: Float) {
            tag(number, 5)
            output.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(value).array())
        }

        fun double(number: Int, value: Double) {
            tag(number, 1)
            output.write(ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(value).array())
        }

        fun packedInt32(number: Int, values: Iterable<Int>) {
            val packed = ByteArrayOutputStream()
            for (value in values) writeVarintTo(packed, value.toLong())
            bytes(number, packed.toByteArray())
        }

        fun packedInt64(number: Int, values: Iterable<Long>) {
            val packed = ByteArrayOutputStream()
            for (value in values) writeVarintTo(packed, value)
            bytes(number, packed.toByteArray())
        }

        fun toByteArray(): ByteArray = output.toByteArray()

        private fun varint(number: Int, value: Long) {
            tag(number, 0)
            writeVarint(value)
        }

        private fun tag(number: Int, wire: Int) {
            require(number in 1..MAX_FIELD_NUMBER) { "protobuf field number 非法" }
            writeVarint((number.toLong() shl 3) or wire.toLong())
        }

        private fun writeVarint(value: Long) = writeVarintTo(output, value)
    }

    private fun writeVarintTo(output: ByteArrayOutputStream, input: Long) {
        var value = input
        while (value and -128L != 0L) {
            output.write(((value and 0x7fL) or 0x80L).toInt())
            value = value ushr 7
        }
        output.write(value.toInt() and 0xff)
    }

    private fun readVarint(data: ByteArray, start: Int): Pair<Long, Int> {
        var result = 0L
        var shift = 0
        var offset = start
        repeat(10) {
            if (offset >= data.size) throw ParseException("protobuf varint 截断")
            val byte = data[offset++].toInt() and 0xff
            if (shift == 63 && byte > 1) throw ParseException("protobuf varint 溢出")
            result = result or ((byte and 0x7f).toLong() shl shift)
            if (byte and 0x80 == 0) return result to offset
            shift += 7
        }
        throw ParseException("protobuf varint 超过 10 字节")
    }

    private fun requireAvailable(data: ByteArray, offset: Int, count: Int) {
        if (offset < 0 || count < 0 || offset > data.size - count)
            throw ParseException("protobuf fixed 字段截断")
    }
}
