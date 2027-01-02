package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class PkModeProtocolContractTest {
    @Test
    fun registersOriginalPkModeChangeRequestAndResponse() {
        val request = SourceProtocolContract.message(61304)
        val response = SourceProtocolContract.message(61305)
        assertNotNull(request)
        assertNotNull(response)
        assertEquals("CSChangePkmode", request!!.sourceType)
        assertEquals(listOf(1), request.fields.map { it.number })
        assertEquals(listOf("pkModeSelected"), request.fields.map { it.name })
        assertEquals("SCChangePkmode", response!!.sourceType)
        assertEquals(listOf(1, 2), response.fields.map { it.number })
        assertEquals(listOf("result", "pkModeSelected"), response.fields.map { it.name })
    }
}
