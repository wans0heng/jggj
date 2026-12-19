package net.zxgl.testserver

import org.junit.Assert.*
import org.junit.Test

class PartyLedgerTest {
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
}
