package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MapTransferPolicyTest {
    @Test
    fun switchLineTransferReadsLineNumberAndOnlyAcceptsRunningLine() {
        assertEquals(1, MapTransferPolicy.targetLineNum(4, listOf(1)))
        assertEquals(2, MapTransferPolicy.targetLineNum(4, listOf(2)))
        assertEquals(null, MapTransferPolicy.targetLineNum(1, listOf(301)))
        assertEquals(null, MapTransferPolicy.targetLineNum(4, emptyList()))
        assertTrue(MapTransferPolicy.isRunningLine(1))
        assertFalse(MapTransferPolicy.isRunningLine(2))
    }

    @Test
    fun onlyWorldMapTransferReadsTargetAsSceneSn() {
        assertEquals(301, MapTransferPolicy.targetSceneSn(1, listOf(301)))
        assertEquals(null, MapTransferPolicy.targetSceneSn(2, listOf(301)))
        assertEquals(null, MapTransferPolicy.targetSceneSn(4, listOf(301)))
        assertEquals(null, MapTransferPolicy.targetSceneSn(5, listOf(301, 1)))
        assertEquals(null, MapTransferPolicy.targetSceneSn(1, emptyList()))
        assertEquals(null, MapTransferPolicy.targetSceneSn(1, listOf(0)))
    }

    @Test
    fun worldMapTransferRequiresBothSupportedSceneAndVerifiedSpawnData() {
        val supported = setOf(301, 302, 303)
        assertTrue(MapTransferPolicy.isSupportedTarget(301, supported) { it == 301 })
        assertFalse(MapTransferPolicy.isSupportedTarget(302, supported) { false })
        assertFalse(MapTransferPolicy.isSupportedTarget(304, supported) { true })
        assertFalse(MapTransferPolicy.isSupportedTarget(null, supported) { true })
    }
}
