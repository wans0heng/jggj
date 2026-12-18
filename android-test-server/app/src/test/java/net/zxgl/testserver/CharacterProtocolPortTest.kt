package net.zxgl.testserver

import org.junit.Assert.*
import org.junit.Test

class CharacterProtocolPortTest {
    @Test
    fun intKeyIntValueRoundTripAndResetMatchesAotSource() {
        val source = DIntKeyIntValue().apply { Key = -7; Value = 300 }
        val bytes = source.toByteArray()
        assertEquals(source.serializedSize, bytes.size)
        val decoded = DIntKeyIntValue.parseFrom(bytes)
        assertTrue(decoded.hasKey); assertTrue(decoded.hasValue)
        assertEquals(-7, decoded.Key); assertEquals(300, decoded.Value)
        decoded.reset()
        assertFalse(decoded.hasKey); assertFalse(decoded.hasValue)
        assertEquals(0, decoded.Key); assertEquals(0, decoded.Value)
    }

    @Test
    fun exteriorNestedColorsRoundTripAndReset() {
        val source = DExterior().apply {
            Sn = 120
            Wear = true
            ExpiredTime = 9876543210L
            ColorDataList = mutableListOf(
                DExteriorColor().apply { Pos = 2; ColorSnsList = mutableListOf(11, 12); ColorUse = 1 },
                DExteriorColor().apply { Pos = 4; ColorSnsList = mutableListOf(21) }
            )
            AwardLevel = 5
            RedPoint = false
        }
        val bytes = source.toByteArray()
        assertEquals(source.serializedSize, bytes.size)
        val decoded = DExterior.parseFrom(bytes)
        assertEquals(120, decoded.Sn)
        assertTrue(decoded.Wear)
        assertEquals(9876543210L, decoded.ExpiredTime)
        assertEquals(listOf(11, 12), decoded.ColorDataList?.first()?.ColorSnsList)
        assertEquals(1, decoded.ColorDataList?.first()?.ColorUse)
        assertEquals(5, decoded.AwardLevel)
        assertFalse(decoded.RedPoint)
        // DExteriorColor.MergeFrom appends each unpacked value to its existing
        // list (unlike DCharacter/DEquipInfo, which recreate their lists).
        assertEquals(bytes.size, decoded.serializedSize)
        decoded.reset()
        assertFalse(decoded.hasSn)
        assertEquals(0, decoded.Sn)
        assertNull(decoded.ColorDataList)
    }

    @Test
    fun wearShowPriorityPreservesUnknownEnumNumbers() {
        val source = DWearShowPriority().apply { Weapon = 99; Clothes = EWearShowPriority.WEAR_EQUIP.wireValue }
        val decoded = DWearShowPriority.parseFrom(source.toByteArray())
        assertEquals(99, decoded.Weapon)
        assertEquals(3, decoded.Clothes)
        decoded.reset()
        assertEquals(1, decoded.Weapon)
        assertEquals(1, decoded.Clothes)
        assertFalse(decoded.hasWeapon)
    }

    @Test
    fun equipInfoSupportsUnpackedAndPackedIntListsAndNestedAttributes() {
        val source = DEquipInfo().apply {
            Quality = 4
            EquipScore = 1500
            RockSnListList = mutableListOf(7, 8, 9)
            ElementSn = 21
            ElementLv = 3
            RandomAttrList = mutableListOf(
                DIntKeyIntValue().apply { Key = 1; Value = 100 },
                DIntKeyIntValue().apply { Key = 2; Value = -5 }
            )
            SerialElementTimes = 6
        }
        val bytes = source.toByteArray()
        assertEquals(bytes.size, source.serializedSize)
        val decoded = DEquipInfo.parseFrom(bytes)
        assertEquals(4, decoded.Quality)
        assertEquals(1500, decoded.EquipScore)
        // C# MergeFrom recreates the list for each unpacked occurrence, so only
        // the last unpacked value remains. Packed input is verified separately.
        assertEquals(listOf(9), decoded.RockSnListList)
        val packedRocks = ProtoWireRuntime.Writer().apply {
            packedInt32(6, listOf(7, 8, 9))
        }.toByteArray()
        assertEquals(listOf(7, 8, 9), DEquipInfo.parseFrom(packedRocks).RockSnListList)
        assertEquals(21, decoded.ElementSn)
        assertEquals(3, decoded.ElementLv)
        assertEquals(2, decoded.RandomAttrList?.size)
        assertEquals(100, decoded.RandomAttrList?.get(0)?.Value)
        assertEquals(-5, decoded.RandomAttrList?.get(1)?.Value)
        assertEquals(6, decoded.SerialElementTimes)
    }

    @Test
    fun characterNestedGraphRoundTripsWithOriginalFieldNumbers() {
        val source = DCharacter().apply {
            Id = 1234567890123L
            Name = "测试角色"
            CharacterSn = 1001
            Profession = 2
            Level = 88
            SurviveTime = 123456L
            Diy = DCharacterDiy().apply { DiyData = "{diy}" }
            CombatPoint = 7654321L
            EquipsList = mutableListOf(1, 2, 300)
            ExteriorsList = mutableListOf(DExterior().apply { Sn = 900; Wear = true })
            ExteriorPrioritysList = mutableListOf(DExteriorPrioriry().apply { Pos = 2; Priority = 1 })
            DressSelect = DDressSelect().apply { Avatar = 10; AvatarFrame = 20; ChatFrame = 30 }
            LastLoginTime = 1700000000L
            DeleteOverTime = 1700003600L
            WearShowPriority = DWearShowPriority().apply { Weapon = 2; Clothes = 3 }
            WeaponRefineLv = 7
            BackSkinSn = 8
            AureoleSn = 9
            MagicTitleSn = 10
            AureoleWeaponSn = 11
            FaceId = 12
            HairId = 13
            EquipInfosList = mutableListOf(DEquipInfo().apply { Quality = 5; RockSnListList = mutableListOf(44, 45) })
            FashionVisible = true
        }
        val bytes = source.toByteArray()
        assertEquals(bytes.size, source.serializedSize)
        val decoded = DCharacter.parseFrom(bytes)
        assertEquals(source.Id, decoded.Id)
        assertEquals("测试角色", decoded.Name)
        assertEquals(88, decoded.Level)
        assertEquals("{diy}", decoded.Diy?.DiyData)
        // Match DCharacter.cs: each unpacked field occurrence replaces the list.
        assertEquals(listOf(300), decoded.EquipsList)
        assertEquals(900, decoded.ExteriorsList?.single()?.Sn)
        assertEquals(1, decoded.ExteriorPrioritysList?.single()?.Priority)
        assertEquals(20, decoded.DressSelect?.AvatarFrame)
        assertEquals(1700000000L, decoded.LastLoginTime)
        assertEquals(3, decoded.WearShowPriority?.Clothes)
        assertEquals(45, decoded.EquipInfosList?.single()?.RockSnListList?.last())
        assertTrue(decoded.FashionVisible)
        // DCharacter and nested DEquipInfo recreate repeated lists for each
        // unpacked occurrence, so parsing intentionally drops earlier values.
        assertEquals(decoded.toByteArray().size, decoded.serializedSize)
        assertTrue(bytes.size > decoded.serializedSize)
        decoded.reset()
        assertFalse(decoded.hasId)
        assertEquals(1234567890123L, decoded.Id)
        assertNull(decoded.EquipsList)
        assertFalse(decoded.hasFashionVisible)
    }

    @Test
    fun characterPackedEquipInputIsAcceptedAndUnknownTagOnlyConsumesTag() {
        val packed = ProtoWireRuntime.Writer().apply { packedInt32(9, listOf(5, 6, 7)) }.toByteArray()
        assertEquals(listOf(5, 6, 7), DCharacter.parseFrom(packed).EquipsList)
        val unknown = DCharacter.parseFrom(byteArrayOf(0xF8.toByte(), 0x01))
        assertFalse(unknown.hasId)
        assertEquals(0, unknown.serializedSize)
    }
    @Test
    fun serverCharacterQueryResponseRoundTripsRepeatedCharacterMessages() {
        val first = DCharacter().apply { Id = 101L; Name = "甲" }
        val second = DCharacter().apply { Id = 202L; Name = "乙"; Level = 20 }
        val source = SCCharacterQuery().apply { CharactersList = mutableListOf(first, second) }
        val bytes = source.toByteArray()
        assertEquals(bytes.size, source.serializedSize)
        val decoded = SCCharacterQuery.parseFrom(bytes)
        assertEquals(30202, decoded.messageId)
        assertEquals(2, decoded.CharactersList?.size)
        assertEquals(101L, decoded.CharactersList?.get(0)?.Id)
        assertEquals("乙", decoded.CharactersList?.get(1)?.Name)
        assertEquals(20, decoded.CharactersList?.get(1)?.Level)
        decoded.reset()
        assertNull(decoded.CharactersList)
    }

}
