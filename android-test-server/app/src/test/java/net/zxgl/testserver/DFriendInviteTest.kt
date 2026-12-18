package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DFriendInviteTest {
    @Test
    fun sourceFieldsRoundTripWithPresenceAndExactWireOrder() {
        val message = DFriendInvite().apply {
            setIcon(ProtoByteString.copyFrom(byteArrayOf(0, 1, 255.toByte())))
            setRoleName("测试角色")
            setRoleId(9_223_372_036_854_000L)
            setServerName("一区")
            setUnionName("公会")
            setPower(300L)
            setBindTime(-7)
        }
        val writer = ProtoWireRuntime.Writer()
        message.writeTo(writer)
        assertEquals(writer.position, message.serializedSize)

        val decoded = DFriendInvite.parseFrom(writer.toByteArray())
        assertTrue(decoded.hasIcon)
        assertEquals(ProtoByteString.copyFrom(byteArrayOf(0, 1, 255.toByte())), decoded.icon)
        assertTrue(decoded.hasRoleName)
        assertEquals("测试角色", decoded.roleName)
        assertEquals(9_223_372_036_854_000L, decoded.roleId)
        assertEquals("一区", decoded.serverName)
        assertEquals("公会", decoded.unionName)
        assertEquals(300L, decoded.power)
        assertEquals(-7, decoded.bindTime)
        assertEquals(message.serializedSize, decoded.serializedSize)
    }

    @Test
    fun absentFieldsKeepSourceDefaultsAndResetClearsPresence() {
        val message = DFriendInvite.parseFrom(byteArrayOf())
        assertFalse(message.hasIcon)
        assertTrue(message.icon === ProtoByteString.Empty)
        assertEquals("", message.roleName)
        assertEquals(0L, message.roleId)
        assertEquals(0, message.bindTime)
        assertEquals(0, message.serializedSize)

        message.setRoleName("x")
        assertEquals(3, message.serializedSize)
        message.reset()
        assertFalse(message.hasRoleName)
        // Source C# Reset() leaves the backing field value intact.
        assertEquals("x", message.roleName)
        assertEquals(0, message.serializedSize)
    }

    @Test
    fun unknownTagMatchesSourceSwitchWithoutPayloadSkipping() {
        // C# ReadTag consumes 0x60, the switch has no default case, and the
        // following 0x00 is read as the next tag (end-of-message).
        val decoded = DFriendInvite.parseFrom(byteArrayOf(0x60, 0x00))
        assertFalse(decoded.hasIcon)
        assertFalse(decoded.hasRoleName)
        assertEquals(0, decoded.serializedSize)
    }

    @Test
    fun mergeFromUsesLastScalarOccurrenceLikeSourceAssignments() {
        val writer = ProtoWireRuntime.Writer()
        writer.string(2, "first")
        writer.string(2, "last")
        writer.int64(3, 1)
        writer.int64(3, 2)

        val decoded = DFriendInvite.parseFrom(writer.toByteArray())
        assertEquals("last", decoded.roleName)
        assertEquals(2L, decoded.roleId)
    }
}
