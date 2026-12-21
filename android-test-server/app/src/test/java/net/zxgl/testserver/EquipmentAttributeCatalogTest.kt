package net.zxgl.testserver

import org.junit.Assert.assertTrue
import org.junit.Test

class EquipmentAttributeCatalogTest {
    @Test fun equippedItemsDoNotActivateUnverifiedAttributeMappings() {
        val catalog = mapOf(
            1001 to mapOf(10 to 100f, 710 to 80f, 70 to 2f, 90 to 57f, 110 to 10f, 120 to 9f),
            1002 to mapOf(70 to 5f, 90 to 10f)
        )
        assertTrue(EquipmentAttributeCatalog.bonusFor(listOf(1001, 1002), catalog).isEmpty())
    }

    @Test fun emptyOrUnknownEquipmentCatalogProducesNoStatBonus() {
        assertTrue(EquipmentAttributeCatalog.bonusFor(listOf(999999), emptyMap()).isEmpty())
    }
}
