package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MapTransferPolicyTest {
    @Test
    fun worldMapAndTeleporterTransferReadTargetAsSceneSn() {
        assertEquals(301, MapTransferPolicy.targetSceneSn(1, listOf(301)))
        assertEquals(301, MapTransferPolicy.targetSceneSn(2, listOf(301)))
        assertEquals(301, MapTransferPolicy.targetSceneSn(11, listOf(301, 1250, 0, -3400)))
        assertEquals(null, MapTransferPolicy.targetSceneSn(4, listOf(301)))
        assertEquals(null, MapTransferPolicy.targetSceneSn(5, listOf(301, 1)))
        assertEquals(null, MapTransferPolicy.targetSceneSn(1, emptyList()))
        assertEquals(null, MapTransferPolicy.targetSceneSn(2, listOf(0)))
    }

    @Test
    fun paidTransferUsesFirstTargetAsSceneSnAndAcceptsClientCoordinateTail() {
        assertEquals(11, MapTransferPolicy.PAID_TRANSFER)
        assertEquals(301, MapTransferPolicy.targetSceneSn(11, listOf(301, 1250, 0, -3400)))
        assertEquals(null, MapTransferPolicy.targetSceneSn(11, emptyList()))
    }

    @Test
    fun paidTransferUsesClientTargetCoordinatesInsteadOfSceneEntryPoint() {
        val position = MapTransferPolicy.paidTargetPosition(11, listOf(301, 1250, 5130, -3400))
        assertEquals(12.5f, position?.x)
        assertEquals(51.3f, position?.y)
        assertEquals(-34.0f, position?.z)
        assertEquals(null, MapTransferPolicy.paidTargetPosition(11, listOf(301)))
        assertEquals(null, MapTransferPolicy.paidTargetPosition(1, listOf(301, 1250, 5130, -3400)))
    }

    @Test
    fun paidTransferRejectsOutOfRangeCoordinates() {
        assertEquals(null, MapTransferPolicy.paidTargetPosition(11, listOf(301, Int.MAX_VALUE, 0, 0)))
    }

    @Test
    fun currentSceneTransferFlagAllowsNormalMapsAndBlocksVerifiedDungeon() {
        for (sceneSn in 301..306) assertTrue("scene=$sceneSn", MapTransferPolicy.canTransferFrom(sceneSn))
        assertFalse(MapTransferPolicy.canTransferFrom(1003))
        assertFalse(MapTransferPolicy.canTransferFrom(999999))
    }

    @Test
    fun supportedTransferRequiresBothSupportedSceneAndVerifiedSpawnData() {
        val supported = setOf(301, 302, 303)
        assertTrue(MapTransferPolicy.isSupportedTarget(301, supported) { it == 301 })
        assertFalse(MapTransferPolicy.isSupportedTarget(302, supported) { false })
        assertFalse(MapTransferPolicy.isSupportedTarget(304, supported) { true })
        assertFalse(MapTransferPolicy.isSupportedTarget(null, supported) { true })
    }
}
