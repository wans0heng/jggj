package net.zxgl.testserver

/** Direct Kotlin port of ZxProtocol/Messages/CSCharacterLogin.cs. */
class CSCharacterLogin {
    val messageId: Int = 30207
    private var _id: Long = 0L
    var Id: Long
        get() = _id
        set(value) { _id = value; hasId=true }
    var hasId: Boolean = false
        private set

    val isInitialized: Boolean get() = required.all { when(it) { "Id" -> hasId; else -> true } }
    val serializedSize: Int get() = encodedSize()
    fun clearSerializedSize() = Unit

    private fun encodedSize(): Int {
        val writer = ProtoWireRuntime.Writer()
        if (hasId) writer.int64(1, _id)
        return writer.position
    }

    fun toByteArray(): ByteArray {
        check(isInitialized) { "Type:CSCharacterLogin has uninitialized fields" }
        val writer = ProtoWireRuntime.Writer()
        if (hasId) writer.int64(1, _id)
        return writer.toByteArray()
    }

    fun reset() {
        hasId=false
    }

    fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) {
            when (val tag = reader.readTag() ?: return) {
                8 -> { _id = reader.readInt64(); hasId=true }
                else -> { /* C# source switch has no default: consume tag only. */ }
            }
        }
    }

    companion object {
        fun parseFrom(bytes: ByteArray): CSCharacterLogin =
            CSCharacterLogin().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
