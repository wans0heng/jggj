package net.zxgl.testserver

/** Direct Kotlin port of ZxProtocol/Messages/CSCharacterQuery.cs. */
class CSCharacterQuery {
    val messageId: Int = 30201


    val isInitialized: Boolean get() = true
    val serializedSize: Int get() = encodedSize()
    fun clearSerializedSize() = Unit

    private fun encodedSize(): Int {
        val writer = ProtoWireRuntime.Writer()
        return writer.position
    }

    fun toByteArray(): ByteArray {
        check(isInitialized) { "Type:CSCharacterQuery has uninitialized fields" }
        val writer = ProtoWireRuntime.Writer()

        return writer.toByteArray()
    }

    fun reset() {

    }

    internal fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) {
            when (val tag = reader.readTag() ?: return) {

                else -> { /* C# source switch has no default: consume tag only. */ }
            }
        }
    }

    companion object {
        fun parseFrom(bytes: ByteArray): CSCharacterQuery =
            CSCharacterQuery().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
