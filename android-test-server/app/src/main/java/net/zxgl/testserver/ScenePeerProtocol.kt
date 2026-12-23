package net.zxgl.testserver

/** Exact 60003/60004 peer payload port from ZxGame/Build60001.BuildPeerSceneRole. */
internal object ScenePeerProtocol {
    data class Role(
        val roleId: Long,
        val name: String,
        val professionSn: Int,
        val level: Int,
        val hp: Float,
        val maxHp: Float,
        val mp: Float,
        val maxMp: Float,
        val xp: Float,
        val x: Float,
        val y: Float,
        val z: Float,
        val dirX: Float,
        val dirY: Float,
        val dirZ: Float,
        val humanModel: ByteArray
    )

    /**
     * Merge live peers with static scene fixtures. A live session wins if an ID
     * appears in both sources; preserve source order for deterministic snapshots.
     */
    fun mergeRoles(liveRoles: List<Role>, fixtureRoles: List<Role>): List<Role> {
        val seen = HashSet<Long>()
        return (liveRoles.asSequence() + fixtureRoles.asSequence())
            .filter { it.roleId > 0L && seen.add(it.roleId) }
            .toList()
    }

    fun enterView(roles: List<Role>): ByteArray {
        val out = ProtoWireRuntime.Writer()
        roles.forEach { out.bytes(1, encodeRole(it)) }
        return out.toByteArray()
    }

    fun leaveView(roleIds: List<Long>): ByteArray {
        val out = ProtoWireRuntime.Writer()
        roleIds.forEach { out.int64(1, it) }
        return out.toByteArray()
    }

    private fun encodeRole(role: Role): ByteArray {
        val position = ProtoWireRuntime.Writer().apply {
            float(1, role.x); float(2, role.y); float(3, role.z)
        }.toByteArray()
        val direction = ProtoWireRuntime.Writer().apply {
            float(1, role.dirX); float(2, role.dirY); float(3, role.dirZ)
        }.toByteArray()
        val aura = ProtoWireRuntime.Writer().apply {
            int64(1, -1L) // DAura.id = ulong.MaxValue in the source builder
            int32(2, 1013)
            int64(3, role.roleId)
            int64(4, role.roleId)
            int32(5, 1)
            int32(6, 0)
            int32(8, 1)
            int32(11, 1)
        }.toByteArray()
        val sceneObject = ProtoWireRuntime.Writer().apply {
            int64(1, role.roleId)
            int32(2, 1)
            string(3, role.name)
            bytes(4, direction)
            bytes(5, position)
            int32(6, role.level)
            int32(8, 1) // EWorldObjectType.HUMAN
            float(10, role.hp)
            float(11, role.maxHp)
            int32(12, 1)
            bytes(13, aura)
            float(14, role.xp)
            float(15, 100f)
            float(16, 5f)
            float(17, 0f)
            int32(18, 0)
            int32(20, 0)
            float(22, role.mp)
            float(23, role.maxMp)
            int32(24, 100)
        }.toByteArray()
        val roleStruct = ProtoWireRuntime.Writer().apply {
            bytes(1, sceneObject)
            int32(2, 0)
            bytes(6, role.humanModel)
            int32(9, 0)
            int32(13, 1)
            int32(14, 0)
            int32(16, role.professionSn)
            int32(25, 0)
        }.toByteArray()
        return ProtoWireRuntime.Writer().apply {
            float(1, role.hp)
            float(2, role.xp)
            float(3, 0f)
            bytes(4, position)
            bytes(5, roleStruct)
            float(8, 4f)
            float(9, 0f)
            float(10, 5f)
            float(11, role.mp)
            bytes(12, direction)
        }.toByteArray()
    }
}
