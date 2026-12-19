package net.zxgl.testserver

/** Per-session monster leash/aggro movement rules ported from ZxGame/Scene.cs. */
internal object MonsterAiPolicy {
    const val AGGRO_RADIUS = 8f
    const val AGGRO_RELEASE_RADIUS = 18f
    const val CHASE_STOP_RADIUS = 3f
    const val LEASH_RADIUS = 20f
    const val MOVE_SPEED = 3.5f

    enum class Action { WAIT, CHASE, RETURN_HOME, IDLE }

    data class State(
        var x: Float,
        var z: Float,
        val homeX: Float,
        val homeZ: Float,
        var aggro: Boolean = false,
        var nextActionAtMs: Long = 0L,
        var nextAttackAtMs: Long = 0L
    )

    data class Decision(
        val action: Action,
        val targetX: Float = 0f,
        val targetZ: Float = 0f,
        val nextActionAtMs: Long = 0L,
        val clearAggro: Boolean = false
    )

    fun tick(state: State, playerX: Float, playerZ: Float, nowMs: Long): Decision {
        val dx = playerX - state.x
        val dz = playerZ - state.z
        val distance = kotlin.math.sqrt(dx * dx + dz * dz)
        val homeDx = state.x - state.homeX
        val homeDz = state.z - state.homeZ
        val strayed = homeDx * homeDx + homeDz * homeDz > LEASH_RADIUS * LEASH_RADIUS

        if (!state.aggro && distance <= AGGRO_RADIUS) state.aggro = true
        else if (state.aggro && (distance > AGGRO_RELEASE_RADIUS || strayed)) {
            state.aggro = false
            state.nextAttackAtMs = 0L
            state.nextActionAtMs = nowMs
            return Decision(Action.RETURN_HOME, state.homeX, state.homeZ, nowMs, clearAggro = true)
        }

        if (nowMs < state.nextActionAtMs) return Decision(Action.WAIT, nextActionAtMs = state.nextActionAtMs)

        if (state.aggro) {
            if (distance <= CHASE_STOP_RADIUS) return Decision(Action.IDLE, nextActionAtMs = nowMs + 200L)
            val step = minOf((distance - CHASE_STOP_RADIUS).coerceAtLeast(0f), MOVE_SPEED * 0.5f)
            if (step < 0.2f) return Decision(Action.WAIT, nextActionAtMs = nowMs + 200L)
            val ux = dx / maxOf(distance, 0.001f)
            val uz = dz / maxOf(distance, 0.001f)
            val tx = state.x + ux * step
            val tz = state.z + uz * step
            val next = nowMs + (step / MOVE_SPEED * 1000f).toLong() + 60L
            state.x = tx
            state.z = tz
            state.nextActionAtMs = next
            return Decision(Action.CHASE, tx, tz, next)
        }

        val backDx = state.homeX - state.x
        val backDz = state.homeZ - state.z
        val back = kotlin.math.sqrt(backDx * backDx + backDz * backDz)
        if (back > 6f) {
            state.x = state.homeX
            state.z = state.homeZ
            val next = nowMs + (back / MOVE_SPEED * 1000f).toLong() + 150L
            state.nextActionAtMs = next
            return Decision(Action.RETURN_HOME, state.homeX, state.homeZ, next)
        }
        return Decision(Action.IDLE, nextActionAtMs = nowMs + 2500L)
    }
}
