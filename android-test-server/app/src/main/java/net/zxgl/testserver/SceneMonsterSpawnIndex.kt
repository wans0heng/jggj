package net.zxgl.testserver

/**
 * Immutable scene partition for spawn data. Keeps hot visibility/transfer lookups
 * proportional to the requested scene instead of all supported maps.
 */
internal class SceneMonsterSpawnIndex<T>(
    spawns: Iterable<T>,
    sceneOf: (T) -> Int
) {
    private val byScene: Map<Int, List<T>> = spawns.groupBy(sceneOf)

    fun inScene(sceneSn: Int): List<T> = byScene[sceneSn].orEmpty()

    fun hasScene(sceneSn: Int): Boolean = byScene[sceneSn]?.isNotEmpty() == true
}
