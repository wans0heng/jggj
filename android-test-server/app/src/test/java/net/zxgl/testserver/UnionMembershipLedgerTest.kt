package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnionMembershipLedgerTest {
    @Test
    fun createApplyAcceptAndMembershipAreUnique() {
        val ledger = UnionMembershipLedger()
        val created = ledger.create(10, "青云", 5_000)
        assertEquals(0, created.errorCode)
        assertEquals(1, created.memberCount)
        assertEquals(1, ledger.apply(20, created.unionId).errorCode)
        assertEquals(0, ledger.apply(20, created.unionId).errorCode)
        assertEquals(1, ledger.apply(20, created.unionId).errorCode)
        assertEquals(listOf(created.unionId), ledger.appliedUnionIds(20))
        val accepted = ledger.decide(10, listOf(20), 1)
        assertEquals(0, accepted.errorCode)
        assertEquals(listOf(20L), accepted.changedRoleIds)
        assertEquals(created.unionId, ledger.unionOf(20)?.id)
        assertEquals(1, ledger.create(20, "另一个帮", 10_000).errorCode)
    }

    @Test
    fun rejectAndKickOnlyRemoveValidMembers() {
        val ledger = UnionMembershipLedger()
        val id = ledger.create(1, "测试帮", 5_000).unionId
        ledger.apply(2, id)
        assertEquals(0, ledger.decide(1, listOf(2), 0).errorCode)
        assertEquals(null, ledger.unionOf(2))
        ledger.apply(2, id)
        ledger.decide(1, listOf(2), 1)
        assertEquals(1, ledger.kick(2, 1).errorCode)
        assertEquals(0, ledger.kick(1, 2).errorCode)
        assertEquals(null, ledger.unionOf(2))
    }

    @Test
    fun leaderLeavingHandsOverAndEmptyUnionIsDeleted() {
        val ledger = UnionMembershipLedger()
        val id = ledger.create(1, "交接", 5_000).unionId
        ledger.apply(2, id)
        ledger.decide(1, listOf(2), 1)
        assertEquals(2L, ledger.leave(1).changedRoleIds.firstOrNull()?.let { ledger.unionOf(2)?.leaderId })
        assertEquals(2L, ledger.unionOf(2)?.leaderId)
        assertEquals(0, ledger.leave(2).errorCode)
        assertTrue(ledger.allUnions().isEmpty())
    }

    @Test
    fun persistedLedgerRoundTripsAndRepairsDuplicateMembership() {
        val ledger = UnionMembershipLedger()
        val id = ledger.create(1, "持久化", 5_000).unionId
        ledger.apply(2, id)
        ledger.decide(1, listOf(2), 1)
        val restored = UnionMembershipLedger.decode(ledger.encode())
        assertEquals(1L, restored.unionOf(1)?.leaderId)
        assertEquals(1L, restored.unionOf(2)?.leaderId)
        assertEquals(2, restored.unionOf(1)?.members?.size)
        assertFalse(restored.encode().isBlank())
    }

    @Test
    fun insufficientFundsAndInvalidNamesAreRejected() {
        val ledger = UnionMembershipLedger()
        assertEquals(1, ledger.create(1, "穷帮", 4_999).errorCode)
        assertEquals(1, ledger.create(1, "  ", 5_000).errorCode)
        assertEquals(0, ledger.create(1, "正常", 5_000).errorCode)
        assertEquals(1, ledger.create(2, "正常", 5_000).errorCode)
    }
}
