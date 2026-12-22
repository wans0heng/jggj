package net.zxgl.testserver

/** Resolves persisted scene state before a role is published to the ordinary scene. */
internal object RoleSceneRestorePolicy {
    data class Decision(val sceneSn: Int, val restoreSavedPosition: Boolean)

    fun resolve(
        savedSceneSn: Int,
        defaultSceneSn: Int,
        supportedSceneSns: Set<Int>,
        hasVerifiedSpawnData: (Int) -> Boolean
    ): Decision {
        val valid = savedSceneSn > 0 &&
            savedSceneSn in supportedSceneSns &&
            hasVerifiedSpawnData(savedSceneSn)
        return if (valid) Decision(savedSceneSn, true)
        else Decision(defaultSceneSn, false)
    }
}
