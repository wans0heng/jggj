package net.zxgl.testserver

import org.json.JSONArray
import org.json.JSONObject

internal data class UnionMemberRecord(
    val roleId: Long,
    val position: Int = 5
)

internal data class UnionRecord(
    val id: Long,
    var leaderId: Long,
    var fund: Long = 0L,
    var name: String,
    var notice: String = "欢迎加入",
    var declaration: String = "",
    val members: MutableList<UnionMemberRecord> = mutableListOf(),
    val applies: MutableList<Long> = mutableListOf(),
    var levelLimit: Int = 0,
    var joinType: Int = 1,
    var powerLimit: Long = 0L
)

internal data class UnionMutationResult(
    val errorCode: Int,
    val unionId: Long = 0L,
    val memberCount: Int = 0,
    val changedRoleIds: List<Long> = emptyList()
)

/**
 * Persistent source-port foundation for ZxGame/UnionReal.cs.
 * Membership is unique across all unions; callers serialize mutations and persist encode()
 * to server_data("unions"). This ledger deliberately does not invent missing role data.
 */
internal class UnionMembershipLedger private constructor(
    private var nextUnionId: Long,
    private val unions: MutableList<UnionRecord>
) {
    constructor() : this(1L, mutableListOf())

    fun unionOf(roleId: Long): UnionRecord? =
        unions.firstOrNull { union -> union.members.any { it.roleId == roleId } }?.copyDeep()

    fun allUnions(): List<UnionRecord> = unions.map { it.copyDeep() }

    fun appliedUnionIds(roleId: Long): List<Long> =
        unions.filter { it.applies.contains(roleId) }.map { it.id }

    fun create(roleId: Long, name: String, copperBalance: Long, cost: Long = 5_000L): UnionMutationResult {
        if (roleId <= 0L || name.isBlank() || name.length > 32 || cost < 0L || copperBalance < cost ||
            unionOf(roleId) != null || unions.any { it.name == name }) return UnionMutationResult(1)
        val id = nextUnionId++
        val union = UnionRecord(id, roleId, name = name.trim())
        union.members += UnionMemberRecord(roleId, 1)
        unions += union
        return UnionMutationResult(0, id, 1, listOf(roleId))
    }

    fun apply(roleId: Long, unionId: Long): UnionMutationResult {
        val union = unions.firstOrNull { it.id == unionId } ?: return UnionMutationResult(1)
        if (roleId <= 0L || unionOf(roleId) != null || union.applies.contains(roleId)) return UnionMutationResult(1)
        union.applies += roleId
        return UnionMutationResult(0, union.id, union.members.size)
    }

    /** type=1 accepts; any other value rejects, matching the original handler's branch. */
    fun decide(leaderId: Long, roleIds: List<Long>, type: Int): UnionMutationResult {
        val union = unions.firstOrNull { it.leaderId == leaderId } ?: return UnionMutationResult(1)
        val changed = mutableListOf<Long>()
        roleIds.distinct().forEach { roleId ->
            if (union.applies.remove(roleId)) {
                if (type == 1 && roleId > 0L && unionOf(roleId) == null) {
                    union.members += UnionMemberRecord(roleId)
                    changed += roleId
                }
            }
        }
        return UnionMutationResult(0, union.id, union.members.size, changed)
    }

    fun leave(roleId: Long): UnionMutationResult {
        val union = unions.firstOrNull { it.members.any { member -> member.roleId == roleId } }
            ?: return UnionMutationResult(1)
        union.members.removeAll { it.roleId == roleId }
        union.applies.remove(roleId)
        if (union.members.isEmpty()) {
            unions.remove(union)
            return UnionMutationResult(0, union.id, 0, listOf(roleId))
        }
        if (union.leaderId == roleId) {
            union.leaderId = union.members.first().roleId
            union.members.indices.forEach { i ->
                union.members[i] = union.members[i].copy(position = if (union.members[i].roleId == union.leaderId) 1 else 5)
            }
        }
        return UnionMutationResult(0, union.id, union.members.size, listOf(roleId))
    }

    fun kick(leaderId: Long, memberId: Long): UnionMutationResult {
        val union = unions.firstOrNull { it.leaderId == leaderId } ?: return UnionMutationResult(1)
        if (memberId == leaderId || union.members.none { it.roleId == memberId }) return UnionMutationResult(1)
        union.members.removeAll { it.roleId == memberId }
        union.applies.remove(memberId)
        return UnionMutationResult(0, union.id, union.members.size, listOf(memberId))
    }

    fun encode(): String = JSONObject().put("nextUnionId", nextUnionId).put("unions", JSONArray().apply {
        unions.forEach { union ->
            put(JSONObject()
                .put("id", union.id).put("leaderId", union.leaderId).put("fund", union.fund)
                .put("name", union.name).put("notice", union.notice).put("declaration", union.declaration)
                .put("levelLimit", union.levelLimit).put("joinType", union.joinType)
                .put("powerLimit", union.powerLimit)
                .put("members", JSONArray().apply {
                    union.members.forEach { put(JSONObject().put("roleId", it.roleId).put("position", it.position)) }
                })
                .put("applies", JSONArray().apply { union.applies.forEach(::put) })
            )
        }
    }).toString()

    private fun UnionRecord.copyDeep() = copy(
        members = members.toMutableList(),
        applies = applies.toMutableList()
    )

    companion object {
        fun decode(raw: String?): UnionMembershipLedger {
            if (raw.isNullOrBlank()) return UnionMembershipLedger()
            return try {
                val root = JSONObject(raw)
                val rows = mutableListOf<UnionRecord>()
                val array = root.optJSONArray("unions") ?: JSONArray()
                for (i in 0 until array.length()) {
                    val row = array.optJSONObject(i) ?: continue
                    val id = row.optLong("id")
                    val leader = row.optLong("leaderId")
                    if (id <= 0L || leader <= 0L) continue
                    val members = mutableListOf<UnionMemberRecord>()
                    val memberArray = row.optJSONArray("members") ?: JSONArray()
                    for (j in 0 until memberArray.length()) {
                        val m = memberArray.optJSONObject(j) ?: continue
                        val roleId = m.optLong("roleId")
                        if (roleId > 0L && members.none { it.roleId == roleId })
                            members += UnionMemberRecord(roleId, m.optInt("position", 5))
                    }
                    if (members.none { it.roleId == leader }) continue
                    val applies = mutableListOf<Long>()
                    val applyArray = row.optJSONArray("applies") ?: JSONArray()
                    for (j in 0 until applyArray.length()) {
                        val roleId = applyArray.optLong(j)
                        if (roleId > 0L && !applies.contains(roleId)) applies += roleId
                    }
                    rows += UnionRecord(
                        id, leader, row.optLong("fund").coerceAtLeast(0L),
                        row.optString("name"), row.optString("notice", "欢迎加入"),
                        row.optString("declaration"), members, applies,
                        row.optInt("levelLimit").coerceAtLeast(0),
                        row.optInt("joinType", 1), row.optLong("powerLimit").coerceAtLeast(0L)
                    )
                }
                // Repair legacy/corrupt duplicate membership deterministically: first union wins.
                val seen = mutableSetOf<Long>()
                rows.forEach { union -> union.members.removeAll { !seen.add(it.roleId) } }
                rows.removeAll { union -> union.members.isEmpty() || union.members.none { it.roleId == union.leaderId } }
                val next = maxOf(root.optLong("nextUnionId", 1L), (rows.maxOfOrNull { it.id } ?: 0L) + 1L)
                UnionMembershipLedger(next, rows)
            } catch (_: Exception) {
                UnionMembershipLedger()
            }
        }
    }
}
