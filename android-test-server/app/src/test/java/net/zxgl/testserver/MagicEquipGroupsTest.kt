package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class MagicEquipGroupsTest {
    @Test
    fun explicitEmptyRequestedGroupDoesNotFallBackToAnotherGroup() {
        val groups = mapOf(0 to emptyList(), 1 to listOf(101, 102))
        assertEquals(emptyList<Int>(), selectMagicEquipGroup(groups, 0, fallbackToOtherGroups = false))
    }

    @Test
    fun missingOrEmptyGroupMayUseFallbackOnlyWhenExplicitlyAllowed() {
        val groups = mapOf(0 to emptyList(), 1 to listOf(101, 102))
        assertEquals(listOf(101, 102), selectMagicEquipGroup(groups, 0))
        assertEquals(emptyList<Int>(), selectMagicEquipGroup(groups, 0, fallbackToOtherGroups = false))
    }

    @Test
    fun nonEmptyRequestedGroupAlwaysWinsOverFallback() {
        val groups = mapOf(0 to listOf(201), 1 to listOf(101, 102))
        assertEquals(listOf(201), selectMagicEquipGroup(groups, 0, fallbackToOtherGroups = false))
    }
}
