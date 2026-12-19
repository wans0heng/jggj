package net.zxgl.testserver

/**
 * Per-connection visibility bookkeeping for the scene-ready (60002) handshake.
 *
 * The C# reference clears its session monster set before force-resending monsters,
 * because the client clears ActorMgr while loading the scene.
 */
internal object SceneMonsterVisibility {
    fun resetForSceneReady(sentMonsterIds: MutableSet<Long>) {
        sentMonsterIds.clear()
    }
}
