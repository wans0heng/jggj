package net.zxgl.testserver

/** Port of ZxProtocol/Messages/DExteriorPrioriry.cs (source spelling retained). */
class DExteriorPrioriry {
    private var posValue = 0
    private var priorityValue = 0
    var hasPos = false
        private set
    var hasPriority = false
        private set
    var Pos: Int
        get() = posValue
        set(value) { posValue = value; hasPos = true }
    var Priority: Int
        get() = priorityValue
        set(value) { priorityValue = value; hasPriority = true }
    val isInitialized: Boolean get() = true
    val serializedSize: Int get() = encodedSize()
    private fun encodedSize() = ProtoWireRuntime.Writer().also {
        if (hasPos) it.int32(1, posValue)
        if (hasPriority) it.int32(2, priorityValue)
    }.position
    fun toByteArray() = ProtoWireRuntime.Writer().also {
        if (hasPos) it.int32(1, posValue)
        if (hasPriority) it.int32(2, priorityValue)
    }.toByteArray()
    internal fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) when (reader.readTag() ?: return) {
            8L -> { posValue = reader.readInt32(); hasPos = true }
            16L -> { priorityValue = reader.readInt32(); hasPriority = true }
            else -> { /* Source switch has no default: consume only the tag. */ }
        }
    }
    fun clearSerializedSize() = Unit
    fun reset() { hasPos = false; hasPriority = false }
    companion object {
        fun parseFrom(bytes: ByteArray) = DExteriorPrioriry().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
