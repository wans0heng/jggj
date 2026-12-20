package net.zxgl.testserver

/** Kotlin conversion of ZxProtocol/Messages/DPassenger.cs (nested IMessage). */
internal class DPassenger {
    var index: Int = 0
        private set
    var hasIndex: Boolean = false
        private set
    var humanData: ProtoByteString = ProtoByteString.Empty
        private set
    var hasHumanData: Boolean = false
        private set

    val isInitialized: Boolean get() = true

    fun setIndex(value: Int) { index = value; hasIndex = true }
    fun setHumanData(value: ProtoByteString) { humanData = value; hasHumanData = true }

    // C# Reset clears presence/cache but retains backing values.
    fun reset() {
        hasIndex = false
        hasHumanData = false
    }

    fun writeTo(output: ProtoWireRuntime.Writer) {
        if (hasIndex) output.int32(1, index)
        if (hasHumanData) output.byteString(2, humanData)
    }

    fun mergeFrom(input: ProtoWireRuntime.Reader) {
        while (true) {
            val tag = input.readTag() ?: break
            when (tag) {
                8L -> setIndex(input.readInt32())
                18L -> setHumanData(input.readByteString())
                // Source C# switch has no default: only the tag is consumed.
                else -> Unit
            }
        }
    }

    val serializedSize: Int
        get() {
            var size = 0
            if (hasIndex) size += ProtoWireRuntime.computeInt32Size(1, index)
            if (hasHumanData) size += ProtoWireRuntime.computeBytesSize(2, humanData.toByteArray())
            return size
        }

    fun clearSerializedSize() { /* size is recomputed on access */ }

    companion object {
        fun parseFrom(bytes: ByteArray): DPassenger = DPassenger().also {
            it.mergeFrom(ProtoWireRuntime.Reader(bytes))
        }
    }
}
