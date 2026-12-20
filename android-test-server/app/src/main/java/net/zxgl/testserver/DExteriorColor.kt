package net.zxgl.testserver

/** Port of DExteriorColor in ZxProtocol/AotDataTypes.cs. */
class DExteriorColor {
    private var posValue = 0
    private var colorUseValue = 0
    private var colorSnsValue: MutableList<Int>? = null
    var hasPos = false
        private set
    var hasColorUse = false
        private set

    var Pos: Int
        get() = posValue
        set(value) { posValue = value; hasPos = true }
    var ColorUse: Int
        get() = colorUseValue
        set(value) { colorUseValue = value; hasColorUse = true }
    var ColorSnsList: MutableList<Int>?
        get() = colorSnsValue
        set(value) { colorSnsValue = value }

    val isInitialized: Boolean get() = true
    val serializedSize: Int get() = encodedSize()

    private fun encodedSize(): Int {
        val w = ProtoWireRuntime.Writer()
        if (hasPos) w.int32(1, posValue)
        colorSnsValue?.forEach { w.int32(2, it) }
        if (hasColorUse) w.int32(3, colorUseValue)
        return w.position
    }

    fun toByteArray(): ByteArray {
        val w = ProtoWireRuntime.Writer()
        if (hasPos) w.int32(1, posValue)
        colorSnsValue?.forEach { w.int32(2, it) }
        if (hasColorUse) w.int32(3, colorUseValue)
        return w.toByteArray()
    }

    internal fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) {
            when (reader.readTag() ?: return) {
                8L -> { posValue = reader.readInt32(); hasPos = true }
                16L -> { if (colorSnsValue == null) colorSnsValue = mutableListOf(); colorSnsValue!!.add(reader.readInt32()) }
                24L -> { colorUseValue = reader.readInt32(); hasColorUse = true }
                else -> { /* Source switch has no default: consume only the tag. */ }
            }
        }
    }

    fun clearSerializedSize() = Unit

    fun reset() {
        hasPos = false; posValue = 0
        colorSnsValue = null
        hasColorUse = false; colorUseValue = 0
    }

    companion object {
        fun parseFrom(bytes: ByteArray) = DExteriorColor().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
