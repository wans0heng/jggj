package net.zxgl.testserver

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ScenePeerProtocolTest {
    @Test
    fun encodesPeerAsRepeatedRoleFieldAndKeepsSourceIdentityFields() {
        val model = byteArrayOf(0x0A, 0x00)
        val role = ScenePeerProtocol.Role(
            roleId = 987654321L,
            name = "同屏侠客",
            professionSn = 2,
            level = 17,
            hp = 321.5f,
            maxHp = 400f,
            mp = 88f,
            maxMp = 120f,
            xp = 45f,
            x = 12.5f,
            y = 49.5f,
            z = 99.25f,
            dirX = 0f,
            dirY = 0f,
            dirZ = 1f,
            humanModel = model
        )

        val outer = ProtoWireRuntime.decode(ScenePeerProtocol.enterView(listOf(role)))
        val roleBytes = assertNotNullAndGet(ProtoWireRuntime.bytes(outer, 1))
        val sceneRole = ProtoWireRuntime.decode(roleBytes)
        assertEquals(321.5f, ProtoWireRuntime.float(sceneRole, 1)!!)
        assertEquals(45f, ProtoWireRuntime.float(sceneRole, 2)!!)
        assertArrayEquals(model, ProtoWireRuntime.bytes(
            ProtoWireRuntime.decode(ProtoWireRuntime.bytes(sceneRole, 5)!!), 6
        ))

        val roleStruct = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(sceneRole, 5)!!)
        val sceneObject = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(roleStruct, 1)!!)
        assertEquals(987654321L, ProtoWireRuntime.varint(sceneObject, 1))
        assertEquals("同屏侠客", ProtoWireRuntime.string(sceneObject, 3))
        assertEquals(1L, ProtoWireRuntime.varint(sceneObject, 8))
        assertEquals(17L, ProtoWireRuntime.varint(sceneObject, 6))
        assertNotNull(ProtoWireRuntime.bytes(sceneObject, 13)) // source DAura
    }

    @Test
    fun mergesLivePeersAndFixturesWithoutDuplicateRoleIds() {
        fun role(id: Long, name: String) = ScenePeerProtocol.Role(
            roleId = id, name = name, professionSn = 1, level = 1,
            hp = 100f, maxHp = 100f, mp = 50f, maxMp = 50f, xp = 0f,
            x = 0f, y = 0f, z = 0f, dirX = 0f, dirY = 0f, dirZ = 1f,
            humanModel = byteArrayOf()
        )

        val merged = ScenePeerProtocol.mergeRoles(
            liveRoles = listOf(role(10L, "在线玩家"), role(11L, "另一玩家")),
            fixtureRoles = listOf(role(10L, "重复假人ID"), role(20L, "出生点假人A"), role(21L, "出生点假人B"))
        )

        assertEquals(listOf(10L, 11L, 20L, 21L), merged.map { it.roleId })
        assertEquals("在线玩家", merged.first().name)
    }

    @Test
    fun leaveViewUsesRoleIdsInFieldOneNotMonsterUnitIds() {
        val fields = ProtoWireRuntime.decode(ScenePeerProtocol.leaveView(listOf(7L, 99L)))
        assertEquals(listOf(7L, 99L), ProtoWireRuntime.repeatedInt64(fields, 1))
    }

    private fun assertNotNullAndGet(value: ByteArray?): ByteArray {
        assertNotNull(value)
        return value!!
    }
}
