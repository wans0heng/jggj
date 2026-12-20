package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoveSyncProtocolTest {
    @Test
    fun echoesOnlyClientMovementFieldsAndAddsRoleAndServerTime() {
        val input = ProtoWireRuntime.Writer().apply {
            bytes(1, ProtoWireRuntime.Writer().apply {
                float(1, 12.5f); float(2, 3f); float(3, 99.25f)
            }.toByteArray())
            bytes(2, ProtoWireRuntime.Writer().apply {
                float(1, 1f); float(2, 0f); float(3, -2f)
            }.toByteArray())
            bytes(3, ProtoWireRuntime.Writer().apply {
                float(1, 0f); float(2, 0f); float(3, 1f)
            }.toByteArray())
            int32(4, 2)
            string(5, "must-not-forward")
        }.toByteArray()

        val fields = ProtoWireRuntime.decode(MoveSyncProtocol.fromClient(1234L, input, 9876.5))
        assertEquals(1234L, ProtoWireRuntime.varint(fields, 1))
        assertEquals(9876.5, ProtoWireRuntime.double(fields, 6)!!, 0.0)
        assertEquals(5, fields.count { it.number in 1..5 })
        assertEquals(2L, ProtoWireRuntime.varint(fields, 5))
        assertTrue(fields.none { it.number == 5 && it.value is ProtoWireRuntime.Value.Bytes })
        val position = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(fields, 2)!!)
        assertEquals(12.5f, ProtoWireRuntime.float(position, 1)!!)
        val velocity = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(fields, 3)!!)
        assertEquals(-2f, ProtoWireRuntime.float(velocity, 3)!!)
    }

    @Test
    fun malformedInputFallsBackToRoleAndTimestampWithoutCrashing() {
        val fields = ProtoWireRuntime.decode(MoveSyncProtocol.fromClient(77L, byteArrayOf(0x0A, 0x05, 0x01), 100.0))
        assertEquals(77L, ProtoWireRuntime.varint(fields, 1))
        assertEquals(100.0, ProtoWireRuntime.double(fields, 6)!!, 0.0)
        assertEquals(2, fields.size)
    }

    @Test
    fun stopBroadcastCarriesEndpointAndZeroVelocity() {
        val fields = ProtoWireRuntime.decode(MoveSyncProtocol.stop(9L, 4f, 5f, 6f))
        assertEquals(9L, ProtoWireRuntime.varint(fields, 1))
        val pos = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(fields, 2)!!)
        val velocity = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(fields, 3)!!)
        assertEquals(4f, ProtoWireRuntime.float(pos, 1)!!)
        assertEquals(5f, ProtoWireRuntime.float(pos, 2)!!)
        assertEquals(6f, ProtoWireRuntime.float(pos, 3)!!)
        assertEquals(0f, ProtoWireRuntime.float(velocity, 1)!!)
        assertEquals(0f, ProtoWireRuntime.float(velocity, 2)!!)
        assertEquals(0f, ProtoWireRuntime.float(velocity, 3)!!)
    }
}
