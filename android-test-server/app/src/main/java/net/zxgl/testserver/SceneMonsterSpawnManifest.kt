package net.zxgl.testserver

/**
 * Full-map monster spawn counts verified against the original C# SpawnData TSV files.
 * A scene is not considered ready when its packaged asset is incomplete.
 */
internal object SceneMonsterSpawnManifest {
    private val expectedCounts = mapOf(
        301 to 465,
        302 to 458,
        303 to 522,
        304 to 435,
        305 to 383,
        306 to 425
    )

    fun expectedMonsterCount(sceneSn: Int): Int =
        expectedCounts[sceneSn] ?: error("unsupported monster scene $sceneSn")

    fun allSceneCounts(): Map<Int, Int> = expectedCounts
}
