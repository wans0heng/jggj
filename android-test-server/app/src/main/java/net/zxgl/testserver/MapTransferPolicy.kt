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

    fun targetSceneSn(transferType: Int, targets: List<Int>): Int? {
        if (transferType != WORLD_MAP_TRANSFER && transferType != TELEPORTER_TRANSFER) return null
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
