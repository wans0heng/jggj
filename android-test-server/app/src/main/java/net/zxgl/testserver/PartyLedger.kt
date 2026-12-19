package net.zxgl.testserver

import org.json.JSONArray
import org.json.JSONObject

/**
 * Persistent party membership ledger ported from the source Party.cs.
 * Union membership is intentionally unrelated. A role may belong to at most one party;
 * parties are capped at five members.
 */
internal class PartyLedger private constructor(
    private val teams: MutableList<Team>,
    private var nextId: Long
) {
    internal data class Team(
        val id: Long,
        var leaderId: Long,
        var goalSn: Int,
        var minLevel: Int,
        var maxLevel: Int,
        var name: String,
        var password: String = "",
        var applyAuto: Boolean = false,
        var openRobot: Boolean = false,
        var autoMatch: Boolean = false,
        var autoAccept: Boolean = false,
        val members: MutableList<Long>,
        val applicants: MutableList<Long>,
        val followStates: MutableMap<Long, Int> = mutableMapOf()
    )

    data class MembershipSnapshot(val teamId: Long, val leaderId: Long, val memberRoleIds: List<Long>)

    @Synchronized fun teamFor(roleId: Long): Team? = teams.firstOrNull { roleId in it.members }?.copyDeep()
    @Synchronized fun team(teamId: Long): Team? = teams.firstOrNull { it.id == teamId }?.copyDeep()
    @Synchronized fun allTeams(): List<Team> = teams.map { it.copyDeep() }

    @Synchronized fun create(roleId: Long, goalSn: Int, minLevel: Int, maxLevel: Int, name: String): Team? {
        if (roleId <= 0L) return null
        val existing = teams.firstOrNull { roleId in it.members }
        if (existing != null && existing.leaderId != roleId) return null
        if (existing != null) teams.remove(existing)
        val team = Team(nextId++, roleId, goalSn, minLevel.coerceAtLeast(1),
            maxLevel.coerceAtLeast(minLevel.coerceAtLeast(1)), name.take(32).ifBlank { "队伍" },
            "", false, false, false, false, mutableListOf(roleId), mutableListOf())
        teams.add(team)
        return team.copyDeep()
    }

    @Synchronized fun join(teamId: Long, roleId: Long): Team? {
        val team = teams.firstOrNull { it.id == teamId } ?: return null
        if (roleId <= 0L || teams.any { roleId in it.members } || team.members.size >= 5) return null
        team.members.add(roleId)
        team.applicants.remove(roleId)
        return team.copyDeep()
    }

    @Synchronized fun apply(teamId: Long, roleId: Long): Team? {
        val team = teams.firstOrNull { it.id == teamId } ?: return null
        if (roleId <= 0L || teams.any { roleId in it.members } || team.members.size >= 5) return null
        if (roleId !in team.applicants) team.applicants.add(roleId)
        return team.copyDeep()
    }

    @Synchronized fun approve(teamId: Long, leaderId: Long, applicantId: Long, agree: Boolean): Team? {
        val team = teams.firstOrNull { it.id == teamId && it.leaderId == leaderId } ?: return null
        if (applicantId !in team.applicants) return null
        if (agree && (teams.any { applicantId in it.members } || team.members.size >= 5)) return null
        team.applicants.remove(applicantId)
        if (agree) team.members.add(applicantId)
        return team.copyDeep()
    }

    @Synchronized fun leave(roleId: Long): Team? {
        val team = teams.firstOrNull { roleId in it.members } ?: return null
        team.members.remove(roleId)
        team.applicants.remove(roleId)
        team.followStates.remove(roleId)
        if (team.members.isEmpty()) {
            teams.remove(team)
            return null
        }
        if (team.leaderId == roleId) team.leaderId = team.members.first()
        return team.copyDeep()
    }

    @Synchronized fun kick(leaderId: Long, memberId: Long): Team? {
        val team = teams.firstOrNull { it.leaderId == leaderId } ?: return null
        if (memberId == leaderId || !team.members.remove(memberId)) return null
        team.followStates.remove(memberId)
        if (team.members.isEmpty()) teams.remove(team)
        return team.copyDeep()
    }

    @Synchronized fun transferLeadership(leaderId: Long, newLeaderId: Long): Team? {
        val team = teams.firstOrNull { it.leaderId == leaderId && newLeaderId in it.members } ?: return null
        team.leaderId = newLeaderId
        return team.copyDeep()
    }

    @Synchronized fun updateSettings(
        teamId: Long, leaderId: Long, goalSn: Int?, applyAuto: Boolean?, minLevel: Int?,
        maxLevel: Int?, openRobot: Boolean?, name: String?, password: String?
    ): Team? {
        val team = teams.firstOrNull { it.id == teamId && it.leaderId == leaderId } ?: return null
        if (goalSn != null) team.goalSn = goalSn
        if (applyAuto != null) team.applyAuto = applyAuto
        if (minLevel != null) team.minLevel = minLevel.coerceAtLeast(1)
        if (maxLevel != null) team.maxLevel = maxLevel.coerceAtLeast(team.minLevel)
        if (openRobot != null) team.openRobot = openRobot
        if (name != null) team.name = name.take(32)
        if (password != null) team.password = password.take(32)
        return team.copyDeep()
    }

    @Synchronized fun setFollowStates(teamId: Long, roleIds: Collection<Long>, state: Int): Team? {
        if (state !in 0..2) return null
        val team = teams.firstOrNull { it.id == teamId } ?: return null
        roleIds.filter { it in team.members && it != team.leaderId }.forEach { team.followStates[it] = state }
        return team.copyDeep()
    }

    @Synchronized fun setAutoAccept(teamId: Long, leaderId: Long, enabled: Boolean): Team? {
        val team = teams.firstOrNull { it.id == teamId && it.leaderId == leaderId } ?: return null
        team.autoAccept = enabled
        if (enabled) {
            val applicants = team.applicants.toList()
            for (applicant in applicants) {
                if (team.members.size >= 5) break
                if (teams.any { applicant in it.members }) continue
                team.applicants.remove(applicant)
                team.members.add(applicant)
            }
        }
        return team.copyDeep()
    }

    @Synchronized fun setAutoMatch(teamId: Long, leaderId: Long, enabled: Boolean, goalSn: Int?): Team? {
        val team = teams.firstOrNull { it.id == teamId && it.leaderId == leaderId } ?: return null
        team.autoMatch = enabled
        if (enabled && goalSn != null && goalSn > 0) team.goalSn = goalSn
        return team.copyDeep()
    }

    @Synchronized fun membershipSnapshot(roleId: Long): MembershipSnapshot? {
        val team = teams.firstOrNull { roleId in it.members } ?: return null
        return MembershipSnapshot(team.id, team.leaderId, team.members.toList())
    }

    @Synchronized fun encode(): String {
        val root = JSONObject().put("nextId", nextId)
        val rows = JSONArray()
        teams.forEach { t ->
            rows.put(JSONObject()
                .put("id", t.id).put("leaderId", t.leaderId).put("goalSn", t.goalSn)
                .put("minLevel", t.minLevel).put("maxLevel", t.maxLevel).put("name", t.name)
                .put("password", t.password).put("applyAuto", t.applyAuto)
                 .put("openRobot", t.openRobot).put("autoMatch", t.autoMatch).put("autoAccept", t.autoAccept)
                .put("members", JSONArray(t.members)).put("applicants", JSONArray(t.applicants))
                .put("followStates", JSONObject().also { states -> t.followStates.forEach { (id, state) -> states.put(id.toString(), state) } }))
        }
        root.put("teams", rows)
        return root.toString()
    }

    private fun Team.copyDeep() = copy(members = members.toMutableList(), applicants = applicants.toMutableList(), followStates = followStates.toMutableMap())

    companion object {
        fun decode(json: String?): PartyLedger {
            if (json.isNullOrBlank()) return PartyLedger(mutableListOf(), 1L)
            return try {
                val root = JSONObject(json)
                val teams = mutableListOf<Team>()
                val rows = root.optJSONArray("teams") ?: JSONArray()
                for (i in 0 until rows.length()) {
                    val row = rows.optJSONObject(i) ?: continue
                    val membersJson = row.optJSONArray("members") ?: JSONArray()
                    val applicantsJson = row.optJSONArray("applicants") ?: JSONArray()
                    val members = (0 until membersJson.length()).map { membersJson.optLong(it) }
                        .filter { it > 0L }.distinct().take(5).toMutableList()
                    val leader = row.optLong("leaderId")
                    if (row.optLong("id") <= 0L || leader !in members || members.isEmpty()) continue
                    val applicants = (0 until applicantsJson.length()).map { applicantsJson.optLong(it) }
                        .filter { it > 0L && it !in members }.distinct().toMutableList()
                    val followJson = row.optJSONObject("followStates") ?: JSONObject()
                    val followStates = mutableMapOf<Long, Int>()
                    followJson.keys().forEach { key ->
                        val roleId = key.toLongOrNull() ?: return@forEach
                        val state = followJson.optInt(key, 0)
                        if (roleId in members && roleId != leader && state in 0..2) followStates[roleId] = state
                    }
                    teams.add(Team(row.optLong("id"), leader, row.optInt("goalSn"),
                        row.optInt("minLevel", 1), row.optInt("maxLevel", 99),
                        row.optString("name", "队伍"), row.optString("password", ""),
                        row.optBoolean("applyAuto", false), row.optBoolean("openRobot", false),
                        row.optBoolean("autoMatch", false), row.optBoolean("autoAccept", false), members, applicants, followStates))
                }
                // Repair corrupt legacy snapshots: keep each role in only the first team.
                val seen = HashSet<Long>()
                val repaired = teams.mapNotNull { t ->
                    t.members.removeAll { !seen.add(it) }
                    if (t.members.isEmpty()) null else {
                        if (t.leaderId !in t.members) t.leaderId = t.members.first()
                        t
                    }
                }.toMutableList()
                PartyLedger(repaired, maxOf(root.optLong("nextId", 1L), (repaired.maxOfOrNull { it.id } ?: 0L) + 1L))
            } catch (_: Exception) {
                PartyLedger(mutableListOf(), 1L)
            }
        }
    }
}
