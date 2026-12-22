package net.zxgl.testserver

import org.junit.Assert.*
import org.junit.Test

class SharedDropLedgerTest {
    @Test fun inventoryGrantKeyIsStableAndUniquePerDrop() {
        assertEquals("monster-drop:77", SharedDropLedger.inventoryGrantKey(77))
        assertEquals(SharedDropLedger.inventoryGrantKey(77), SharedDropLedger.inventoryGrantKey(77))
        assertNotEquals(SharedDropLedger.inventoryGrantKey(77), SharedDropLedger.inventoryGrantKey(78))
    }

    @Test fun killTimePartySnapshotDefinesEligibilityAndSurvivesRestart() {
        val ledger = SharedDropLedger.decode(null)
        val record = ledger.create(
            requestedId = 9001L, sceneSn = 301, spawnSn = 30102018L,
            itemSn = 203479, itemCount = 1, killerRoleId = 10L,
            teamId = 77L, pickFlag = 2, eligibleRoleIds = listOf(10L, 11L, 12L, 11L),
            createdAtMs = 123456L, itemQuality = 3, overlap = 1
        )!!
        assertEquals(listOf(10L, 11L, 12L), record.eligibleRoleIds)
        assertTrue(ledger.canAccess(9001L, 10L))
        assertTrue(ledger.canAccess(9001L, 11L))
        assertFalse(ledger.canAccess(9001L, 13L))
        val restored = SharedDropLedger.decode(ledger.encode())
        assertEquals(record, restored.get(9001L))
        assertEquals(3, restored.get(9001L)!!.itemQuality)
        assertEquals(1, restored.get(9001L)!!.overlap)
        assertTrue(restored.canAccess(9001L, 12L))
        assertFalse(restored.canAccess(9001L, 99L))
    }

    @Test fun dropPositionIsPersistedAcrossLedgerRestart() {
        val ledger = SharedDropLedger.decode(null)
        val record = ledger.create(
            requestedId = 7001L, sceneSn = 301, spawnSn = 30102018L,
            itemSn = 203479, itemCount = 2, killerRoleId = 10L,
            teamId = 77L, pickFlag = PartyLedger.PICK_FLAG_FREE,
            eligibleRoleIds = listOf(10L, 11L), createdAtMs = 100L,
            dropX = 1234.5f, dropY = 51.25f, dropZ = 1198.75f
        )!!
        val restored = SharedDropLedger.decode(ledger.encode()).get(7001L)!!
        assertEquals(1234.5f, restored.dropX!!, 0f)
        assertEquals(51.25f, restored.dropY!!, 0f)
        assertEquals(1198.75f, restored.dropZ!!, 0f)
        assertEquals(record, restored)
    }

    @Test fun legacyDropRecordsWithoutPositionRemainBackwardCompatible() {
        val legacy = SharedDropLedger.decode(null)
        legacy.create(7002L, 301, 30102018L, 203479, 1, 10, 0, 0, listOf(10), 100)
        val restored = SharedDropLedger.decode(legacy.encode()).get(7002L)!!
        assertNull(restored.dropX)
        assertNull(restored.dropY)
        assertNull(restored.dropZ)
    }

    @Test fun sceneVisibilityUsesKillTimeEligibilityAndConsumedDropsDisappear() {
        val ledger = SharedDropLedger.decode(null)
        ledger.create(91, 301, 30102018L, 203479, 1, 10, 77, 1, listOf(10, 11), 100)
        ledger.create(92, 302, 30102019L, 203480, 1, 10, 77, 1, listOf(10, 11), 101)
        assertEquals(listOf(91L), ledger.visibleForRole(301, 11).map { it.dropId })
        assertTrue(ledger.visibleForRole(301, 12).isEmpty())
        assertTrue(ledger.visibleForRole(302, 11).single().dropId == 92L)
        assertEquals(91L, ledger.remove(91)?.dropId)
        assertTrue(ledger.visibleForRole(301, 11).isEmpty())
        assertNull(ledger.remove(91))
    }

    @Test fun dropVisibilityAndPersistenceAreIsolatedByOrdinaryLine() {
        val ledger = SharedDropLedger.decode(null)
        val lineOne = ledger.create(
            requestedId = 801L, sceneSn = 301, spawnSn = 30102018L,
            itemSn = 203479, itemCount = 1, killerRoleId = 10L,
            teamId = 0L, pickFlag = 0, eligibleRoleIds = listOf(10L),
            createdAtMs = 100L, lineId = 1
        )!!
        val lineTwo = ledger.create(
            requestedId = 802L, sceneSn = 301, spawnSn = 30102018L,
            itemSn = 203479, itemCount = 1, killerRoleId = 11L,
            teamId = 0L, pickFlag = 0, eligibleRoleIds = listOf(11L),
            createdAtMs = 101L, lineId = 2
        )!!
        assertEquals(1, lineOne.lineId)
        assertEquals(2, lineTwo.lineId)
        assertEquals(listOf(801L), ledger.visibleForRole(301, 10L, 1).map { it.dropId })
        assertEquals(listOf(802L), ledger.visibleForRole(301, 11L, 2).map { it.dropId })
        assertTrue(ledger.visibleForRole(301, 10L, 2).isEmpty())
        val restored = SharedDropLedger.decode(ledger.encode())
        assertEquals(1, restored.get(801L)!!.lineId)
        assertEquals(2, restored.get(802L)!!.lineId)
    }

    @Test fun nonRoundRobinTeamDropIsVisibleToKillTimeMembersButClaimStaysAssigned() {
        val ledger = SharedDropLedger.decode(null)
        val membersAtKill = listOf(10L, 11L, 12L)
        ledger.create(
            requestedId = 501L, sceneSn = 301, spawnSn = 30102018L,
            itemSn = 203479, itemCount = 1, killerRoleId = 10L,
            teamId = 77L, pickFlag = PartyLedger.PICK_FLAG_FREE,
            eligibleRoleIds = membersAtKill, createdAtMs = 100L,
            assignedRoleId = 10L
        )
        assertTrue(ledger.canAccess(501L, 10L))
        assertTrue(ledger.canAccess(501L, 11L))
        assertTrue(ledger.canAccess(501L, 12L))
        assertFalse(ledger.canAccess(501L, 13L))
        assertTrue(ledger.canClaim(501L, 10L))
        assertFalse(ledger.canClaim(501L, 11L))
        assertFalse(ledger.canClaim(501L, 12L))

        // Party changes after the kill do not expand or revoke the persisted kill-time snapshot.
        val restored = SharedDropLedger.decode(ledger.encode())
        assertTrue(restored.canAccess(501L, 11L))
        assertFalse(restored.canAccess(501L, 13L))
        assertFalse(restored.canClaim(501L, 11L))
    }

    @Test fun soloKillBelongsOnlyToKillerAndRejectsInvalidRecords() {
        val ledger = SharedDropLedger.decode(null)
        assertNull(ledger.create(1, 301, 1, 203479, 1, 5, 0, 0, listOf(6), 1))
        val solo = ledger.create(2, 301, 1, 203479, 1, 5, 0, 0, listOf(5), 1)!!
        assertTrue(solo.canAccess(5))
        assertFalse(solo.canAccess(6))
        assertNull(ledger.create(2, 301, 1, 203479, 1, 5, 0, 0, listOf(5), 2))
    }

    @Test fun allocatedIdsContinueAfterRestartAndNeverReuseRetainedIds() {
        val first = SharedDropLedger.decode(null)
        val id1 = first.allocateDropId()
        assertEquals(1L, id1)
        first.create(id1, 301, 1, 203479, 1, 5, 0, 0, listOf(5), 1)
        first.create(9001L, 301, 2, 203479, 1, 5, 0, 0, listOf(5), 2)
        val restored = SharedDropLedger.decode(first.encode())
        assertEquals(9002L, restored.allocateDropId())
        restored.create(9002L, 301, 3, 203479, 1, 5, 0, 0, listOf(5), 3)
        val restartedAgain = SharedDropLedger.decode(restored.encode())
        assertEquals(9003L, restartedAgain.allocateDropId())
    }

    @Test fun pickupRequiresAssignedRecipientAndGrantStatePersists() {
        val ledger = SharedDropLedger.decode(null)
        ledger.create(77, 301, 30102018L, 203479, 1, 10, 5, 1, listOf(10, 11), 100, assignedRoleId = 11)
        assertFalse(ledger.canClaim(999, 10))
        assertFalse(ledger.canClaim(77, 10)) // killer is not the round-robin recipient
        assertFalse(ledger.canClaim(77, 12))
        assertTrue(ledger.canClaim(77, 11))
        assertFalse(ledger.get(77)!!.granted)
        ledger.markGranted(77)
        val restored = SharedDropLedger.decode(ledger.encode())
        assertTrue(restored.get(77)!!.granted)
        assertEquals(11L, restored.get(77)!!.assignedRoleId)
        assertTrue(restored.canClaim(77, 11))
    }

    @Test fun corruptStorageSafelyStartsEmptyAndPendingDropsAreNeverEvicted() {
        assertTrue(SharedDropLedger.decode("{broken").all().isEmpty())
        val ledger = SharedDropLedger.decode(null)
        repeat(5000) { i ->
            assertNotNull(ledger.create(i + 1L, 301, 1, 203479, 1, 5, 0, 0, listOf(5), i.toLong()))
        }
        assertNull(ledger.create(5001L, 301, 1, 203479, 1, 5, 0, 0, listOf(5), 5001L))
        assertEquals(5000, ledger.all().size)
        assertNotNull(ledger.get(1L))
        assertNotNull(ledger.get(5000L))
    }

    @Test fun completedHistoryIsPrunedBeforeAnyPendingDrop() {
        val ledger = SharedDropLedger.decode(null)
        ledger.create(1L, 301, 1, 203479, 1, 5, 0, 0, listOf(5), 1L)
        ledger.markGranted(1L)
        repeat(4999) { i ->
            assertNotNull(ledger.create(i + 2L, 301, 1, 203479, 1, 5, 0, 0, listOf(5), i + 2L))
        }
        assertNotNull(ledger.create(5001L, 301, 1, 203479, 1, 5, 0, 0, listOf(5), 5001L))
        assertNull(ledger.get(1L))
        assertNotNull(ledger.get(2L))
        assertNotNull(ledger.get(5001L))
        assertEquals(5000, ledger.all().size)
    }

    @Test fun decodePreservesLegacyPendingDropsBeyondHistoryRetentionLimit() {
        val rows = org.json.JSONArray()
        repeat(5002) { i ->
            rows.put(org.json.JSONObject()
                .put("dropId", i + 1L).put("sceneSn", 301).put("spawnSn", 1L)
                .put("itemSn", 203479).put("itemCount", 1).put("killerRoleId", 5L)
                .put("teamId", 0L).put("pickFlag", 0)
                .put("eligibleRoleIds", org.json.JSONArray().put(5L))
                .put("createdAtMs", i.toLong()).put("assignedRoleId", 5L)
                .put("granted", false))
        }
        val raw = org.json.JSONObject().put("nextId", 5003L).put("records", rows).toString()
        val restored = SharedDropLedger.decode(raw)
        assertEquals(5002, restored.all().size)
        assertNotNull(restored.get(1L))
        assertNotNull(restored.get(5002L))
    }
}
