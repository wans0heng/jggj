package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StarterStateParityTest {
    @Test fun freshRoleGetsSourceDefinedCopperSilverAndMedicine() {
        val defaults = GameDatabase.starterCurrencyDefaults(emptyMap())
        assertEquals(100_000L, defaults[1103])
        assertEquals(100_000L, defaults[1101])
        assertTrue(GameDatabase.shouldGrantStarterMedicine(emptyMap(), inventoryEmpty = true))
    }

    @Test fun existingBalancesAreNeverOverwritten() {
        val defaults = GameDatabase.starterCurrencyDefaults(mapOf(1103 to 25L, 1101 to 70L, 1200 to 9L))
        assertEquals(25L, defaults[1103])
        assertEquals(70L, defaults[1101])
        assertEquals(9L, defaults[1200])
        assertFalse(GameDatabase.shouldGrantStarterMedicine(mapOf(1103 to 25L), inventoryEmpty = true))
    }

    @Test fun starterMedicineIsNotRepeatedForExistingInventoryOrCurrencyLedger() {
        assertFalse(GameDatabase.shouldGrantStarterMedicine(emptyMap(), inventoryEmpty = false))
        assertFalse(GameDatabase.shouldGrantStarterMedicine(mapOf(1103 to 0L), inventoryEmpty = true))
    }
}
