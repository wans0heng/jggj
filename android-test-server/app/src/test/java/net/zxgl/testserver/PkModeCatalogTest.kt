package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PkModeCatalogTest {
    @Test
    fun publicSceneResolvesSelectedRowToModeBit() {
        val policy = PkModeCatalog.ScenePolicy(
            sceneSn = 301, modeSetSn = 11, availableMask = 127, initialMode = 1, hasPkLine = true, protect = true
        )
        val allMode = PkModeCatalog.Selection(
            selectedSn = 8, pkSn = 64, isSect = false, isWhite = false, isRed = false
        )
        val resolved = PkModeCatalog.resolve(policy, allMode)
        assertEquals(8, resolved?.selection?.selectedSn)
        assertEquals(64, resolved?.modeBit)
        assertTrue(policy.canSwitchMode)
    }

    @Test
    fun initialSelectionMustResolveInsideSceneAvailableMask() {
        val policy = PkModeCatalog.ScenePolicy(
            sceneSn = 301, modeSetSn = 11, availableMask = 64,
            initialMode = 64, hasPkLine = true, protect = false
        )
        val candidates = listOf(
            PkModeCatalog.Selection(1, 1, true, true, true),
            PkModeCatalog.Selection(8, 64, false, false, false)
        )
        val selected = PkModeCatalog.initialSelection(policy.initialMode, candidates)
        assertEquals(8, selected?.selectedSn)
        assertEquals(64, PkModeCatalog.resolve(policy, selected!!)?.modeBit)
        assertNull(PkModeCatalog.resolve(
            policy, PkModeCatalog.Selection(1, 1, true, true, true)
        ))
    }

    @Test
    fun restrictedSceneRejectsModesOutsideAvailableMask() {
        val policy = PkModeCatalog.ScenePolicy(
            sceneSn = 300, modeSetSn = 4, availableMask = 64, initialMode = 64, hasPkLine = true, protect = false
        )
        val peace = PkModeCatalog.Selection(
            selectedSn = 1, pkSn = 1, isSect = true, isWhite = true, isRed = true
        )
        val allMode = PkModeCatalog.Selection(
            selectedSn = 8, pkSn = 64, isSect = false, isWhite = false, isRed = false
        )
        assertNull(PkModeCatalog.resolve(policy, peace))
        assertEquals(64, PkModeCatalog.resolve(policy, allMode)?.modeBit)
        assertFalse(policy.canSwitchMode)
    }

    @Test
    fun instancePolicyOnlyAllowsPeaceAndCannotSwitch() {
        val policy = PkModeCatalog.ScenePolicy(
            sceneSn = 1003, modeSetSn = 2, availableMask = 1, initialMode = 1, hasPkLine = false, protect = true
        )
        val peace = PkModeCatalog.Selection(
            selectedSn = 1, pkSn = 1, isSect = true, isWhite = true, isRed = true
        )
        val union = PkModeCatalog.Selection(
            selectedSn = 7, pkSn = 2, isSect = true, isWhite = false, isRed = false
        )
        assertEquals(1, PkModeCatalog.resolve(policy, peace)?.modeBit)
        assertNull(PkModeCatalog.resolve(policy, union))
        assertFalse(policy.canSwitchMode)
    }

    @Test
    fun initialModeChoosesLowestMatchingProtectionRow() {
        val candidates = listOf(
            PkModeCatalog.Selection(2, 1, false, true, true),
            PkModeCatalog.Selection(1, 1, true, true, true),
            PkModeCatalog.Selection(8, 64, false, false, false)
        )
        assertEquals(1, PkModeCatalog.initialSelection(1, candidates)?.selectedSn)
        assertEquals(8, PkModeCatalog.initialSelection(64, candidates)?.selectedSn)
        assertNull(PkModeCatalog.initialSelection(4, candidates))
    }


    @Test
    fun appliesOriginalProtectLevelGateAndTenSecondCooldown() {
        val protectedPolicy = PkModeCatalog.ScenePolicy(
            sceneSn = 301, modeSetSn = 11, availableMask = 127,
            initialMode = 1, hasPkLine = true, protect = true
        )
        assertFalse(protectedPolicy.canSwitchMode(roleLevel = 10, protectLevel = 10))
        assertTrue(protectedPolicy.canSwitchMode(roleLevel = 11, protectLevel = 10))

        val unprotectedPolicy = protectedPolicy.copy(protect = false)
        assertTrue(unprotectedPolicy.canSwitchMode(roleLevel = 1, protectLevel = 10))

        assertEquals(10_000L, PkModeCatalog.parseSwitchCooldownMs("10"))
        assertEquals(1_500L, PkModeCatalog.parseSwitchCooldownMs("1.5"))
        assertNull(PkModeCatalog.parseSwitchCooldownMs("0"))
        assertNull(PkModeCatalog.parseSwitchCooldownMs("-1"))
        assertNull(PkModeCatalog.parseSwitchCooldownMs("invalid"))
        assertNull(PkModeCatalog.parseSwitchCooldownMs(null))
        assertNull(PkModeCatalog.parseSwitchCooldownMs("601"))
    }

    @Test
    fun persistedSwitchCooldownSurvivesReconnectAndClockRollback() {
        assertTrue(PkModeCatalog.isSwitchCooldownActive(15_000L, 10_000L, 10_000L))
        assertFalse(PkModeCatalog.isSwitchCooldownActive(20_000L, 10_000L, 10_000L))
        assertTrue(PkModeCatalog.isSwitchCooldownActive(9_000L, 10_000L, 10_000L))
        assertFalse(PkModeCatalog.isSwitchCooldownActive(20_000L, 0L, 10_000L))
        assertFalse(PkModeCatalog.isSwitchCooldownActive(20_000L, 10_000L, 0L))
    }

    @Test
    fun rejectsNonModeBitAndUnknownSelectionRow() {
        val policy = PkModeCatalog.ScenePolicy(
            sceneSn = 301, modeSetSn = 11, availableMask = 127, initialMode = 1, hasPkLine = true, protect = true
        )
        assertNull(PkModeCatalog.resolve(
            policy, PkModeCatalog.Selection(9, 1, false, false, false)
        ))
        assertNull(PkModeCatalog.resolve(
            policy, PkModeCatalog.Selection(1, 3, false, false, false)
        ))
    }
}
