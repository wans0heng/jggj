package net.zxgl.testserver

/** Port of ZxProtocol/Messages/DDressSelect.cs. */
class DDressSelect {
    private var avatarValue = 0
    private var avatarFrameValue = 0
    private var chatFrameValue = 0
    var hasAvatar = false
        private set
    var hasAvatarFrame = false
        private set
    var hasChatFrame = false
        private set
    var Avatar: Int
        get() = avatarValue
        set(value) { avatarValue = value; hasAvatar = true }
    var AvatarFrame: Int
        get() = avatarFrameValue
        set(value) { avatarFrameValue = value; hasAvatarFrame = true }
    var ChatFrame: Int
        get() = chatFrameValue
        set(value) { chatFrameValue = value; hasChatFrame = true }
    val isInitialized: Boolean get() = true
    val serializedSize: Int get() = encodedSize()
    private fun encodedSize() = ProtoWireRuntime.Writer().also {
        if (hasAvatar) it.int32(1, avatarValue)
        if (hasAvatarFrame) it.int32(2, avatarFrameValue)
        if (hasChatFrame) it.int32(3, chatFrameValue)
    }.position
    fun toByteArray() = ProtoWireRuntime.Writer().also {
        if (hasAvatar) it.int32(1, avatarValue)
        if (hasAvatarFrame) it.int32(2, avatarFrameValue)
        if (hasChatFrame) it.int32(3, chatFrameValue)
    }.toByteArray()
    internal fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) when (reader.readTag() ?: return) {
            8L -> { avatarValue = reader.readInt32(); hasAvatar = true }
            16L -> { avatarFrameValue = reader.readInt32(); hasAvatarFrame = true }
            24L -> { chatFrameValue = reader.readInt32(); hasChatFrame = true }
            else -> { /* Source switch has no default: consume only the tag. */ }
        }
    }
    fun clearSerializedSize() = Unit
    fun reset() { hasAvatar = false; hasAvatarFrame = false; hasChatFrame = false }
    companion object {
        fun parseFrom(bytes: ByteArray) = DDressSelect().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
