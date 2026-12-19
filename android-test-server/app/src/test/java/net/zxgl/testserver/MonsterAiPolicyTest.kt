package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MonsterAiPolicyTest {
    @Test
    fun aggroChasesAtCappedHalfSecondSpeed() {
        val state = MonsterAiPolicy.State(0f, 0f, 0f, 0f)
        val decision = MonsterAiPolicy.tick(state, 7f, 0f, 1_000L, 2f, 0f)
        assertEquals(MonsterAiPolicy.Action.CHASE, decision.action)
        assertEquals(1.75f, decision.targetX, 0.001f)
        assertEquals(0f, decision.targetZ, 0f)
        assertTrue(state.aggro)
    }

    @Test
    fun attackCooldownAndActionDelayMatchSceneTick() {
        val state = MonsterAiPolicy.State(0f, 0f, 0f, 0f, aggro = true)
        val decision = MonsterAiPolicy.tick(state, 2f, 0f, 10_000L, 0f, 0f)
        assertEquals(MonsterAiPolicy.Action.ATTACK, decision.action)
        assertEquals(13_200L, state.nextAttackAtMs)
        assertEquals(10_900L, state.nextActionAtMs)
    }

    @Test
    fun releaseDistanceClearsAggroAndReturnsHome() {
        val state = MonsterAiPolicy.State(10f, 0f, 0f, 0f, aggro = true)
        val decision = MonsterAiPolicy.tick(state, 30f, 0f, 5_000L, 1f, 1f)
        assertEquals(MonsterAiPolicy.Action.RETURN_HOME, decision.action)
        assertTrue(decision.clearAggro)
        assertFalse(state.aggro)
        assertEquals(0f, decision.targetX, 0f)
    }

    @Test
    fun leashForcesReturnEvenWhenPlayerIsNearby() {
        val state = MonsterAiPolicy.State(21f, 0f, 0f, 0f, aggro = true)
        val decision = MonsterAiPolicy.tick(state, 22f, 0f, 8_000L, 1f, 1f)
        assertEquals(MonsterAiPolicy.Action.RETURN_HOME, decision.action)
        assertTrue(decision.clearAggro)
    }

    @Test
    fun patrolOnlyRunsWhenPlayerIsWithinSixtyMeters() {
        val near = MonsterAiPolicy.State(0f, 0f, 0f, 0f)
        assertEquals(MonsterAiPolicy.Action.PATROL, MonsterAiPolicy.tick(near, 20f, 0f, 1_000L, 2f, 0f).action)
        val far = MonsterAiPolicy.State(0f, 0f, 0f, 0f)
        assertEquals(MonsterAiPolicy.Action.IDLE, MonsterAiPolicy.tick(far, 61f, 0f, 1_000L, 2f, 0f).action)
    }

    @Test
    fun idleMonsterReturnsHomeWhenMoreThanSixMetersAway() {
        val state = MonsterAiPolicy.State(8f, 0f, 0f, 0f)
        val decision = MonsterAiPolicy.tick(state, 50f, 0f, 9_000L, 1f, 1f)
        assertEquals(MonsterAiPolicy.Action.RETURN_HOME, decision.action)
        assertEquals(0f, decision.targetX, 0f)
    }
    @Test
    fun startMoveUsesOriginalScStartMoveFieldContract() {
        val payload = MonsterAiProtocol.startMove(123L, 0f, 1f, 0f, 3.5f, 1f, 0f)
        assertEquals(123L, ProtoWireRuntime.readVarintField(payload, 1))
        assertEquals(8L, ProtoWireRuntime.readVarintField(payload, 7))
        val direction = ProtoWireRuntime.readBytesField(payload, 2)!!
        val start = ProtoWireRuntime.readBytesField(payload, 3)!!
        val target = ProtoWireRuntime.readBytesField(payload, 4)!!
        val face = ProtoWireRuntime.readBytesField(payload, 6)!!
        assertEquals(1f, ProtoWireRuntime.readFloatField(direction, 1)!!, 0.001f)
        assertEquals(0f, ProtoWireRuntime.readFloatField(direction, 2)!!, 0.001f)
        assertEquals(0f, ProtoWireRuntime.readFloatField(direction, 3)!!, 0.001f)
        assertEquals(0f, ProtoWireRuntime.readFloatField(start, 1)!!, 0f)
        assertEquals(1f, ProtoWireRuntime.readFloatField(start, 2)!!, 0f)
        assertEquals(3.5f, ProtoWireRuntime.readFloatField(target, 1)!!, 0f)
        assertEquals(1f, ProtoWireRuntime.readFloatField(target, 2)!!, 0f)
        assertEquals(1f, ProtoWireRuntime.readFloatField(face, 1)!!, 0.001f)
    }

}
