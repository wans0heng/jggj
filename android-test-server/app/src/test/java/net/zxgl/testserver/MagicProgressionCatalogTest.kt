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
    fun zeroPointsAreValidClientConfiguration() {
        assertEquals(0, MagicProgressionCatalog.clientBasePoints(0, 0, 1))
        assertEquals(0, MagicProgressionCatalog.clientBasePoints(0, 0, 2))
    }
}
