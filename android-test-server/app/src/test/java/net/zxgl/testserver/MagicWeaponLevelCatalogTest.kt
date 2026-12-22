package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MagicWeaponLevelCatalogTest {
    @Test fun sourceLevelThresholdsAndPlayerGatesMatchOriginalClientConfig() {
        val rules = MagicWeaponLevelCatalog.rules()
        assertEquals((1..31).toSet(), rules.keys)
        assertEquals(MagicWeaponLevelCatalog.Rule(2, 350L, 1), rules[2])
        assertEquals(MagicWeaponLevelCatalog.Rule(12, 3_390L, 50), rules[12])
        assertEquals(MagicWeaponLevelCatalog.Rule(30, 13_900L, 140), rules[30])
        assertEquals(MagicWeaponLevelCatalog.Rule(31, 20_000L, 999), rules[31])
        assertNotNull(MagicWeaponLevelCatalog.rule(31))
    }

    @Test fun levelProgressionStopsAtPlayerLevelGate() {
        val rules = MagicWeaponLevelCatalog.rules()
        var level = 1
        var exp = 17_500L
        val roleLevel = 1
        while (level < 31) {
            val next = rules[level + 1] ?: break
            if (roleLevel < next.playerLevel || exp < next.exp) break
            exp -= next.exp
            level++
        }
        assertEquals(2, level)
        assertEquals(17_150L, exp)
    }
}
