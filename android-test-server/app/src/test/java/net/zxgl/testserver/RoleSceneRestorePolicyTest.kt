package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class RoleSceneRestorePolicyTest {
    private val supported = setOf(301, 302, 303, 304, 305, 306)

    @Test
    fun preservesOnlyKnownScenesWithVerifiedSpawnData() {
        assertEquals(
            RoleSceneRestorePolicy.Decision(302, true),
            RoleSceneRestorePolicy.resolve(302, 301, supported) { it == 302 }
        )
    }

    @Test
    fun fallsBackToOrdinaryDefaultAndDiscardsSavedPositionForDungeonScene() {
        assertEquals(
            RoleSceneRestorePolicy.Decision(301, false),
            RoleSceneRestorePolicy.resolve(1003, 301, supported) { true }
        )
    }

    @Test
    fun fallsBackWhenSceneHasNoVerifiedSpawnData() {
        assertEquals(
            RoleSceneRestorePolicy.Decision(301, false),
            RoleSceneRestorePolicy.resolve(303, 301, supported) { false }
        )
    }

    @Test
    fun fallsBackForUnknownOrInvalidSceneNumbers() {
        for (scene in listOf(0, -1, 999999)) {
            assertEquals(
                RoleSceneRestorePolicy.Decision(301, false),
                RoleSceneRestorePolicy.resolve(scene, 301, supported) { true }
            )
        }
    }
}
