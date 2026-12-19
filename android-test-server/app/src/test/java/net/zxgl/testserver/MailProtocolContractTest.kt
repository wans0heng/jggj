package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MailProtocolContractTest {
    @Test
    fun registersMailRequestAndResponseIds() {
        val ids = listOf(30401, 30402, 30404, 30405, 30406, 30407, 30408, 30409, 30410, 30411, 31625, 31626, 31654, 31655)
        ids.forEach { assertNotNull("missing mail message $it", SourceProtocolContract.message(it)) }
        assertEquals(emptyList<Int>(), SourceProtocolContract.message(30408)!!.fields.map { it.number })
        assertEquals(emptyList<Int>(), SourceProtocolContract.message(30409)!!.fields.map { it.number })
        assertEquals(listOf(1), SourceProtocolContract.message(30410)!!.fields.map { it.number })
        assertEquals(listOf(1, 2), SourceProtocolContract.message(31625)!!.fields.map { it.number })
        assertEquals(listOf(1, 2), SourceProtocolContract.message(31626)!!.fields.map { it.number })
        assertEquals(emptyList<Int>(), SourceProtocolContract.message(31654)!!.fields.map { it.number })
        assertEquals(listOf(1, 2), SourceProtocolContract.message(31655)!!.fields.map { it.number })
        assertEquals("DUnionMailInfo", SourceProtocolContract.message(31655)!!.fields[0].nestedType)
        assertTrue(SourceProtocolContract.message(31655)!!.fields[0].repeated)
        assertEquals(listOf(1, 2), SourceProtocolContract.message(30402)!!.fields.map { it.number })
        assertEquals(listOf(1), SourceProtocolContract.message(30404)!!.fields.map { it.number })
        assertEquals(listOf(1, 2, 3), SourceProtocolContract.message(30405)!!.fields.map { it.number })
        assertEquals(listOf(1, 2), SourceProtocolContract.message(30406)!!.fields.map { it.number })
    }

    @Test
    fun preservesDMailAndAttachmentFieldNumbers() {
        assertEquals((1..12).toList(), SourceProtocolContract.dataTypes.getValue("DMail").map { it.number })
        assertEquals(listOf(1, 2), SourceProtocolContract.dataTypes.getValue("DEndTime").map { it.number })
        assertEquals("DMailInfo", SourceProtocolContract.message(30401)!!.fields.single().nestedType)
        assertTrue(SourceProtocolContract.message(30401)!!.fields.single().repeated)
        assertEquals("DAward", SourceProtocolContract.message(30405)!!.fields[2].nestedType)
        assertEquals(listOf(1, 2, 3, 4, 5), SourceProtocolContract.dataTypes.getValue("DUnionMailInfo").map { it.number })
    }
}
