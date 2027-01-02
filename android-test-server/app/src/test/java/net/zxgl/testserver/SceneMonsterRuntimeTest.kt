package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

class SceneMonsterRuntimeTest {
    private fun spawn() = SceneMonsterRuntime.Spawn(301, 30102018L, 1, 0f, 0f)

    @Test
    fun configuredCreatureHpIsUsedForSharedStateAndRespawn() {
        val runtime = SceneMonsterRuntime()
        val configured = SceneMonsterRuntime.Spawn(301, 30102018L, 1, 0f, 0f, 79f)
        val initial = runtime.ensure(configured, 0L)
        assertEquals(79f, initial.maxHp, 0f)
        assertEquals(79f, initial.hp, 0f)
        runtime.damage(301, 30102018L, 80f, 1_000L, 25_000L)
        val respawn = runtime.respawnIfDue(301, 30102018L, 26_000L, observerPresent = true)
        assertNotNull(respawn)
        assertEquals(79f, respawn!!.maxHp, 0f)
        assertEquals(79f, respawn.hp, 0f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidConfiguredMonsterHpIsRejected() {
        SceneMonsterRuntime().ensure(
            SceneMonsterRuntime.Spawn(301, 30102018L, 1, 0f, 0f, Float.NaN),
            0L
        )
    }

    @Test(expected = IllegalStateException::class)
    fun observersCannotReconfigureOneSharedSpawnWithDifferentMaxHp() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(SceneMonsterRuntime.Spawn(301, 30102018L, 1, 0f, 0f, 79f), 0L)
        runtime.ensure(SceneMonsterRuntime.Spawn(301, 30102018L, 1, 0f, 0f, 80f), 1L)
    }

    @Test
    fun authoritativeMonsterLevelIsRetainedInSnapshotsAndRespawn() {
        val runtime = SceneMonsterRuntime()
        val configured = SceneMonsterRuntime.Spawn(301, 30102018L, 37, 0f, 0f)
        assertEquals(37, runtime.ensure(configured, 0L).level)
        assertEquals(37, runtime.snapshot(301, 30102018L)!!.level)
        runtime.damage(301, 30102018L, 100_000f, 1_000L)
        val respawn = runtime.respawnIfDue(301, 30102018L, 26_000L, observerPresent = true)
        assertEquals(37, respawn!!.level)
    }

    @Test(expected = IllegalStateException::class)
    fun observersCannotReconfigureOneSharedSpawnWithDifferentLevel() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(SceneMonsterRuntime.Spawn(301, 30102018L, 37, 0f, 0f), 0L)
        runtime.ensure(SceneMonsterRuntime.Spawn(301, 30102018L, 38, 0f, 0f), 1L)
    }

    @Test
    fun twoObserversReadOneSharedHpAndDeathState() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 1_000L)
        val hit = runtime.damage(301, 30102018L, 20f, 2_000L)!!
        assertEquals(40f, hit.hp, 0f)
        assertEquals(40f, runtime.snapshot(301, 30102018L)!!.hp, 0f)
        assertFalse(runtime.snapshot(301, 30102018L)!!.dead)
        val kill = runtime.damage(301, 30102018L, 50f, 3_000L)!!
        assertTrue(kill.killedNow)
        assertTrue(runtime.snapshot(301, 30102018L)!!.dead)
        assertNull(runtime.damage(301, 30102018L, 1f, 4_000L))
    }

    @Test
    fun concurrentHitsCanOnlyProduceOneKillTransition() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 0L)
        val pool = Executors.newFixedThreadPool(8)
        val gate = CountDownLatch(1)
        val results = (1..8).map {
            pool.submit<Boolean> {
                gate.await()
                runtime.damage(301, 30102018L, 100f, 10_000L)?.killedNow == true
            }
        }
        gate.countDown()
        val kills = results.count { it.get() }
        pool.shutdownNow()
        assertEquals(1, kills)
    }

    @Test
    fun respawnOccursOnceAndRestoresFullHp() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 0L)
        runtime.damage(301, 30102018L, 100f, 1_000L, 25_000L)
        assertNull(runtime.respawnIfDue(301, 30102018L, 25_999L, observerPresent = true))
        val respawn = runtime.respawnIfDue(301, 30102018L, 26_000L, observerPresent = true)
        assertNotNull(respawn)
        assertEquals(60f, respawn!!.hp, 0f)
        assertFalse(respawn.dead)
        assertNull(runtime.respawnIfDue(301, 30102018L, 27_000L, observerPresent = true))
    }

    @Test
    fun delayedMonsterAttackIsInvalidatedWhenSharedMonsterDiesAndResumesAfterRespawn() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 0L)
        assertTrue(runtime.isAlive(301, 30102018L))
        val kill = runtime.damage(301, 30102018L, 60f, 1_000L)
        assertTrue(kill!!.killedNow)
        assertFalse(runtime.isAlive(301, 30102018L))
        assertFalse(runtime.isAlive(302, 30102018L))
        assertNotNull(runtime.respawnIfDue(301, 30102018L, 26_000L, observerPresent = true))
        assertTrue(runtime.isAlive(301, 30102018L))
    }

    @Test
    fun respawnWaitsForCooldownAndAnActiveNearbyObserver() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 0L)
        runtime.damage(301, 30102018L, 100f, 1_000L)
        assertNull(runtime.respawnIfDue(301, 30102018L, 40_000L, observerPresent = false))
        assertTrue(runtime.snapshot(301, 30102018L)!!.dead)
        assertNull(runtime.respawnIfDue(301, 30102018L, 25_999L, observerPresent = true))
        val respawn = runtime.respawnIfDue(301, 30102018L, 26_000L, observerPresent = true)
        assertNotNull(respawn)
        assertFalse(respawn!!.dead)
    }

    @Test
    fun respawnSweepIsClaimedOncePerSceneIntervalAcrossWorkers() {
        val runtime = SceneMonsterRuntime()
        val pool = Executors.newFixedThreadPool(8)
        val gate = CountDownLatch(1)
        val claims = (1..8).map {
            pool.submit<Boolean> {
                gate.await()
                runtime.claimRespawnSweep(301, 10_000L)
            }
        }
        gate.countDown()
        assertEquals(1, claims.count { it.get() })
        pool.shutdownNow()
        assertFalse(runtime.claimRespawnSweep(301, 10_100L))
        assertTrue(runtime.claimRespawnSweep(301, 10_450L))
        assertTrue(runtime.claimRespawnSweep(302, 10_100L))
    }

    @Test
    fun sharedSnapshotRetainsAuthoritativeMonsterPositionAfterAiMovement() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 0L)
        val moved = runtime.tickAi(301, 30102018L, 1_000L, 7f, 0f, 1f, 0f)
        assertNotNull(moved)
        assertEquals(1.75f, moved!!.currentX, 0.001f)
        val observerSnapshot = runtime.snapshot(301, 30102018L)!!
        assertEquals(moved.currentX, observerSnapshot.x, 0f)
        assertEquals(moved.currentZ, observerSnapshot.z, 0f)
    }

    @Test
    fun leavingAViewDoesNotDeleteSceneMonsterState() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 0L)
        runtime.damage(301, 30102018L, 15f, 1_000L)
        // Session visibility is deliberately not represented in this scene-owned runtime.
        assertEquals(45f, runtime.snapshot(301, 30102018L)!!.hp, 0f)
    }

    @Test
    fun deadSnapshotsReturnOnlyDeadEntitiesInTheRequestedScene() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 0L)
        runtime.ensure(SceneMonsterRuntime.Spawn(301, 30102019L, 1, 1f, 1f), 0L)
        runtime.ensure(SceneMonsterRuntime.Spawn(302, 30102018L, 1, 0f, 0f), 0L)
        runtime.damage(301, 30102018L, 60f, 1_000L)
        assertEquals(listOf(30102018L), runtime.deadSnapshots(301).map { it.spawnSn })
        assertTrue(runtime.deadSnapshots(302).isEmpty())
        assertNotNull(runtime.respawnIfDue(301, 30102018L, 26_000L, observerPresent = true))
        assertTrue(runtime.deadSnapshots(301).isEmpty())
    }

    @Test
    fun snapshotsReturnOnlyEntitiesIndexedForTheRequestedScene() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 0L)
        runtime.ensure(SceneMonsterRuntime.Spawn(301, 30102019L, 1, 1f, 1f), 0L)
        runtime.ensure(SceneMonsterRuntime.Spawn(302, 30102018L, 1, 0f, 0f), 0L)

        assertEquals(listOf(30102018L, 30102019L), runtime.snapshots(301).map { it.spawnSn }.sorted())
        assertEquals(listOf(30102018L), runtime.snapshots(302).map { it.spawnSn })
        assertTrue(runtime.snapshots(303).isEmpty())
    }

    @Test
    fun sameSpawnNumberInDifferentScenesHasIndependentState() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 0L)
        runtime.ensure(SceneMonsterRuntime.Spawn(302, 30102018L, 1, 0f, 0f), 0L)
        runtime.damage(301, 30102018L, 30f, 1_000L)
        assertEquals(60f, runtime.snapshot(302, 30102018L)!!.hp, 0f)
    }

    @Test
    fun sameSceneAndSpawnHaveIndependentMonsterStatePerLine() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(SceneMonsterRuntime.Spawn(301, 30102018L, 1, 0f, 0f, 60f, 1), 0L)
        runtime.ensure(SceneMonsterRuntime.Spawn(301, 30102018L, 1, 0f, 0f, 90f, 2), 0L)
        runtime.damage(301, 30102018L, 20f, 1_000L, lineNum = 1)
        assertEquals(40f, runtime.snapshot(301, 30102018L, 1)!!.hp, 0f)
        assertEquals(90f, runtime.snapshot(301, 30102018L, 2)!!.hp, 0f)
        assertEquals(1, runtime.snapshots(301, 1).single().lineNum)
        assertEquals(2, runtime.snapshots(301, 2).single().lineNum)
    }

    @Test
    fun respawnSweepWindowsAreIndependentPerLine() {
        val runtime = SceneMonsterRuntime()
        assertTrue(runtime.claimRespawnSweep(301, 10_000L, lineNum = 1))
        assertTrue(runtime.claimRespawnSweep(301, 10_000L, lineNum = 2))
        assertFalse(runtime.claimRespawnSweep(301, 10_100L, lineNum = 1))
    }

    @Test
    fun onlyOneSessionWorkerCanClaimEachSceneAiTickWindow() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 0L)
        val pool = Executors.newFixedThreadPool(8)
        val gate = CountDownLatch(1)
        val claims = (1..8).map {
            pool.submit<Boolean> {
                gate.await()
                runtime.claimAiTick(301, 30102018L, 5_000L)
            }
        }
        gate.countDown()
        assertEquals(1, claims.count { it.get() })
        pool.shutdownNow()
        assertFalse(runtime.claimAiTick(301, 30102018L, 5_100L))
        assertTrue(runtime.claimAiTick(301, 30102018L, 5_500L))
    }

    @Test
    fun sharedAiTickIsAtomicWithEntityState() {
        val runtime = SceneMonsterRuntime()
        runtime.ensure(spawn(), 0L)
        val pool = Executors.newFixedThreadPool(8)
        val gate = CountDownLatch(1)
        val ticks = (1..8).map {
            pool.submit<Boolean> {
                gate.await()
                runtime.tickAi(301, 30102018L, 10_000L, 7f, 0f, 1f, 0f) != null
            }
        }
        gate.countDown()
        assertEquals(1, ticks.count { it.get() })
        pool.shutdownNow()
        assertNull(runtime.tickAi(301, 30102018L, 10_100L, 7f, 0f, 1f, 0f))
    }

}
