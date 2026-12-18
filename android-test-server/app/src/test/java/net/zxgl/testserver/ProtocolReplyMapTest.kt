package net.zxgl.testserver

import java.io.BufferedReader
import java.io.StringReader
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class ProtocolReplyMapTest {
    @Test
    fun parsesOriginalMapColumnsAndHexBody() {
        val map = ProtocolReplyMap.parseTsv(
            BufferedReader(StringReader(
                "# header\n" +
                    "30101\t30102\t08001000\tCSLogin\tSCLogin\thigh\tsame-name/same-mod\n" +
                    "30007\t30008\t\tCSItemBagClearUp\tSCItemBagClearUp\thigh\tplus1\n"
            ))
        )

        val login = map.getValue(30101L)
        assertEquals(30102, login.scId)
        assertArrayEquals(byteArrayOf(0x08, 0x00, 0x10, 0x00), login.body)
        assertEquals("CSLogin", login.csClass)
        assertEquals("SCLogin", login.scClass)
        assertEquals("high", login.confidence)

        val empty = map.getValue(30007L)
        assertEquals(30008, empty.scId)
        assertTrue(empty.body.isEmpty())
    }

    @Test
    fun skipsMalformedRowsAndLastDuplicateWinsLikeSourceDictionary() {
        val map = ProtocolReplyMap.parseTsv(
            BufferedReader(StringReader(
                "bad\trow\n" +
                    "1\t2\t0\tOdd\tOdd\tlow\n" +
                    "7\t8\tAA\tFirst\tFirst\tlow\n" +
                    "7\t9\tBBCC\tSecond\tSecond\thigh\n"
            ))
        )

        assertFalse(map.containsKey(1L))
        assertEquals(9, map.getValue(7L).scId)
        assertArrayEquals(byteArrayOf(0xBB.toByte(), 0xCC.toByte()), map.getValue(7L).body)
        assertEquals("Second", map.getValue(7L).csClass)
    }

    @Test
    fun rejectsOddOrNonHexDefaultBodies() {
        val map = ProtocolReplyMap.parseTsv(
            BufferedReader(StringReader(
                "1\t2\tABC\tA\tB\thigh\n" +
                    "3\t4\tGG\tC\tD\thigh\n" +
                    "5\t6\t0102\tE\tF\thigh\n"
            ))
        )
        assertEquals(setOf(5L), map.keys)
    }
}
