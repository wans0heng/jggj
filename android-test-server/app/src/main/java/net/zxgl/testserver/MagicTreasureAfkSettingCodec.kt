package net.zxgl.testserver

/**
 * Wire-compatible codec for GOEGame.Message.DAfkSetting.
 *
 * Field numbers and element signatures are taken from the client ScriptLib audit:
 * 1 repeated int32, 2 int32 enum, 3/4 repeated string, 5 repeated int32,
 * 6 optional bool with explicit presence, 7 repeated int64.
 */
internal data class MagicTreasureAfkSetting(
    val targetSelectList: List<Int> = emptyList(),
    val pickUpType: Int = 0,
    val pickUpFilterList: List<String> = emptyList(),
    val notPickUpFilterList: List<String> = emptyList(),
    val magicIntervalList: List<Int> = emptyList(),
    val hasNotUseMagic: Boolean = false,
    val notUseMagic: Boolean = false,
    val itemSetList: List<Long> = emptyList()
)

internal object MagicTreasureAfkSettingCodec {
    fun decode(bytes: ByteArray): MagicTreasureAfkSetting {
        val target = mutableListOf<Int>()
        val pickUp = mutableListOf<String>()
        val notPickUp = mutableListOf<String>()
        val intervals = mutableListOf<Int>()
        val itemSet = mutableListOf<Long>()
        var pickUpType = 0
        var hasNotUseMagic = false
        var notUseMagic = false
        var p = 0

        while (p < bytes.size) {
            val (tag, afterTag) = readVarint(bytes, p)
            p = afterTag
            require(tag != 0L && tag <= 0xffff_ffffL) { "Invalid protobuf tag" }
            val field = (tag ushr 3).toInt()
            val wire = (tag and 7L).toInt()
            require(field in 1..0x1fff_ffff) { "Invalid protobuf field number $field" }
            when (field) {
                1 -> readInt32Repeated(bytes, wire, field, { value -> target += value }, { p = it }, p)
                2 -> {
                    require(wire == 0) { "DAfkSetting field 2 must use varint wire type" }
                    val (value, end) = readVarint(bytes, p); p = end
                    pickUpType = value.toInt()
                }
                3, 4 -> {
                    require(wire == 2) { "DAfkSetting field $field must use length-delimited wire type" }
                    val (length, end) = readVarint(bytes, p); p = end
                    require(length >= 0 && length <= (bytes.size - p).toLong()) { "Invalid string length" }
                    val value = String(bytes, p, length.toInt(), Charsets.UTF_8)
                    p += length.toInt()
                    if (field == 3) pickUp += value else notPickUp += value
                }
                5 -> readInt32Repeated(bytes, wire, field, { value -> intervals += value }, { p = it }, p)
                6 -> {
                    require(wire == 0) { "DAfkSetting field 6 must use varint wire type" }
                    val (value, end) = readVarint(bytes, p); p = end
                    hasNotUseMagic = true
                    notUseMagic = value != 0L
                }
                7 -> readInt64Repeated(bytes, wire, { value -> itemSet += value }, { p = it }, p)
                else -> p = skipUnknown(bytes, wire, p)
            }
        }
        return MagicTreasureAfkSetting(target, pickUpType, pickUp, notPickUp, intervals,
            hasNotUseMagic, notUseMagic, itemSet)
    }

    fun encode(value: MagicTreasureAfkSetting): ByteArray {
        val out = ProtoWriter()
        out.packedInt32(1, value.targetSelectList)
        if (value.pickUpType != 0) out.int32(2, value.pickUpType)
        value.pickUpFilterList.forEach { out.string(3, it) }
        value.notPickUpFilterList.forEach { out.string(4, it) }
        out.packedInt32(5, value.magicIntervalList)
        if (value.hasNotUseMagic) out.bool(6, value.notUseMagic)
        out.packedInt64(7, value.itemSetList)
        return out.toByteArray()
    }

    private fun readInt32Repeated(
        bytes: ByteArray, wire: Int, field: Int, add: (Int) -> Unit, setPosition: (Int) -> Unit, start: Int
    ) {
        var p = start
        when (wire) {
            0 -> { val (v, end) = readVarint(bytes, p); add(v.toInt()); p = end }
            2 -> {
                val (length, end) = readVarint(bytes, p); p = end
                require(length >= 0 && length <= (bytes.size - p).toLong()) { "Invalid packed field $field length" }
                val limit = p + length.toInt()
                while (p < limit) { val (v, next) = readVarint(bytes, p); require(next <= limit); add(v.toInt()); p = next }
                require(p == limit) { "Malformed packed field $field" }
            }
            else -> throw IllegalArgumentException("DAfkSetting field $field has invalid wire type $wire")
        }
        setPosition(p)
    }

    private fun readInt64Repeated(
        bytes: ByteArray, wire: Int, add: (Long) -> Unit, setPosition: (Int) -> Unit, start: Int
    ) {
        var p = start
        when (wire) {
            0 -> { val (v, end) = readVarint(bytes, p); add(v); p = end }
            2 -> {
                val (length, end) = readVarint(bytes, p); p = end
                require(length >= 0 && length <= (bytes.size - p).toLong()) { "Invalid packed field 7 length" }
                val limit = p + length.toInt()
                while (p < limit) { val (v, next) = readVarint(bytes, p); require(next <= limit); add(v); p = next }
                require(p == limit) { "Malformed packed field 7" }
            }
            else -> throw IllegalArgumentException("DAfkSetting field 7 has invalid wire type $wire")
        }
        setPosition(p)
    }

    private fun skipUnknown(bytes: ByteArray, wire: Int, start: Int): Int {
        var p = start
        when (wire) {
            0 -> p = readVarint(bytes, p).second
            1 -> p += 8
            2 -> {
                val (length, end) = readVarint(bytes, p); p = end
                require(length >= 0 && length <= (bytes.size - p).toLong()) { "Invalid unknown field length" }
                p += length.toInt()
            }
            5 -> p += 4
            else -> throw IllegalArgumentException("Unsupported protobuf wire type $wire")
        }
        require(p <= bytes.size) { "Truncated protobuf field" }
        return p
    }

    private fun readVarint(bytes: ByteArray, start: Int): Pair<Long, Int> {
        var result = 0L
        var shift = 0
        var p = start
        while (p < bytes.size && shift < 64) {
            val b = bytes[p++].toInt() and 0xff
            // A 64-bit protobuf varint may use at most one payload bit in byte ten.
            if (shift == 63 && (b and 0x7e) != 0) {
                throw IllegalArgumentException("Protobuf varint exceeds 64 bits")
            }
            result = result or ((b and 0x7f).toLong() shl shift)
            if (b and 0x80 == 0) return result to p
            shift += 7
        }
        throw IllegalArgumentException("Malformed protobuf varint")
    }

    private class ProtoWriter {
        private val out = java.io.ByteArrayOutputStream()
        private fun varint(input: Long) {
            var value = input
            while (value and -128L != 0L) { out.write(((value and 0x7fL) or 0x80L).toInt()); value = value ushr 7 }
            out.write(value.toInt())
        }
        private fun tag(field: Int, wire: Int) = varint(((field shl 3) or wire).toLong())
        fun int32(field: Int, value: Int) { tag(field, 0); varint(value.toLong()) }
        fun bool(field: Int, value: Boolean) { tag(field, 0); varint(if (value) 1 else 0) }
        fun string(field: Int, value: String) {
            val bytes = value.toByteArray(Charsets.UTF_8)
            tag(field, 2); varint(bytes.size.toLong()); out.write(bytes)
        }
        fun packedInt32(field: Int, values: List<Int>) {
            if (values.isEmpty()) return
            val packed = ProtoWriter()
            values.forEach { packed.rawVarint(it.toLong()) }
            val bytes = packed.toByteArray()
            tag(field, 2); varint(bytes.size.toLong()); out.write(bytes)
        }
        fun packedInt64(field: Int, values: List<Long>) {
            if (values.isEmpty()) return
            val packed = ProtoWriter()
            values.forEach { packed.rawVarint(it) }
            val bytes = packed.toByteArray()
            tag(field, 2); varint(bytes.size.toLong()); out.write(bytes)
        }
        private fun rawVarint(value: Long) = varint(value)
        fun toByteArray(): ByteArray = out.toByteArray()
    }
}
