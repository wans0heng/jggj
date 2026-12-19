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
    var powerLimit: Long = 0L,
    var legacyJson: String = ""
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

    fun nextIdValue(): Long = nextUnionId

    /** Emit the original C# UnionBookState field layout (Members is a list of role IDs). */
    fun encode(): String = JSONObject().put("Unions", JSONArray().apply {
        unions.forEach { union ->
            put(JSONObject(union.legacyJson.ifBlank { "{}" })
                .put("Id", union.id).put("LeaderId", union.leaderId).put("Fund", union.fund)
                .put("Name", union.name).put("Notice", union.notice).put("Declaration", union.declaration)
                .put("LvLimit", union.levelLimit).put("JoinType", union.joinType)
                .put("PowerLimit", union.powerLimit)
                .put("Members", JSONArray().apply { union.members.forEach { put(it.roleId) } })
                .put("Applies", JSONArray().apply { union.applies.forEach(::put) })
                .put("Positions", JSONObject().apply {
                    union.members.forEach { put(it.roleId.toString(), it.position) }
                })
            )
        }
    }).toString()

    private fun UnionRecord.copyDeep() = copy(
        members = members.toMutableList(),
        applies = applies.toMutableList()
    )

    companion object {
        private fun JSONObject.valueIgnoreCase(name: String): Any? {
            val keys = keys()
            while (keys.hasNext()) {
                val key = keys.next()
                if (key.equals(name, ignoreCase = true)) return opt(key)
            }
            return null
        }

        private fun JSONObject.longIgnoreCase(name: String, fallback: Long = 0L): Long =
            (valueIgnoreCase(name) as? Number)?.toLong() ?: fallback

        private fun JSONObject.intIgnoreCase(name: String, fallback: Int = 0): Int =
            (valueIgnoreCase(name) as? Number)?.toInt() ?: fallback

        private fun JSONObject.stringIgnoreCase(name: String, fallback: String = ""): String =
            valueIgnoreCase(name) as? String ?: fallback

        private fun JSONObject.objectIgnoreCase(name: String): JSONObject? =
            valueIgnoreCase(name) as? JSONObject

        private fun JSONObject.arrayIgnoreCase(name: String): JSONArray? =
            valueIgnoreCase(name) as? JSONArray

        fun decode(raw: String?, nextIdFloor: Long = 1L): UnionMembershipLedger {
            if (raw.isNullOrBlank()) return UnionMembershipLedger(nextIdFloor.coerceAtLeast(1L), mutableListOf())
            return try {
                val root = JSONObject(raw)
                val rows = mutableListOf<UnionRecord>()
                val array = root.arrayIgnoreCase("unions") ?: JSONArray()
                for (i in 0 until array.length()) {
                    val row = array.optJSONObject(i) ?: continue
                    val id = row.longIgnoreCase("id")
                    val leader = row.longIgnoreCase("leaderId")
                    if (id <= 0L || leader <= 0L) continue
                    val members = mutableListOf<UnionMemberRecord>()
                    val positions = row.objectIgnoreCase("positions")
                    val memberArray = row.arrayIgnoreCase("members") ?: JSONArray()
                    for (j in 0 until memberArray.length()) {
                        val rawMember = memberArray.opt(j)
                        val roleId: Long
                        val position: Int
                        if (rawMember is JSONObject) {
                            roleId = rawMember.longIgnoreCase("roleId")
                            position = rawMember.intIgnoreCase("position", 5)
                        } else if (rawMember is Number) {
                            roleId = rawMember.toLong()
                            position = positions?.optInt(roleId.toString(), if (roleId == leader) 1 else 5)
                                ?: if (roleId == leader) 1 else 5
                        } else continue
                        if (roleId > 0L && members.none { it.roleId == roleId })
                            members += UnionMemberRecord(roleId, position)
                    }
                    if (members.none { it.roleId == leader }) continue
                    val applies = mutableListOf<Long>()
                    val applyArray = row.arrayIgnoreCase("applies") ?: JSONArray()
                    for (j in 0 until applyArray.length()) {
                        val roleId = applyArray.optLong(j)
                        if (roleId > 0L && !applies.contains(roleId)) applies += roleId
                    }
                    rows += UnionRecord(
                        id, leader, row.longIgnoreCase("fund").coerceAtLeast(0L),
                        row.stringIgnoreCase("name"), row.stringIgnoreCase("notice", "欢迎加入"),
                        row.stringIgnoreCase("declaration"), members, applies,
                        row.intIgnoreCase("lvLimit").coerceAtLeast(0),
                        row.intIgnoreCase("joinType", 1), row.longIgnoreCase("powerLimit").coerceAtLeast(0L),
                        row.toString()
                    )
                }
                val seen = mutableSetOf<Long>()
                rows.forEach { union -> union.members.removeAll { !seen.add(it.roleId) } }
                rows.removeAll { union -> union.members.isEmpty() || union.members.none { it.roleId == union.leaderId } }
                val next = maxOf(nextIdFloor, root.longIgnoreCase("nextUnionId", 1L),
                    (rows.maxOfOrNull { it.id } ?: 0L) + 1L)
                UnionMembershipLedger(next, rows)
            } catch (_: Exception) {
                UnionMembershipLedger(nextIdFloor.coerceAtLeast(1L), mutableListOf())
            }
        }
    }\n}