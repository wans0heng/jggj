package net.zxgl.testserver

/** Scene.cs TickSession: 6s out of combat, then 2 HP every 500ms tick. */
internal object CombatRecoveryPolicy {
    fun healAmount(currentHp: Float, maxHp: Float, lastHurtAtMs: Long, nowMs: Long): Float {
        if (currentHp <= 0f || currentHp >= maxHp || maxHp <= 0f) return 0f
        if (lastHurtAtMs <= 0L || nowMs - lastHurtAtMs <= 6_000L) return 0f
        return minOf(2f, maxHp - currentHp)
    }
}
