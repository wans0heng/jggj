package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PingProtocolTest {
    @Test
    fun echoesClientSequenceAndAddsUtcUnixMilliseconds() {
        // Original client sample: CSPing { seq: 151 } -> 08 97 01.
        val response = ProtoWireRuntime.decode(
            PingProtocol.pong(byteArrayOf(0x08, 0x97.toByte(), 0x01), 1_797_768_000_123L)
        )
        assertEquals(151L, ProtoWireRuntime.varint(response, 1))
        assertEquals(1_797_768_000_123L, ProtoWireRuntime.varint(response, 2))
        assertEquals(2, response.size)
    }

    @Test
    fun omitsSequenceWhenClientDidNotSendIt() {
        val response = ProtoWireRuntime.decode(PingProtocol.pong(byteArrayOf(), 1234L))
        assertNull(ProtoWireRuntime.varint(response, 1))
        assertEquals(1234L, ProtoWireRuntime.varint(response, 2))
        assertEquals(1, response.size)
    }
}
