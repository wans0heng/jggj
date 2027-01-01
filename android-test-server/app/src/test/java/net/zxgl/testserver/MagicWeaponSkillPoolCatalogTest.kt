package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MagicWeaponSkillPoolCatalogTest {
    @Test fun allOriginalMagicTreasuresReferenceTheFiveSourcePools() {
        assertEquals(18, MagicWeaponSkillPoolCatalog.weaponSns().size)
        for (weaponSn in MagicWeaponSkillPoolCatalog.weaponSns()) {
            assertEquals(listOf(10001, 10101, 10201, 10301, 10401),
                MagicWeaponSkillPoolCatalog.poolIdsForWeapon(weaponSn))
        }
        assertTrue(MagicWeaponSkillPoolCatalog.poolIdsForWeapon(123456).isEmpty())
    }

    @Test fun retainsEveryOriginalPoolAndSkillMasteryPair() {
        assertEquals(setOf(10001, 10101, 10201, 10301, 10401), MagicWeaponSkillPoolCatalog.poolIds())
        assertEquals(listOf(
            MagicWeaponSkillPoolCatalog.Skill(12, 2),
            MagicWeaponSkillPoolCatalog.Skill(13, 2),
            MagicWeaponSkillPoolCatalog.Skill(14, 2),
            MagicWeaponSkillPoolCatalog.Skill(15, 3)
        ), MagicWeaponSkillPoolCatalog.skills(10001))
        assertTrue(MagicWeaponSkillPoolCatalog.skills(10501).isEmpty())
        val expectedSizes = mapOf(10001 to 4, 10101 to 24, 10201 to 24, 10301 to 24, 10401 to 24)
        expectedSizes.forEach { (poolSn, expectedSize) ->
            val entries = MagicWeaponSkillPoolCatalog.skills(poolSn)
            assertEquals("source row count mismatch for pool $poolSn", expectedSize, entries.size)
            assertTrue("invalid skill row in pool $poolSn", entries.all {
                it.skillId > 0 && it.masteryLevel > 0
            })
        }
    }

    @Test fun nineCellCultivateRequestIsDistinctFromTenCellMartialRequest() {
        assertTrue(MagicTreasureCultivateEquip.isRequest(5, 9, 10))
        assertTrue(MagicTreasureCultivateEquip.isRequest(6, 10, 10))
        assertTrue(!MagicTreasureCultivateEquip.isRequest(1, 9, 10))
    }

    @Test fun cultivateResolutionPreservesObservedClientGroupFiveAndSparseSlots() {
        val slots = listOf(-1, -1, 13, -1, -1, -1, -1, -1, -1)
        val result = MagicTreasureCultivateEquip.resolve(70013111, 5, slots) { skillId, level ->
            MagicDefinition(
                sn = skillId * 100 + level, skillId = skillId, level = level,
                maxLevel = level, requireLevel = 0, requireSkill = 0,
                needLastJobLevelTotalPoint = 0, job = 0, jobLevel = 0,
                initUnlock = false, skillType = 1
            )
        }
        assertEquals(listOf(
            MagicTreasureCultivateEquip.ResolvedSkill(202, 13, 2, 1302)
        ), result)
    }

    @Test fun cultivateResolutionRejectsWeaponIntrinsicExSkillOutsideRandomPools() {
        val slots = listOf(-1, -1, 100001, -1, -1, -1, -1, -1, -1)
        val result = MagicTreasureCultivateEquip.resolve(70013111, 5, slots) { skillId, level ->
            MagicDefinition(
                sn = 10000101, skillId = skillId, level = level,
                maxLevel = level, requireLevel = 0, requireSkill = 0,
                needLastJobLevelTotalPoint = 0, job = 0, jobLevel = 0,
                initUnlock = false, skillType = 5
            )
        }
        assertNull(result)
    }

    @Test fun intrinsicTreasureSkillsAreInjectedIntoFirstTwoDedicatedCellsForEachGroup() {
        for (group in 5..7) {
            val result = MagicTreasureCultivateEquip.resolve(
                70013111, group, List(9) { -1 }, intrinsicSkills = listOf(100001 to 1)
            ) { skillId, level ->
                MagicDefinition(
                    sn = 10000101, skillId = skillId, level = level,
                    maxLevel = level, requireLevel = 0, requireSkill = 0,
                    needLastJobLevelTotalPoint = 0, job = 0, jobLevel = 0,
                    initUnlock = false, skillType = 5
                )
            }
            assertEquals(
                listOf(MagicTreasureCultivateEquip.ResolvedSkill(
                    MagicTreasureCultivateEquip.locForGroupSlot(group, 0)!!,
                    100001, 1, 10000101
                )),
                result
            )
        }
    }

    @Test fun clientCannotOverwriteEitherSystemOwnedDedicatedCell() {
        val invalidFirst = listOf(100001, -1, -1, -1, -1, -1, -1, -1, -1)
        val invalidSecond = listOf(-1, 100001, -1, -1, -1, -1, -1, -1, -1)
        for (slots in listOf(invalidFirst, invalidSecond)) {
            assertNull(MagicTreasureCultivateEquip.resolve(
                70013111, 5, slots, intrinsicSkills = listOf(100001 to 1)
            ) { skillId, level ->
                MagicDefinition(
                    sn = 10000101, skillId = skillId, level = level,
                    maxLevel = level, requireLevel = 0, requireSkill = 0,
                    needLastJobLevelTotalPoint = 0, job = 0, jobLevel = 0,
                    initUnlock = false, skillType = 5
                )
            })
        }
    }

    @Test fun eachClientSlotGroupMapsToItsOriginalNineLocRange() {
        assertEquals(200, MagicTreasureCultivateEquip.locForGroupSlot(5, 0))
        assertEquals(208, MagicTreasureCultivateEquip.locForGroupSlot(5, 8))
        assertEquals(209, MagicTreasureCultivateEquip.locForGroupSlot(6, 0))
        assertEquals(217, MagicTreasureCultivateEquip.locForGroupSlot(6, 8))
        assertEquals(218, MagicTreasureCultivateEquip.locForGroupSlot(7, 0))
        assertEquals(226, MagicTreasureCultivateEquip.locForGroupSlot(7, 8))
        assertNull(MagicTreasureCultivateEquip.locForGroupSlot(4, 0))
        assertNull(MagicTreasureCultivateEquip.locForGroupSlot(5, 9))
    }

    @Test fun emptyCultivateSlotsAreValidButInvalidWeaponOrWrapperIsRejected() {
        assertEquals(emptyList<MagicTreasureCultivateEquip.ResolvedSkill>(),
            MagicTreasureCultivateEquip.resolve(70013111, 5, List(9) { -1 }) { _, _ -> null })
        assertNull(MagicTreasureCultivateEquip.resolve(123456, 5, List(9) { -1 }) { _, _ -> null })
        assertNull(MagicTreasureCultivateEquip.resolve(70013111, 4, List(9) { -1 }) { _, _ -> null })
        assertNull(MagicTreasureCultivateEquip.resolve(70013111, 5,
            listOf(13, 13, -1, -1, -1, -1, -1, -1, -1)) { _, _ -> null })
    }
}
