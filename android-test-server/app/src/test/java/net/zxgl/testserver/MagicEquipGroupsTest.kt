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
    fun allEmptyClientSlotsNormalizeToAnExplicitTenSlotClear() {
        assertEquals(List(10) { -1 }, normalizeMagicEquipRequestSlots(List(10) { -1 }))
        assertEquals(List(10) { -1 }, normalizeMagicEquipRequestSlots(emptyList()))
        assertEquals(List(10) { -1 }, resolveMagicEquipRequestSns(
            normalizeMagicEquipRequestSlots(List(10) { -1 }), setOf(101), mapOf(1 to 101)
        ))
    }

    @Test
    fun emptySentinelsPreserveTheirOriginalSlotPositions() {
        val request = normalizeMagicEquipRequestSlots(listOf(12, -1, 13, -1))
        assertEquals(listOf(12, -1, 13, -1, -1, -1, -1, -1, -1, -1), request)
        assertEquals(listOf(1206, -1, 1302, -1, -1, -1, -1, -1, -1, -1),
            resolveMagicEquipRequestSns(request, setOf(1206, 1302), mapOf(12 to 1206, 13 to 1302)))
    }

    @Test
    fun firstProgrammeUsesClientLocOneThroughTenAndPreservesGaps() {
        assertEquals(mapOf(1206 to 1, 1302 to 3), magicEquipSlotLocations(listOf(1206, -1, 1302, -1), 1))
    }

    @Test
    fun secondProgrammeUsesClientLocTwentyOneThroughThirty() {
        assertEquals(mapOf(1206 to 21, 1302 to 23), magicEquipSlotLocations(listOf(1206, -1, 1302, -1), 2))
    }

    @Test
    fun ordinaryProgrammeOneHasExactlyTenVisibleLocations() {
        val ten = normalizeMagicEquipRequestSlots(listOf(1206, -1, 1302))
        assertEquals(10, ten.size)
        assertEquals(mapOf(1206 to 1, 1302 to 3), magicEquipSlotLocations(ten, 1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownProgrammeCannotSilentlyUseWrongLocRange() {
        magicEquipSlotLocations(listOf(1206), 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun unexpectedNegativeValuesAreRejected() {
        normalizeMagicEquipRequestSlots(listOf(-2, 101))
    }

    @Test(expected = IllegalArgumentException::class)
    fun moreThanTenOrdinarySlotsAreRejected() {
        normalizeMagicEquipRequestSlots(List(11) { 101 })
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
    fun allTenSlotsPreserveTheirExactIndexes() {
        val tenSlots = listOf(1101, 1202, 1303, 1404, 1505, 1606, 1707, 1808, 1909, 2010)
        assertEquals(10, tenSlots.size)
        assertEquals(
            tenSlots.mapIndexed { index, sn -> sn to (index + 1) }.toMap(),
            magicEquipSlotLocations(tenSlots, 1)
        )
    }

    @Test
    fun replacingOneOfTenSlotsDoesNotMoveOrEraseTheOtherNine() {
        val before = listOf(1101, 1202, 1303, 1404, 1505, 1606, 1707, 1808, 1909, 2010)
        val after = before.toMutableList().apply { this[7] = 2808 }
        val beforeLocations = magicEquipSlotLocations(before)
        val afterLocations = magicEquipSlotLocations(after)

        assertEquals(10, after.size)
        assertEquals(8, afterLocations[2808])
        before.forEachIndexed { index, sn ->
            if (index != 7) assertEquals(index + 1, afterLocations[sn])
        }
        assertEquals(false, afterLocations.containsKey(1808))
        assertEquals(10, afterLocations.size)
    }

    @Test
    fun tenSlotsWithEmptyGapsDoNotCompactWhenAnotherSkillIsEquipped() {
        val before = listOf(1101, -1, 1303, -1, 1505, -1, 1707, -1, 1909, -1)
        val after = before.toMutableList().apply { this[9] = 2010 }
        assertEquals(
            mapOf(1101 to 1, 1303 to 3, 1505 to 5, 1707 to 7, 1909 to 9),
            magicEquipSlotLocations(before, 1)
        )
        assertEquals(
            mapOf(1101 to 1, 1303 to 3, 1505 to 5, 1707 to 7, 1909 to 9, 2010 to 10),
            magicEquipSlotLocations(after, 1)
        )
    }
}


class MagicInfoWrapperSelectionTest {
    @Test
    fun onlyOneWrapperPerSkillIdIsSentAndEquippedWrapperKeepsItsLoc() {
        val learned = listOf(
            Triple(12, 1202, 2),
            Triple(12, 1206, 6),
            Triple(13, 1302, 2),
            Triple(13, 1305, 5)
        )
        assertEquals(
            listOf(1202, 1305),
            selectMagicInfoWrapperSns(learned, setOf(1202))
        )
    }

    @Test
    fun unEquippedSkillUsesHighestLearnedWrapperLevel() {
        val learned = listOf(Triple(12, 1202, 2), Triple(12, 1206, 6))
        assertEquals(listOf(1206), selectMagicInfoWrapperSns(learned, emptySet()))
    }

    @Test
    fun wrapperSelectionIsIndependentOfDatabaseIterationOrder() {
        val a = listOf(Triple(12, 1202, 2), Triple(12, 1206, 6), Triple(13, 1302, 2))
        val b = a.reversed()
        assertEquals(
            selectMagicInfoWrapperSns(a, setOf(1202)),
            selectMagicInfoWrapperSns(b, setOf(1202))
        )
    }
}


class MagicEquipIntrinsicSkillTest {
    @Test
    fun currentlyWornIntrinsicSkillCanResolveIntoOrdinarySkillSlots() {
        val learned = setOf(1206)
        val intrinsic = mapOf(100001 to 700001)
        val resolved = resolveMagicEquipRequestSns(
            listOf(12, -1, 100001),
            learned + intrinsic.values,
            mapOf(12 to 1206, 100001 to 700001)
        )
        assertEquals(listOf(1206, -1, 700001), resolved)
    }

    @Test
    fun intrinsicSkillIsRejectedWhenItIsNotProvidedByWornTreasure() {
        assertEquals(
            null,
            resolveMagicEquipRequestSns(listOf(100001), setOf(1206), mapOf(12 to 1206))
        )
    }

    @Test
    fun intrinsicSkillKeepsTheRequestedOrdinarySlotIndex() {
        assertEquals(
            mapOf(1206 to 1, 700001 to 3),
            magicEquipSlotLocations(listOf(1206, -1, 700001), 1)
        )
    }
}



class MagicTreasureCultivateRequestRoutingTest {
    @Test
    fun ordinaryGroupFiveIsNotMisclassifiedAsCultivate() {
        assertEquals(false, MagicTreasureCultivateEquip.isRequest(1, 9, 10))
        assertEquals(false, MagicTreasureCultivateEquip.isRequest(2, 9, 10))
        assertEquals(true, MagicTreasureCultivateEquip.isRequest(5, 9, 10))
        assertEquals(true, MagicTreasureCultivateEquip.isRequest(5, 1, 10))
        assertEquals(true, MagicTreasureCultivateEquip.isRequest(5, 0, 10))
    }

    @Test
    fun dedicatedCultivateGroupsRequireNineCells() {
        assertEquals(true, MagicTreasureCultivateEquip.isRequest(6, 9, 10))
        assertEquals(true, MagicTreasureCultivateEquip.isRequest(7, 9, 10))
        assertEquals(true, MagicTreasureCultivateEquip.isRequest(5, 10, 10))
    }
}

