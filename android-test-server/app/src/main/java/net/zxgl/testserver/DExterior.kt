package net.zxgl.testserver

/** Port of DExterior in ZxProtocol/AotDataTypes.cs. */
class DExterior {
    private var snValue = 0
    private var wearValue = false
    private var expiredTimeValue = 0L
    private var awardLevelValue = 0
    private var redPointValue = false
    private var colorDataValue: MutableList<DExteriorColor>? = null
    var hasSn = false
        private set
    var hasWear = false
        private set
    var hasExpiredTime = false
        private set
    var hasAwardLevel = false
        private set
    var hasRedPoint = false
        private set

    var Sn: Int
        get() = snValue
        set(value) { snValue = value; hasSn = true }
    var Wear: Boolean
        get() = wearValue
        set(value) { wearValue = value; hasWear = true }
    var ExpiredTime: Long
        get() = expiredTimeValue
        set(value) { expiredTimeValue = value; hasExpiredTime = true }
    var AwardLevel: Int
        get() = awardLevelValue
        set(value) { awardLevelValue = value; hasAwardLevel = true }
    var RedPoint: Boolean
        get() = redPointValue
        set(value) { redPointValue = value; hasRedPoint = true }
    var ColorDataList: MutableList<DExteriorColor>?
        get() = colorDataValue
        set(value) { colorDataValue = value }

    val isInitialized: Boolean get() = true
    val serializedSize: Int get() = encodedSize()

    private fun encodedSize(): Int {
        val w = ProtoWireRuntime.Writer()
        if (hasSn) w.int32(1, snValue)
        if (hasWear) w.bool(2, wearValue)
        if (hasExpiredTime) w.int64(3, expiredTimeValue)
        colorDataValue?.forEach { w.messageHeader(4, it.serializedSize); w.raw(it.toByteArray()) }
        if (hasAwardLevel) w.int32(5, awardLevelValue)
        if (hasRedPoint) w.bool(6, redPointValue)
        return w.position
    }

    fun toByteArray(): ByteArray {
        val w = ProtoWireRuntime.Writer()
        if (hasSn) w.int32(1, snValue)
        if (hasWear) w.bool(2, wearValue)
        if (hasExpiredTime) w.int64(3, expiredTimeValue)
        colorDataValue?.forEach { w.messageHeader(4, it.serializedSize); w.raw(it.toByteArray()) }
        if (hasAwardLevel) w.int32(5, awardLevelValue)
        if (hasRedPoint) w.bool(6, redPointValue)
        return w.toByteArray()
    }

    internal fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) {
            when (reader.readTag() ?: return) {
                8L -> { snValue = reader.readInt32(); hasSn = true }
                16L -> { wearValue = reader.readBool(); hasWear = true }
                24L -> { expiredTimeValue = reader.readInt64(); hasExpiredTime = true }
                34L -> {
                    if (colorDataValue == null) colorDataValue = mutableListOf()
                    val length = reader.readRawVarint32().toInt()
                    val old = reader.pushLimit(length)
                    val item = DExteriorColor()
                    item.mergeFrom(reader)
                    reader.popLimit(old)
                    colorDataValue!!.add(item)
                }
                40L -> { awardLevelValue = reader.readInt32(); hasAwardLevel = true }
                48L -> { redPointValue = reader.readBool(); hasRedPoint = true }
                else -> { /* Source switch has no default: consume only the tag. */ }
            }
        }
    }

    fun clearSerializedSize() { colorDataValue?.forEach { it.clearSerializedSize() } }

    fun reset() {
        hasSn = false; snValue = 0
        hasWear = false; wearValue = false
        hasExpiredTime = false; expiredTimeValue = 0L
        colorDataValue = null
        hasAwardLevel = false; awardLevelValue = 0
        hasRedPoint = false; redPointValue = false
    }

    companion object {
        fun parseFrom(bytes: ByteArray) = DExterior().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
