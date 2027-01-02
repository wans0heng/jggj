package net.zxgl.testserver

import java.util.concurrent.ConcurrentHashMap

/**
 * One authoritative monster state per (sceneSn, lineNum, spawnSn).
 * View subscriptions belong to TCP sessions; HP/death/respawn/AI do not.
 */
internal class SceneMonsterRuntime {
    companion object {
        // Matches the original server's MON_RESPAWN_MS = 25_000.
        const val RESPAWN_DELAY_MS = 25_000L
        const val RESPAWN_SWEEP_INTERVAL_MS = 450L
        const val RESPAWN_AI_WARMUP_MIN_MS = 800L
        const val RESPAWN_AI_WARMUP_MAX_MS = 3_000L
    }
    internal data class Key(val sceneSn: Int, val lineNum: Int, val spawnSn: Long)
    private data class SceneLineKey(val sceneSn: Int, val lineNum: Int)

    internal data class Snapshot(
        val sceneSn: Int,
        val spawnSn: Long,
        val hp: Float,
        val maxHp: Float,
        val dead: Boolean,
        val respawnAtMs: Long,
        val x: Float,
        val z: Float,
        val lineNum: Int = 1,
        val level: Int = 1
    )

    internal data class DamageResult(
        val beforeHp: Float,
        val hp: Float,
        val killedNow: Boolean
    )

    internal data class Spawn(
        val sceneSn: Int,
        val spawnSn: Long,
        val level: Int,
        val homeX: Float,
        val homeZ: Float,
        // Production callers pass the original conf_CreatureCommonAttr value-id 11.
        // The default keeps isolated policy tests/source-compatible until they supply config.
        val maxHp: Float = 60f + maxOf(0, level - 1) * 30f,
        val lineNum: Int = 1
    )

    private class Entry(spawn: Spawn) {
        val level = spawn.level
        val maxHp = spawn.maxHp.takeIf { it.isFinite() && it > 0f } ?: 1f
        var hp = maxHp
        var dead = false
        var respawnAtMs = 0L
        var lastAiTickAtMs = 0L
        val ai = MonsterAiPolicy.State(spawn.homeX, spawn.homeZ, spawn.homeX, spawn.homeZ)
    }

    private val entries = ConcurrentHashMap<Key, Entry>()
    // Scene membership index keeps scene snapshots from scanning entities in other maps.
    private val spawnIdsBySceneLine = ConcurrentHashMap<SceneLineKey, MutableSet<Long>>()
    // Index only dead spawn IDs per scene; respawn sweeps avoid scanning every live entity.
    private val deadSpawnIdsBySceneLine = ConcurrentHashMap<SceneLineKey, MutableSet<Long>>()
    private val lastRespawnSweepAtMs = ConcurrentHashMap<SceneLineKey, Long>()
    private val respawnSweepLock = Any()

    /** Only one session worker scans scene respawns during each shared 450ms window. */
    fun claimRespawnSweep(sceneSn: Int, nowMs: Long, intervalMs: Long = RESPAWN_SWEEP_INTERVAL_MS, lineNum: Int = 1): Boolean =
        synchronized(respawnSweepLock) {
            require(lineNum > 0) { "line number must be positive" }
            val scope = SceneLineKey(sceneSn, lineNum)
            val previous = lastRespawnSweepAtMs[scope]
            if (previous != null && nowMs - previous < intervalMs) false
            else {
                lastRespawnSweepAtMs[scope] = nowMs
                true
            }
        }

    fun ensure(spawn: Spawn, nowMs: Long): Snapshot {
        // Reject malformed source stats before creating shared state for every observer.
        require(spawn.maxHp.isFinite() && spawn.maxHp > 0f) { "monster max HP must be a positive finite value" }
        require(spawn.lineNum > 0) { "line number must be positive" }
        require(spawn.level > 0) { "monster level must be positive" }
        val key = Key(spawn.sceneSn, spawn.lineNum, spawn.spawnSn)
        val entry = entries.computeIfAbsent(key) { Entry(spawn) }
        spawnIdsBySceneLine.computeIfAbsent(SceneLineKey(spawn.sceneSn, spawn.lineNum)) { ConcurrentHashMap.newKeySet<Long>() }.add(spawn.spawnSn)
        return synchronized(entry) {
            check(entry.level == spawn.level) {
                "conflicting level for shared monster ${spawn.sceneSn}/${spawn.lineNum}/${spawn.spawnSn}"
            }
            check(kotlin.math.abs(entry.maxHp - spawn.maxHp) <= 0.001f) {
                "conflicting max HP for shared monster ${spawn.sceneSn}/${spawn.lineNum}/${spawn.spawnSn}"
            }
            entry.snapshot(spawn)
        }
    }

    fun snapshot(sceneSn: Int, spawnSn: Long, lineNum: Int = 1): Snapshot? {
        val entry = entries[Key(sceneSn, lineNum, spawnSn)] ?: return null
        return synchronized(entry) { entry.snapshot(sceneSn, lineNum, spawnSn) }
    }

    /** Revalidates delayed AI impacts against the authoritative scene entity state. */
    fun isAlive(sceneSn: Int, spawnSn: Long, lineNum: Int = 1): Boolean {
        val entry = entries[Key(sceneSn, lineNum, spawnSn)] ?: return false
        return synchronized(entry) { !entry.dead && entry.hp > 0f }
    }

    fun damage(sceneSn: Int, spawnSn: Long, amount: Float, nowMs: Long, respawnDelayMs: Long = RESPAWN_DELAY_MS, lineNum: Int = 1): DamageResult? {
        if (!amount.isFinite() || amount <= 0f) return null
        val entry = entries[Key(sceneSn, lineNum, spawnSn)] ?: return null
        return synchronized(entry) {
            if (entry.dead || entry.hp <= 0f) return@synchronized null
            val before = entry.hp
            entry.hp = maxOf(0f, before - amount)
            val killed = entry.hp <= 0f
            if (killed) {
                entry.dead = true
                entry.respawnAtMs = nowMs + respawnDelayMs
                deadSpawnIdsBySceneLine.computeIfAbsent(SceneLineKey(sceneSn, lineNum)) { ConcurrentHashMap.newKeySet<Long>() }.add(spawnSn)
            }
            DamageResult(before, entry.hp, killed)
        }
    }

    /** Returns true exactly once when a dead monster becomes alive again. */
    fun respawnIfDue(sceneSn: Int, spawnSn: Long, nowMs: Long, observerPresent: Boolean, lineNum: Int = 1): Snapshot? {
        if (!observerPresent) return null
        val entry = entries[Key(sceneSn, lineNum, spawnSn)] ?: return null
        return synchronized(entry) {
            if (!entry.dead || entry.respawnAtMs <= 0L || nowMs < entry.respawnAtMs) {
                return@synchronized null
            }
            entry.dead = false
            entry.hp = entry.maxHp
            deadSpawnIdsBySceneLine[SceneLineKey(sceneSn, lineNum)]?.remove(spawnSn)
            entry.respawnAtMs = 0L
            entry.ai.x = entry.ai.homeX
            entry.ai.z = entry.ai.homeZ
            entry.ai.aggro = false
            entry.ai.nextAttackAtMs = 0L
            // Original Scene.cs delays the first post-respawn AI action by 0.8-3.0s.
            entry.ai.nextActionAtMs = nowMs + kotlin.random.Random.Default.nextLong(
                RESPAWN_AI_WARMUP_MIN_MS, RESPAWN_AI_WARMUP_MAX_MS + 1L
            )
            entry.snapshot(sceneSn, lineNum, spawnSn)
        }
    }

    internal data class AiTickResult(
        val startX: Float,
        val startZ: Float,
        val currentX: Float,
        val currentZ: Float,
        val decision: MonsterAiPolicy.Decision
    )

    /** Atomically claims and advances one scene AI tick under the same entity lock as damage/respawn. */
    fun tickAi(
        sceneSn: Int,
        spawnSn: Long,
        nowMs: Long,
        playerX: Float,
        playerZ: Float,
        patrolX: Float,
        patrolZ: Float,
        intervalMs: Long = 450L,
        lineNum: Int = 1
    ): AiTickResult? {
        val entry = entries[Key(sceneSn, lineNum, spawnSn)] ?: return null
        return synchronized(entry) {
            if (entry.dead || nowMs - entry.lastAiTickAtMs < intervalMs) return@synchronized null
            entry.lastAiTickAtMs = nowMs
            val startX = entry.ai.x
            val startZ = entry.ai.z
            val decision = MonsterAiPolicy.tick(entry.ai, playerX, playerZ, nowMs, patrolX, patrolZ)
            AiTickResult(startX, startZ, entry.ai.x, entry.ai.z, decision)
        }
    }

    /** Multiple session workers may poll, but only one may advance a scene monster per interval. */
    fun claimAiTick(sceneSn: Int, spawnSn: Long, nowMs: Long, intervalMs: Long = 450L, lineNum: Int = 1): Boolean {
        val entry = entries[Key(sceneSn, lineNum, spawnSn)] ?: return false
        return synchronized(entry) {
            if (entry.dead || nowMs - entry.lastAiTickAtMs < intervalMs) false
            else { entry.lastAiTickAtMs = nowMs; true }
        }
    }

    /** Snapshot only indexed dead entities; live scene spawns are never scanned by respawn workers. */
    fun deadSnapshots(sceneSn: Int, lineNum: Int = 1): List<Snapshot> =
        deadSpawnIdsBySceneLine[SceneLineKey(sceneSn, lineNum)].orEmpty().mapNotNull { spawnSn ->
            val entry = entries[Key(sceneSn, lineNum, spawnSn)] ?: return@mapNotNull null
            synchronized(entry) {
                if (entry.dead) entry.snapshot(sceneSn, lineNum, spawnSn) else null
            }
        }

    fun snapshots(sceneSn: Int, lineNum: Int = 1): List<Snapshot> = spawnIdsBySceneLine[SceneLineKey(sceneSn, lineNum)].orEmpty()
        .mapNotNull { spawnSn ->
            val entry = entries[Key(sceneSn, lineNum, spawnSn)] ?: return@mapNotNull null
            synchronized(entry) { entry.snapshot(sceneSn, lineNum, spawnSn) }
        }

    private fun Entry.snapshot(spawn: Spawn) =
        Snapshot(spawn.sceneSn, spawn.spawnSn, hp, maxHp, dead, respawnAtMs, ai.x, ai.z, spawn.lineNum, level)

    private fun Entry.snapshot(sceneSn: Int, lineNum: Int, spawnSn: Long) =
        Snapshot(sceneSn, spawnSn, hp, maxHp, dead, respawnAtMs, ai.x, ai.z, lineNum, level)
}
