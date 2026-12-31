package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class MagicEquipGroupsTest {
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
        assertEquals(List(10) { -1 }, normalizeMagicEquipRequestSlots(List(10) { -1 }))
        assertEquals(List(10) { -1 }, resolveMagicEquipRequestSns(
            normalizeMagicEquipRequestSlots(List(10) { -1 }), setOf(101), mapOf(1 to 101)
        ))
    }

    @Test
    fun emptySentinelsPreserveTheirOriginalSlotPositions() {
        val request = normalizeMagicEquipRequestSlots(listOf(12, -1, 13, -1))
        assertEquals(listOf(12, -1, 13, -1), request)
        assertEquals(listOf(1206, -1, 1302, -1),
            resolveMagicEquipRequestSns(request, setOf(1206, 1302), mapOf(12 to 1206, 13 to 1302)))
    }

    @Test
    fun slotLocationsKeepGapsInsteadOfCompactingSkills() {
        assertEquals(mapOf(1206 to 0, 1302 to 2), magicEquipSlotLocations(listOf(1206, -1, 1302, -1)))
    }

    @Test
    fun unexpectedNegativeValuesAreNotSilentlyTreatedAsEmpty() {
        assertEquals(listOf(-2, -1, 101), normalizeMagicEquipRequestSlots(listOf(-2, -1, 101)))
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

class MagicEquipSkillIdResolutionTest {
    @Test
    fun sameSkillIdAlwaysResolvesToHighestLearnedWrapperLevel() {
        val resolved = resolveLearnedWrapperBySkillId(
            listOf(
                Triple(12, 1202, 2),
                Triple(13, 1302, 2),
                Triple(12, 1206, 6)
            )
        )
        assertEquals(mapOf(12 to 1206, 13 to 1302), resolved)
    }

    @Test
    fun resolutionIsIndependentOfDatabaseIterationOrder() {
        val a = listOf(Triple(12, 1202, 2), Triple(12, 1206, 6), Triple(13, 1302, 2))
        val b = listOf(Triple(13, 1302, 2), Triple(12, 1206, 6), Triple(12, 1202, 2))
        assertEquals(resolveLearnedWrapperBySkillId(a), resolveLearnedWrapperBySkillId(b))
    }

    @Test
    fun twoDifferentSkillsKeepTheirOriginalSlotIndexesAfterSequentialUpdates() {
        val first = listOf(1206, -1, 1302, -1)
        val second = listOf(1206, -1, 1302, -1)
        assertEquals(mapOf(1206 to 0, 1302 to 2), magicEquipSlotLocations(first))
        assertEquals(mapOf(1206 to 0, 1302 to 2), magicEquipSlotLocations(second))
    }
}
