package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class CombatRecoveryPolicyTest {
    @Test
    fun recoveryWaitsSixSecondsAfterLastDamage() {
        assertEquals(0f, CombatRecoveryPolicy.healAmount(80f, 100f, 10_000L, 16_000L), 0f)
        assertEquals(2f, CombatRecoveryPolicy.healAmount(80f, 100f, 10_000L, 16_001L), 0f)
    }

    @Test
    fun recoveryIsCappedAtMissingHpAndNeverRevivesDeadRole() {
        assertEquals(0.5f, CombatRecoveryPolicy.healAmount(99.5f, 100f, 1_000L, 7_001L), 0f)
        assertEquals(0f, CombatRecoveryPolicy.healAmount(0f, 100f, 1_000L, 20_000L), 0f)
        assertEquals(0f, CombatRecoveryPolicy.healAmount(100f, 100f, 1_000L, 20_000L), 0f)
    }
}
