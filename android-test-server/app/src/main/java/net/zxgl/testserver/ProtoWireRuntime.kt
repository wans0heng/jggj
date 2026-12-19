package net.zxgl.testserver

import java.io.ByteArrayOutputStream
import java.io.OutputStream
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

    /**
     * Stateful reader matching the source CodedInputStream contract:
     * tags, nested limits, scalar reads and packed/unpacked repeated fields.
     * ByteString is represented as ByteArray in the Android port.
     */
    class Reader(private val data: ByteArray, offset: Int = 0, length: Int = data.size - offset) {
        private val start = offset
        private val end = offset + length
        private var position = offset
        private var currentLimit = end
        private val limits = ArrayDeque<Int>()

        init {
            require(offset >= 0 && length >= 0 && offset <= data.size - length) { "protobuf input range 非法" }
        }

        val relativePosition: Int get() = position - start
        val isAtEnd: Boolean get() = position >= currentLimit

        fun readTag(): Long? {
            if (isAtEnd) return null
            val tag = readRawVarint32()
            if (tag == 0L) return null
            val fieldNumber = (tag ushr 3).toInt()
            if (fieldNumber !in 1..MAX_FIELD_NUMBER) throw ParseException("protobuf field number 非法")
            return tag
        }

        /**
         * Consume an unrecognized field without losing stream alignment.
         * This mirrors the defensive wire-type handling used by the legacy
         * server's CSLogin handler when newer clients add fields.
         */
        fun skipField(tag: Long) {
            when ((tag and 7L).toInt()) {
                0 -> readRawVarint64()
                1 -> requireWithinLimit(8).also { position += 8 }
                2 -> readBytes()
                5 -> requireWithinLimit(4).also { position += 4 }
                else -> throw ParseException("protobuf unknown field wire type 不支持：${tag and 7L}")
            }
        }

        fun readRawVarint32(): Long {
            if (position >= currentLimit) throw ParseException("protobuf varint 超出当前 limit")
            var result = 0L
            var shift = 0
            while (shift < 64) {
                // A nested message boundary is stricter than the backing byte-array end.
                if (position >= currentLimit || position >= end)
                    throw ParseException("protobuf varint 截断或超出当前 limit")
                val b = data[position++].toInt() and 0xff
                result = result or ((b and 0x7f).toLong() shl shift)
                if (b and 0x80 == 0) {
                    if (shift >= 28 && (result ushr 32) != 0L) throw ParseException("protobuf varint32 溢出")
                    return result
                }
                shift += 7
            }
            throw ParseException("protobuf varint 格式错误")
        }

        fun readRawVarint64(): Long {
            var result = 0L
            var shift = 0
            repeat(10) {
                // Do not parse against the whole backing array: the active nested
                // message limit is part of the input contract.
                if (position >= currentLimit || position >= end)
                    throw ParseException("protobuf varint 截断或超出当前 limit")
                val b = data[position++].toInt() and 0xff
                if (shift == 63 && b > 1)
                    throw ParseException("protobuf varint 溢出")
                result = result or ((b and 0x7f).toLong() shl shift)
                if (b and 0x80 == 0) return result
                shift += 7
            }
            throw ParseException("protobuf varint 超过 10 字节")
        }

        fun pushLimit(byteCount: Int): Int {
            if (byteCount < 0 || byteCount > currentLimit - position)
                throw ParseException("protobuf nested limit 超出外层范围")
            val old = currentLimit
            currentLimit = position + byteCount
            limits.addLast(old)
            return old
        }

        fun popLimit(oldLimit: Int) {
            if (limits.isEmpty() || limits.last() != oldLimit)
                throw ParseException("protobuf limit 栈不匹配")
            position = currentLimit // 与源 C# 一样，跳过未消费的嵌套尾部
            currentLimit = limits.removeLast()
        }

        fun readBool(): Boolean = readRawVarint32() != 0L
        fun readInt32(): Int = readRawVarint64().toInt()
        fun readInt64(): Long = readRawVarint64()
        fun readEnum(): Int = readRawVarint32().toInt()

        fun readBytes(): ByteArray {
            val size = checkedLength()
            requireWithinLimit(size)
            return data.copyOfRange(position, position + size).also { position += size }
        }

        fun readString(): String = readBytes().toString(Charsets.UTF_8)

        /** C# CodedInputStream.ReadBytes(ref ByteString) compatibility. */
        fun readByteString(): ProtoByteString = ProtoByteString.copyFrom(readBytes())

        fun readFloat(): Float {
            requireWithinLimit(4)
            return ByteBuffer.wrap(data, position, 4).order(ByteOrder.LITTLE_ENDIAN).float.also { position += 4 }
        }

        fun readDouble(): Double {
            requireWithinLimit(8)
            return ByteBuffer.wrap(data, position, 8).order(ByteOrder.LITTLE_ENDIAN).double.also { position += 8 }
        }

        fun readBoolArray(tag: Long): List<Boolean> = readVarintArray(tag) { readBool() }
        fun readEnumArray(tag: Long): List<Int> = readVarintArray(tag) { readEnum() }
        fun readInt32Array(tag: Long): List<Int> = readVarintArray(tag) { readInt32() }
        fun readInt64Array(tag: Long): List<Long> = readVarintArray(tag) { readInt64() }

        // Source CodedInputStream.ReadLengthDelimArray consumes exactly one item
        // for these APIs (including float/double); preserve that implementation.
        fun readBytesArray(tag: Long): List<ByteArray> = listOf(readBytes())

        /** C# ReadBytesArray returns immutable ByteString values. */
        fun readByteStringArray(tag: Long): List<ProtoByteString> = listOf(readByteString())
        fun readStringArray(tag: Long): List<String> = listOf(readString())
        fun readFloatArray(tag: Long): List<Float> = listOf(readFloat())
        fun readDoubleArray(tag: Long): List<Double> = listOf(readDouble())

        private fun <T> readVarintArray(tag: Long, readOne: () -> T): List<T> {
            val result = ArrayList<T>()
            if ((tag and 7L) == 2L) {
                val old = pushLimit(checkedLength())
                while (!isAtEnd) result.add(readOne())
                popLimit(old)
            } else {
                // Match source CodedInputStream.ReadArray: only wire type 2 is
                // treated as packed; every other wire type follows the unpacked
                // single-value path, as in the original C# implementation.
                result.add(readOne())
            }
            return result
        }

        private fun checkedLength(): Int {
            val n = readRawVarint32()
            if (n < 0L || n > Int.MAX_VALUE.toLong()) throw ParseException("protobuf length 非法")
            return n.toInt()
        }

        private fun requireWithinLimit(count: Int) {
            if (count < 0 || position > currentLimit - count || position > end - count)
                throw ParseException("protobuf 字段截断或超出当前 limit")
        }
    }

    class Writer {
        private val output = ByteArrayOutputStream()

        fun int32(number: Int, value: Int) = varint(number, value.toLong())
        fun int64(number: Int, value: Long) = varint(number, value)
        fun bool(number: Int, value: Boolean) = varint(number, if (value) 1L else 0L)
        fun enum(number: Int, value: Int) = varint(number, value.toLong())

        fun string(number: Int, value: String?) = bytes(number, value?.toByteArray(Charsets.UTF_8) ?: ByteArray(0))

        fun bytes(number: Int, value: ByteArray?) {
            val actual = value ?: ByteArray(0)
            tag(number, 2)
            writeVarint(actual.size.toLong())
            output.write(actual)
        }

        /** C# CodedOutputStream.WriteBytes(ByteString) compatibility. */
        fun byteString(number: Int, value: ProtoByteString?) =
            bytes(number, value?.toByteArray())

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

        fun messageHeader(number: Int, contentSize: Int) {
            require(contentSize >= 0) { "protobuf message size 非法" }
            tag(number, 2)
            writeVarint(contentSize.toLong())
        }

        // Source CodedOutputStream writes repeated values unpacked, one tag per item.
        fun boolArray(number: Int, values: Iterable<Boolean>) { values.forEach { bool(number, it) } }
        fun bytesArray(number: Int, values: Iterable<ByteArray?>) { values.forEach { bytes(number, it) } }
        fun byteStringArray(number: Int, values: Iterable<ProtoByteString?>) { values.forEach { byteString(number, it) } }
        fun doubleArray(number: Int, values: Iterable<Double>) { values.forEach { double(number, it) } }
        fun enumArray(number: Int, values: Iterable<Int>) { values.forEach { enum(number, it) } }
        fun floatArray(number: Int, values: Iterable<Float>) { values.forEach { float(number, it) } }
        fun int32Array(number: Int, values: Iterable<Int>) { values.forEach { int32(number, it) } }
        fun int64Array(number: Int, values: Iterable<Long>) { values.forEach { int64(number, it) } }
        fun stringArray(number: Int, values: Iterable<String?>) { values.forEach { string(number, it) } }

        val position: Int get() = output.size()

        /** Append an already encoded nested message body. */
        fun raw(bytes: ByteArray) { output.write(bytes) }

        fun toByteArray(): ByteArray = output.toByteArray()

        fun writeTo(destination: OutputStream) {
            output.writeTo(destination)
            destination.flush()
        }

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

    private fun varintSize(input: Long): Int {
            var value = input
            var count = 1
            while (value ushr 7 != 0L) {
                value = value ushr 7
                count++
            }
            return count
        }

        private fun tagSize(fieldNumber: Int): Int {
            require(fieldNumber in 1..MAX_FIELD_NUMBER) { "protobuf field number 非法" }
            return varintSize(fieldNumber.toLong() shl 3)
        }

        fun computeBoolSize(fieldNumber: Int, value: Boolean): Int = tagSize(fieldNumber) + 1
        fun computeDoubleSize(fieldNumber: Int, value: Double): Int = tagSize(fieldNumber) + 8
        fun computeEnumSize(fieldNumber: Int, value: Int): Int = tagSize(fieldNumber) + varintSize(value.toLong())
        fun computeEnumSizeNoTag(value: Int): Int = varintSize(value.toLong())
        fun computeFloatSize(fieldNumber: Int, value: Float): Int = tagSize(fieldNumber) + 4
        fun computeInt32Size(fieldNumber: Int, value: Int): Int = tagSize(fieldNumber) + varintSize(value.toLong())
        fun computeInt32SizeNoTag(value: Int): Int = varintSize(value.toLong())
        fun computeInt64Size(fieldNumber: Int, value: Long): Int = tagSize(fieldNumber) + varintSize(value)
        fun computeInt64SizeNoTag(value: Long): Int = varintSize(value)
        fun computeStringSize(fieldNumber: Int, value: String?): Int {
            val size = value?.toByteArray(Charsets.UTF_8)?.size ?: 0
            return tagSize(fieldNumber) + varintSize(size.toLong()) + size
        }
        fun computeStringSizeNoTag(value: String?): Int {
            val size = value?.toByteArray(Charsets.UTF_8)?.size ?: 0
            return varintSize(size.toLong()) + size
        }
        fun computeBytesSize(fieldNumber: Int, value: ByteArray?): Int {
            val size = value?.size ?: 0
            return tagSize(fieldNumber) + varintSize(size.toLong()) + size
        }
        fun computeBytesSizeNoTag(value: ByteArray?): Int {
            val size = value?.size ?: 0
            return varintSize(size.toLong()) + size
        }
        fun computeMessageSize(fieldNumber: Int, contentSize: Int): Int {
            require(contentSize >= 0) { "protobuf message size 非法" }
            return tagSize(fieldNumber) + varintSize(contentSize.toLong()) + contentSize
        }
        fun computeMessageSizeNoTag(contentSize: Int): Int {
            require(contentSize >= 0) { "protobuf message size 非法" }
            return varintSize(contentSize.toLong()) + contentSize
        }
    fun computeTagSize(fieldNumber: Int): Int = tagSize(fieldNumber)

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
