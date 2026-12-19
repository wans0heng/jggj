package net.zxgl.testserver

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolePositionSemanticsTest {
    @Test fun originIsNotAStoredPosition() {
        assertFalse(GameDatabase.hasSavedPosition(0f, 0f))
        assertFalse(GameDatabase.hasSavedPosition(0f, 12f).not()) // Z alone is sufficient
    }

    @Test fun xOrZMakesPositionValidButYAloneDoesNot() {
        assertTrue(GameDatabase.hasSavedPosition(1f, 0f))
        assertTrue(GameDatabase.hasSavedPosition(0f, 1f))
        assertFalse(GameDatabase.hasSavedPosition(0f, 0f))
    }
}
