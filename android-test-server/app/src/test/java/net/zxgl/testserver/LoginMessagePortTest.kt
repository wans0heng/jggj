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

    @Test fun unknownTagsOnlyConsumeTagLikeOriginalCSharpSwitch() {
        val decoded=SCLogin.parseFrom(byteArrayOf(0x30, 0x01))
        assertFalse(decoded.hasResultCode)
        assertEquals(0, decoded.serializedSize)
    }
}
