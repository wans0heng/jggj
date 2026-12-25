package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class MagicEquipGroupsTest {
    @Test
    fun onlyTheTwoClientDefinedGroupsAreAccepted() {
        assertEquals(true, isValidMagicEquipGroup(1))
        assertEquals(true, isValidMagicEquipGroup(2))
        assertEquals(false, isValidMagicEquipGroup(0))
        assertEquals(false, isValidMagicEquipGroup(3))
        assertEquals(false, isValidMagicEquipGroup(-1))
    }

    @Test
    fun explicitEmptyRequestedGroupDoesNotFallBackToAnotherGroup() {
        val groups = mapOf(1 to emptyList(), 2 to listOf(101, 102))
        assertEquals(emptyList<Int>(), selectMagicEquipGroup(groups, 1, fallbackToOtherGroups = false))
    }

    @Test
    fun missingOrEmptyGroupMayUseFallbackOnlyWhenExplicitlyAllowed() {
        val groups = mapOf(1 to emptyList(), 2 to listOf(101, 102))
        assertEquals(listOf(101, 102), selectMagicEquipGroup(groups, 1))
        assertEquals(emptyList<Int>(), selectMagicEquipGroup(groups, 1, fallbackToOtherGroups = false))
    }

    @Test
    fun nonEmptyRequestedGroupAlwaysWinsOverFallback() {
        val groups = mapOf(1 to listOf(201), 2 to listOf(101, 102))
        assertEquals(listOf(201), selectMagicEquipGroup(groups, 1, fallbackToOtherGroups = false))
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
        assertEquals(emptyList<Int>(), selectMagicEquipSnapshot(true, mapOf(1 to emptyList()), 1))
    }

    @Test
    fun fullSnapshotNeverFallsBackToAnotherGroupWhenDefaultGroupIsEmpty() {
        assertEquals(emptyList<Int>(), selectMagicEquipSnapshot(true, mapOf(1 to emptyList(), 2 to listOf(201)), 1))
        assertEquals(emptyList<Int>(), selectMagicEquipSnapshot(true, mapOf(2 to listOf(201)), 1))
    }

    @Test
    fun fullSnapshotUsesClientDefaultGroupOne() {
        assertEquals(listOf(202), selectMagicEquipSnapshot(true, mapOf(1 to listOf(202), 2 to listOf(201)), 1))
    }

    @Test
    fun fullSnapshotCanSelectAnExplicitlyConfiguredDefaultGroup() {
        assertEquals(listOf(201), selectMagicEquipSnapshot(true, mapOf(1 to listOf(202), 2 to listOf(201)), 1, defaultGroup = 2))
    }
}

class MagicEquipRequestNormalizationTest {
    @Test
    fun clientSkillIdsResolveToLearnedWrapperSns() {
        assertEquals(
            listOf(1206, 1502),
            resolveMagicEquipRequestSns(listOf(12, 15), setOf(101, 1206, 1502), mapOf(1 to 101, 12 to 1206, 15 to 1502))
        )
    }

    @Test
    fun directWrapperSnsRemainSupported() {
        assertEquals(
            listOf(101, 1206),
            resolveMagicEquipRequestSns(listOf(101, 1206), setOf(101, 1206), mapOf(1 to 101, 12 to 1206))
        )
    }

    @Test
    fun unlearnedSkillIdRejectsTheWholeRequest() {
        assertEquals(
            null,
            resolveMagicEquipRequestSns(listOf(12, 99), setOf(1206), mapOf(12 to 1206))
        )
    }

    @Test
    fun allEmptyClientSlotsNormalizeToAnExplicitClear() {
        assertEquals(emptyList<Int>(), normalizeMagicEquipRequestSlots(List(10) { -1 }))
    }

    @Test
    fun emptySentinelsAreRemovedWithoutChangingOccupiedSkillOrder() {
        assertEquals(listOf(101, 1201), normalizeMagicEquipRequestSlots(listOf(-1, 101, -1, 1201, -1)))
    }

    @Test
    fun unexpectedNegativeValuesAreNotSilentlyTreatedAsEmpty() {
        assertEquals(listOf(-2, 101), normalizeMagicEquipRequestSlots(listOf(-2, -1, 101)))
    }
}

class MagicEquipSkillTypeTest {
    @Test
    fun birthSkillTypeThreeUsesTheSameSlotContractAsTheSyncSnapshot() {
        assertEquals(true, isMagicEquipSkillTypeAllowed(3))
        assertEquals(true, isMagicEquipSkillTypeAllowed(1))
        assertEquals(true, isMagicEquipSkillTypeAllowed(2))
        assertEquals(false, isMagicEquipSkillTypeAllowed(5))
        assertEquals(false, isMagicEquipSkillTypeAllowed(6))
    }
}


class MagicSlotCountTest {
    @Test
    fun eachOccupiedSlotConsumesExactlyOneFromTheTotal() {
        assertEquals(10, remainingMagicSlotCount(10, 0))
        assertEquals(9, remainingMagicSlotCount(10, 1))
        assertEquals(8, remainingMagicSlotCount(10, 2))
        assertEquals(5, remainingMagicSlotCount(10, 5))
        assertEquals(0, remainingMagicSlotCount(10, 10))
    }

    @Test
    fun remainingSlotsNeverBecomeNegative() {
        assertEquals(0, remainingMagicSlotCount(10, 11))
        assertEquals(0, remainingMagicSlotCount(0, 1))
    }
}


class MagicEquipLocOffsetTest {
    @Test
    fun groupOneUsesClientLocRangeStartingAtOne() {
        assertEquals(1, magicEquipLocOffset(1))
    }

    @Test
    fun groupTwoUsesClientLocRangeStartingAtTwentyOne() {
        assertEquals(21, magicEquipLocOffset(2))
    }

    @Test(expected = IllegalArgumentException::class)
    fun unsupportedGroupHasNoClientLocRange() {
        magicEquipLocOffset(3)
    }
}
