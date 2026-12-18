package net.zxgl.testserver

/** Port of ZxProtocol/Messages/DCharacterDiy.cs. */
class DCharacterDiy {
    private var diyDataValue = ""
    var hasDiyData = false
        private set
    var DiyData: String
        get() = diyDataValue
        set(value) { diyDataValue = value; hasDiyData = true }
    val isInitialized: Boolean get() = true
    val serializedSize: Int get() = encodedSize()
    private fun encodedSize(): Int = ProtoWireRuntime.Writer().also { if (hasDiyData) it.string(1, diyDataValue) }.position
    fun toByteArray() = ProtoWireRuntime.Writer().also { if (hasDiyData) it.string(1, diyDataValue) }.toByteArray()
    internal fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) when (reader.readTag() ?: return) {
            10L -> { diyDataValue = reader.readString(); hasDiyData = true }
            else -> { /* Source switch has no default: consume only the tag. */ }
        }
    }
    fun clearSerializedSize() = Unit
    fun reset() { hasDiyData = false }
    companion object {
        fun parseFrom(bytes: ByteArray) = DCharacterDiy().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
