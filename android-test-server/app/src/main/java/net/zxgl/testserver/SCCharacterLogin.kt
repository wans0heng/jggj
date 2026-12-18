package net.zxgl.testserver

/** Direct Kotlin port of ZxProtocol/Messages/SCCharacterLogin.cs. */
class SCCharacterLogin {
    val messageId: Int = 30208
    private var _result: Int = 0
    var Result: Int
        get() = _result
        set(value) { _result = value; hasResult=true }
    var hasResult: Boolean = false
        private set

    private var _banEndTime: Long = 0L
    var BanEndTime: Long
        get() = _banEndTime
        set(value) { _banEndTime = value; hasBanEndTime=true }
    var hasBanEndTime: Boolean = false
        private set

    private var _serverTimeZone: Int = 0
    var ServerTimeZone: Int
        get() = _serverTimeZone
        set(value) { _serverTimeZone = value; hasServerTimeZone=true }
    var hasServerTimeZone: Boolean = false
        private set

    val isInitialized: Boolean get() = required.all { when(it) { "Result" -> hasResult; else -> true } }
    val serializedSize: Int get() = encodedSize()
    fun clearSerializedSize() = Unit

    private fun encodedSize(): Int {
        val writer = ProtoWireRuntime.Writer()
        if (hasResult) writer.int32(1, _result)
        if (hasBanEndTime) writer.int64(2, _banEndTime)
        if (hasServerTimeZone) writer.int32(3, _serverTimeZone)
        return writer.position
    }

    fun toByteArray(): ByteArray {
        check(isInitialized) { "Type:SCCharacterLogin has uninitialized fields" }
        val writer = ProtoWireRuntime.Writer()
        if (hasResult) writer.int32(1, _result)
        if (hasBanEndTime) writer.int64(2, _banEndTime)
        if (hasServerTimeZone) writer.int32(3, _serverTimeZone)
        return writer.toByteArray()
    }

    fun reset() {
        hasResult=false
        hasBanEndTime=false
        hasServerTimeZone=false
    }

    fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) {
            when (val tag = reader.readTag() ?: return) {
                8 -> { _result = reader.readInt32(); hasResult=true }
                16 -> { _banEndTime = reader.readInt64(); hasBanEndTime=true }
                24 -> { _serverTimeZone = reader.readInt32(); hasServerTimeZone=true }
                else -> { /* C# source switch has no default: consume tag only. */ }
            }
        }
    }

    companion object {
        fun parseFrom(bytes: ByteArray): SCCharacterLogin =
            SCCharacterLogin().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
