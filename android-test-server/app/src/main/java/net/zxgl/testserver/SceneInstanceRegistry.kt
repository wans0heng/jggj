package net.zxgl.testserver

/**
 * Server-side identity for a scene copy.
 *
 * A normal line is shared by all players on (sceneSn, lineNum) with instanceId=0.
 * A dungeon is a private copy identified by a server-generated positive instanceId;
 * lineNum remains a protocol-facing line number and is not used as the isolation key.
 */
internal data class SceneInstanceKey(
    val sceneSn: Int,
    val lineNum: Int,
    val instanceId: Long,
    val kind: Kind
) {
    enum class Kind { NORMAL, DUNGEON }

    init {
        require(sceneSn > 0)
        require(lineNum > 0)
        require(if (kind == Kind.NORMAL) instanceId == 0L else instanceId > 0L)
    }

    companion object {
        fun normal(sceneSn: Int, lineNum: Int = 1) =
            SceneInstanceKey(sceneSn, lineNum, 0L, Kind.NORMAL)
    }
}

/**
 * Allocates scene-copy identities and binds roles to exactly one active copy.
 * Persistence is deliberately left to the owning session/party layer: transient
 * dungeon instances must not survive a server restart as live worlds.
 */
internal class SceneInstanceRegistry {
    private val roleInstances = mutableMapOf<Long, SceneInstanceKey>()
    private val dungeonMembers = mutableMapOf<Long, Set<Long>>()
    private var nextInstanceId = 1L

    @Synchronized
    fun enterNormal(roleId: Long, sceneSn: Int, lineNum: Int = 1): SceneInstanceKey {
        require(roleId > 0L)
        val key = SceneInstanceKey.normal(sceneSn, lineNum)
        roleInstances[roleId] = key
        return key
    }

    /** Creates one isolated dungeon copy for the supplied party snapshot. */
    @Synchronized
    fun createDungeon(sceneSn: Int, teamId: Long, memberRoleIds: Collection<Long>): SceneInstanceKey? {
        val members = memberRoleIds.filter { it > 0L }.distinct().toSet()
        if (teamId <= 0L || members.isEmpty() || members.size != memberRoleIds.size) return null
        check(nextInstanceId < Long.MAX_VALUE) { "dungeon instance id space exhausted" }
        val key = SceneInstanceKey(sceneSn, 1, nextInstanceId++, SceneInstanceKey.Kind.DUNGEON)
        dungeonMembers[key.instanceId] = members
        members.forEach { roleInstances[it] = key }
        return key
    }

    /** Rebinds a party member only when the server's dungeon membership snapshot allows it. */
    @Synchronized
    fun enterDungeon(roleId: Long, key: SceneInstanceKey): Boolean {
        if (roleId <= 0L || key.kind != SceneInstanceKey.Kind.DUNGEON) return false
        if (roleId !in dungeonMembers[key.instanceId].orEmpty()) return false
        roleInstances[roleId] = key
        return true
    }

    @Synchronized fun current(roleId: Long): SceneInstanceKey? = roleInstances[roleId]

    @Synchronized
    fun leave(roleId: Long): SceneInstanceKey? = roleInstances.remove(roleId)

    @Synchronized
    fun sameInstance(firstRoleId: Long, secondRoleId: Long): Boolean {
        val first = roleInstances[firstRoleId] ?: return false
        return first == roleInstances[secondRoleId]
    }

    @Synchronized
    fun members(key: SceneInstanceKey): Set<Long> =
        if (key.kind == SceneInstanceKey.Kind.DUNGEON) dungeonMembers[key.instanceId].orEmpty()
        else roleInstances.filterValues { it == key }.keys.toSet()

    @Synchronized
    fun closeDungeon(key: SceneInstanceKey): Boolean {
        if (key.kind != SceneInstanceKey.Kind.DUNGEON) return false
        val members = dungeonMembers.remove(key.instanceId) ?: return false
        members.forEach { roleId -> if (roleInstances[roleId] == key) roleInstances.remove(roleId) }
        return true
    }
}
