package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SecuritiesTradeProtocolContractTest {
    @Test
    fun registersAllOriginal391xxRequestAndResponseMessages() {
        val ids = (39101..39118).toSet()
        assertTrue(ids.all { SourceProtocolContract.message(it) != null })
        assertEquals(18, ids.size)
    }

    @Test
    fun preservesRepeatedFundsDepthAndRecordFields() {
        val deposit = SourceProtocolContract.message(39101)!!
        assertEquals(listOf(1), deposit.fields.map { it.number })
        assertEquals("DFundsData", deposit.fields.single().nestedType)
        assertTrue(deposit.fields.single().repeated)

        val overview = SourceProtocolContract.message(39110)!!
        assertEquals((1..7).toList(), overview.fields.map { it.number })
        assertTrue(overview.fields[0].repeated)
        assertTrue(overview.fields[1].repeated)
        assertEquals("DSecurityTradeData", overview.fields[0].nestedType)

        val records = SourceProtocolContract.message(39118)!!
        assertEquals(listOf(1, 2, 3), records.fields.map { it.number })
        assertEquals("DOperationRecord", records.fields[0].nestedType)
        assertEquals("DDealRecord", records.fields[1].nestedType)
        assertTrue(records.fields[0].repeated)
        assertTrue(records.fields[1].repeated)
    }

    @Test
    fun includesAllFourNestedDataContracts() {
        listOf("DFundsData", "DSecurityTradeData", "DOperationRecord", "DDealRecord")
            .forEach { assertNotNull(SourceProtocolContract.dataTypes[it]) }
        assertEquals(listOf(1, 2), SourceProtocolContract.dataTypes.getValue("DFundsData").map { it.number })
        assertEquals((1..6).toList(), SourceProtocolContract.dataTypes.getValue("DOperationRecord").map { it.number })
    }
}
