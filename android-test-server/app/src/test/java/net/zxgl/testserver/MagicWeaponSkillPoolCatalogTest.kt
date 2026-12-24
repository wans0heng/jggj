package net.zxgl.testserver

import org.junit.Assert.assertEquals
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
        val expectedPoolSizes = mapOf(10101 to 24, 10201 to 24, 10301 to 22, 10401 to 24)
        expectedPoolSizes.forEach { (poolSn, expectedSize) ->
            val skills = MagicWeaponSkillPoolCatalog.skills(poolSn)
            assertEquals("source row count mismatch for pool $poolSn", expectedSize, skills.size)
            assertTrue(skills.all { it.skillId > 0 && it.masteryLevel > 0 })
            assertEquals(expectedSize, skills.map { it.skillId }.distinct().size)
        }
        assertTrue(MagicWeaponSkillPoolCatalog.skills(10501).isEmpty())
        val expectedSizes = mapOf(10001 to 4, 10101 to 24, 10201 to 24, 10301 to 22, 10401 to 24)
        expectedSizes.forEach { (poolSn, expectedSize) ->
            val entries = MagicWeaponSkillPoolCatalog.skills(poolSn)
            assertEquals("source row count mismatch for pool $poolSn", expectedSize, entries.size)
            assertTrue("invalid skill row in pool $poolSn", entries.all {
                it.skillId > 0 && it.masteryLevel > 0
            })
            assertEquals("duplicate skill in pool $poolSn", entries.size,
                entries.map { it.skillId }.distinct().size)
        }
    }
}
