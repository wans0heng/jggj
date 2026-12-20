package net.zxgl.testserver

import org.junit.Assert.assertTrue
import org.junit.Test

class SceneMonsterVisibilityTest {
    @Test
    fun sceneReadyClearsPreviouslySentIdsSoVisibleMonstersCanBeResent() {
        val sentMonsterIds = mutableSetOf(30102018L, 30102019L, 30102101L)

        SceneMonsterVisibility.resetForSceneReady(sentMonsterIds)

        assertTrue(sentMonsterIds.isEmpty())
    }
}
