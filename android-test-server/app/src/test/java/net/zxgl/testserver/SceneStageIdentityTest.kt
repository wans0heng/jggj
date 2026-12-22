package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Regression coverage for the original client's StageInfo.Id / 1000 guard.
class SceneStageIdentityTest {
    @Test
    fun normalSceneIdentityMatchesClientDecimalSceneCheck() {
        val stageId = SceneStageIdentity.encode(301, 1)
        assertEquals(301001L, stageId)
        assertTrue(SceneStageIdentity.matchesScene(stageId, 301))
        assertFalse(SceneStageIdentity.matchesScene(stageId, 302))
    }

    @Test
    fun currentHighBitIdentityIsRejectedByClientSceneCheck() {
        val oldStageId = (1L shl 32) or 301L
        assertFalse(SceneStageIdentity.matchesScene(oldStageId, 301))
    }

    @Test
    fun suffixMustRemainInsideTheSceneThousandRange() {
        assertEquals(1003001L, SceneStageIdentity.encode(1003, 1))
        assertFalse(SceneStageIdentity.matchesScene(SceneStageIdentity.encode(301, 1), 1003))
    }
}
