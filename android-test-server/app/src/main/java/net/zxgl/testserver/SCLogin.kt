package net.zxgl.testserver

/** Direct Kotlin port of ZxProtocol/Messages/SCLogin.cs. */
class SCLogin {
    val messageId: Int = 30102
    private var _resultCode: Int = 0
    var ResultCode: Int
        get() = _resultCode
        set(value) { _resultCode = value; hasResultCode=true }
    var hasResultCode: Boolean = false
        private set

    private var _resultReason: String = ""
    var ResultReason: String
        get() = _resultReason
        set(value) { _resultReason = value; hasResultReason=true }
    var hasResultReason: Boolean = false
        private set

    private var _banEndTime: Long = 0L
    var BanEndTime: Long
        get() = _banEndTime
        set(value) { _banEndTime = value; hasBanEndTime=true }
    var hasBanEndTime: Boolean = false
        private set

    private var _serverTime: Long = 0L
    var ServerTime: Long
        get() = _serverTime
        set(value) { _serverTime = value; hasServerTime=true }
    var hasServerTime: Boolean = false
        private set

    private var _timeZone: Int = 0
    var TimeZone: Int
        get() = _timeZone
        set(value) { _timeZone = value; hasTimeZone=true }
    var hasTimeZone: Boolean = false
        private set

    val isInitialized: Boolean get() = true
    val serializedSize: Int get() = encodedSize()
    fun clearSerializedSize() = Unit

    private fun encodedSize(): Int {
        val writer = ProtoWireRuntime.Writer()
        if (hasResultCode) writer.int32(1, _resultCode)
        if (hasResultReason) writer.string(2, _resultReason)
        if (hasBanEndTime) writer.int64(3, _banEndTime)
        if (hasServerTime) writer.int64(4, _serverTime)
        if (hasTimeZone) writer.int32(5, _timeZone)
        return writer.position
    }

    fun toByteArray(): ByteArray {
        check(isInitialized) { "Type:SCLogin has uninitialized fields" }
        val writer = ProtoWireRuntime.Writer()
        if (hasResultCode) writer.int32(1, _resultCode)
        if (hasResultReason) writer.string(2, _resultReason)
        if (hasBanEndTime) writer.int64(3, _banEndTime)
        if (hasServerTime) writer.int64(4, _serverTime)
        if (hasTimeZone) writer.int32(5, _timeZone)
        return writer.toByteArray()
    }

    fun reset() {
        hasResultCode=false
        hasResultReason=false
        hasBanEndTime=false
        hasServerTime=false
        hasTimeZone=false
    }

    internal fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) {
            when (val tag = reader.readTag() ?: return) {
                8L -> { _resultCode = reader.readInt32(); hasResultCode=true }
                18L -> { _resultReason = reader.readString(); hasResultReason=true }
                24L -> { _banEndTime = reader.readInt64(); hasBanEndTime=true }
                32L -> { _serverTime = reader.readInt64(); hasServerTime=true }
                40L -> { _timeZone = reader.readInt32(); hasTimeZone=true }
                else -> { /* C# source switch has no default: consume tag only. */ }
            }
        }
    }

    companion object {
        fun parseFrom(bytes: ByteArray): SCLogin =
            SCLogin().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
