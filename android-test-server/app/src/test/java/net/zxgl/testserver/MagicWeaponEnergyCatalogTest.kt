package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MagicWeaponEnergyCatalogTest {
    @Test fun sixSourceItemsMapToExactOriginalEnergyAmounts() {
        val catalog = MagicWeaponEnergyCatalog.parse(
            "itemSn\tenergy\n" +
                "203661\t100000\n203662\t240000\n203663\t5000\n" +
                "203664\t500\n203665\t1000\n203666\t10000\n"
        )
        assertEquals(6, catalog.size)
        assertEquals(100_000L, catalog.getValue(203661).energy)
        assertEquals(240_000L, catalog.getValue(203662).energy)
        assertEquals(5_000L, catalog.getValue(203663).energy)
        assertEquals(500L, catalog.getValue(203664).energy)
        assertEquals(1_000L, catalog.getValue(203665).energy)
        assertEquals(10_000L, catalog.getValue(203666).energy)
    }

    @Test fun unknownItemDoesNotMapToMagicWeaponEnergy() {
        assertNull(MagicWeaponEnergyCatalog.parse(
            "itemSn\tenergy\n203661\t100000\n203662\t240000\n203663\t5000\n" +
                "203664\t500\n203665\t1000\n203666\t10000\n"
        )[203660])
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateItemRowsAreRejected() {
        MagicWeaponEnergyCatalog.parse("itemSn\tenergy\n203661\t100000\n203661\t100000\n")
    }

    @Test(expected = IllegalArgumentException::class)
    fun incompleteSourceCatalogIsRejected() {
        MagicWeaponEnergyCatalog.parse("itemSn\tenergy\n203661\t100000\n")
    }
}
