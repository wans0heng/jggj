package net.zxgl.testserver

/**
 * Original CSTransfer contract (源码/ZxGame/Scene.cs):
 * WORLD_MAP_TRANSFER (1) and TELEPORTER_TRANSFER (2) both carry target scene SN
 * in TargetList[0]. SWITCH_LINE_TRANSFER (4) is not a scene transfer and must
 * not be reinterpreted as a scene SN.
 */
internal object MapTransferPolicy {
    const val WORLD_MAP_TRANSFER = 1
    const val TELEPORTER_TRANSFER = 2
    const val PAID_TRANSFER = 11

    // Verified from the supplied original conf_Scene.tsv isTransfer column.
    // Only scenes whose flag has been checked are allowed; unknown scenes fail closed.
    private val transferAllowedByScene = mapOf(
        301 to true, 302 to true, 303 to true,
        304 to true, 305 to true, 306 to true,
        1003 to false
    )

    fun canTransferFrom(currentSceneSn: Int): Boolean =
        transferAllowedByScene[currentSceneSn] == true

    fun targetSceneSn(transferType: Int, targets: List<Int>): Int? {
        if (transferType != WORLD_MAP_TRANSFER && transferType != TELEPORTER_TRANSFER && transferType != PAID_TRANSFER) return null
        return targets.firstOrNull()?.takeIf { it > 0 }
    }

    fun isSupportedTarget(
        targetSceneSn: Int?,
        supportedSceneSns: Set<Int>,
        hasVerifiedSpawnData: (Int) -> Boolean
    ): Boolean {
        val sceneSn = targetSceneSn ?: return false
        return sceneSn in supportedSceneSns && hasVerifiedSpawnData(sceneSn)
    }
}
