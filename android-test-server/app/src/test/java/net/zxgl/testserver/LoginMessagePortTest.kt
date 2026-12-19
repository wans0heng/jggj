package net.zxgl.testserver

import org.junit.Assert.*
import org.junit.Test

class LoginMessagePortTest {
    @Test fun csLoginPreservesAllFieldsAndPresenceAcrossWireRoundTrip() {
        val source = CSLogin().apply {
            SnId="sn"; ServerId="server"; Uid="uid"; Token="token"; Version="v"
            Os="android"; ServiceCode="svc"; Mac="mac"; Seed=Long.MIN_VALUE
            DeviceId="device"; ServiceId="service"; Ip="127.0.0.1"; ChannelUid="channel"
            DeviceUuid="uuid"; Platform="android"; Mediaid="media"; Language="zh"
            Udid="udid"; DeviceModel="model"; DeviceSys="system"; DeviceRam="8g"; PlatformOS=-2
        }
        val bytes=source.toByteArray()
        assertEquals(source.serializedSize, bytes.size)
        val decoded=CSLogin.parseFrom(bytes)
        assertEquals(30101, decoded.messageId)
        assertEquals("sn", decoded.SnId); assertTrue(decoded.hasSnId)
        assertEquals("server", decoded.ServerId); assertTrue(decoded.hasServerId)
        assertEquals(Long.MIN_VALUE, decoded.Seed); assertTrue(decoded.hasSeed)
        assertEquals(-2, decoded.PlatformOS); assertTrue(decoded.hasPlatformOS)
        assertEquals(bytes.toList(), decoded.toByteArray().toList())
        decoded.reset()
        assertFalse(decoded.hasSnId); assertFalse(decoded.hasSeed)
        assertEquals("sn", decoded.SnId); assertEquals(Long.MIN_VALUE, decoded.Seed)
    }

    @Test fun csLoginIdentityReadsUidAndTokenWhileSkippingUnknownWireFields() {
        // Unknown field 30 as varint, 31 as fixed64, 32 as bytes, 33 as fixed32.
        val payload = byteArrayOf(
            0xF0.toByte(), 0x01, 0x07,
            0xF9.toByte(), 0x01, 1, 2, 3, 4, 5, 6, 7, 8,
            0x82.toByte(), 0x02, 0x02, 0x41, 0x42,
            0x8D.toByte(), 0x02, 9, 8, 7, 6,
            0x1A, 0x03, 0x75, 0x69, 0x64,
            0x22, 0x06, 0x74, 0x69, 0x63, 0x6B, 0x65, 0x74
        )
        val identity = CSLoginIdentity.parse(payload)
        assertEquals("uid", identity.uid)
        assertEquals("ticket", identity.token)
    }

    @Test fun csLoginIdentityIgnoresObservedExtraField23WhenReadingUid() {
        // Captured 0.3.30 traffic showed field 23 as an additional string
        // whose value matched field 3. Its meaning is unknown; identity stays field 3.
        val payload = byteArrayOf(
            0x1A, 0x06, 0x61, 0x31, 0x32, 0x33, 0x34, 0x35, // field 3 uid
            0x22, 0x06, 0x74, 0x69, 0x63, 0x6B, 0x65, 0x74, // field 4 token
            0xBA.toByte(), 0x01, 0x06, 0x61, 0x31, 0x32, 0x33, 0x34, 0x35 // field 23
        )
        val identity = CSLoginIdentity.parse(payload)
        assertEquals("a12345", identity.uid)
        assertEquals("ticket", identity.token)
    }

    @Test fun csLoginIdentityUsesLastNonEmptyUidAndDoesNotExposeMissingToken() {
        val payload = byteArrayOf(
            0x1A, 0x03, 0x6F, 0x6C, 0x64,
            0x1A, 0x00,
            0x1A, 0x03, 0x6E, 0x65, 0x77
        )
        val identity = CSLoginIdentity.parse(payload)
        assertEquals("new", identity.uid)
        assertEquals("", identity.token)
        assertEquals("guest", CSLoginIdentity.parse(byteArrayOf()).uid)
    }

    @Test fun scLoginRoundTripsAndKeepsOptionalPresence() {
        val source=SCLogin().apply {
            ResultCode=-1; ResultReason="denied"; BanEndTime=123456789L
            ServerTime=987654321L; TimeZone=-8
        }
        val decoded=SCLogin.parseFrom(source.toByteArray())
        assertEquals(30102, decoded.messageId)
        assertEquals(-1, decoded.ResultCode); assertTrue(decoded.hasResultCode)
        assertEquals("denied", decoded.ResultReason); assertTrue(decoded.hasResultReason)
        assertEquals(123456789L, decoded.BanEndTime)
        assertEquals(987654321L, decoded.ServerTime)
        assertEquals(-8, decoded.TimeZone)
        decoded.reset()
        assertFalse(decoded.hasResultCode); assertEquals(-1, decoded.ResultCode)
    }

    @Test fun emptyCharacterQueryHasNoPayload() {
        val query=CSCharacterQuery()
        assertEquals(30201, query.messageId)
        assertEquals(0, query.serializedSize)
        assertTrue(query.toByteArray().isEmpty())
        assertTrue(CSCharacterQuery.parseFrom(byteArrayOf()).toByteArray().isEmpty())
    }

    @Test fun characterLoginRequiredFieldsMatchSourceInitializationRules() {
        val request=CSCharacterLogin()
        assertFalse(request.isInitialized)
        assertEquals(0, request.serializedSize)
        request.Id=0L
        assertTrue(request.isInitialized)
        val decoded=CSCharacterLogin.parseFrom(request.toByteArray())
        assertTrue(decoded.isInitialized); assertTrue(decoded.hasId)
        assertEquals(0L, decoded.Id)
        decoded.reset()
        assertFalse(decoded.isInitialized); assertEquals(0L, decoded.Id)
    }

    @Test fun characterLoginResponseRequiresResultAndPreservesOptionalFields() {
        val response=SCCharacterLogin()
        assertFalse(response.isInitialized)
        response.Result=2; response.BanEndTime=999L; response.ServerTimeZone=8
        assertTrue(response.isInitialized)
        val decoded=SCCharacterLogin.parseFrom(response.toByteArray())
        assertEquals(30208, decoded.messageId)
        assertEquals(2, decoded.Result); assertTrue(decoded.hasResult)
        assertEquals(999L, decoded.BanEndTime); assertEquals(8, decoded.ServerTimeZone)
    }

    @Test fun unknownFieldsAreSkippedWithoutLosingMessageAlignment() {
        // Unknown field 7 (length-delimited) precedes the known SCLogin resultCode field 1.
        val decoded = SCLogin.parseFrom(byteArrayOf(
            0x3A, 0x02, 0x41, 0x42,
            0x08, 0x05
        ))
        assertTrue(decoded.hasResultCode)
        assertEquals(5, decoded.ResultCode)
    }

    @Test fun truncatedUnknownFieldsAreRejected() {
        // Unknown field 7 declares three bytes but only one follows.
        assertThrows(ProtoWireRuntime.ParseException::class.java) {
            SCLogin.parseFrom(byteArrayOf(0x3A, 0x03, 0x41))
        }
    }
}
