package net.zxgl.testserver

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TownRevivePolicyTest {
    @Test
    fun recognizesOnlySourceConfirmedTownResurgenceTypes() {
        listOf(4, 10, 11, 12, 24, 41, 51, 52, 53, 55).forEach {
            assertTrue("type $it should relocate to town", TownRevivePolicy.isTownRevive(it))
        }
        listOf(-1, 0, 1, 2, 3, 5, 54, 56, 100).forEach {
            assertFalse("type $it should remain local", TownRevivePolicy.isTownRevive(it))
        }
    }
}
