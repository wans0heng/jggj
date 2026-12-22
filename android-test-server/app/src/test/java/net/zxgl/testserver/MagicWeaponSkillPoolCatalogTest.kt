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
        for (poolSn in listOf(10101, 10201, 10301, 10401)) {
            val skills = MagicWeaponSkillPoolCatalog.skills(poolSn)
            assertEquals(24, skills.size)
            assertTrue(skills.all { it.skillId > 0 && it.masteryLevel > 0 })
            assertEquals(24, skills.map { it.skillId }.distinct().size)
        }
        assertTrue(MagicWeaponSkillPoolCatalog.skills(10501).isEmpty())
    }
}
