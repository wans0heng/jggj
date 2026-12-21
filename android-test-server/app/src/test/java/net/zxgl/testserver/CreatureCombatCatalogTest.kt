package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CreatureCombatCatalogTest {
    @Test fun resolvesSourceCreatureCommonAttributesIncludingDamageMitigation() {
        val catalog = CreatureCombatCatalog.fromTsv(
            "# creatureSn\tattrSn\tmaxHp\tattack\tdefense\tattributes\n" +
                "21001\t95\t79\t20\t11\t10:79,70:20,90:11,760:-150,1190:500\n" +
                "21101\t180\t1280\t35\t14\t10:1280,70:35,90:14,760:25,1190:1200\n"
        )
        assertEquals(CreatureCombatStats(79f, 20, 11, mapOf(10 to 79f, 70 to 20f, 90 to 11f, 760 to -150f, 1190 to 500f)), catalog.get(21001))
        assertEquals(-150f, catalog.get(21001)!!.attribute(760))
        assertEquals(500f, catalog.get(21001)!!.attribute(1190))
        assertEquals(1200f, catalog.get(21101)!!.attribute(1190))
    }

    @Test fun preservesOldFiveColumnRowsWithoutInventingMissingAttributes() {
        val catalog = CreatureCombatCatalog.fromTsv("22001\t261\t10\t0\t99999999\n")
        assertEquals(CreatureCombatStats(10f, 0, 99999999), catalog.get(22001))
        assertEquals(0f, catalog.get(22001)!!.attribute(760))
        assertEquals(1f, catalog.get(22001)!!.attribute(1190, 1f))
    }

    @Test fun ignoresMalformedOrNonPositiveStats() {
        val catalog = CreatureCombatCatalog.fromTsv(
            "21001\t95\t0\t20\t11\t760:5\n" +
                "bad\t95\t79\t20\t11\t760:5\n" +
                "21002\t96\t128\t32\t14\t760:2\n"
        )
        assertNull(catalog.get(21001))
        assertNull(catalog.get(0))
        assertEquals(CreatureCombatStats(128f, 32, 14, mapOf(760 to 2f)), catalog.get(21002))
    }
}
