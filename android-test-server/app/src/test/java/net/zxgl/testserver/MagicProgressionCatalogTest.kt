package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MagicProgressionCatalogTest {
    @Test
    fun selectsClientSkillAndBookPointColumnsBySkillType() {
        assertEquals(35, MagicProgressionCatalog.clientBasePoints(35, 7, 1))
        assertEquals(7, MagicProgressionCatalog.clientBasePoints(35, 7, 2))
    }

    @Test
    fun rejectsUnknownSkillType() {
        assertNull(MagicProgressionCatalog.clientBasePoints(35, 7, 0))
        assertNull(MagicProgressionCatalog.clientBasePoints(35, 7, 3))
    }

    @Test
    fun learnedWrapperPointsSubtractAdditionLevelAndRespectSkillTypeAndStage() {
        val learned = listOf(
            MagicDefinition(1, 100, 3, 5, 1, 0, 0, 0, 1, true, 1),
            MagicDefinition(2, 200, 4, 5, 1, 0, 0, 0, 2, true, 1),
            MagicDefinition(3, 300, 2, 5, 1, 0, 0, 0, 1, true, 2)
        )
        val invested = MagicProgressionCatalog.clientInvestedPoints(
            skillType = 1,
            stageJobLevel = 1,
            learned = learned,
            additionLevelsBySkillId = mapOf(100 to 1, 200 to 2, 300 to 1)
        )
        assertEquals(4, invested.total) // (3-1) + (4-2); type 2 is excluded.
        assertEquals(2, invested.stage) // only the first wrapper belongs to stage 1.
        assertEquals(6, MagicProgressionCatalog.clientAvailablePoints(10, invested.total))
    }

    @Test
    fun invalidSkillTypeHasNoInvestedPointContribution() {
        val learned = listOf(MagicDefinition(1, 100, 3, 5, 1, 0, 0, 0, 1, true, 1))
        assertEquals(
            MagicProgressionCatalog.InvestedPoints(0, 0),
            MagicProgressionCatalog.clientInvestedPoints(9, 1, learned, emptyMap())
        )
    }

    @Test
    fun learnedWrapperPointsSubtractAdditionLevelAndRespectSkillTypeAndStage() {
        val learned = listOf(
            MagicDefinition(1, 100, 3, 5, 1, 0, 0, 0, 1, true, 1),
            MagicDefinition(2, 200, 4, 5, 1, 0, 0, 0, 2, true, 1),
            MagicDefinition(3, 300, 2, 5, 1, 0, 0, 0, 1, true, 2)
        )
        val invested = MagicProgressionCatalog.clientInvestedPoints(
            skillType = 1,
            stageJobLevel = 1,
            learned = learned,
            additionLevelsBySkillId = mapOf(100 to 1, 200 to 2, 300 to 1)
        )
        assertEquals(4, invested.total)
        assertEquals(2, invested.stage)
        assertEquals(6, MagicProgressionCatalog.clientAvailablePoints(10, invested.total))
    }

    @Test
    fun invalidSkillTypeHasNoInvestedPointContribution() {
        val learned = listOf(MagicDefinition(1, 100, 3, 5, 1, 0, 0, 0, 1, true, 1))
        assertEquals(
            MagicProgressionCatalog.InvestedPoints(0, 0),
            MagicProgressionCatalog.clientInvestedPoints(9, 1, learned, emptyMap())
        )
    }

    @Test
    fun zeroPointsAreValidClientConfiguration() {
        assertEquals(0, MagicProgressionCatalog.clientBasePoints(0, 0, 1))
        assertEquals(0, MagicProgressionCatalog.clientBasePoints(0, 0, 2))
    }
}
