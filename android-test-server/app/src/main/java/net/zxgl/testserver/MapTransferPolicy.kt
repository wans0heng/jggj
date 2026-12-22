package net.zxgl.testserver

/**
 * CSTransfer target_list contract:
 * - fields[0]: target scene SN
 * - PAID_TRANSFER additionally carries target X/Y/Z in centimeters
 *   (client serializes each world coordinate multiplied by 100).
 */
internal object MapTransferPolicy {
    const val WORLD_MAP_TRANSFER = 1
    const val TELEPORTER_TRANSFER = 2
    const val PAID_TRANSFER = 11
    const val CLIENT_COORDINATE_SCALE = 100f

    data class TargetPosition(val x: Float, val y: Float, val z: Float)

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

    /**
     * Paid map-click flight has a position tail after scene SN. Do not silently
     * replace it with the scene entry point: that makes the avatar appear to
     * load and then return to the same spawn location.
     */
    fun paidTargetPosition(transferType: Int, targets: List<Int>): TargetPosition? {
        if (transferType != PAID_TRANSFER || targets.size < 4) return null
        val position = TargetPosition(
            targets[1] / CLIENT_COORDINATE_SCALE,
            targets[2] / CLIENT_COORDINATE_SCALE,
            targets[3] / CLIENT_COORDINATE_SCALE
        )
        if (!position.x.isFinite() || !position.y.isFinite() || !position.z.isFinite()) return null
        if (kotlin.math.abs(position.x) > 100_000f ||
            kotlin.math.abs(position.y) > 100_000f ||
            kotlin.math.abs(position.z) > 100_000f) return null
        return position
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
