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

class MagicEquipSnapshotTest {
    @Test
    fun freshRoleGetsOnlyBirthSkillWhenItIsLearned() {
        assertEquals(listOf(101), selectMagicEquipSnapshot(false, emptyMap(), 1))
        assertEquals(emptyList<Int>(), selectMagicEquipSnapshot(false, emptyMap(), 0))
    }

    @Test
    fun explicitClearNeverRestoresBirthSkill() {
        assertEquals(emptyList<Int>(), selectMagicEquipSnapshot(true, mapOf(0 to emptyList()), 1))
    }

    @Test
    fun persistedOtherGroupRemainsSelectableButDoesNotInventBirthSkill() {
        assertEquals(listOf(201), selectMagicEquipSnapshot(true, mapOf(0 to emptyList(), 1 to listOf(201)), 1))
        assertEquals(emptyList<Int>(), selectMagicEquipSnapshot(true, emptyMap(), 1))
    }
}
