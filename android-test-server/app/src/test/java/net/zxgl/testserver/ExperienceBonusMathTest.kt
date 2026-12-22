package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class ExperienceBonusMathTest {
    @Test fun titleExperiencePercentAppliesToMonsterAndQuestRewards() {
        // 200 means +2% on the original 1/10000 attribute scale.
        assertEquals(102, ExperienceBonusMath.apply(100, 200f))
        assertEquals(51, ExperienceBonusMath.apply(50, 200f))
    }

    @Test fun titleAndAuraExperiencePercentBonusesStack() {
        assertEquals(250, ExperienceBonusMath.apply(100, 10_000f, 5_000f))
    }

    @Test fun zeroNegativeAndOverflowCasesAreSafe() {
        assertEquals(100, ExperienceBonusMath.apply(100, 0f))
        assertEquals(100, ExperienceBonusMath.apply(100, -100f))
        assertEquals(0, ExperienceBonusMath.apply(0, 10_000f))
        assertEquals(Int.MAX_VALUE, ExperienceBonusMath.apply(Int.MAX_VALUE, 10_000f))
    }
}
