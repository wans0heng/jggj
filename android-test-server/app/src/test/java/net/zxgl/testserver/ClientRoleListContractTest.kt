package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test

class ClientRoleListContractTest {
    @Test
    fun roleListEntryKeepsRoleNestedAndServerFieldsAtOuterLevel() {
        val role = GameDatabase.Role(
            id = 10001L,
            accountId = 20001L,
            serverId = 1,
            name = "测试角色",
            characterSn = 2,
            profession = 1001,
            level = 145,
            faceId = 7,
            hairId = 3,
            characterDiy = "{}",
            lastLoginAt = 1_765_000_000_000L,
            deleteOverTime = 0L
        )

        val entry = buildClientRoleListEntry(role)
        val nested = entry.getJSONObject("role")

        assertEquals(1, entry.getInt("serverId"))
        assertEquals("诛仙归来首区", entry.getString("serverName"))
        assertEquals("127.0.0.1", entry.getString("serverIp"))
        assertEquals(GameTcpProtocolServer.DEFAULT_PORT, entry.getInt("serverPort"))
        assertEquals(1, entry.getInt("serverStatus"))
        assertEquals(1, entry.getInt("status"))

        assertEquals(10001L, nested.getLong("id"))
        assertEquals(20001L, nested.getLong("accountId"))
        assertEquals(1001, nested.getInt("profession"))
        assertEquals("测试角色", nested.getString("name"))
        assertEquals(145, nested.getInt("level"))
        assertEquals(7, nested.getInt("headIcon"))
        assertFalse(nested.getBoolean("isForbid"))
        assertEquals(1_765_000_000_000L, nested.getLong("lastLoginTime"))
        assertEquals(0, nested.getInt("forbidTime"))
        assertEquals("", nested.getString("forbidReason"))

        assertFalse("role fields must not be flattened onto the server entry", entry.has("name"))
        assertFalse(entry.has("level"))
        assertNotNull(entry.optJSONObject("role"))
    }
}
