package net.zxgl.testserver

/**
 * CSTransfer type 1 is the original client's WORLD_MAP_TRANSFER contract.
 * Other transfer modes have different TargetList layouts and must never be
 * interpreted as a world-map scene SN.
 */
internal object MapTransferPolicy {
    const val WORLD_MAP_TRANSFER = 1

    fun targetSceneSn(transferType: Int, targets: List<Int>): Int? {
        if (transferType != WORLD_MAP_TRANSFER) return null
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
