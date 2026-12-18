package net.zxgl.testserver

/**
 * Kotlin conversion of ZxProtocol/Messages/DTransactionRecord.cs.
 *
 * The C# source declares no IMessage/MessageID registration: this is a nested
 * data object, not an independently dispatchable TCP message.
 */
internal class DTransactionRecord {
    var type: Int = 0
        private set
    var hasType: Boolean = false
        private set
    var timestamp: Int = 0
        private set
    var hasTimestamp: Boolean = false
        private set
    var item: ProtoByteString = ProtoByteString.Empty
        private set
    var hasItem: Boolean = false
        private set
    var num: Int = 0
        private set
    var hasNum: Boolean = false
        private set
    var price: Int = 0
        private set
    var hasPrice: Boolean = false
        private set

    val isInitialized: Boolean get() = true

    fun setType(value: Int) { type = value; hasType = true }
    fun setTimestamp(value: Int) { timestamp = value; hasTimestamp = true }
    fun setItem(value: ProtoByteString) { item = value; hasItem = true }
    fun setNum(value: Int) { num = value; hasNum = true }
    fun setPrice(value: Int) { price = value; hasPrice = true }

    /**
     * C# Reset() invalidates its memoized size and clears only presence flags.
     * This port recomputes serializedSize, so there is no cache to invalidate;
     * backing field values deliberately remain unchanged.
     */
    fun reset() {
        hasType = false
        hasTimestamp = false
        hasItem = false
        hasNum = false
        hasPrice = false
    }

    fun clearSerializedSize() {
        // serializedSize is calculated on demand; no memoized value exists.
    }

    /** Exact C# WriteTo order and protobuf wire types. */
    fun writeTo(output: ProtoWireRuntime.Writer) {
        if (hasType) output.int32(1, type)
        if (hasTimestamp) output.int32(2, timestamp)
        if (hasItem) output.byteString(3, item)
        if (hasNum) output.int32(4, num)
        if (hasPrice) output.int32(5, price)
    }

    /**
     * Mirrors the source switch over exact tags (8, 16, 26, 32, 40).
     * The source CodedInputStream does not skip unknown fields: the switch has
     * no default branch, so an unrecognized tag is consumed and ignored.
     */
    fun mergeFrom(input: ProtoWireRuntime.Reader) {
        while (true) {
            val tag = input.readTag() ?: break
            when (tag) {
                8L -> setType(input.readInt32())
                16L -> setTimestamp(input.readInt32())
                26L -> setItem(input.readByteString())
                32L -> setNum(input.readInt32())
                40L -> setPrice(input.readInt32())
                else -> Unit
            }
        }
    }

    /** Recomputed on access; equivalent serialized result without stale cache. */
    val serializedSize: Int
        get() {
            var size = 0
            if (hasType) size += ProtoWireRuntime.computeInt32Size(1, type)
            if (hasTimestamp) size += ProtoWireRuntime.computeInt32Size(2, timestamp)
            if (hasItem) size += ProtoWireRuntime.computeBytesSize(3, item.toByteArray())
            if (hasNum) size += ProtoWireRuntime.computeInt32Size(4, num)
            if (hasPrice) size += ProtoWireRuntime.computeInt32Size(5, price)
            return size
        }

    companion object {
        fun parseFrom(bytes: ByteArray): DTransactionRecord = DTransactionRecord().also {
            it.mergeFrom(ProtoWireRuntime.Reader(bytes))
        }
    }
}
