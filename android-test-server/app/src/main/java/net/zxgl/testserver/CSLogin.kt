package net.zxgl.testserver

/** Direct Kotlin port of ZxProtocol/Messages/CSLogin.cs. */
class CSLogin {
    val messageId: Int = 30101
    private var _snId: String = ""
    var SnId: String
        get() = _snId
        set(value) { _snId = value; hasSnId=true }
    var hasSnId: Boolean = false
        private set

    private var _serverId: String = ""
    var ServerId: String
        get() = _serverId
        set(value) { _serverId = value; hasServerId=true }
    var hasServerId: Boolean = false
        private set

    private var _uid: String = ""
    var Uid: String
        get() = _uid
        set(value) { _uid = value; hasUid=true }
    var hasUid: Boolean = false
        private set

    private var _token: String = ""
    var Token: String
        get() = _token
        set(value) { _token = value; hasToken=true }
    var hasToken: Boolean = false
        private set

    private var _version: String = ""
    var Version: String
        get() = _version
        set(value) { _version = value; hasVersion=true }
    var hasVersion: Boolean = false
        private set

    private var _os: String = ""
    var Os: String
        get() = _os
        set(value) { _os = value; hasOs=true }
    var hasOs: Boolean = false
        private set

    private var _serviceCode: String = ""
    var ServiceCode: String
        get() = _serviceCode
        set(value) { _serviceCode = value; hasServiceCode=true }
    var hasServiceCode: Boolean = false
        private set

    private var _mac: String = ""
    var Mac: String
        get() = _mac
        set(value) { _mac = value; hasMac=true }
    var hasMac: Boolean = false
        private set

    private var _seed: Long = 0L
    var Seed: Long
        get() = _seed
        set(value) { _seed = value; hasSeed=true }
    var hasSeed: Boolean = false
        private set

    private var _deviceId: String = ""
    var DeviceId: String
        get() = _deviceId
        set(value) { _deviceId = value; hasDeviceId=true }
    var hasDeviceId: Boolean = false
        private set

    private var _serviceId: String = ""
    var ServiceId: String
        get() = _serviceId
        set(value) { _serviceId = value; hasServiceId=true }
    var hasServiceId: Boolean = false
        private set

    private var _ip: String = ""
    var Ip: String
        get() = _ip
        set(value) { _ip = value; hasIp=true }
    var hasIp: Boolean = false
        private set

    private var _channelUid: String = ""
    var ChannelUid: String
        get() = _channelUid
        set(value) { _channelUid = value; hasChannelUid=true }
    var hasChannelUid: Boolean = false
        private set

    private var _deviceUuid: String = ""
    var DeviceUuid: String
        get() = _deviceUuid
        set(value) { _deviceUuid = value; hasDeviceUuid=true }
    var hasDeviceUuid: Boolean = false
        private set

    private var _platform: String = ""
    var Platform: String
        get() = _platform
        set(value) { _platform = value; hasPlatform=true }
    var hasPlatform: Boolean = false
        private set

    private var _mediaid: String = ""
    var Mediaid: String
        get() = _mediaid
        set(value) { _mediaid = value; hasMediaid=true }
    var hasMediaid: Boolean = false
        private set

    private var _language: String = ""
    var Language: String
        get() = _language
        set(value) { _language = value; hasLanguage=true }
    var hasLanguage: Boolean = false
        private set

    private var _udid: String = ""
    var Udid: String
        get() = _udid
        set(value) { _udid = value; hasUdid=true }
    var hasUdid: Boolean = false
        private set

    private var _deviceModel: String = ""
    var DeviceModel: String
        get() = _deviceModel
        set(value) { _deviceModel = value; hasDeviceModel=true }
    var hasDeviceModel: Boolean = false
        private set

    private var _deviceSys: String = ""
    var DeviceSys: String
        get() = _deviceSys
        set(value) { _deviceSys = value; hasDeviceSys=true }
    var hasDeviceSys: Boolean = false
        private set

    private var _deviceRam: String = ""
    var DeviceRam: String
        get() = _deviceRam
        set(value) { _deviceRam = value; hasDeviceRam=true }
    var hasDeviceRam: Boolean = false
        private set

    private var _platformOS: Int = 0
    var PlatformOS: Int
        get() = _platformOS
        set(value) { _platformOS = value; hasPlatformOS=true }
    var hasPlatformOS: Boolean = false
        private set

    val isInitialized: Boolean get() = true
    val serializedSize: Int get() = encodedSize()
    fun clearSerializedSize() = Unit

    private fun encodedSize(): Int {
        val writer = ProtoWireRuntime.Writer()
        if (hasSnId) writer.string(1, _snId)
        if (hasServerId) writer.string(2, _serverId)
        if (hasUid) writer.string(3, _uid)
        if (hasToken) writer.string(4, _token)
        if (hasVersion) writer.string(5, _version)
        if (hasOs) writer.string(6, _os)
        if (hasServiceCode) writer.string(7, _serviceCode)
        if (hasMac) writer.string(8, _mac)
        if (hasSeed) writer.int64(9, _seed)
        if (hasDeviceId) writer.string(10, _deviceId)
        if (hasServiceId) writer.string(11, _serviceId)
        if (hasIp) writer.string(12, _ip)
        if (hasChannelUid) writer.string(13, _channelUid)
        if (hasDeviceUuid) writer.string(14, _deviceUuid)
        if (hasPlatform) writer.string(15, _platform)
        if (hasMediaid) writer.string(16, _mediaid)
        if (hasLanguage) writer.string(17, _language)
        if (hasUdid) writer.string(18, _udid)
        if (hasDeviceModel) writer.string(19, _deviceModel)
        if (hasDeviceSys) writer.string(20, _deviceSys)
        if (hasDeviceRam) writer.string(21, _deviceRam)
        if (hasPlatformOS) writer.int32(22, _platformOS)
        return writer.position
    }

    fun toByteArray(): ByteArray {
        check(isInitialized) { "Type:CSLogin has uninitialized fields" }
        val writer = ProtoWireRuntime.Writer()
        if (hasSnId) writer.string(1, _snId)
        if (hasServerId) writer.string(2, _serverId)
        if (hasUid) writer.string(3, _uid)
        if (hasToken) writer.string(4, _token)
        if (hasVersion) writer.string(5, _version)
        if (hasOs) writer.string(6, _os)
        if (hasServiceCode) writer.string(7, _serviceCode)
        if (hasMac) writer.string(8, _mac)
        if (hasSeed) writer.int64(9, _seed)
        if (hasDeviceId) writer.string(10, _deviceId)
        if (hasServiceId) writer.string(11, _serviceId)
        if (hasIp) writer.string(12, _ip)
        if (hasChannelUid) writer.string(13, _channelUid)
        if (hasDeviceUuid) writer.string(14, _deviceUuid)
        if (hasPlatform) writer.string(15, _platform)
        if (hasMediaid) writer.string(16, _mediaid)
        if (hasLanguage) writer.string(17, _language)
        if (hasUdid) writer.string(18, _udid)
        if (hasDeviceModel) writer.string(19, _deviceModel)
        if (hasDeviceSys) writer.string(20, _deviceSys)
        if (hasDeviceRam) writer.string(21, _deviceRam)
        if (hasPlatformOS) writer.int32(22, _platformOS)
        return writer.toByteArray()
    }

    fun reset() {
        hasSnId=false
        hasServerId=false
        hasUid=false
        hasToken=false
        hasVersion=false
        hasOs=false
        hasServiceCode=false
        hasMac=false
        hasSeed=false
        hasDeviceId=false
        hasServiceId=false
        hasIp=false
        hasChannelUid=false
        hasDeviceUuid=false
        hasPlatform=false
        hasMediaid=false
        hasLanguage=false
        hasUdid=false
        hasDeviceModel=false
        hasDeviceSys=false
        hasDeviceRam=false
        hasPlatformOS=false
    }

    internal fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) {
            when (val tag = reader.readTag() ?: return) {
                10L -> { _snId = reader.readString(); hasSnId=true }
                18L -> { _serverId = reader.readString(); hasServerId=true }
                26L -> { _uid = reader.readString(); hasUid=true }
                34L -> { _token = reader.readString(); hasToken=true }
                42L -> { _version = reader.readString(); hasVersion=true }
                50L -> { _os = reader.readString(); hasOs=true }
                58L -> { _serviceCode = reader.readString(); hasServiceCode=true }
                66L -> { _mac = reader.readString(); hasMac=true }
                72L -> { _seed = reader.readInt64(); hasSeed=true }
                82L -> { _deviceId = reader.readString(); hasDeviceId=true }
                90L -> { _serviceId = reader.readString(); hasServiceId=true }
                98L -> { _ip = reader.readString(); hasIp=true }
                106L -> { _channelUid = reader.readString(); hasChannelUid=true }
                114L -> { _deviceUuid = reader.readString(); hasDeviceUuid=true }
                122L -> { _platform = reader.readString(); hasPlatform=true }
                130L -> { _mediaid = reader.readString(); hasMediaid=true }
                138L -> { _language = reader.readString(); hasLanguage=true }
                146L -> { _udid = reader.readString(); hasUdid=true }
                154L -> { _deviceModel = reader.readString(); hasDeviceModel=true }
                162L -> { _deviceSys = reader.readString(); hasDeviceSys=true }
                170L -> { _deviceRam = reader.readString(); hasDeviceRam=true }
                176L -> { _platformOS = reader.readInt32(); hasPlatformOS=true }
                else -> { /* C# source switch has no default: consume tag only. */ }
            }
        }
    }

    companion object {
        fun parseFrom(bytes: ByteArray): CSLogin =
            CSLogin().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
