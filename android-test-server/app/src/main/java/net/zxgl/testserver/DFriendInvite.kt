package net.zxgl.testserver

/**
 * Kotlin conversion of ZxProtocol/Messages/DFriendInvite.cs.
 * This is a nested data object (the C# source declares no MessageID).
 */
internal class DFriendInvite {
    var icon: ProtoByteString = ProtoByteString.Empty
        private set
    var hasIcon: Boolean = false
        private set
    var roleName: String = ""
        private set
    var hasRoleName: Boolean = false
        private set
    var roleId: Long = 0L
        private set
    var hasRoleId: Boolean = false
        private set
    var serverName: String = ""
        private set
    var hasServerName: Boolean = false
        private set
    var unionName: String = ""
        private set
    var hasUnionName: Boolean = false
        private set
    var power: Long = 0L
        private set
    var hasPower: Boolean = false
        private set
    var bindTime: Int = 0
        private set
    var hasBindTime: Boolean = false
        private set

    val isInitialized: Boolean get() = true

    fun setIcon(value: ProtoByteString) { icon = value; hasIcon = true }
    fun setRoleName(value: String) { roleName = value; hasRoleName = true }
    fun setRoleId(value: Long) { roleId = value; hasRoleId = true }
    fun setServerName(value: String) { serverName = value; hasServerName = true }
    fun setUnionName(value: String) { unionName = value; hasUnionName = true }
    fun setPower(value: Long) { power = value; hasPower = true }
    fun setBindTime(value: Int) { bindTime = value; hasBindTime = true }

    // Match C# Reset(): clear presence flags only; backing values remain readable.
    fun reset() {
        hasIcon = false
        hasRoleName = false
        hasRoleId = false
        hasServerName = false
        hasUnionName = false
        hasPower = false
        hasBindTime = false
    }

    /** C# WriteTo field order and wire types are preserved exactly. */
    fun writeTo(output: ProtoWireRuntime.Writer) {
        if (hasIcon) output.byteString(1, icon)
        if (hasRoleName) output.string(2, roleName)
        if (hasRoleId) output.int64(3, roleId)
        if (hasServerName) output.string(4, serverName)
        if (hasUnionName) output.string(5, unionName)
        if (hasPower) output.int64(6, power)
        if (hasBindTime) output.int32(7, bindTime)
    }

    /** Parses the seven exact tags emitted by the source C# implementation. */
    fun mergeFrom(input: ProtoWireRuntime.Reader) {
        while (true) {
            val tag = input.readTag() ?: break
            when (tag) {
                10L -> setIcon(input.readByteString())
                18L -> setRoleName(input.readString())
                24L -> setRoleId(input.readInt64())
                34L -> setServerName(input.readString())
                42L -> setUnionName(input.readString())
                48L -> setPower(input.readInt64())
                56L -> setBindTime(input.readInt32())
                // Match the original C# switch with no default branch:
                // ReadTag has consumed only the tag; unknown payload bytes are
                // deliberately not skipped and are read as the next tag.
                else -> Unit
            }
        }
    }

    /** Recomputed rather than memoized to avoid stale size after Kotlin updates. */
    val serializedSize: Int
        get() {
            var size = 0
            if (hasIcon) size += ProtoWireRuntime.computeBytesSize(1, icon.toByteArray())
            if (hasRoleName) size += ProtoWireRuntime.computeStringSize(2, roleName)
            if (hasRoleId) size += ProtoWireRuntime.computeInt64Size(3, roleId)
            if (hasServerName) size += ProtoWireRuntime.computeStringSize(4, serverName)
            if (hasUnionName) size += ProtoWireRuntime.computeStringSize(5, unionName)
            if (hasPower) size += ProtoWireRuntime.computeInt64Size(6, power)
            if (hasBindTime) size += ProtoWireRuntime.computeInt32Size(7, bindTime)
            return size
        }

    companion object {
        fun parseFrom(bytes: ByteArray): DFriendInvite = DFriendInvite().also {
            it.mergeFrom(ProtoWireRuntime.Reader(bytes))
        }
    }
}
