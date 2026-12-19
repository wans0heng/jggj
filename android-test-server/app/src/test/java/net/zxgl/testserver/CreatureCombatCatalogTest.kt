package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CreatureCombatCatalogTest {
    @Test fun resolvesSourceCreatureCommonAttributes() {
        val catalog = CreatureCombatCatalog.fromTsv(
            "# creatureSn\tattrSn\tmaxHp\tattack\tdefense\n" +
                "21001\t95\t79\t20\t11\n" +
                "21101\t180\t1280\t35\t14\n"
        )
        assertEquals(CreatureCombatStats(79f, 20, 11), catalog.get(21001))
        assertEquals(CreatureCombatStats(1280f, 35, 14), catalog.get(21101))
    }

    @Test fun preservesSourceSpecialMonsterValuesWithoutInventingCombatRules() {
        val catalog = CreatureCombatCatalog.fromTsv("22001\\t261\\t10\\t0\\t99999999\\n")
        assertEquals(CreatureCombatStats(10f, 0, 99999999), catalog.get(22001))
    }

    @Test fun ignoresMalformedOrNonPositiveStats() {
        val catalog = CreatureCombatCatalog.fromTsv(
            "21001\t95\t0\t20\t11\n" +
                "bad\t95\t79\t20\t11\n" +
                "21002\t96\t128\t32\t14\n"
        )
        assertNull(catalog.get(21001))
        assertNull(catalog.get(0))
        assertEquals(CreatureCombatStats(128f, 32, 14), catalog.get(21002))
    }
}
