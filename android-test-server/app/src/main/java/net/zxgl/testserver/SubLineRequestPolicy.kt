package net.zxgl.testserver

/**
 * Defensive parsing for the client-controlled 60043 sub-line pagination fields.
 * Keep scene comparison in Long space: narrowing first can make an out-of-range
 * scene number wrap around and accidentally match the active scene.
 */
internal object SubLineRequestPolicy {
    fun matchesActiveScene(requestedSceneSn: Long, activeSceneSn: Int): Boolean =
        requestedSceneSn == activeSceneSn.toLong()

    fun page(rawPage: Long): Int =
        rawPage.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()

    fun pageSize(rawPageSize: Long): Int =
        rawPageSize.coerceIn(1L, 50L).toInt()
}
