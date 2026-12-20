package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneMonsterSpawnIndexTest {
    private data class Spawn(val sceneSn: Int, val spawnSn: Long)

    @Test
    fun partitionsSpawnsWithoutLeakingOtherScenes() {
        val index = SceneMonsterSpawnIndex(
            listOf(Spawn(301, 1), Spawn(302, 2), Spawn(301, 3), Spawn(306, 4))
        ) { it.sceneSn }

        assertEquals(listOf(1L, 3L), index.inScene(301).map { it.spawnSn })
        assertEquals(listOf(2L), index.inScene(302).map { it.spawnSn })
        assertTrue(index.inScene(303).isEmpty())
        assertTrue(index.hasScene(306))
        assertFalse(index.hasScene(305))
    }

    @Test
    fun emptyAndUnknownScenesReturnNoSpawns() {
        val index = SceneMonsterSpawnIndex(emptyList<Spawn>()) { it.sceneSn }
        assertTrue(index.inScene(301).isEmpty())
        assertFalse(index.hasScene(301))
    }
}
