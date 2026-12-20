package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneInstanceRegistryTest {
    @Test
    fun normalLineIsSharedOnlyByMatchingSceneAndLine() {
        val registry = SceneInstanceRegistry()
        val first = registry.enterNormal(11L, 301, 1)
        val same = registry.enterNormal(12L, 301, 1)
        val otherLine = registry.enterNormal(13L, 301, 2)
        val otherScene = registry.enterNormal(14L, 302, 1)

        assertEquals(first, same)
        assertNotEquals(first, otherLine)
        assertNotEquals(first, otherScene)
        assertTrue(registry.sameInstance(11L, 12L))
        assertFalse(registry.sameInstance(11L, 13L))
        assertFalse(registry.sameInstance(11L, 14L))
    }

    @Test
    fun dungeonCopyIsUniqueAndPartyMembersShareOnlyThatCopy() {
        val registry = SceneInstanceRegistry()
        val first = registry.createDungeon(501, 7001L, listOf(11L, 12L, 13L))!!
        val second = registry.createDungeon(501, 7002L, listOf(21L, 22L))!!

        assertEquals(SceneInstanceKey.Kind.DUNGEON, first.kind)
        assertNotEquals(first.instanceId, second.instanceId)
        assertTrue(registry.sameInstance(11L, 12L))
        assertFalse(registry.sameInstance(11L, 21L))
        assertEquals(setOf(11L, 12L, 13L), registry.members(first))
        assertFalse(registry.enterDungeon(21L, first))
        assertTrue(registry.enterDungeon(13L, first))
    }

    @Test
    fun closingDungeonClearsOnlyItsRoleBindings() {
        val registry = SceneInstanceRegistry()
        val dungeon = registry.createDungeon(501, 7001L, listOf(11L, 12L))!!
        registry.enterNormal(21L, 301)

        assertTrue(registry.closeDungeon(dungeon))
        assertNull(registry.current(11L))
        assertNull(registry.current(12L))
        assertEquals(SceneInstanceKey.normal(301), registry.current(21L))
        assertFalse(registry.closeDungeon(dungeon))
    }

    @Test
    fun rejectsInvalidDungeonMembership() {
        val registry = SceneInstanceRegistry()
        assertNull(registry.createDungeon(501, 0L, listOf(11L)))
        assertNull(registry.createDungeon(501, 7001L, listOf(11L, 11L)))
        assertFalse(registry.enterDungeon(11L, SceneInstanceKey.normal(301)))
    }
}
