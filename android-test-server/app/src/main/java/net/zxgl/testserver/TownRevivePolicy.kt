package net.zxgl.testserver

/** Resurgence IDs confirmed by ZxGame/Scene.cs TOWN_REVIVE. */
internal object TownRevivePolicy {
    private val townTypes = setOf(4, 10, 11, 12, 24, 41, 51, 52, 53, 55)

    fun isTownRevive(type: Int): Boolean = type in townTypes
}
