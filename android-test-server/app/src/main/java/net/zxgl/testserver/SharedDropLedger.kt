package net.zxgl.testserver

import org.json.JSONArray
import org.json.JSONObject

/**
 * Scene-independent persisted ownership snapshot for monster drops.
 *
 * Eligibility and the assigned recipient are captured at kill time. Free pickup is
 * killer-only; round-robin pickup is assigned in the persisted party member order.
 */
internal class SharedDropLedger private constructor(
    private val records: LinkedHashMap<Long, DropRecord>,
    private var nextId: Long
) {
    data class DropRecord(
        val dropId: Long,
        val sceneSn: Int,
        val spawnSn: Long,
        val itemSn: Int,
        val itemCount: Int,
        val killerRoleId: Long,
        val teamId: Long,
        val pickFlag: Int,
        val eligibleRoleIds: List<Long>,
        val createdAtMs: Long,
        val assignedRoleId: Long = killerRoleId,
        val granted: Boolean = false,
        val itemQuality: Int = 0,
        val overlap: Int = 999,
        val dropX: Float? = null,
        val dropY: Float? = null,
        val dropZ: Float? = null,
        val lineId: Int = 1
    ) {
        fun canAccess(roleId: Long): Boolean = roleId > 0L && roleId in eligibleRoleIds
    }

    @Synchronized fun create(
        requestedId: Long,
        sceneSn: Int,
        spawnSn: Long,
        itemSn: Int,
        itemCount: Int,
        killerRoleId: Long,
        teamId: Long,
        pickFlag: Int,
        eligibleRoleIds: List<Long>,
        createdAtMs: Long,
        assignedRoleId: Long = killerRoleId,
        itemQuality: Int = 0,
        overlap: Int = 999,
        dropX: Float? = null,
        dropY: Float? = null,
        dropZ: Float? = null,
        lineId: Int = 1
    ): DropRecord? {
        if (requestedId <= 0L || sceneSn <= 0 || lineId <= 0 || spawnSn <= 0L || itemSn <= 0 ||
            itemCount <= 0 || killerRoleId <= 0L || records.containsKey(requestedId) ||
            listOf(dropX, dropY, dropZ).any { it != null && !it.isFinite() }) return null
        val owners = eligibleRoleIds.filter { it > 0L }.distinct()
        if (killerRoleId !in owners || assignedRoleId !in owners) return null
        val record = DropRecord(requestedId, sceneSn, spawnSn, itemSn, itemCount,
            killerRoleId, teamId.coerceAtLeast(0L), pickFlag, owners, createdAtMs.coerceAtLeast(0L),
            assignedRoleId, false, itemQuality.coerceIn(0, 5), overlap.coerceAtLeast(1),
            dropX, dropY, dropZ, lineId)
        // Never evict an ungranted drop: doing so would permanently lose a pending reward.
        if (records.size >= MAX_RECORDS) {
            val completedId = records.values.firstOrNull { it.granted }?.dropId ?: return null
            records.remove(completedId)
        }
        records[requestedId] = record
        nextId = maxOf(nextId, requestedId + 1L)
        return record
    }

    /** Allocates a monotonically increasing ID across process restarts. */
    @Synchronized fun allocateDropId(): Long {
        val allocated = nextId.coerceAtLeast(1L)
        check(allocated < Long.MAX_VALUE) { "shared drop ID space exhausted" }
        nextId = allocated + 1L
        return allocated
    }

    @Synchronized fun get(dropId: Long): DropRecord? = records[dropId]
    @Synchronized fun canAccess(dropId: Long, roleId: Long): Boolean =
        records[dropId]?.canAccess(roleId) == true

    /** Only the kill-time assigned recipient may consume the shared ground drop. */
    @Synchronized fun canClaim(dropId: Long, roleId: Long): Boolean {
        val record = records[dropId] ?: return false
        return record.assignedRoleId == roleId && record.canAccess(roleId)
    }

    @Synchronized fun markGranted(dropId: Long): DropRecord? {
        val record = records[dropId] ?: return null
        if (record.granted) return record
        return record.copy(granted = true).also { records[dropId] = it }
    }
    /** Active scene drops visible to this role under the kill-time party snapshot. */
    @Synchronized fun visibleForRole(sceneSn: Int, roleId: Long, lineId: Int = 1): List<DropRecord> =
        records.values.filter { it.sceneSn == sceneSn && it.lineId == lineId && it.canAccess(roleId) }

    /** Removes a consumed drop so it is no longer re-announced after movement/reconnect. */
    @Synchronized fun remove(dropId: Long): DropRecord? = records.remove(dropId)

    /** Restores an in-memory snapshot after a failed atomic persistence operation. */
    @Synchronized fun restore(encodedSnapshot: String) {
        val snapshot = decode(encodedSnapshot)
        records.clear()
        records.putAll(snapshot.records)
        nextId = snapshot.nextId
    }

    @Synchronized fun all(): List<DropRecord> = records.values.toList()

    @Synchronized fun encode(): String {
        val rows = JSONArray()
        records.values.forEach { r ->
            val row = JSONObject()
                .put("dropId", r.dropId).put("sceneSn", r.sceneSn).put("spawnSn", r.spawnSn)
                .put("itemSn", r.itemSn).put("itemCount", r.itemCount)
                .put("killerRoleId", r.killerRoleId).put("teamId", r.teamId)
                .put("pickFlag", r.pickFlag).put("eligibleRoleIds", JSONArray(r.eligibleRoleIds))
                .put("createdAtMs", r.createdAtMs).put("assignedRoleId", r.assignedRoleId)
                .put("granted", r.granted).put("itemQuality", r.itemQuality).put("overlap", r.overlap)
            r.dropX?.let { row.put("dropX", it) }
            r.dropY?.let { row.put("dropY", it) }
            r.dropZ?.let { row.put("dropZ", it) }
            row.put("lineId", r.lineId)
            rows.put(row)
        }
        return JSONObject().put("nextId", nextId).put("records", rows).toString()
    }

    companion object {
        private const val MAX_RECORDS = 5000

        /** Stable database idempotency key shared by kill-time grant and pickup retry. */
        fun inventoryGrantKey(dropId: Long): String {
            require(dropId > 0L)
            return "monster-drop:$dropId"
        }

        fun decode(raw: String?): SharedDropLedger {
            if (raw.isNullOrBlank()) return SharedDropLedger(linkedMapOf(), 1L)
            return try {
                val root = JSONObject(raw)
                val records = linkedMapOf<Long, DropRecord>()
                val rows = root.optJSONArray("records") ?: JSONArray()
                for (i in 0 until rows.length()) {
                    val row = rows.optJSONObject(i) ?: continue
                    val ids = row.optJSONArray("eligibleRoleIds") ?: JSONArray()
                    val owners = (0 until ids.length()).map { ids.optLong(it) }.filter { it > 0L }.distinct()
                    val record = DropRecord(
                        row.optLong("dropId"), row.optInt("sceneSn"), row.optLong("spawnSn"),
                        row.optInt("itemSn"), row.optInt("itemCount", 1), row.optLong("killerRoleId"),
                        row.optLong("teamId"), row.optInt("pickFlag"), owners, row.optLong("createdAtMs"),
                        row.optLong("assignedRoleId", row.optLong("killerRoleId")),
                        row.optBoolean("granted", true),
                        row.optInt("itemQuality", 0).coerceIn(0, 5),
                        row.optInt("overlap", 999).coerceAtLeast(1),
                        row.optDouble("dropX", Double.NaN).toFloat().takeIf { it.isFinite() },
                        row.optDouble("dropY", Double.NaN).toFloat().takeIf { it.isFinite() },
                        row.optDouble("dropZ", Double.NaN).toFloat().takeIf { it.isFinite() },
                        row.optInt("lineId", 1).takeIf { it > 0 } ?: 1
                    )
                    if (record.dropId > 0L && record.sceneSn > 0 && record.lineId > 0 && record.spawnSn > 0L &&
                        record.itemSn > 0 && record.itemCount > 0 && record.killerRoleId in owners &&
                        record.assignedRoleId in owners) {
                        records[record.dropId] = record
                    }
                }
                // Preserve every pending reward on restart; prune only completed history.
                while (records.size > MAX_RECORDS) {
                    val completedId = records.values.firstOrNull { it.granted }?.dropId ?: break
                    records.remove(completedId)
                }
                SharedDropLedger(records, maxOf(root.optLong("nextId", 1L), (records.keys.maxOrNull() ?: 0L) + 1L))
            } catch (_: Exception) {
                SharedDropLedger(linkedMapOf(), 1L)
            }
        }
    }
}
