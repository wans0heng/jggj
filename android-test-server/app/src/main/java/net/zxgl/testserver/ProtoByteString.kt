package net.zxgl.testserver

/**
 * Immutable byte string adapted from ZxProtocol/ProtoRuntime/ByteString.cs.
 * Input and output arrays are defensively copied to preserve immutability.
 */
internal class ProtoByteString private constructor(private val bytes: ByteArray) {
    val length: Int get() = bytes.size
    val isEmpty: Boolean get() = bytes.isEmpty()

    operator fun get(index: Int): Byte = bytes[index]

    fun toByteArray(): ByteArray = bytes.copyOf()

    override fun equals(other: Any?): Boolean =
        other is ProtoByteString && bytes.contentEquals(other.bytes)

    override fun hashCode(): Int {
        var hash = 17
        for (byte in bytes) hash = hash * 31 + (byte.toInt() and 0xff)
        return hash
    }

    companion object {
        val Empty: ProtoByteString = ProtoByteString(ByteArray(0))

        fun copyFrom(source: ByteArray?): ProtoByteString {
            if (source == null || source.isEmpty()) return Empty
            return ProtoByteString(source.copyOf())
        }

        fun copyFrom(source: ByteArray?, offset: Int, count: Int): ProtoByteString {
            if (source == null || count <= 0) return Empty
            require(offset >= 0 && offset <= source.size - count) { "byte string source range 非法" }
            return ProtoByteString(source.copyOfRange(offset, offset + count))
        }
    }
}
