package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.json.JSONObject
import org.junit.Test

class UnionMembershipLedgerTest {
    @Test
    fun createApplyAcceptAndMembershipAreUnique() {
        val ledger = UnionMembershipLedger()
        val created = ledger.create(10, "青云", 5_000)
        assertEquals(0, created.errorCode)
        assertEquals(1, created.memberCount)
        assertEquals(0, ledger.apply(20, created.unionId).errorCode)
        assertEquals(1, ledger.apply(20, created.unionId).errorCode)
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
    fun readsOriginalCSharpFieldNamesAndPreservesUnportedUnionState() {
        val legacy = """{"Unions":[{"Id":9,"LeaderId":41,"Fund":120,"Name":"旧帮派","Notice":"公告","Members":[41,42],"Applies":[43],"Positions":{"41":1,"42":7},"Magics":{"1001":2},"Buildings":{"1":3},"AgentLeader":42}]}]"""
        val ledger = UnionMembershipLedger.decode(legacy, nextIdFloor = 15)
        val union = ledger.unionOf(42)
        assertEquals(9L, union?.id)
        assertEquals(7, union?.members?.firstOrNull { it.roleId == 42L }?.position)
        assertEquals(listOf(9L), ledger.appliedUnionIds(43))
        assertEquals(15L, ledger.nextIdValue())
        val saved = JSONObject(ledger.encode()).getJSONArray("Unions").getJSONObject(0)
        assertEquals(2, saved.getJSONObject("Magics").getInt("1001"))
        assertEquals(3, saved.getJSONObject("Buildings").getInt("1"))
        assertEquals(42L, saved.getLong("AgentLeader"))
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
