package net.zxgl.testserver

/** Per-session monster AI state and tick rules ported from ZxGame/Scene.cs. */
internal object MonsterAiPolicy {
    const val AGGRO_RADIUS = 8f
    const val AGGRO_RELEASE_RADIUS = 18f
    const val CHASE_STOP_RADIUS = 3f
    const val LEASH_RADIUS = 20f
    const val MOVE_SPEED = 3.5f
    const val PATROL_PLAYER_RADIUS = 60f
    const val HOME_RETURN_RADIUS = 6f
    const val PATROL_RADIUS = 2.5f

    enum class Action { WAIT, CHASE, RETURN_HOME, PATROL, ATTACK, IDLE }

    data class State(
        var x: Float,
        var z: Float,
        val homeX: Float,
        val homeZ: Float,
        var aggro: Boolean = false,
        var nextActionAtMs: Long = 0L,
        var nextAttackAtMs: Long = 0L
    )

    fun resetForTownRevive(states: Collection<State>, nowMs: Long) {
        states.forEach { state ->
            state.aggro = false
            state.nextAttackAtMs = 0L
            state.nextActionAtMs = nowMs
        }
    }

    data class Decision(
        val action: Action,
        val targetX: Float = 0f,
        val targetZ: Float = 0f,
        val nextActionAtMs: Long = 0L,
        val clearAggro: Boolean = false
    )

    fun tick(
        state: State,
        playerX: Float,
        playerZ: Float,
        nowMs: Long,
        patrolX: Float,
        patrolZ: Float
    ): Decision {
        val dx = playerX - state.x
        val dz = playerZ - state.z
        val distance = kotlin.math.sqrt(dx * dx + dz * dz)
        val homeDx = state.x - state.homeX
        val homeDz = state.z - state.homeZ
        val strayed = homeDx * homeDx + homeDz * homeDz > LEASH_RADIUS * LEASH_RADIUS
        var cleared = false

        if (!state.aggro && distance <= AGGRO_RADIUS) {
            state.aggro = true
            state.nextActionAtMs = nowMs
        } else if (state.aggro && (distance > AGGRO_RELEASE_RADIUS || strayed)) {
            state.aggro = false
            state.nextAttackAtMs = 0L
            state.nextActionAtMs = nowMs
            cleared = true
        }

        if (state.aggro) {
            if (distance > CHASE_STOP_RADIUS) {
                if (nowMs < state.nextActionAtMs) return Decision(Action.WAIT, nextActionAtMs = state.nextActionAtMs)
                val step = minOf((distance - CHASE_STOP_RADIUS).coerceAtLeast(0f), MOVE_SPEED * 0.5f)
                if (step < 0.2f) {
                    state.nextActionAtMs = nowMs + 200L
                    return Decision(Action.WAIT, nextActionAtMs = state.nextActionAtMs)
                }
                val ux = dx / maxOf(distance, 0.001f)
                val uz = dz / maxOf(distance, 0.001f)
                val tx = state.x + ux * step
                val tz = state.z + uz * step
                state.x = tx
                state.z = tz
                val next = nowMs + (step / MOVE_SPEED * 1000f).toLong() + 60L
                state.nextActionAtMs = next
                return Decision(Action.CHASE, tx, tz, next, cleared)
            }
            if (nowMs >= state.nextAttackAtMs) {
                state.nextAttackAtMs = nowMs + 3_200L
                state.nextActionAtMs = nowMs + 900L
                return Decision(Action.ATTACK, nextActionAtMs = state.nextActionAtMs, clearAggro = cleared)
            }
            return Decision(Action.WAIT, nextActionAtMs = maxOf(state.nextActionAtMs, state.nextAttackAtMs), clearAggro = cleared)
        }

        if (nowMs < state.nextActionAtMs) return Decision(Action.WAIT, nextActionAtMs = state.nextActionAtMs, clearAggro = cleared)

        val backDx = state.homeX - state.x
        val backDz = state.homeZ - state.z
        val back = kotlin.math.sqrt(backDx * backDx + backDz * backDz)
        if (back > HOME_RETURN_RADIUS) {
            state.x = state.homeX
            state.z = state.homeZ
            val next = nowMs + (back / MOVE_SPEED * 1000f).toLong() + 150L
            state.nextActionAtMs = next
            return Decision(Action.RETURN_HOME, state.homeX, state.homeZ, next, cleared)
        }
        if (distance > PATROL_PLAYER_RADIUS) {
            state.nextActionAtMs = nowMs + 4_000L
            return Decision(Action.IDLE, nextActionAtMs = state.nextActionAtMs, clearAggro = cleared)
        }
        val pdx = patrolX - state.x
        val pdz = patrolZ - state.z
        val patrolDistance = kotlin.math.sqrt(pdx * pdx + pdz * pdz)
        if (patrolDistance > 0.8f) {
            state.x = patrolX
            state.z = patrolZ
            val next = nowMs + (patrolDistance / MOVE_SPEED * 1000f).toLong() + 120L
            state.nextActionAtMs = next
            return Decision(Action.PATROL, patrolX, patrolZ, next, cleared)
        }
        state.nextActionAtMs = nowMs + 2_500L
        return Decision(Action.IDLE, nextActionAtMs = state.nextActionAtMs, clearAggro = cleared)
    }
}

internal object MonsterAiProtocol {
    fun startMove(id: Long, sx: Float, sy: Float, sz: Float, tx: Float, ty: Float, tz: Float): ByteArray {
        var dx = tx - sx
        var dy = ty - sy
        var dz = tz - sz
        var length = kotlin.math.sqrt(dx * dx + dy * dy + dz * dz)
        if (length < 1e-4f) length = 1f
        dx /= length
        dy /= length
        dz /= length
        fun vec(x: Float, y: Float, z: Float): ByteArray = ProtoWireRuntime.Writer().apply {
            float(1, x); float(2, y); float(3, z)
        }.toByteArray()
        val direction = vec(dx, dy, dz)
        return ProtoWireRuntime.Writer().apply {
            int64(1, id)
            bytes(2, direction)
            bytes(3, vec(sx, sy, sz))
            bytes(4, vec(tx, ty, tz))
            bytes(6, direction)
            int32(7, 8)
        }.toByteArray()
    }
}
