package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MonsterAiPolicyTest {
    @Test
    fun aggroChasesAtCappedHalfSecondSpeed() {
        val state = MonsterAiPolicy.State(0f, 0f, 0f, 0f)
        val decision = MonsterAiPolicy.tick(state, 10f, 0f, 1_000L)
        assertEquals(MonsterAiPolicy.Action.CHASE, decision.action)
        assertEquals(1.75f, decision.targetX, 0.001f)
        assertEquals(0f, decision.targetZ, 0f)
        assertTrue(state.aggro)
    }

    @Test
    fun releaseDistanceClearsAggroAndReturnsHome() {
        val state = MonsterAiPolicy.State(10f, 0f, 0f, 0f, aggro = true)
        val decision = MonsterAiPolicy.tick(state, 30f, 0f, 5_000L)
        assertEquals(MonsterAiPolicy.Action.RETURN_HOME, decision.action)
        assertTrue(decision.clearAggro)
        assertFalse(state.aggro)
        assertEquals(0f, decision.targetX, 0f)
    }

    @Test
    fun leashForcesReturnEvenWhenPlayerIsNearby() {
        val state = MonsterAiPolicy.State(21f, 0f, 0f, 0f, aggro = true)
        val decision = MonsterAiPolicy.tick(state, 22f, 0f, 8_000L)
        assertEquals(MonsterAiPolicy.Action.RETURN_HOME, decision.action)
        assertTrue(decision.clearAggro)
    }

    @Test
    fun idleMonsterReturnsHomeWhenMoreThanSixMetersAway() {
        val state = MonsterAiPolicy.State(8f, 0f, 0f, 0f)
        val decision = MonsterAiPolicy.tick(state, 50f, 0f, 9_000L)
        assertEquals(MonsterAiPolicy.Action.RETURN_HOME, decision.action)
        assertEquals(0f, decision.targetX, 0f)
    }
}
