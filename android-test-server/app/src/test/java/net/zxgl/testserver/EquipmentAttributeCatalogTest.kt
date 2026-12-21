package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class EquipmentAttributeCatalogTest {
    @Test fun mapsAttackRangeCriticalAndFixedDamageFromOriginalValueIds() {
        val weapon = EquipmentDef(
            sn = 302, pos = 1, useLevel = 105, profession = 1, quality = 4, sex = 0, tier = 2,
            baseAttr = listOf(1321, 131, 141, 151, 161, 171, 181, 771, 761, 1671, 3111, 72),
            baseAttrSectionMin = listOf(4f, 798f, 865f, 600f, 10f, 1500f, 20f, 25f, 3f, 6f, 8f, 999f),
            baseAttrSectionMax = listOf(4f, 798f, 865f, 600f, 10f, 1500f, 20f, 25f, 3f, 6f, 8f, 999f)
        )
        val bonus = EquipmentAttributeCatalog.bonusFor(listOf(weapon))
        assertEquals(4f, bonus[1320]!!)
        assertEquals(798f, bonus[130]!!)
        assertEquals(865f, bonus[140]!!)
        assertEquals(600f, bonus[150]!!)
        assertEquals(10f, bonus[160]!!)
        assertEquals(1500f, bonus[170]!!)
        assertEquals(20f, bonus[180]!!)
        assertEquals(25f, bonus[770]!!)
        assertEquals(3f, bonus[760]!!)
        assertEquals(6f, bonus[1670]!!)
        assertEquals(8f, bonus[3110]!!)
        assertFalse("percentId-only keys must not be guessed", bonus.containsKey(71))
    }

    @Test fun aggregatesBonusesAcrossAllEquippedItems() {
        val first = EquipmentDef(1001, 1, 1, 0, 1, 0, 1, listOf(131, 141), listOf(10f, 20f), listOf(10f, 20f))
        val second = EquipmentDef(1002, 2, 1, 0, 1, 0, 1, listOf(131, 151, 771), listOf(5f, 30f, 7f), listOf(5f, 30f, 7f))
        val bonus = EquipmentAttributeCatalog.bonusFor(listOf(first, second))
        assertEquals(15f, bonus[130]!!)
        assertEquals(20f, bonus[140]!!)
        assertEquals(30f, bonus[150]!!)
        assertEquals(7f, bonus[770]!!)
    }

    @Test fun mergedAttributeSnapshotContainsEquipmentValuesForBothSyncPackets() {
        val merged = EquipmentAttributeCatalog.merge(
            listOf(70 to 15f, 130 to 0f, 140 to 0f, 150 to 100f, 170 to 15000f, 770 to 0f),
            mapOf(130 to 798f, 140 to 865f, 150 to 600f, 770 to 25f)
        ).toMap()
        assertEquals(15f, merged[70]!!)
        assertEquals(798f, merged[130]!!)
        assertEquals(865f, merged[140]!!)
        assertEquals(700f, merged[150]!!)
        assertEquals(15000f, merged[170]!!)
        assertEquals(25f, merged[770]!!)
    }

    @Test fun aggregatesOnlyConfirmedRandomAttributesForEquippedItemIds() {
        val equipped = listOf(
            GameDatabase.EquippedItem(5001L, 7L, 1, 302, 4, 0),
            GameDatabase.EquippedItem(5002L, 7L, 2, 303, 4, 0)
        )
        val ledger = """{"Items":{"5001":{"Keys":[11,71,111,741,771,761,72,1162,742],"Confirmed":[50,5,3,7,9,4,20,10,20],"Pending":[50,50,50,50,50,50,50,50,50],"Rolls":1},"9999":{"Keys":[771],"Confirmed":[999]}}}"""
        val bonus = EquipmentAttributeCatalog.bonusFromLedger(ledger, equipped)
        assertEquals(50f, bonus[10]!!)
        assertEquals(5f, bonus[70]!!)
        assertEquals(3f, bonus[110]!!)
        assertEquals(7f, bonus[740]!!)
        assertEquals(9f, bonus[770]!!)
        assertEquals(4f, bonus[760]!!)
        assertFalse("percentId-only keys are not mapped by guess", bonus.containsKey(71))
        assertFalse("pending reroll values must not be active", bonus[770] == 50f)
        assertEquals(6, bonus.size)
    }

    @Test fun unknownKeysAreIgnoredRatherThanMappedByGuess() {
        val item = EquipmentDef(1003, 1, 1, 0, 1, 0, 1, listOf(72, 12, 712, 152, 9999), listOf(1f, 2f, 3f, 4f, 5f), listOf(1f, 2f, 3f, 4f, 5f))
        assertEquals(emptyMap<Int, Float>(), EquipmentAttributeCatalog.bonusFor(listOf(item)))
    }
}
