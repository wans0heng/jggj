package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Test

class MagicTreasureAfkSettingCodecTest {
    @Test fun allSevenFieldsRoundTripIncludingPresenceAndUtf8() {
        val expected = MagicTreasureAfkSetting(
            targetSelectList = listOf(1, 2, 300),
            pickUpType = 2,
            pickUpFilterList = listOf("装备", "材料"),
            notPickUpFilterList = listOf("任务物品"),
            magicIntervalList = listOf(100, 250, 1000),
            hasNotUseMagic = true,
            notUseMagic = false,
            itemSetList = listOf(1L, 300L, 9_000_000_000L)
        )
        assertEquals(expected, MagicTreasureAfkSettingCodec.decode(MagicTreasureAfkSettingCodec.encode(expected)))
    }

    @Test fun absentBooleanIsDifferentFromExplicitFalse() {
        val absent = MagicTreasureAfkSettingCodec.decode(byteArrayOf())
        val explicitFalse = MagicTreasureAfkSettingCodec.decode(byteArrayOf(0x30, 0x00))
        assertEquals(false, absent.hasNotUseMagic)
        assertEquals(true, explicitFalse.hasNotUseMagic)
        assertEquals(false, explicitFalse.notUseMagic)
    }

    @Test fun acceptsUnpackedRepeatedIntegersAndLongs() {
        // field 1 = 7, field 5 = 99, field 7 = 300
        val payload = byteArrayOf(0x08, 0x07, 0x28, 0x63, 0x38, 0xAC.toByte(), 0x02)
        val decoded = MagicTreasureAfkSettingCodec.decode(payload)
        assertEquals(listOf(7), decoded.targetSelectList)
        assertEquals(listOf(99), decoded.magicIntervalList)
        assertEquals(listOf(300L), decoded.itemSetList)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsTruncatedLengthDelimitedField() {
        MagicTreasureAfkSettingCodec.decode(byteArrayOf(0x1A, 0x05, 0x41))
    }
}
