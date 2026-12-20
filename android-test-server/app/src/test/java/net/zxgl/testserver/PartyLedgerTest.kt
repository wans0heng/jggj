package net.zxgl.testserver

import org.junit.Assert.*
import org.junit.Test

class PartyLedgerTest {
    @Test fun roundRobinLootFollowsMemberOrderAndCursorSurvivesRestart() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(200, 0, 1, 99, "loot")!!
        ledger.join(team.id, 201)
        ledger.join(team.id, 202)
        ledger.join(team.id, 203)
        ledger.updateSettings(team.id, 200, null, null, null, null, null, null, null, 1)
        assertEquals(200L, ledger.nextLootRecipient(team.id))
        assertEquals(201L, ledger.nextLootRecipient(team.id))
        val restored = PartyLedger.decode(ledger.encode())
        assertEquals(202L, restored.nextLootRecipient(team.id))
        assertEquals(203L, restored.nextLootRecipient(team.id))
        assertEquals(200L, restored.nextLootRecipient(team.id))
    }

    @Test fun roundRobinPeekDoesNotAdvanceUntilExpectedRecipientIsCommitted() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(205, 0, 1, 99, "loot-preview")!!
        ledger.join(team.id, 206)
        ledger.join(team.id, 207)
        ledger.updateSettings(team.id, 205, null, null, null, null, null, null, null, 1)

        assertEquals(205L, ledger.peekNextLootRecipient(team.id))
        assertEquals(205L, ledger.peekNextLootRecipient(team.id))
        assertFalse(ledger.advanceLootCursor(team.id, 206L))
        assertEquals(205L, ledger.peekNextLootRecipient(team.id))
        assertTrue(ledger.advanceLootCursor(team.id, 205L))
        assertEquals(206L, ledger.peekNextLootRecipient(team.id))
        assertTrue(ledger.rollbackLootCursor(team.id, 205L))
        assertEquals(205L, ledger.peekNextLootRecipient(team.id))
        assertTrue(ledger.advanceLootCursor(team.id, 205L))
        assertEquals(206L, ledger.peekNextLootRecipient(team.id))
    }

    @Test fun roundRobinLootCursorAdaptsToMembershipChangesWithoutInvalidRecipient() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(210, 0, 1, 99, "loot-membership")!!
        ledger.join(team.id, 211)
        ledger.join(team.id, 212)
        ledger.updateSettings(team.id, 210, null, null, null, null, null, null, null, 1)
        assertEquals(210L, ledger.nextLootRecipient(team.id))
        assertEquals(211L, ledger.nextLootRecipient(team.id))
        ledger.leave(212)
        assertEquals(210L, ledger.nextLootRecipient(team.id))
        assertEquals(211L, ledger.nextLootRecipient(team.id))
    }

    @Test fun roundRobinCursorKeepsNextRecipientWhenEarlierMemberLeaves() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(220, 0, 1, 99, "leave-cursor")!!
        ledger.join(team.id, 221)
        ledger.join(team.id, 222)
        ledger.join(team.id, 223)
        ledger.updateSettings(team.id, 220, null, null, null, null, null, null, null, 1)
        assertEquals(220L, ledger.nextLootRecipient(team.id))
        assertEquals(221L, ledger.nextLootRecipient(team.id))
        ledger.leave(221)
        val restored = PartyLedger.decode(ledger.encode())
        assertEquals(222L, restored.nextLootRecipient(team.id))
        assertEquals(223L, restored.nextLootRecipient(team.id))
        assertEquals(220L, restored.nextLootRecipient(team.id))
    }

    @Test fun roundRobinCursorKeepsNextRecipientWhenEarlierMemberIsKicked() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(230, 0, 1, 99, "kick-cursor")!!
        ledger.join(team.id, 231)
        ledger.join(team.id, 232)
        ledger.join(team.id, 233)
        ledger.updateSettings(team.id, 230, null, null, null, null, null, null, null, 1)
        assertEquals(230L, ledger.nextLootRecipient(team.id))
        assertEquals(231L, ledger.nextLootRecipient(team.id))
        ledger.kick(230, 231)
        assertEquals(232L, ledger.nextLootRecipient(team.id))
        assertEquals(233L, ledger.nextLootRecipient(team.id))
    }

    @Test fun membershipIsExclusiveAndPartyIsCappedAtFive() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(1, 0, 1, 99, "alpha")!!
        assertNotNull(ledger.join(team.id, 2))
        assertNotNull(ledger.join(team.id, 3))
        assertNotNull(ledger.join(team.id, 4))
        assertNotNull(ledger.join(team.id, 5))
        assertNull(ledger.join(team.id, 6))
        assertNull(ledger.create(2, 0, 1, 99, "other"))
        assertNull(ledger.join(999, 6))
    }

    @Test fun leaveTransfersLeadershipAndDeletesEmptyParty() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(10, 0, 1, 99, "team")!!
        ledger.join(team.id, 11)
        val after = ledger.leave(10)!!
        assertEquals(11L, after.leaderId)
        assertNull(ledger.leave(11))
        assertNull(ledger.team(team.id))
    }

    @Test fun membershipSnapshotIsStableForLootOwnership() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(20, 0, 1, 99, "team")!!
        ledger.join(team.id, 21)
        val snapshot = ledger.membershipSnapshot(20)!!
        ledger.leave(21)
        assertEquals(listOf(20L, 21L), snapshot.memberRoleIds)
        assertNull(ledger.membershipSnapshot(21))
    }

    @Test fun encodeDecodePreservesMembership() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(30, 2, 10, 50, "队伍")!!
        ledger.join(team.id, 31)
        val restored = PartyLedger.decode(ledger.encode())
        assertEquals(listOf(30L, 31L), restored.teamFor(30)!!.members)
        assertEquals(team.id, restored.teamFor(31)!!.id)
    }
    @Test fun leaderCanRecreateButOrdinaryMemberCannotDeleteParty() {
        val ledger = PartyLedger.decode(null)
        val first = ledger.create(40, 1, 1, 99, "first")!!
        ledger.join(first.id, 41)
        assertNull(ledger.create(41, 2, 1, 99, "blocked"))
        val replacement = ledger.create(40, 2, 5, 60, "replacement")!!
        assertNotEquals(first.id, replacement.id)
        assertNull(ledger.team(first.id))
        assertEquals(listOf(40L), replacement.members)
    }

    @Test fun rejectedApprovalDoesNotSilentlyDeleteApplicant() {
        val ledger = PartyLedger.decode(null)
        val first = ledger.create(50, 0, 1, 99, "first")!!
        val second = ledger.create(52, 0, 1, 99, "second")!!
        ledger.join(second.id, 53)
        ledger.join(second.id, 54)
        ledger.join(second.id, 55)
        ledger.apply(second.id, 51)
        ledger.join(second.id, 56)
        assertNull(ledger.approve(second.id, 52, 51, true))
        assertTrue(ledger.team(second.id)!!.applicants.contains(51L))
    }


    @Test fun followStateIsPersistedAndOnlyAppliesToEligibleMembers() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(60, 0, 1, 99, "follow")!!
        ledger.join(team.id, 61)
        ledger.join(team.id, 62)
        val updated = ledger.setFollowStates(team.id, listOf(61L, 62L, 60L), 1)!!
        assertEquals(1, updated.followStates[61L])
        assertEquals(1, updated.followStates[62L])
        assertNull(updated.followStates[60L])
        val restored = PartyLedger.decode(ledger.encode())
        assertEquals(1, restored.teamFor(60)!!.followStates[61L])
        assertEquals(1, restored.teamFor(60)!!.followStates[62L])
        ledger.leave(61)
        assertNull(ledger.team(team.id)!!.followStates[61L])
    }


    @Test fun leaderSettingsArePersistedAndNonLeaderCannotChangeThem() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(70, 1, 1, 99, "old")!!
        ledger.join(team.id, 71)
        assertNull(ledger.updateSettings(team.id, 71, 2, true, 10, 50, true, "intruder", "pw"))
        val changed = ledger.updateSettings(team.id, 70, 3, true, 12, 45, true, "new-name", "secret", 1)!!
        assertEquals(3, changed.goalSn)
        assertTrue(changed.applyAuto)
        assertEquals(12, changed.minLevel)
        assertEquals(45, changed.maxLevel)
        assertTrue(changed.openRobot)
        assertEquals("new-name", changed.name)
        assertEquals("secret", changed.password)
        assertEquals(1, changed.pickFlag)
        val restored = PartyLedger.decode(ledger.encode()).teamFor(70)!!
        assertEquals("new-name", restored.name)
        assertEquals("secret", restored.password)
        assertEquals(1, restored.pickFlag)
        assertTrue(restored.applyAuto)
        assertTrue(restored.openRobot)
    }


    @Test fun autoMatchCanOnlyBeChangedByLeaderAndSurvivesRestart() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(80, 1, 1, 99, "match")!!
        ledger.join(team.id, 81)
        assertNull(ledger.setAutoMatch(team.id, 81, true, 3))
        val started = ledger.setAutoMatch(team.id, 80, true, 3)!!
        assertTrue(started.autoMatch)
        assertEquals(3, started.goalSn)
        val stopped = ledger.setAutoMatch(team.id, 80, false, null)!!
        assertFalse(stopped.autoMatch)
        val restored = PartyLedger.decode(ledger.encode()).teamFor(80)!!
        assertFalse(restored.autoMatch)
        assertEquals(3, restored.goalSn)
    }


    @Test fun autoAcceptPromotesPendingApplicantsWithinCapacityAndPersistsFlag() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(90, 0, 1, 99, "auto")!!
        ledger.apply(team.id, 91)
        ledger.apply(team.id, 92)
        val enabled = ledger.setAutoAccept(team.id, 90, true)!!
        assertTrue(enabled.autoAccept)
        assertEquals(listOf(90L, 91L, 92L), enabled.members)
        assertTrue(enabled.applicants.isEmpty())
        val restored = PartyLedger.decode(ledger.encode()).teamFor(90)!!
        assertTrue(restored.autoAccept)
        val disabled = ledger.setAutoAccept(team.id, 90, false)!!
        assertFalse(disabled.autoAccept)
    }

    @Test fun autoAcceptDoesNotPutOneRoleIntoTwoPartiesOrExceedFiveMembers() {
        val ledger = PartyLedger.decode(null)
        val first = ledger.create(100, 0, 1, 99, "first")!!
        ledger.join(first.id, 101)
        val second = ledger.create(110, 0, 1, 99, "second")!!
        ledger.apply(second.id, 101)
        ledger.apply(second.id, 111)
        ledger.apply(second.id, 112)
        ledger.apply(second.id, 113)
        ledger.apply(second.id, 114)
        ledger.apply(second.id, 115)
        val enabled = ledger.setAutoAccept(second.id, 110, true)!!
        assertFalse(101L in enabled.members)
        assertEquals(5, enabled.members.size)
        assertFalse(101L in enabled.applicants) // apply() rejects roles already belonging to another party.
        assertTrue(115L in enabled.applicants)
    }


    @Test fun teamGroupDeputyVoiceAndReadyStatesPersistAndRespectPermissions() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(120, 1, 1, 99, "group")!!
        ledger.join(team.id, 121)
        ledger.join(team.id, 122)
        assertNull(ledger.promoteVice(team.id, 121, 122, true, 2))
        val deputy = ledger.promoteVice(team.id, 120, 121, true, 2)!!
        assertEquals(listOf(121L), deputy.viceLeaders)
        assertNull(ledger.promoteVice(team.id, 120, 121, true, 2))
        val grouped = ledger.changeTeamType(team.id, 120, 1)!!
        assertEquals(1, grouped.teamType)
        assertEquals(2, grouped.voiceStates[122L])
        assertEquals(1, grouped.voiceStates[121L] ?: 1)
        assertNull(ledger.startReady(team.id, 122, 1000, 30))
        val ready = ledger.startReady(team.id, 121, 1000, 30)!!
        assertEquals(1000L, ready.readyLast)
        assertNull(ledger.startReady(team.id, 120, 1010, 30))
        val replied = ledger.replyReady(team.id, 122, true)!!
        assertEquals(true, replied.readyStates[122L])
        val voiced = ledger.setVoice(team.id, 122, 3)!!
        assertEquals(3, voiced.voiceStates[122L])
        val restored = PartyLedger.decode(ledger.encode()).teamFor(120)!!
        assertEquals(listOf(121L), restored.viceLeaders)
        assertEquals(1, restored.teamType)
        assertEquals(3, restored.voiceStates[122L])
        assertEquals(true, restored.readyStates[122L])
        ledger.leave(121)
        val afterLeave = ledger.team(team.id)!!
        assertFalse(121L in afterLeave.viceLeaders)
    }


    @Test fun successionRemovesNewLeaderFromViceRoster() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(130, 1, 1, 99, "succession")!!
        ledger.join(team.id, 131)
        ledger.join(team.id, 132)
        ledger.promoteVice(team.id, 130, 131, true, 2)
        ledger.promoteVice(team.id, 130, 132, true, 2)
        val transferred = ledger.transferLeadership(130, 131)!!
        assertEquals(131L, transferred.leaderId)
        assertFalse(131L in transferred.viceLeaders)
        val afterLeave = ledger.leave(131)!!
        assertEquals(130L, afterLeave.leaderId)
        assertFalse(130L in afterLeave.viceLeaders)
    }


    @Test fun roundRobinLootFollowsOrderedMembersAndCursorSurvivesRestart() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(140, 0, 1, 99, "loot")!!
        ledger.join(team.id, 141)
        ledger.join(team.id, 142)
        ledger.updateSettings(team.id, 140, null, null, null, null, null, null, null, PartyLedger.PICK_FLAG_ROUND_ROBIN)
        assertEquals(140L, ledger.nextLootRecipient(team.id))
        assertEquals(141L, ledger.nextLootRecipient(team.id))
        val restored = PartyLedger.decode(ledger.encode())
        assertEquals(142L, restored.nextLootRecipient(team.id))
        assertEquals(140L, restored.nextLootRecipient(team.id))
    }

    @Test fun unknownPickFlagFallsBackToFreePickup() {
        val ledger = PartyLedger.decode(null)
        val team = ledger.create(150, 0, 1, 99, "safe")!!
        val updated = ledger.updateSettings(team.id, 150, null, null, null, null, null, null, null, 99)!!
        assertEquals(PartyLedger.PICK_FLAG_FREE, updated.pickFlag)
    }
}
