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
        assertTrue(MagicTreasureCultivateEquip.isRequest(9, 10))
        assertTrue(!MagicTreasureCultivateEquip.isRequest(10, 10))
        assertTrue(!MagicTreasureCultivateEquip.isRequest(9, 9))
    }

    @Test fun cultivateResolutionUsesSourcePoolAndSkillTypeFourWrapper() {
        val slots = listOf(12, -1, 13, -1, -1, -1, -1, -1, -1)
        val result = MagicTreasureCultivateEquip.resolve(70013111, 1, slots) { skillId, level ->
            MagicDefinition(
                sn = skillId * 100 + level, skillId = skillId, level = level,
                maxLevel = level, requireLevel = 0, requireSkill = 0,
                needLastJobLevelTotalPoint = 0, job = 0, jobLevel = 0,
                initUnlock = false, skillType = 4
            )
        }
        assertEquals(listOf(
            MagicTreasureCultivateEquip.ResolvedSkill(12, 2, 1202),
            MagicTreasureCultivateEquip.ResolvedSkill(13, 2, 1302)
        ), result)
    }

    @Test fun emptyCultivateSlotsAreValidButInvalidWeaponOrWrapperIsRejected() {
        assertEquals(emptyList<MagicTreasureCultivateEquip.ResolvedSkill>(),
            MagicTreasureCultivateEquip.resolve(70013111, 3, List(9) { -1 }) { _, _ -> null })
        assertNull(MagicTreasureCultivateEquip.resolve(123456, 1, List(9) { -1 }) { _, _ -> null })
        assertNull(MagicTreasureCultivateEquip.resolve(70013111, 4, List(9) { -1 }) { _, _ -> null })
        assertNull(MagicTreasureCultivateEquip.resolve(70013111, 1,
            listOf(12, 12, -1, -1, -1, -1, -1, -1, -1)) { _, _ -> null })
        assertNull(MagicTreasureCultivateEquip.resolve(70013111, 1,
            listOf(12, -1, -1, -1, -1, -1, -1, -1, -1)) { id, level ->
                MagicDefinition(id * 100 + level, id, level, level, 0, 0, 0, 0, 0, false, 5)
            })
    }
}
