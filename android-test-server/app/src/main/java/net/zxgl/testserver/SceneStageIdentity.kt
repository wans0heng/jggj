package net.zxgl.testserver

/**
 * DStage.Id is a decimal scene-instance identity. The original client checks
 * StageInfo.Id / 1000 == StageInfo.Sn before allowing navigation/transfer.
 */
internal object SceneStageIdentity {
    const val SCENE_ID_MULTIPLIER = 1_000L

    fun encode(sceneSn: Int, instanceSuffix: Int): Long {
        require(sceneSn > 0) { "scene SN must be positive" }
        require(instanceSuffix in 1..999) { "scene instance suffix must be in 1..999" }
        return sceneSn.toLong() * SCENE_ID_MULTIPLIER + instanceSuffix
    }

    fun matchesScene(stageId: Long, sceneSn: Int): Boolean =
        stageId > 0L && sceneSn > 0 &&
            stageId / SCENE_ID_MULTIPLIER == sceneSn.toLong()
}
