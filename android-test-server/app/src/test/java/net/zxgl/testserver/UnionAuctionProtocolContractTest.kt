package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UnionAuctionProtocolContractTest {
    @Test
    fun registersAllFourAuctionMessages() {
        val expected = setOf(31668, 31669, 31670, 31671)
        assertTrue(expected.all { SourceProtocolContract.message(it) != null })
        assertEquals(emptyList<Int>(), SourceProtocolContract.message(31668)!!.fields.map { it.number })
        assertEquals(listOf(1), SourceProtocolContract.message(31669)!!.fields.map { it.number })
        assertEquals(listOf(1, 2, 3), SourceProtocolContract.message(31670)!!.fields.map { it.number })
        assertEquals(listOf(1, 2), SourceProtocolContract.message(31671)!!.fields.map { it.number })
    }

    @Test
    fun preservesRepeatedItemInfoAndBidConcurrencyToken() {
        val list = SourceProtocolContract.message(31669)!!.fields.single()
        assertEquals("DUnionAuctionItemInfo", list.nestedType)
        assertTrue(list.repeated)
        assertEquals("nowBidder", SourceProtocolContract.message(31670)!!.fields[2].name)
        assertEquals(listOf(1, 2, 3, 4, 5),
            SourceProtocolContract.dataTypes.getValue("DUnionAuctionItemInfo").map { it.number })
    }
}
