package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class AuraProtocolCodecTest {
    @Test fun beganPacketMatchesSourceDauraFieldNumbersAndWireTypes() {
        val body = AuraProtocolCodec.began(roleId = 1234L, auraSn = 423, remainingMs = 3_599_000L)
        val outer = ProtoWireRuntime.decode(body)
        val auraBytes = ProtoWireRuntime.bytes(outer, 1)!!
        val aura = ProtoWireRuntime.decode(auraBytes)

        assertEquals(423L, ProtoWireRuntime.varint(aura, 1))
        assertEquals(423L, ProtoWireRuntime.varint(aura, 2))
        assertEquals(1234L, ProtoWireRuntime.varint(aura, 3))
        assertEquals(1234L, ProtoWireRuntime.varint(aura, 4))
        assertEquals(1L, ProtoWireRuntime.varint(aura, 5))
        assertEquals(3_599_000L, ProtoWireRuntime.varint(aura, 6))
        assertEquals(1L, ProtoWireRuntime.varint(aura, 8))
        assertEquals(null, ProtoWireRuntime.varint(aura, 7))
    }


    @Test fun beganPacketCanRepresentASeparateAuraCasterAndOwner() {
        val body = AuraProtocolCodec.began(casterId = 1234L, ownerId = 5678L, auraSn = 10000623, remainingMs = 30_500L, level = 3)
        val aura = ProtoWireRuntime.decode(ProtoWireRuntime.bytes(ProtoWireRuntime.decode(body), 1)!!)
        assertEquals(10000621L, ProtoWireRuntime.varint(aura, 1))
        assertEquals(10000621L, ProtoWireRuntime.varint(aura, 2))
        assertEquals(1234L, ProtoWireRuntime.varint(aura, 3))
        assertEquals(5678L, ProtoWireRuntime.varint(aura, 4))
        assertEquals(30_500L, ProtoWireRuntime.varint(aura, 6))
        assertEquals(3L, ProtoWireRuntime.varint(aura, 8))
    }

    @Test(expected = IllegalArgumentException::class)
    fun beganPacketRejectsMissingAuraOwner() {
        AuraProtocolCodec.began(casterId = 1234L, ownerId = 0L, auraSn = 10000621, remainingMs = 30_500L)
    }

    @Test fun endedPacketContainsOwnerAndAuraId() {
        val body = AuraProtocolCodec.ended(roleId = 1234L, auraId = 423L)
        val decoded = ProtoWireRuntime.decode(body)
        assertEquals(1234L, ProtoWireRuntime.varint(decoded, 1))
        assertEquals(423L, ProtoWireRuntime.varint(decoded, 2))
        assertEquals(null, ProtoWireRuntime.varint(decoded, 3))
    }

    @Test(expected = IllegalArgumentException::class)
    fun beganPacketRejectsInvalidIdentityOrDuration() {
        AuraProtocolCodec.began(roleId = 0L, auraSn = 423, remainingMs = 1000L)
    }
}
