package net.zxgl.testserver

import org.junit.Assert.*
import org.junit.Test

class CharacterLifecycleProtocolPortTest {
    @Test fun characterCreateRequestRoundTripsAllFieldsAndNestedDiy() {
        val source=CSCharacterCreate().apply {
            Name="测试角色"; CharacterSn=1001
            CharacterDiy=DCharacterDiy().apply { DiyData="diy-payload" }
            FaceId=12; HairId=13
        }
        val bytes=source.toByteArray()
        assertEquals(bytes.size,source.serializedSize)
        val decoded=CSCharacterCreate.parseFrom(bytes)
        assertEquals(30203,decoded.messageId)
        assertEquals("测试角色",decoded.Name)
        assertEquals(1001,decoded.CharacterSn)
        assertEquals("diy-payload",decoded.CharacterDiy?.DiyData)
        assertEquals(12,decoded.FaceId); assertEquals(13,decoded.HairId)
        decoded.reset()
        assertFalse(decoded.hasName); assertEquals("测试角色",decoded.Name)
    }

    @Test fun characterCreateResponseRequiresResultAndCarriesCharacter() {
        val source=SCCharacterCreate().apply {
            Result=0
            Character=DCharacter().apply { Id=987654321L; Name="角色" }
        }
        val bytes=source.toByteArray()
        val decoded=SCCharacterCreate.parseFrom(bytes)
        assertEquals(30204,decoded.messageId)
        assertTrue(decoded.hasResult); assertEquals(0,decoded.Result)
        assertEquals(987654321L,decoded.Character?.Id)
        assertEquals("角色",decoded.Character?.Name)
    }

    @Test fun characterDeleteRequestRequiresInt64Id() {
        val source=CSCharacterDelete().apply { Id=9876543210123L }
        val decoded=CSCharacterDelete.parseFrom(source.toByteArray())
        assertEquals(30205,decoded.messageId)
        assertTrue(decoded.isInitialized)
        assertEquals(9876543210123L,decoded.Id)
        decoded.reset()
        assertFalse(decoded.hasId)
        assertEquals(9876543210123L,decoded.Id)
    }

    @Test fun characterDeleteResponseRequiresResultAndPreservesInt64Times() {
        val source=SCCharacterDelete().apply { Result=2; Id=1234567890123L; SurviveTime=9876543210L }
        val bytes=source.toByteArray()
        val decoded=SCCharacterDelete.parseFrom(bytes)
        assertEquals(30206,decoded.messageId)
        assertTrue(decoded.isInitialized)
        assertEquals(2,decoded.Result)
        assertEquals(1234567890123L,decoded.Id)
        assertEquals(9876543210L,decoded.SurviveTime)
    }

    @Test fun deleteCancelRequestAndResponseRoundTrip() {
        val request=CSCharacterDeleteCancel().apply { RoleId=1234567890123L }
        val requestDecoded=CSCharacterDeleteCancel.parseFrom(request.toByteArray())
        assertEquals(30225,requestDecoded.messageId)
        assertEquals(1234567890123L,requestDecoded.RoleId)

        val response=SCCharacterDeleteCancel().apply { RoleId=1234567890123L; Result=4 }
        val responseDecoded=SCCharacterDeleteCancel.parseFrom(response.toByteArray())
        assertEquals(30226,responseDecoded.messageId)
        assertEquals(1234567890123L,responseDecoded.RoleId)
        assertEquals(4,responseDecoded.Result)
    }
}