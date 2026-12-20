package net.zxgl.testserver

/** Port of DIntKeyIntValue in ZxProtocol/AotDataTypes.cs. */
class DIntKeyIntValue {
    private var keyValue = 0
    private var valueValue = 0
    var hasKey = false
        private set
    var hasValue = false
        private set

    var Key: Int
        get() = keyValue
        set(value) { keyValue = value; hasKey = true }
    var Value: Int
        get() = valueValue
        set(value) { valueValue = value; hasValue = true }

    val isInitialized: Boolean get() = true
    val serializedSize: Int get() = encodedSize()

    private fun encodedSize(): Int {
        val w = ProtoWireRuntime.Writer()
        if (hasKey) w.int32(1, keyValue)
        if (hasValue) w.int32(2, valueValue)
        return w.position
    }

    fun toByteArray(): ByteArray {
        val w = ProtoWireRuntime.Writer()
        if (hasKey) w.int32(1, keyValue)
        if (hasValue) w.int32(2, valueValue)
        return w.toByteArray()
    }

    internal fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) {
            when (reader.readTag() ?: return) {
                8L -> { keyValue = reader.readInt32(); hasKey = true }
                16L -> { valueValue = reader.readInt32(); hasValue = true }
                else -> { /* Source switch has no default: consume only the tag. */ }
            }
        }
    }

    fun clearSerializedSize() = Unit

    /** Source AOT implementation resets both presence and backing values. */
    fun reset() {
        hasKey = false; keyValue = 0
        hasValue = false; valueValue = 0
    }

    companion object {
        fun parseFrom(bytes: ByteArray) = DIntKeyIntValue().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
