package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class PositionSyncProtocolTest {
    @Test
    fun responseContainsRolePositionAndOriginalArgument() {
        val fields = ProtoWireRuntime.decode(PositionSyncProtocol.response(42L, 12.5f, 3f, -8.25f, 7))

        assertEquals(42L, ProtoWireRuntime.varint(fields, 1))
        assertEquals(7L, ProtoWireRuntime.varint(fields, 3))
        val position = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(fields, 2)!!)
        assertEquals(12.5f, ProtoWireRuntime.float(position, 1)!!)
        assertEquals(3f, ProtoWireRuntime.float(position, 2)!!)
        assertEquals(-8.25f, ProtoWireRuntime.float(position, 3)!!)
    }
}
