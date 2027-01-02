package net.zxgl.testserver

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject

internal fun giveItemNextCount(existingCount: Int?, grantCount: Int, overlap: Int): Int {
    require(grantCount > 0 && overlap > 0 && (existingCount == null || existingCount >= 0))
    return existingCount?.let { minOf(overlap, Math.addExact(it, grantCount)) } ?: grantCount
}

internal fun splitInventoryCount(count: Int, overlap: Int): List<Int> {
    if (count <= 0 || overlap <= 0) return emptyList()
    val chunks = mutableListOf<Int>()
    var remaining = count
    while (remaining > 0) {
        val chunk = minOf(overlap, remaining)
        chunks += chunk
        remaining -= chunk
    }
    return chunks
}

/**
 * Private, device-local persistence for the protocol test server.
 *
 * SQLite is the source of truth. Callers receive success only after the
 * surrounding transaction has committed.
 */
class GameDatabase(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    private val appContext: Context = context.applicationContext

    /** Client-authoritative item identity; defaults remain separately validated by MagicWeaponEnergyCatalog. */
    private fun isClientMagicTreasure(itemSn: Int): Boolean =
        EquipmentCatalog.get(appContext, itemSn)?.pos == 31 ||
            MagicWeaponEnergyCatalog.isMagicWeapon(itemSn)

    companion object {
        private const val DATABASE_NAME = "zx_test_server.db"
        private const val DATABASE_VERSION = 24
        private const val DEFAULT_SERVER_ID = 1
        private const val DEFAULT_SCENE_SN = 301

        internal fun hasSavedPosition(x: Float, z: Float): Boolean = x != 0f || z != 0f
        internal fun starterCurrencyDefaults(existing: Map<Int, Long>): Map<Int, Long> = buildMap {
            putAll(existing)
            putIfAbsent(1103, 100_000L)
            putIfAbsent(1101, 100_000L)
        }
        internal fun shouldGrantStarterMedicine(existingCurrencies: Map<Int, Long>, inventoryEmpty: Boolean): Boolean =
            existingCurrencies.isEmpty() && inventoryEmpty
        internal fun hasUniqueInventoryItemIds(items: List<InventoryItem>): Boolean =
            items.map { it.itemId }.distinct().size == items.size
        internal fun hasUniqueEquipmentSlots(items: List<EquippedItem>): Boolean =
            items.map { it.slotId }.distinct().size == items.size
        internal fun hasUniqueEquipmentItemIds(items: List<EquippedItem>): Boolean =
            items.map { it.itemId }.distinct().size == items.size
        internal fun isValidShopLimitSnapshot(roleId: Long, bought: Map<Int, Int>): Boolean =
            roleId > 0L && bought.all { (goodsSn, count) -> goodsSn > 0 && count >= 0 }
        internal fun hasValidEquipmentSnapshot(roleId: Long, items: List<EquippedItem>): Boolean =
            roleId > 0L && items.all {
                it.roleId == roleId && it.itemId > 0L && it.slotId > 0 && it.itemSn > 0 &&
                    it.quality >= 0 && it.refineLevel >= 0
            } && hasUniqueEquipmentSlots(items) && hasUniqueEquipmentItemIds(items)
        private const val DEFAULT_ROLE_NAME = "测试角色"
        private const val DEFAULT_ROLE_SN = 1
        private const val DEFAULT_PROFESSION = 1001
    }

    data class GiftCode(
        val card: String,
        val createdAt: Long,
        val expireAt: Long,
        val disabled: Boolean,
        val usedBy: Long,
        val usedAt: Long,
        val note: String
    )

    data class Account(
        val id: Long,
        val uid: String
    )

    data class RolePosition(val roleId: Long, val x: Float, val y: Float, val z: Float)
    data class ShopPurchaseResult(
        val resultCode: Int, val currencyKey: Int = 0, val currencyBalance: Long = 0L,
        val inventoryChange: InventoryChange? = null, val boughtCount: Int = 0
    )
    data class NpcSaleBatchResult(val changes: List<InventoryChange>, val totalCopper: Long, val currencyBalance: Long)
    data class NpcRestoreResult(val change: InventoryChange, val cost: Long, val currencyBalance: Long)
    data class EquipmentGemInlayResult(val attempted: Boolean, val success: Boolean, val position: Int, val gemSn: Int, val inventoryChanges: List<InventoryChange>, val currencyKey: Int, val currencyBalance: Long)
    data class EquipmentGemRemovalResult(val gemSn: Int, val inventoryChanges: List<InventoryChange>)
    data class EquipmentRefineResult(
        val itemId: Long,
        val position: Int,
        val success: Boolean,
        val refineLevel: Int,
        val materialChanges: List<InventoryChange>,
        val currencyKey: Int,
        val currencyBalance: Long
    )
    data class EquipmentDecomposeResult(
        val changes: List<InventoryChange>,
        val currencyKey: Int,
        val totalCurrency: Long,
        val currencyBalance: Long
    )
    data class RoleProgress(val level: Int, val xp: Float, val hp: Float, val mp: Float)
    data class FashionActivationResult(val fashionSn: Int, val activeFashionSuits: List<Int>, val inventoryChanges: List<InventoryChange>)

    data class InventoryItem(
        val itemId: Long, val itemSn: Int, val count: Int,
        val bagType: Int, val pageId: Int, val quality: Int
    )
    data class InventoryChange(val item: InventoryItem, val isNew: Boolean, val isDeleted: Boolean = false)

    data class ItemRecoveryUseResult(val change: InventoryChange, val hpAfter: Float, val mpAfter: Float?)
    data class MagicWeaponEnergyState(val level: Int, val energy: Long, val exp: Long = 0L)
    data class MagicWeaponEnergyUseResult(
        val consumed: InventoryChange, val weaponItemId: Long, val level: Int,
        val energyAfter: Long, val maxEnergy: Long
    )

    data class ItemAwardUseResult(val consumed: InventoryChange, val rewards: List<InventoryChange>)

    data class TitleWearResult(val accepted: Boolean, val wearing: Boolean, val reason: String)

    /** Idempotently unlock source-verified test titles without consuming inventory or changing the worn title. */
    internal fun grantUnlockedTitlesForTesting(roleId: Long, titleSns: Collection<Int>): Int {
        if (roleId <= 0L || titleSns.isEmpty() || titleSns.any { it <= 0 }) return 0
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'title' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val state = if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val unlocked = state.optJSONArray("Unlocked") ?: JSONArray()
            val existing = (0 until unlocked.length()).map { unlocked.optInt(it) }.toMutableSet()
            val redPoint = state.optJSONArray("RedPoint") ?: JSONArray()
            val redExisting = (0 until redPoint.length()).map { redPoint.optInt(it) }.toMutableSet()
            var added = 0
            titleSns.distinct().sorted().forEach { sn ->
                if (existing.add(sn)) {
                    unlocked.put(sn)
                    redPoint.put(sn)
                    redExisting.add(sn)
                    added++
                }
            }
            if (added == 0) {
                db.setTransactionSuccessful()
                return 0
            }
            state.put("Unlocked", unlocked)
            state.put("RedPoint", redPoint)
            if (!state.has("ExpireAt")) state.put("ExpireAt", JSONObject())
            if (!state.has("Granted")) state.put("Granted", JSONArray())
            if (!state.has("ClaimedLimited")) state.put("ClaimedLimited", JSONArray())
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", "title")
                put("value", state.toString())
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return added
        } catch (e: Exception) {
            android.util.Log.e("ZXTitleGrant", "grantUnlockedTitlesForTesting failed roleId=$roleId", e)
            return -1
        } finally {
            db.endTransaction()
        }
    }

    /** Persist wear state for any unlocked, unexpired title SN present in the title ledger. */
    internal fun setTitleWearing(roleId: Long, titleSn: Int, wear: Boolean, nowSec: Long): TitleWearResult {
        if (roleId <= 0L) return TitleWearResult(false, false, "invalid_role")
        if (titleSn <= 0) return TitleWearResult(false, false, "invalid_title_sn")
        if (nowSec <= 0L) return TitleWearResult(false, false, "invalid_time")
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'title' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            if (raw.isNullOrBlank()) return TitleWearResult(false, false, "title_state_missing")
            val state = JSONObject(raw)
            val unlocked = state.optJSONArray("Unlocked") ?: JSONArray()
            if ((0 until unlocked.length()).none { unlocked.optInt(it) == titleSn })
                return TitleWearResult(false, false, "title_not_unlocked")
            val expires = state.optJSONObject("ExpireAt")
            val expiry = expires?.optLong(titleSn.toString(), 0L) ?: 0L
            if (expiry > 0L && expiry <= nowSec) return TitleWearResult(false, false, "title_expired")

            val current = state.optInt("Wearing", 0)
            if (wear) {
                state.put("Wearing", titleSn)
                // A successful wear action must activate the visible title layer too.
                // Otherwise Magic remains false until a title consumable is used once.
                state.put("Magic", true)
                val redPoint = state.optJSONArray("RedPoint") ?: JSONArray()
                val retained = JSONArray()
                for (i in 0 until redPoint.length()) {
                    val value = redPoint.optInt(i)
                    if (value != titleSn) retained.put(value)
                }
                state.put("RedPoint", retained)
            } else if (current == titleSn) {
                state.put("Wearing", 0)
            }
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", "title")
                put("value", state.toString())
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return TitleWearResult(true, wear, "ok")
        } catch (e: Exception) {
            return TitleWearResult(false, false, "database_error:" + e.javaClass.simpleName)
        } finally {
            db.endTransaction()
        }
    }


    data class ItemTitleUnlockResult(
        val consumed: InventoryChange,
        val titleSn: Int,
        val newlyUnlocked: Boolean
    )



    /** Persist the title effect toggle for the currently source-verified title. */
    internal fun setTitleMagic(roleId: Long, titleSn: Int, magic: Boolean): Boolean {
        if (roleId <= 0L || titleSn <= 0) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'title' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            if (raw.isNullOrBlank()) return false
            val state = JSONObject(raw)
            val unlocked = state.optJSONArray("Unlocked") ?: JSONArray()
            if ((0 until unlocked.length()).none { unlocked.optInt(it) == titleSn }) return false
            state.put("Magic", magic)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", "title")
                put("value", state.toString())
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return true
        } catch (_: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    /** Restore the currently worn, source-verified title at login; expired titles are cleared. */
    internal fun getWornTitle(roleId: Long, nowSec: Long): Int {
        if (roleId <= 0L || nowSec <= 0L) return 0
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'title' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            if (raw.isNullOrBlank()) {
                db.setTransactionSuccessful()
                return 0
            }
            val state = JSONObject(raw)
            val wearing = state.optInt("Wearing", 0)
            if (wearing <= 0) {
                db.setTransactionSuccessful()
                return 0
            }
            val unlocked = state.optJSONArray("Unlocked") ?: JSONArray()
            val expiry = state.optJSONObject("ExpireAt")?.optLong(wearing.toString(), 0L) ?: 0L
            val valid = (0 until unlocked.length()).any { unlocked.optInt(it) == wearing } &&
                (expiry <= 0L || expiry > nowSec)
            if (!valid) {
                if (expiry > 0L && expiry <= nowSec) {
                    val retained = JSONArray()
                    for (i in 0 until unlocked.length()) {
                        val sn = unlocked.optInt(i)
                        if (sn != wearing) retained.put(sn)
                    }
                    state.put("Unlocked", retained)
                    val red = state.optJSONArray("RedPoint") ?: JSONArray()
                    val retainedRed = JSONArray()
                    for (i in 0 until red.length()) {
                        val sn = red.optInt(i)
                        if (sn != wearing) retainedRed.put(sn)
                    }
                    state.put("RedPoint", retainedRed)
                    state.optJSONObject("ExpireAt")?.remove(wearing.toString())
                }
                state.put("Wearing", 0)
                db.insertWithOnConflict("role_data", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("data_key", "title")
                    put("value", state.toString())
                    put("updated_at", System.currentTimeMillis())
                }, SQLiteDatabase.CONFLICT_REPLACE)
                db.setTransactionSuccessful()
                return 0
            }
            db.setTransactionSuccessful()
            return wearing
        } catch (_: Exception) {
            return 0
        } finally {
            db.endTransaction()
        }
    }

    /** Consume a title item and persist the title ledger in the same SQLite transaction. */
    internal fun consumeInventoryItemAndUnlockTitle(
        roleId: Long,
        requestedId: Long,
        titleSn: Int
    ): ItemTitleUnlockResult? {
        if (roleId <= 0L || titleSn <= 0) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val item = db.rawQuery(
                """SELECT item_id, item_sn, item_count, bag_type, page_id, quality
                   FROM role_inventory WHERE role_id = ? AND
                   (item_id = ? OR (? BETWEEN 1 AND 2147483647 AND item_sn = ?))
                   ORDER BY CASE WHEN item_id = ? THEN 0 ELSE 1 END LIMIT 1""",
                arrayOf(roleId.toString(), requestedId.toString(), requestedId.toString(),
                    requestedId.toString(), requestedId.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst()) null else InventoryItem(
                    cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                    cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                )
            } ?: return null
            if (item.count < 1) return null

            val rawState = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'title' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val state = if (rawState.isNullOrBlank()) JSONObject() else JSONObject(rawState)
            val unlocked = state.optJSONArray("Unlocked") ?: JSONArray()
            val alreadyUnlocked = (0 until unlocked.length()).any { unlocked.optInt(it) == titleSn }
            if (alreadyUnlocked) return null
            unlocked.put(titleSn)
            state.put("Unlocked", unlocked)

            // Using a title item unlocks and equips it immediately. Attribute wear and
            // visible title display are separate client states, so persist both atomically.
            state.put("Wearing", titleSn)
            state.put("Magic", true)
            val redPoint = state.optJSONArray("RedPoint") ?: JSONArray()
            val retainedRedPoint = JSONArray()
            for (i in 0 until redPoint.length()) {
                val value = redPoint.optInt(i)
                if (value != titleSn) retainedRedPoint.put(value)
            }
            state.put("RedPoint", retainedRedPoint)
            if (!state.has("PeculiarLevel")) state.put("PeculiarLevel", 0)
            if (!state.has("ExpireAt")) state.put("ExpireAt", JSONObject())
            if (!state.has("Granted")) state.put("Granted", JSONArray())
            if (!state.has("ClaimedLimited")) state.put("ClaimedLimited", JSONArray())

            val remaining = item.count - 1
            val consumed = if (remaining == 0) {
                if (db.delete("role_inventory", "role_id = ? AND item_id = ?",
                        arrayOf(roleId.toString(), item.itemId.toString())) != 1) return null
                InventoryChange(item.copy(count = 0), false, true)
            } else {
                if (db.update("role_inventory", ContentValues().apply {
                        put("item_count", remaining)
                        put("updated_at", System.currentTimeMillis())
                    }, "role_id = ? AND item_id = ?",
                    arrayOf(roleId.toString(), item.itemId.toString())) != 1) return null
                InventoryChange(item.copy(count = remaining), false, false)
            }
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", "title")
                put("value", state.toString())
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return ItemTitleUnlockResult(consumed, titleSn, true)
        } catch (_: Exception) {
            return null
        } finally {
            db.endTransaction()
        }
    }


    internal data class AuraItemUseResult(
        val consumed: InventoryChange,
        val activated: AuraConsumableCatalog.Rule,
        val replacedAuraSns: List<Int>,
        val active: List<AuraConsumableCatalog.Rule>
    )

    private fun auraRuleJson(rule: AuraConsumableCatalog.Rule, expiresAtMs: Long): JSONObject =
        JSONObject().apply {
            put("itemSn", rule.itemSn)
            put("auraSn", rule.auraSn)
            put("expiresAtMs", expiresAtMs)
            put("durationMs", rule.durationMs)
            put("conflictGroup", rule.conflictGroup)
            put("groupPriority", rule.groupPriority)
            put("timeWhenOffline", rule.timeWhenOffline)
            put("finishWhenOffline", rule.finishWhenOffline)
            put("finishWhenDead", rule.finishWhenDead)
            put("effectAttribute1", rule.effectAttribute1)
            put("effectValue1", rule.effectValue1)
            put("effectAttribute2", rule.effectAttribute2)
            put("effectValue2", rule.effectValue2)
        }

    private fun parseAuraRules(raw: String?, nowMs: Long): List<AuraConsumableCatalog.Rule> {
        if (raw.isNullOrBlank()) return emptyList()
        val array = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val row = array.optJSONObject(i) ?: continue
                if (row.optLong("expiresAtMs", 0L) <= nowMs) continue
                val itemSn = row.optInt("itemSn")
                val auraSn = row.optInt("auraSn")
                val duration = row.optLong("durationMs")
                val group = row.optInt("conflictGroup")
                val priority = row.optInt("groupPriority")
                val attr1 = row.optInt("effectAttribute1")
                val value1 = row.optInt("effectValue1")
                val attr2 = row.optInt("effectAttribute2")
                val value2 = row.optInt("effectValue2")
                if (itemSn <= 0 || auraSn <= 0 || duration <= 0L || group <= 0 ||
                    priority <= 0 || attr1 <= 0 || value1 <= 0 ||
                    !((attr2 == 0 && value2 == 0) || (attr2 > 0 && value2 > 0))) continue
                add(AuraConsumableCatalog.Rule(
                    itemSn, auraSn, duration, group, priority,
                    row.optBoolean("timeWhenOffline"), row.optBoolean("finishWhenOffline"),
                    row.optBoolean("finishWhenDead"), attr1, value1, attr2, value2
                ))
            }
        }
    }

    /** Consume one Aura item and replace lower-priority effects in its conflict group atomically. */
    internal fun consumeInventoryItemAndActivateAura(
        roleId: Long,
        requestedId: Long,
        rule: AuraConsumableCatalog.Rule,
        nowMs: Long
    ): AuraItemUseResult? {
        if (roleId <= 0L || requestedId <= 0L || nowMs <= 0L ||
            rule.itemSn <= 0 || rule.auraSn <= 0 || rule.durationMs <= 0L) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val item = db.rawQuery(
                """SELECT item_id, item_sn, item_count, bag_type, page_id, quality
                   FROM role_inventory WHERE role_id = ? AND
                   (item_id = ? OR (? BETWEEN 1 AND 2147483647 AND item_sn = ?))
                   ORDER BY CASE WHEN item_id = ? THEN 0 ELSE 1 END LIMIT 1""",
                arrayOf(roleId.toString(), requestedId.toString(), requestedId.toString(),
                    requestedId.toString(), requestedId.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst()) null else InventoryItem(
                    cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                    cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                )
            } ?: return null
            if (item.itemSn != rule.itemSn || item.count < 1) return null

            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'aura' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val active = parseAuraRules(raw, nowMs).toMutableList()
            val sameGroup = active.filter { it.conflictGroup == rule.conflictGroup }
            // The supplied source confirms group IDs and priority values, but does not include
            // the runtime conflict-resolution comparator. Never guess which effect wins:
            // reject a same-group activation without consuming the item until that rule is ported.
            if (sameGroup.isNotEmpty()) return null
            val replaced = emptyList<Int>()
            active += rule

            val remaining = item.count - 1
            val consumed = if (remaining == 0) {
                if (db.delete("role_inventory", "role_id = ? AND item_id = ?",
                        arrayOf(roleId.toString(), item.itemId.toString())) != 1) return null
                InventoryChange(item.copy(count = 0), false, true)
            } else {
                if (db.update("role_inventory", ContentValues().apply {
                        put("item_count", remaining)
                        put("updated_at", nowMs)
                    }, "role_id = ? AND item_id = ?",
                    arrayOf(roleId.toString(), item.itemId.toString())) != 1) return null
                InventoryChange(item.copy(count = remaining), false, false)
            }
            val expiresAt = Math.addExact(nowMs, rule.durationMs)
            val json = JSONArray()
            active.forEach { entry ->
                val expiry = if (entry.itemSn == rule.itemSn && entry.auraSn == rule.auraSn) expiresAt
                    else {
                        // Preserve each existing entry's original absolute expiry from storage.
                        val old = JSONArray(raw ?: "[]")
                        var found = 0L
                        for (index in 0 until old.length()) {
                            val row = old.optJSONObject(index) ?: continue
                            if (row.optInt("auraSn") == entry.auraSn) {
                                found = row.optLong("expiresAtMs", 0L)
                                break
                            }
                        }
                        found
                    }
                if (expiry > nowMs) json.put(auraRuleJson(entry, expiry))
            }
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", "aura")
                put("value", json.toString())
                put("updated_at", nowMs)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return AuraItemUseResult(consumed, rule, replaced, active)
        } catch (_: Exception) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    internal data class AuraSnapshot(
        val rule: AuraConsumableCatalog.Rule,
        val expiresAtMs: Long
    )

    /** Includes absolute expiry so protocol packets can send the remaining Aura duration. */
    internal fun getActiveAuraSnapshots(roleId: Long, nowMs: Long): List<AuraSnapshot> {
        val active = getActiveAuras(roleId, nowMs)
        if (active.isEmpty()) return emptyList()
        val raw = readableDatabase.rawQuery(
            "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'aura' LIMIT 1",
            arrayOf(roleId.toString())
        ).use { if (it.moveToFirst()) it.getString(0) else null }
        val rows = runCatching { JSONArray(raw ?: "[]") }.getOrDefault(JSONArray())
        return active.mapNotNull { rule ->
            var expiry = 0L
            for (index in 0 until rows.length()) {
                val row = rows.optJSONObject(index) ?: continue
                if (row.optInt("auraSn") == rule.auraSn && row.optInt("itemSn") == rule.itemSn) {
                    expiry = row.optLong("expiresAtMs", 0L)
                    break
                }
            }
            expiry.takeIf { it > nowMs }?.let { AuraSnapshot(rule, it) }
        }
    }

    /** Returns unexpired persisted Aura effects and removes expired entries durably. */
    internal fun getActiveAuras(roleId: Long, nowMs: Long): List<AuraConsumableCatalog.Rule> {
        if (roleId <= 0L || nowMs <= 0L) return emptyList()
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'aura' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val active = parseAuraRules(raw, nowMs)
            val old = if (raw.isNullOrBlank()) JSONArray() else runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
            if (active.size != old.length()) {
                val json = JSONArray()
                active.forEach { rule ->
                    for (i in 0 until old.length()) {
                        val row = old.optJSONObject(i) ?: continue
                        if (row.optInt("auraSn") == rule.auraSn) {
                            json.put(row)
                            break
                        }
                    }
                }
                db.insertWithOnConflict("role_data", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("data_key", "aura")
                    put("value", json.toString())
                    put("updated_at", nowMs)
                }, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
            return active
        } catch (_: Exception) {
            return emptyList()
        } finally {
            db.endTransaction()
        }
    }

    /** Consume an award item and grant every configured fixed reward in one SQLite transaction. */
    internal fun consumeInventoryItemAndGrantFixedAward(
        roleId: Long,
        requestedId: Long,
        count: Int,
        rewards: List<ItemEffectCatalog.FixedAwardReward>
    ): ItemAwardUseResult? {
        if (roleId <= 0L || count <= 0 || rewards.isEmpty() ||
            rewards.any { it.itemSn <= 0 || it.count <= 0 || it.quality < 0 || it.overlap <= 0 }) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val item = db.rawQuery(
                """SELECT item_id, item_sn, item_count, bag_type, page_id, quality
                   FROM role_inventory WHERE role_id = ? AND
                   (item_id = ? OR (? BETWEEN 1 AND 2147483647 AND item_sn = ?))
                   ORDER BY CASE WHEN item_id = ? THEN 0 ELSE 1 END LIMIT 1""",
                arrayOf(roleId.toString(), requestedId.toString(), requestedId.toString(),
                    requestedId.toString(), requestedId.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst()) null else InventoryItem(
                    cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                    cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                )
            } ?: return null
            if (item.count < count) return null

            val remaining = item.count - count
            val consumed = if (remaining == 0) {
                if (db.delete("role_inventory", "role_id = ? AND item_id = ?",
                        arrayOf(roleId.toString(), item.itemId.toString())) != 1) return null
                InventoryChange(item.copy(count = 0), false, true)
            } else {
                if (db.update("role_inventory", ContentValues().apply {
                        put("item_count", remaining)
                        put("updated_at", System.currentTimeMillis())
                    }, "role_id = ? AND item_id = ?",
                    arrayOf(roleId.toString(), item.itemId.toString())) != 1) return null
                InventoryChange(item.copy(count = remaining), false, false)
            }

            val granted = mutableListOf<InventoryChange>()
            val now = System.currentTimeMillis()
            for (reward in rewards) {
                if (isClientMagicTreasure(reward.itemSn)) {
                    granted += insertUniqueMagicWeaponItems(
                        db, roleId, reward.itemSn, reward.count, reward.quality, 1, 0, now
                    )
                    continue
                }
                var left = reward.count
                val existing = db.rawQuery(
                    """SELECT item_id, item_count FROM role_inventory
                       WHERE role_id = ? AND bag_type = 1 AND page_id = 0 AND item_sn = ? AND quality = ?
                       ORDER BY item_id""",
                    arrayOf(roleId.toString(), reward.itemSn.toString(), reward.quality.toString())
                ).use { cursor ->
                    buildList {
                        while (cursor.moveToNext()) add(cursor.getLong(0) to cursor.getInt(1))
                    }
                }
                for ((existingId, currentCount) in existing) {
                    if (left <= 0) break
                    val added = minOf(left, (reward.overlap - currentCount).coerceAtLeast(0))
                    if (added <= 0) continue
                    val nextCount = currentCount + added
                    if (db.update("role_inventory", ContentValues().apply {
                            put("item_count", nextCount)
                            put("updated_at", now)
                        }, "role_id = ? AND item_id = ?",
                        arrayOf(roleId.toString(), existingId.toString())) != 1) return null
                    granted += InventoryChange(
                        InventoryItem(existingId, reward.itemSn, nextCount, 1, 0, reward.quality), false
                    )
                    left -= added
                }
                splitInventoryCount(left, reward.overlap).forEach { chunk ->
                    val newId = nextGlobalItemId(db)
                    db.insertOrThrow("role_inventory", null, ContentValues().apply {
                        put("item_id", newId)
                        put("role_id", roleId)
                        put("bag_type", 1)
                        put("page_id", 0)
                        put("item_sn", reward.itemSn)
                        put("item_count", chunk)
                        put("quality", reward.quality)
                        put("updated_at", now)
                    })
                    granted += InventoryChange(
                        InventoryItem(newId, reward.itemSn, chunk, 1, 0, reward.quality), true
                    )
                }
            }
            db.setTransactionSuccessful()
            return ItemAwardUseResult(consumed, granted)
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return null
        } catch (_: ArithmeticException) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /** Consume a recovery item and persist the capped HP update atomically. */
    fun consumeInventoryItemAndRecoverHp(
        roleId: Long,
        requestedId: Long,
        count: Int,
        hpHealPerItem: Int,
        maxHp: Float,
        restoreHpFully: Boolean = false,
        restoreMpTo: Float? = null,
        mpHealPerItem: Int = 0,
        maxMp: Float = 0f
    ): ItemRecoveryUseResult? {
        if (roleId <= 0L || count <= 0 || (hpHealPerItem <= 0 && !restoreHpFully && restoreMpTo == null && mpHealPerItem <= 0) ||
            !maxHp.isFinite() || maxHp <= 0f || (mpHealPerItem > 0 && (!maxMp.isFinite() || maxMp <= 0f)) ||
            (restoreMpTo != null && (!restoreMpTo.isFinite() || restoreMpTo < 0f))) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val item = db.rawQuery(
                """SELECT item_id, item_sn, item_count, bag_type, page_id, quality
                   FROM role_inventory WHERE role_id = ? AND
                   (item_id = ? OR (? BETWEEN 1 AND 2147483647 AND item_sn = ?))
                   ORDER BY CASE WHEN item_id = ? THEN 0 ELSE 1 END LIMIT 1""",
                arrayOf(roleId.toString(), requestedId.toString(), requestedId.toString(),
                    requestedId.toString(), requestedId.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst()) null else InventoryItem(
                    cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                    cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                )
            } ?: return null
            if (item.count < count) return null

            val progress = db.rawQuery(
                "SELECT level, xp, hp, mp FROM roles WHERE role_id = ? LIMIT 1",
                arrayOf(roleId.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst()) null else RoleProgress(
                    cursor.getInt(0), cursor.getFloat(1), cursor.getFloat(2), cursor.getFloat(3)
                )
            } ?: return null
            val heal = hpHealPerItem.toFloat() * count.toFloat()
            if (!heal.isFinite()) return null
            val hpAfter = if (restoreHpFully) maxHp else
                if (hpHealPerItem > 0) minOf(maxHp, progress.hp + heal).coerceAtLeast(0f) else progress.hp
            val mpHeal = mpHealPerItem.toFloat() * count.toFloat()
            if (!mpHeal.isFinite()) return null
            val mpAfter = restoreMpTo ?: if (mpHealPerItem > 0) minOf(maxMp, progress.mp + mpHeal).coerceAtLeast(0f) else progress.mp
            if (!hpAfter.isFinite() || !mpAfter.isFinite()) return null
            val vitals = ContentValues().apply {
                if (restoreHpFully || hpHealPerItem > 0) put("hp", hpAfter)
                if (restoreMpTo != null || mpHealPerItem > 0) put("mp", mpAfter)
                put("updated_at", System.currentTimeMillis())
            }
            if (db.update("roles", vitals, "role_id = ?", arrayOf(roleId.toString())) != 1) return null

            val remaining = item.count - count
            val change = if (remaining == 0) {
                db.delete("role_inventory", "role_id = ? AND item_id = ?",
                    arrayOf(roleId.toString(), item.itemId.toString()))
                InventoryChange(item.copy(count = 0), false, true)
            } else {
                if (db.update("role_inventory", ContentValues().apply {
                        put("item_count", remaining)
                        put("updated_at", System.currentTimeMillis())
                    }, "role_id = ? AND item_id = ?",
                    arrayOf(roleId.toString(), item.itemId.toString())) != 1) return null
                InventoryChange(item.copy(count = remaining), false, false)
            }
            db.setTransactionSuccessful()
            return ItemRecoveryUseResult(change, hpAfter, if (restoreMpTo != null || mpHealPerItem > 0) mpAfter else null)
        } finally {
            db.endTransaction()
        }
    }


    internal data class AuraResourceTickResult(
        val hpBefore: Float,
        val hpAfter: Float,
        val mpBefore: Float,
        val mpAfter: Float,
        val killedNow: Boolean
    )

    /**
     * Atomically applies one negative skill-Aura resource tick.
     * Positive drain amounts are clamped at zero; this method deliberately does not
     * revive, heal, or decide combat death/reward policy. Callers must process killedNow.
     */
    internal fun applyAuraResourceDrainTick(
        roleId: Long,
        hpDrain: Int,
        mpDrain: Int
    ): AuraResourceTickResult? {
        if (roleId <= 0L || hpDrain < 0 || mpDrain < 0 || (hpDrain == 0 && mpDrain == 0)) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val current = db.rawQuery(
                "SELECT hp, mp FROM roles WHERE role_id = ? LIMIT 1",
                arrayOf(roleId.toString())
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getFloat(0) to cursor.getFloat(1) else null
            } ?: return null
            if (!current.first.isFinite() || !current.second.isFinite() ||
                current.first < 0f || current.second < 0f) return null
            val hpAfter = maxOf(0f, current.first - hpDrain)
            val mpAfter = maxOf(0f, current.second - mpDrain)
            if (!hpAfter.isFinite() || !mpAfter.isFinite()) return null
            if (db.update("roles", ContentValues().apply {
                put("hp", hpAfter)
                put("mp", mpAfter)
                put("updated_at", System.currentTimeMillis())
            }, "role_id = ?", arrayOf(roleId.toString())) != 1) return null
            db.setTransactionSuccessful()
            return AuraResourceTickResult(
                current.first, hpAfter, current.second, mpAfter,
                killedNow = current.first > 0f && hpAfter <= 0f
            )
        } finally {
            db.endTransaction()
        }
    }

    /** Apply one capped HP/MP regeneration tick without consuming another item. */
    internal fun applyRecoveryTick(roleId: Long, hpDelta: Int, mpDelta: Int, maxHp: Float, maxMp: Float): Pair<Float, Float>? {
        if (roleId <= 0L || hpDelta < 0 || mpDelta < 0 || (hpDelta == 0 && mpDelta == 0) ||
            !maxHp.isFinite() || maxHp <= 0f || !maxMp.isFinite() || maxMp <= 0f) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val current = db.rawQuery(
                "SELECT hp, mp FROM roles WHERE role_id = ? LIMIT 1", arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getFloat(0) to it.getFloat(1) else null } ?: return null
            val hp = minOf(maxHp, current.first + hpDelta).coerceAtLeast(0f)
            val mp = minOf(maxMp, current.second + mpDelta).coerceAtLeast(0f)
            if (!hp.isFinite() || !mp.isFinite()) return null
            if (db.update("roles", ContentValues().apply {
                put("hp", hp); put("mp", mp); put("updated_at", System.currentTimeMillis())
            }, "role_id = ?", arrayOf(roleId.toString())) != 1) return null
            db.setTransactionSuccessful()
            return hp to mp
        } finally { db.endTransaction() }
    }

    data class QuestState(
        val roleId: Long,
        val questSn: Int,
        val state: Int,
        val progress: Int,
        val acceptTimeSeconds: Long
    )

    data class Role(
        val id: Long,
        val accountId: Long,
        val serverId: Int,
        val name: String,
        val characterSn: Int,
        val profession: Int,
        val level: Int,
        val faceId: Int,
        val hairId: Int,
        val characterDiy: String,
        val lastLoginAt: Long,
        val deleteOverTime: Long
    )

    init {
        setWriteAheadLoggingEnabled(true)
    }

    /**
     * Original ZxGame uses one process-wide ItemIdSeq for all roles. Persist the
     * high-water mark in SQLite so grants cannot reuse another role's item ID.
     * Call only while holding a write transaction.
     */
    private fun nextGlobalItemId(db: SQLiteDatabase): Long {
        val stored = db.rawQuery(
            "SELECT value FROM server_data WHERE data_key = 'global_item_id_seq' LIMIT 1",
            null
        ).use { if (it.moveToFirst()) it.getString(0).toLongOrNull() ?: 1000L else 1000L }
        val existingMax = db.rawQuery(
            "SELECT COALESCE(MAX(item_id), 1000) FROM role_inventory",
            null
        ).use { it.moveToFirst(); it.getLong(0) }
        val next = Math.addExact(maxOf(1000L, stored, existingMax), 1L)
        db.insertWithOnConflict("server_data", null, ContentValues().apply {
            put("data_key", "global_item_id_seq")
            put("value", next.toString())
            put("updated_at", System.currentTimeMillis())
        }, SQLiteDatabase.CONFLICT_REPLACE)
        return next
    }

    /**
     * One-time cleanup for role 1's former test fixtures.
     * Role 1 is now currency-only: remove all equipped rows, but remove bag items
     * only when the corresponding historical test-kit grant ledger proves they were injected.
     */
    /**
     * One-time, non-destructive level migration for the designated role-1 test character.
     * Unlike the legacy fixture cleanup, this changes only roles.level/xp and its migration marker.
     */
    fun ensureRoleOneLevel145(roleId: Long): Boolean {
        if (roleId != 1L) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val marker = "role-1-level-145-v1"
            val alreadyApplied = db.rawQuery(
                "SELECT 1 FROM inventory_grants WHERE grant_key = ? AND role_id = ? LIMIT 1",
                arrayOf(marker, roleId.toString())
            ).use { it.moveToFirst() }
            if (alreadyApplied) {
                db.setTransactionSuccessful()
                return false
            }
            val exists = db.rawQuery(
                "SELECT 1 FROM roles WHERE role_id = ? LIMIT 1",
                arrayOf(roleId.toString())
            ).use { it.moveToFirst() }
            check(exists) { "ID1角色不存在，拒绝执行145级迁移" }
            val now = System.currentTimeMillis()
            check(db.update("roles", ContentValues().apply {
                put("level", 145)
                put("xp", 0f)
                put("updated_at", now)
            }, "role_id = ?", arrayOf(roleId.toString())) == 1) {
                "ID1角色等级迁移未能更新唯一角色记录"
            }
            db.insertOrThrow("inventory_grants", null, ContentValues().apply {
                put("grant_key", marker)
                put("role_id", roleId)
                put("created_at", now)
            })
            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
        }
    }

    fun removeRoleOneTestFixtures(roleId: Long): Pair<Int, Boolean> {
        if (roleId != 1L) return 0 to false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val marker = "role-1-test-fixture-cleanup-v3"
            val alreadyCleaned = db.rawQuery(
                "SELECT 1 FROM inventory_grants WHERE grant_key = ? AND role_id = ? LIMIT 1",
                arrayOf(marker, roleId.toString())
            ).use { it.moveToFirst() }
            if (alreadyCleaned) {
                db.setTransactionSuccessful()
                return 0 to false
            }

            val fixtureSets = listOf(
                "equipment-restriction-test-kit-v1" to intArrayOf(
                    10000001, 21030111, 22030111, 21030231, 21030251, 3000006, 3000000
                ),
                "equipment-test-kit-v2" to intArrayOf(
                    10000001, 10000002, 10000003, 10000004, 20140505,
                    20271401, 20271402, 3000015, 3000000, 3000001, 3000002,
                    70013111, 20013211, 20013311, 20274101, 55012895
                )
            )
            var removedInventory = 0
            fixtureSets.forEach { (grantKey, itemSns) ->
                val wasGranted = db.rawQuery(
                    "SELECT 1 FROM inventory_grants WHERE grant_key = ? AND role_id = ? LIMIT 1",
                    arrayOf(grantKey, roleId.toString())
                ).use { it.moveToFirst() }
                if (wasGranted) {
                    val placeholders = itemSns.joinToString(",") { "?" }
                    removedInventory += db.delete(
                        "role_inventory",
                        "role_id = ? AND item_sn IN ($placeholders)",
                        arrayOf(roleId.toString(), *itemSns.map(Int::toString).toTypedArray())
                    )
                }
                db.delete(
                    "inventory_grants", "grant_key = ? AND role_id = ?",
                    arrayOf(grantKey, roleId.toString())
                )
            }

            // The old v2 cleanup only touched bag rows; stale test weapons could remain equipped.
            // Role 1 is explicitly a currency-only test role, so clear its equipped slots and
            // their per-item refine state while preserving unrelated bag inventory.
            val removedEquipped = db.delete("role_equipment", "role_id = ?", arrayOf(roleId.toString()))
            db.delete("role_equipment_item_state", "role_id = ?", arrayOf(roleId.toString()))

            // Restore the intended role-1 test level after the earlier cleanup reset it.
            // This is guarded by the versioned one-time marker and will not overwrite later progression.
            db.update("roles", ContentValues().apply {
                put("level", 145)
                put("xp", 0f)
                put("updated_at", System.currentTimeMillis())
            }, "role_id = ?", arrayOf(roleId.toString()))
            db.insertOrThrow("inventory_grants", null, ContentValues().apply {
                put("grant_key", marker)
                put("role_id", roleId)
                put("created_at", System.currentTimeMillis())
            })
            db.setTransactionSuccessful()
            val removed = removedInventory + removedEquipped
            android.util.Log.i(
                "ZXRoleOneCleanup",
                "roleId=1 removedFixtureInventory=$removedInventory removedEquipped=$removedEquipped " +
                    "levelResetTo=1 oneTime=true"
            )
            return removed to true
        } finally {
            db.endTransaction()
        }
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE accounts (
                account_id INTEGER PRIMARY KEY AUTOINCREMENT,
                client_uid TEXT NOT NULL UNIQUE,
                guest_device_hash TEXT UNIQUE,
                web_username TEXT UNIQUE,
                password_salt TEXT,
                password_hash TEXT,
                created_at INTEGER NOT NULL,
                last_login_at INTEGER NOT NULL,
                status INTEGER NOT NULL DEFAULT 1
            )"""
        )
        db.execSQL(
            """CREATE TABLE auth_tickets (
                token_digest TEXT PRIMARY KEY,
                account_id INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                expires_at INTEGER NOT NULL,
                revoked INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(account_id) REFERENCES accounts(account_id) ON DELETE CASCADE
            )"""
        )
        db.execSQL("CREATE INDEX idx_auth_tickets_account ON auth_tickets(account_id)")
        db.execSQL("CREATE UNIQUE INDEX idx_accounts_guest_device_hash ON accounts(guest_device_hash)")
        db.execSQL(
            """CREATE TABLE roles (
                role_id INTEGER PRIMARY KEY AUTOINCREMENT,
                account_id INTEGER NOT NULL,
                server_id INTEGER NOT NULL,
                role_name TEXT NOT NULL,
                character_sn INTEGER NOT NULL,
                profession INTEGER NOT NULL,
                level INTEGER NOT NULL DEFAULT 1,
                xp REAL NOT NULL DEFAULT 0,
                hp REAL NOT NULL DEFAULT 150,
                mp REAL NOT NULL DEFAULT 120,
                face_id INTEGER NOT NULL DEFAULT 0,
                hair_id INTEGER NOT NULL DEFAULT 0,
                character_diy TEXT NOT NULL DEFAULT '',
                delete_over_time INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                last_login_at INTEGER NOT NULL DEFAULT 0,
                state_version INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(account_id) REFERENCES accounts(account_id) ON DELETE CASCADE,
                UNIQUE(account_id, server_id, role_name)
            )"""
        )
        db.execSQL("CREATE INDEX idx_roles_account_server ON roles(account_id, server_id)")
        db.execSQL(
            """CREATE TABLE role_state (
                role_id INTEGER PRIMARY KEY,
                schema_version INTEGER NOT NULL DEFAULT 1,
                payload BLOB,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE role_inventory (
                item_id INTEGER NOT NULL,
                role_id INTEGER NOT NULL,
                bag_type INTEGER NOT NULL,
                page_id INTEGER NOT NULL DEFAULT 0,
                item_sn INTEGER NOT NULL,
                item_count INTEGER NOT NULL,
                quality INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE,
                PRIMARY KEY(role_id, item_id)
            )"""
        )
        db.execSQL("CREATE INDEX idx_inventory_role ON role_inventory(role_id)")
        db.execSQL(
            """CREATE TABLE role_equipment (
                item_id INTEGER NOT NULL,
                role_id INTEGER NOT NULL,
                slot_id INTEGER NOT NULL,
                item_sn INTEGER NOT NULL,
                quality INTEGER NOT NULL DEFAULT 0,
                refine_level INTEGER NOT NULL DEFAULT 0,
                bag_type INTEGER NOT NULL DEFAULT 1,
                page_id INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE,
                PRIMARY KEY(role_id, slot_id)
            )"""
        )
        db.execSQL(
            """CREATE TABLE role_equipment_item_state (
                role_id INTEGER NOT NULL,
                item_id INTEGER NOT NULL,
                refine_level INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL,
                PRIMARY KEY(role_id, item_id),
                FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
            )"""
        )

        db.execSQL(
            """CREATE TABLE role_position (
                role_id INTEGER PRIMARY KEY,
                scene_sn INTEGER NOT NULL,
                x REAL NOT NULL,
                y REAL NOT NULL,
                z REAL NOT NULL,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE role_currency (
                role_id INTEGER NOT NULL,
                currency_key INTEGER NOT NULL,
                amount INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL,
                PRIMARY KEY(role_id, currency_key),
                FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE role_magic (
                role_id INTEGER NOT NULL,
                magic_sn INTEGER NOT NULL,
                level INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                PRIMARY KEY(role_id, magic_sn),
                FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE role_magic_addition (
                role_id INTEGER NOT NULL,
                skill_id INTEGER NOT NULL,
                addition_level INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                PRIMARY KEY(role_id, skill_id),
                FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE role_data (
                role_id INTEGER NOT NULL,
                data_key TEXT NOT NULL,
                value TEXT NOT NULL,
                updated_at INTEGER NOT NULL,
                PRIMARY KEY(role_id, data_key),
                FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE role_shop_limit (
                role_id INTEGER NOT NULL,
                goods_sn INTEGER NOT NULL,
                bought INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                PRIMARY KEY(role_id, goods_sn),
                FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE server_data (
                data_key TEXT PRIMARY KEY,
                value TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE union_auction_mail_outbox (
                item_id INTEGER PRIMARY KEY,
                role_id INTEGER NOT NULL,
                item_sn INTEGER NOT NULL,
                item_count INTEGER NOT NULL,
                quality INTEGER NOT NULL DEFAULT 0,
                paid_amount INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                delivered_at INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE giftcodes (
                card TEXT PRIMARY KEY,
                created_at INTEGER NOT NULL,
                expire_at INTEGER NOT NULL,
                disabled INTEGER NOT NULL DEFAULT 0,
                used_by INTEGER NOT NULL DEFAULT 0,
                used_at INTEGER NOT NULL DEFAULT 0,
                note TEXT NOT NULL DEFAULT ''
            )"""
        )

        db.execSQL(
            """CREATE TABLE role_quest (
                role_id INTEGER PRIMARY KEY,
                quest_sn INTEGER NOT NULL,
                quest_state INTEGER NOT NULL,
                progress INTEGER NOT NULL DEFAULT 0,
                accept_time INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL,
FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE inventory_grants (
                grant_key TEXT PRIMARY KEY,
                role_id INTEGER NOT NULL,
                created_at INTEGER NOT NULL
            )"""
        )
        db.execSQL("""CREATE TABLE shared_drop_records (
            drop_id INTEGER PRIMARY KEY, payload TEXT NOT NULL
        )""")
        db.execSQL("""CREATE TABLE shared_drop_meta (
            meta_key TEXT PRIMARY KEY, meta_value TEXT NOT NULL
        )""")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 22 && newVersion >= 22) {
        db.execSQL("""CREATE TABLE shared_drop_records (
            drop_id INTEGER PRIMARY KEY, payload TEXT NOT NULL
        )""")
        db.execSQL("""CREATE TABLE shared_drop_meta (
            meta_key TEXT PRIMARY KEY, meta_value TEXT NOT NULL
        )""")
        }

        // Keep migrations explicit. Never drop player data during an upgrade.
        if (oldVersion < 2 && newVersion >= 2) {
            db.execSQL("ALTER TABLE roles ADD COLUMN face_id INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE roles ADD COLUMN hair_id INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE roles ADD COLUMN character_diy TEXT NOT NULL DEFAULT ''")
        }
        if (oldVersion < 3 && newVersion >= 3) {
            db.execSQL("ALTER TABLE roles ADD COLUMN delete_over_time INTEGER NOT NULL DEFAULT 0")
        }
        if (oldVersion < 4 && newVersion >= 4) {
            db.execSQL(
                """CREATE TABLE role_quest (
                    role_id INTEGER PRIMARY KEY,
                    quest_sn INTEGER NOT NULL,
                    quest_state INTEGER NOT NULL,
                    progress INTEGER NOT NULL DEFAULT 0,
                    accept_time INTEGER NOT NULL DEFAULT 0,
                    updated_at INTEGER NOT NULL,
FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
                )"""
            )
        }
        if (oldVersion < 5 && newVersion >= 5) {
            db.execSQL("ALTER TABLE role_inventory ADD COLUMN quality INTEGER NOT NULL DEFAULT 0")
            db.execSQL(
                """CREATE TABLE role_currency (
                    role_id INTEGER NOT NULL,
                    currency_key INTEGER NOT NULL,
                    amount INTEGER NOT NULL DEFAULT 0,
                    updated_at INTEGER NOT NULL,
                    PRIMARY KEY(role_id, currency_key),
                    FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
                )"""
            )
        }
        if (oldVersion < 6 && newVersion >= 6) {
            db.execSQL(
                """CREATE TABLE role_position (
                    role_id INTEGER PRIMARY KEY,
                    scene_sn INTEGER NOT NULL,
                    x REAL NOT NULL,
                    y REAL NOT NULL,
                    z REAL NOT NULL,
                    updated_at INTEGER NOT NULL,
                    FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
                )"""
            )
        }
        if (oldVersion < 7 && newVersion >= 7) {
            db.execSQL(
                """CREATE TABLE role_equipment (
                    item_id INTEGER PRIMARY KEY,
                    role_id INTEGER NOT NULL,
                    slot_id INTEGER NOT NULL,
                    item_sn INTEGER NOT NULL,
                    quality INTEGER NOT NULL DEFAULT 0,
                    refine_level INTEGER NOT NULL DEFAULT 0,
                    updated_at INTEGER NOT NULL,
                    FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE,
                    UNIQUE(role_id, slot_id)
                )"""
            )
            db.execSQL("CREATE UNIQUE INDEX idx_equipment_role_slot ON role_equipment(role_id, slot_id)")
        }
        if (oldVersion < 8 && newVersion >= 8) {
            db.execSQL("ALTER TABLE role_equipment ADD COLUMN bag_type INTEGER NOT NULL DEFAULT 1")
            db.execSQL("ALTER TABLE role_equipment ADD COLUMN page_id INTEGER NOT NULL DEFAULT 0")
        }

        if (oldVersion < 9 && newVersion >= 9) {
            db.execSQL(
                """CREATE TABLE role_data (
                    role_id INTEGER NOT NULL,
                    data_key TEXT NOT NULL,
                    value TEXT NOT NULL,
                    updated_at INTEGER NOT NULL,
                    PRIMARY KEY(role_id, data_key),
                    FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
                )"""
            )
        }

        if (oldVersion < 10 && newVersion >= 10) {
            db.execSQL(
                """CREATE TABLE role_magic (
                    role_id INTEGER NOT NULL,
                    magic_sn INTEGER NOT NULL,
                    level INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL,
                    PRIMARY KEY(role_id, magic_sn),
                    FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
                )"""
            )
        }

        if (oldVersion < 11 && newVersion >= 11) {
            db.execSQL(
                """CREATE TABLE giftcodes (
                    card TEXT PRIMARY KEY,
                    created_at INTEGER NOT NULL,
                    expire_at INTEGER NOT NULL,
                    disabled INTEGER NOT NULL DEFAULT 0,
                    used_by INTEGER NOT NULL DEFAULT 0,
                    used_at INTEGER NOT NULL DEFAULT 0,
                    note TEXT NOT NULL DEFAULT ''
                )"""
            )
        }

        if (oldVersion < 12 && newVersion >= 12) {
            db.execSQL("ALTER TABLE accounts ADD COLUMN web_username TEXT")
            db.execSQL("ALTER TABLE accounts ADD COLUMN password_salt TEXT")
            db.execSQL("ALTER TABLE accounts ADD COLUMN password_hash TEXT")
            db.execSQL("CREATE UNIQUE INDEX idx_accounts_web_username ON accounts(web_username)")
        }

        if (oldVersion < 13 && newVersion >= 13) {
            db.execSQL(
                """CREATE TABLE auth_tickets (
                    token_digest TEXT PRIMARY KEY,
                    account_id INTEGER NOT NULL,
                    created_at INTEGER NOT NULL,
                    expires_at INTEGER NOT NULL,
                    revoked INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY(account_id) REFERENCES accounts(account_id) ON DELETE CASCADE
                )"""
            )
            db.execSQL("CREATE INDEX idx_auth_tickets_account ON auth_tickets(account_id)")
        }
        if (oldVersion < 15 && newVersion >= 15) {
            db.execSQL("ALTER TABLE accounts ADD COLUMN guest_device_hash TEXT")
            db.execSQL("CREATE UNIQUE INDEX idx_accounts_guest_device_hash ON accounts(guest_device_hash)")
        }
        if (oldVersion < 16 && newVersion >= 16) {
            db.execSQL(
                """CREATE TABLE role_shop_limit (
                    role_id INTEGER NOT NULL,
                    goods_sn INTEGER NOT NULL,
                    bought INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL,
                    PRIMARY KEY(role_id, goods_sn),
                    FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
                )"""
            )
            db.execSQL(
                """CREATE TABLE server_data (
                    data_key TEXT PRIMARY KEY,
                    value TEXT NOT NULL,
                    updated_at INTEGER NOT NULL
                )"""
            )
        }
        if (oldVersion < 20 && newVersion >= 20) {
            db.execSQL(
                """CREATE TABLE union_auction_mail_outbox (
                    item_id INTEGER PRIMARY KEY,
                    role_id INTEGER NOT NULL,
                    item_sn INTEGER NOT NULL,
                    item_count INTEGER NOT NULL,
                    quality INTEGER NOT NULL DEFAULT 0,
                    paid_amount INTEGER NOT NULL,
                    created_at INTEGER NOT NULL,
                    delivered_at INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
                )"""
            )
            db.execSQL("CREATE INDEX idx_union_auction_outbox_role ON union_auction_mail_outbox(role_id, delivered_at)")
        }
        if (oldVersion < 21 && newVersion >= 21) {
            db.execSQL(
                """CREATE TABLE inventory_grants (
                    grant_key TEXT PRIMARY KEY,
                    role_id INTEGER NOT NULL,
                    created_at INTEGER NOT NULL
                )"""
            )
        }
        if (oldVersion < 19 && newVersion >= 19) {
            // C# role_equip uses PRIMARY KEY(role_id,pos), not a globally unique item_id.
            // Rebuild to preserve the original per-role slot identity semantics.
            db.execSQL("DROP INDEX IF EXISTS idx_equipment_role_slot")
            db.execSQL(
                """CREATE TABLE role_equipment_v19 (
                    item_id INTEGER NOT NULL,
                    role_id INTEGER NOT NULL,
                    slot_id INTEGER NOT NULL,
                    item_sn INTEGER NOT NULL,
                    quality INTEGER NOT NULL DEFAULT 0,
                    refine_level INTEGER NOT NULL DEFAULT 0,
                    bag_type INTEGER NOT NULL DEFAULT 1,
                    page_id INTEGER NOT NULL DEFAULT 0,
                    updated_at INTEGER NOT NULL,
                    FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE,
                    PRIMARY KEY(role_id, slot_id)
                )"""
            )
            db.execSQL(
                """INSERT INTO role_equipment_v19
                   (item_id, role_id, slot_id, item_sn, quality, refine_level, bag_type, page_id, updated_at)
                   SELECT item_id, role_id, slot_id, item_sn, quality, refine_level, bag_type, page_id, updated_at
                   FROM role_equipment"""
            )
            db.execSQL("DROP TABLE role_equipment")
            db.execSQL("ALTER TABLE role_equipment_v19 RENAME TO role_equipment")
        }
        if (oldVersion < 18 && newVersion >= 18) {
            // C# RoleDb.SaveBag stores independent item instances. Multiple rows may
            // share the same item SN/bag type; the old Kotlin UNIQUE constraint
            // incorrectly forced those rows into one stack. Rebuild without losing IDs.
            db.execSQL(
                """CREATE TABLE role_inventory_v18 (
                    item_id INTEGER NOT NULL,
                    role_id INTEGER NOT NULL,
                    bag_type INTEGER NOT NULL,
                    page_id INTEGER NOT NULL DEFAULT 0,
                    item_sn INTEGER NOT NULL,
                    item_count INTEGER NOT NULL,
                    quality INTEGER NOT NULL DEFAULT 0,
                    updated_at INTEGER NOT NULL,
                    FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE,
                    PRIMARY KEY(role_id, item_id)
                )"""
            )
            db.execSQL(
                """INSERT INTO role_inventory_v18
                   (item_id, role_id, bag_type, page_id, item_sn, item_count, quality, updated_at)
                   SELECT item_id, role_id, bag_type, page_id, item_sn, item_count, quality, updated_at
                   FROM role_inventory"""
            )
            db.execSQL("DROP TABLE role_inventory")
            db.execSQL("ALTER TABLE role_inventory_v18 RENAME TO role_inventory")
            db.execSQL("CREATE INDEX idx_inventory_role ON role_inventory(role_id)")
        }
        if (oldVersion < 17 && newVersion >= 17) {
            // C# RoleDb.SaveProgress stores XP/HP/MP as REAL columns. Restore the
            // best values available from the previous Kotlin representation.
            db.execSQL("ALTER TABLE roles ADD COLUMN xp REAL NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE roles ADD COLUMN hp REAL NOT NULL DEFAULT 150")
            db.execSQL("ALTER TABLE roles ADD COLUMN mp REAL NOT NULL DEFAULT 120")
            db.execSQL(
                """UPDATE roles SET xp = COALESCE((
                    SELECT CAST(amount AS REAL) FROM role_currency
                    WHERE role_currency.role_id = roles.role_id AND currency_key = 1104
                ), 0)"""
            )
            val legacyVitals = db.rawQuery(
                "SELECT role_id, value FROM role_data WHERE data_key = 'core_progress'",
                null
            ).use { cursor ->
                buildList {
                    while (cursor.moveToNext()) add(cursor.getLong(0) to cursor.getString(1))
                }
            }
            legacyVitals.forEach { (roleId, saved) ->
                val values = saved.split(',', limit = 2)
                val hp = values.getOrNull(0)?.toFloatOrNull()
                val mp = values.getOrNull(1)?.toFloatOrNull()
                if (hp != null && hp.isFinite() && hp >= 0f &&
                    mp != null && mp.isFinite() && mp >= 0f) {
                    db.execSQL("UPDATE roles SET hp = ?, mp = ? WHERE role_id = ?",
                        arrayOf(hp, mp, roleId))
                }
            }
        }
        if (oldVersion < 14 && newVersion >= 14) {
            // Preserve existing web accounts, password hashes and roles while assigning numeric UIDs.
            val legacyIds = db.rawQuery(
                "SELECT account_id FROM accounts WHERE web_username IS NOT NULL AND client_uid LIKE 'web:%'",
                null
            ).use { cursor ->
                buildList { while (cursor.moveToNext()) add(cursor.getLong(0)) }
            }
            val random = java.security.SecureRandom()
            legacyIds.forEach { accountId ->
                var assignedUid: String? = null
                repeat(64) {
                    val candidate = (100000 + random.nextInt(900000)).toString()
                    val exists = db.rawQuery(
                        "SELECT 1 FROM accounts WHERE client_uid = ? LIMIT 1", arrayOf(candidate)
                    ).use { it.moveToFirst() }
                    if (!exists && assignedUid == null) assignedUid = candidate
                }
                val uid = assignedUid ?: throw IllegalStateException("无法为已有账号分配数字 UID")
                db.update("accounts", ContentValues().apply { put("client_uid", uid) },
                    "account_id = ?", arrayOf(accountId.toString()))
            }
        }

            if (oldVersion < 23 && newVersion >= 23) {
            db.execSQL(
                """CREATE TABLE role_equipment_item_state (
                    role_id INTEGER NOT NULL,
                    item_id INTEGER NOT NULL,
                    refine_level INTEGER NOT NULL DEFAULT 0,
                    updated_at INTEGER NOT NULL,
                    PRIMARY KEY(role_id, item_id),
                    FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
                )"""
            )
            db.execSQL(
                """INSERT INTO role_equipment_item_state(role_id, item_id, refine_level, updated_at)
                   SELECT role_id, item_id, refine_level, updated_at FROM role_equipment"""
            )
        }

        if (oldVersion < 24 && newVersion >= 24) {
            db.execSQL(
                """CREATE TABLE role_magic_addition (
                    role_id INTEGER NOT NULL,
                    skill_id INTEGER NOT NULL,
                    addition_level INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL,
                    PRIMARY KEY(role_id, skill_id),
                    FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE
                )"""
            )
        }

}

    /** Creates a web account and assigns a unique six-digit numeric client UID. */
    fun registerWebAccount(username: String, password: CharArray): Boolean =
        registerWebAccountWithUid(username, password) != null

    /** Returns the assigned UID so the registration page can show it to the player. */
    fun registerWebAccountWithUid(username: String, password: CharArray): String? {
        var salt: ByteArray? = null
        var hash: ByteArray? = null
        var spec: javax.crypto.spec.PBEKeySpec? = null
        try {
            require(username.matches(Regex("[A-Za-z0-9_]{3,16}"))) { "账号需为3-16位字母、数字或下划线" }
            require(password.size in 6..32) { "密码长度需为6-32位" }
            salt = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
            spec = javax.crypto.spec.PBEKeySpec(password, salt, 160_000, 256)
            hash = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).encoded
            val encode = { bytes: ByteArray -> android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP) }
            val now = System.currentTimeMillis()
            val db = writableDatabase
            db.beginTransaction()
            try {
                val random = java.security.SecureRandom()
                var assignedUid: String? = null
                repeat(64) {
                    val candidate = (100000 + random.nextInt(900000)).toString()
                    val exists = db.rawQuery(
                        "SELECT 1 FROM accounts WHERE client_uid = ? LIMIT 1", arrayOf(candidate)
                    ).use { it.moveToFirst() }
                    if (!exists && assignedUid == null) assignedUid = candidate
                }
                val uid = assignedUid ?: throw IllegalStateException("暂时无法分配数字 UID，请稍后重试")
                val values = ContentValues().apply {
                    put("client_uid", uid)
                    put("web_username", username)
                    put("password_salt", encode(salt!!))
                    put("password_hash", encode(hash!!))
                    put("created_at", now)
                    put("last_login_at", 0L)
                    put("status", 1)
                }
                db.insertOrThrow("accounts", null, values)
                db.setTransactionSuccessful()
                return uid
            } catch (_: android.database.sqlite.SQLiteConstraintException) {
                return null
            } finally {
                db.endTransaction()
            }
        } finally {
            spec?.clearPassword()
            password.fill('\u0000')
            salt?.fill(0)
            hash?.fill(0)
        }
    }
    data class WebCredentials(
        val account: Account,
        val saltBase64: String?,
        val hashBase64: String?,
        val enabled: Boolean
    )

    /** Fetches password verifier material by registered username, never by client-supplied UID. */
    fun findWebCredentials(username: String): WebCredentials? {
        if (!username.matches(Regex("[A-Za-z0-9_]{3,16}"))) return null
        return readableDatabase.rawQuery(
            """SELECT account_id, client_uid, password_salt, password_hash, status
               FROM accounts WHERE web_username = ? LIMIT 1""",
            arrayOf(username)
        ).use { cursor ->
            if (!cursor.moveToFirst()) null else WebCredentials(
                Account(cursor.getLong(0), cursor.getString(1)),
                cursor.getString(2), cursor.getString(3), cursor.getInt(4) == 1
            )
        }
    }

    /** Stores only the SHA-256 digest of an opaque login ticket. */
    fun storeAuthTicket(accountId: Long, tokenDigest: String, createdAt: Long, expiresAt: Long): Boolean {
        if (accountId <= 0L || tokenDigest.isBlank() || expiresAt <= createdAt) return false
        val values = ContentValues().apply {
            put("token_digest", tokenDigest)
            put("account_id", accountId)
            put("created_at", createdAt)
            put("expires_at", expiresAt)
            put("revoked", 0)
        }
        return writableDatabase.insertWithOnConflict(
            "auth_tickets", null, values, SQLiteDatabase.CONFLICT_REPLACE
        ) != -1L
    }

    /** Resolves a ticket to its account only while unrevoked, unexpired, and enabled. */
    fun resolveAuthTicket(tokenDigest: String, nowMillis: Long): Account? {
        if (tokenDigest.isBlank()) return null
        return readableDatabase.rawQuery(
            """SELECT a.account_id, a.client_uid
               FROM auth_tickets t JOIN accounts a ON a.account_id = t.account_id
               WHERE t.token_digest = ? AND t.revoked = 0 AND t.expires_at > ? AND a.status = 1
               LIMIT 1""",
            arrayOf(tokenDigest, nowMillis.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) null else Account(cursor.getLong(0), cursor.getString(1))
        }
    }

    /**
     * Atomically consumes a valid ticket for the first TCP login. The same ticket
     * may be used for HTTP role-list lookup before this point, but cannot open a
     * second TCP session after it has been consumed.
     */
    fun consumeAuthTicket(tokenDigest: String, expectedUid: String, nowMillis: Long): Account? {
        if (tokenDigest.isBlank() || expectedUid.isBlank()) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val account = db.rawQuery(
                """SELECT a.account_id, a.client_uid
                   FROM auth_tickets t JOIN accounts a ON a.account_id = t.account_id
                   WHERE t.token_digest = ? AND a.client_uid = ? AND t.revoked = 0 AND t.expires_at > ? AND a.status = 1
                   LIMIT 1""",
                arrayOf(tokenDigest, expectedUid, nowMillis.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst()) null else Account(cursor.getLong(0), cursor.getString(1))
            } ?: return null
            val values = ContentValues().apply { put("revoked", 1) }
            val consumed = db.update(
                "auth_tickets", values,
                "token_digest = ? AND account_id = ? AND revoked = 0 AND expires_at > ?",
                arrayOf(tokenDigest, account.id.toString(), nowMillis.toString())
            )
            if (consumed != 1) return null
            db.setTransactionSuccessful()
            return account
        } finally {
            db.endTransaction()
        }
    }

    fun revokeAuthTicket(tokenDigest: String): Boolean {
        val values = ContentValues().apply { put("revoked", 1) }
        return writableDatabase.update("auth_tickets", values, "token_digest = ?", arrayOf(tokenDigest)) == 1
    }

    fun revokeAccountTickets(accountId: Long): Int {
        val values = ContentValues().apply { put("revoked", 1) }
        return writableDatabase.update("auth_tickets", values, "account_id = ?", arrayOf(accountId.toString()))
    }

    fun purgeExpiredAuthTickets(nowMillis: Long): Int = writableDatabase.delete(
        "auth_tickets", "expires_at <= ? OR revoked != 0", arrayOf(nowMillis.toString())
    )

    fun findAccount(uid: String): Account? {
        if (uid.isBlank() || uid.length > 256) return null
        return readableDatabase.rawQuery(
            "SELECT account_id, client_uid FROM accounts WHERE client_uid = ? LIMIT 1",
            arrayOf(uid)
        ).use { cursor ->
            if (!cursor.moveToFirst()) null else Account(cursor.getLong(0), cursor.getString(1))
        }
    }

    /** UID-only compatibility lookup for the isolated test server; disabled accounts never resolve. */
    fun findActiveAccountByUid(uid: String): Account? {
        if (!uid.matches(Regex("[0-9]{6}"))) return null
        return readableDatabase.rawQuery(
            "SELECT account_id, client_uid FROM accounts WHERE client_uid = ? AND status = 1 LIMIT 1",
            arrayOf(uid)
        ).use { cursor ->
            if (!cursor.moveToFirst()) null else Account(cursor.getLong(0), cursor.getString(1))
        }
    }

    /**
     * Creates or reuses one passwordless test account per server-app installation.
     * Only a SHA-256 digest of the Android installation identity is persisted.
     */
    /**
     * Creates isolated, non-login scene preview roles for equipment inspection.
     * The account has no guest hash or credentials and is disabled for authentication.
     * All rows and item IDs are created in one SQLite transaction.
     */
    fun ensureSceneDummyFixtures(context: Context): List<Role> {
        // Resolve assumed fixture equipment against the hash-verified original client SQLite before writing rows.
        val ordinaryEquipment = EquipmentCatalog.get(context, 10000001)
            ?: error("Scene fixture equipment SN 10000001 is absent from original conf_Equipment")
        check(EquipmentPositionCatalog.equipmentType(context, 11) == ordinaryEquipment.pos) { "Scene fixture equipment SN 10000001 has original conf_Equipment.pos=${ordinaryEquipment.pos}, but client slot 11 maps to type ${EquipmentPositionCatalog.equipmentType(context, 11)}" }
        check(OriginalClientConfigCatalog.row(context, "conf_Character", "sn=?", arrayOf("1")) != null) {
            "Scene fixture character template 1 is absent from original conf_Character"
        }
        data class Fixture(val roleId: Long, val name: String, val itemSn: Int, val slot: Int, val x: Float, val blood: List<Float>)
        val fixtures = listOf(
            Fixture(900000001L, "ZX场景展示-普通装备", 10000001, 11, 1185.5f, emptyList()),
            Fixture(900000002L, "ZX场景展示-成长法宝", 70013111, 311, 1188.5f, emptyList()),
            Fixture(900000003L, "ZX场景展示-血炼法宝", 70093111, 311, 1191.5f, listOf(0.25f,0.5f,0.75f,1.0f,1.25f,1.5f,1.75f,2.0f,2.25f))
        )
        val db = writableDatabase
        db.beginTransaction()
        try {
            // Legacy fixture IDs may be referenced by rows with foreign keys; defer checks until migration commits.
            db.execSQL("PRAGMA defer_foreign_keys=ON")
            val accountUid = "zx-scene-dummy-fixtures-v1"
            var accountId = db.rawQuery(
                "SELECT account_id FROM accounts WHERE client_uid=? LIMIT 1", arrayOf(accountUid)
            ).use { if (it.moveToFirst()) it.getLong(0) else 0L }
            if (accountId == 0L) {
                accountId = db.insertOrThrow("accounts", null, ContentValues().apply {
                    put("client_uid", accountUid)
                    putNull("guest_device_hash")
                    putNull("web_username")
                    putNull("password_salt")
                    putNull("password_hash")
                    put("created_at", System.currentTimeMillis())
                    put("last_login_at", 0L)
                    put("status", 0)
                })
            } else {
                val disabled = db.rawQuery(
                    "SELECT status, guest_device_hash, web_username, password_hash FROM accounts WHERE account_id=?",
                    arrayOf(accountId.toString())
                ).use { c -> c.moveToFirst() && c.getInt(0) == 0 && c.isNull(1) && c.isNull(2) && c.isNull(3) }
                check(disabled) { "场景展示账号安全状态异常，拒绝修改" }
            }
            // Reserve explicit, stable IDs for fixtures. Never take an ID belonging to a real player.
            fixtures.forEach { fixture ->
                val occupied = db.rawQuery(
                    "SELECT account_id, role_name FROM roles WHERE role_id=? LIMIT 1",
                    arrayOf(fixture.roleId.toString())
                ).use { c -> if (c.moveToFirst()) c.getLong(0) to c.getString(1) else null }
                check(occupied == null || (occupied.first == accountId && occupied.second == fixture.name)) {
                    "固定场景假人 ID ${fixture.roleId} 已被真实角色占用，拒绝覆盖"
                }
                val oldId = db.rawQuery(
                    "SELECT role_id FROM roles WHERE account_id=? AND server_id=? AND role_name=? LIMIT 1",
                    arrayOf(accountId.toString(), DEFAULT_SERVER_ID.toString(), fixture.name)
                ).use { if (it.moveToFirst()) it.getLong(0) else 0L }
                if (oldId > 0L && oldId != fixture.roleId) {
                    // Upgrade installations created before fixture IDs were fixed.
                    val tables = mutableListOf<String>()
                    db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'", null).use { cur ->
                        while (cur.moveToNext()) {
                            val table = cur.getString(0)
                            val hasRoleId = db.rawQuery("PRAGMA table_info(`$table`)", null).use { cols ->
                                var found = false
                                while (cols.moveToNext()) if (cols.getString(1) == "role_id") found = true
                                found
                            }
                            if (hasRoleId && table != "roles") tables += table
                        }
                    }
                    db.execSQL("UPDATE roles SET role_id=? WHERE role_id=? AND account_id=?", arrayOf(fixture.roleId, oldId, accountId))
                    tables.forEach { table ->
                        db.execSQL("UPDATE OR ABORT `$table` SET role_id=? WHERE role_id=?", arrayOf(fixture.roleId, oldId))
                    }
                }
            }
            val now = System.currentTimeMillis()
            fixtures.forEach { fixture ->
                var roleId = db.rawQuery(
                    "SELECT role_id FROM roles WHERE account_id=? AND server_id=? AND role_name=? LIMIT 1",
                    arrayOf(accountId.toString(), DEFAULT_SERVER_ID.toString(), fixture.name)
                ).use { if (it.moveToFirst()) it.getLong(0) else 0L }
                if (roleId == 0L) {
                    roleId = db.insertOrThrow("roles", null, ContentValues().apply {
                        put("role_id", fixture.roleId)
                        put("account_id", accountId); put("server_id", DEFAULT_SERVER_ID)
                        put("role_name", fixture.name); put("character_sn", 1); put("profession", 1001)
                        put("level", 145); put("face_id", 0); put("hair_id", 0); put("character_diy", "")
                        put("created_at", now); put("updated_at", now); put("last_login_at", 0L)
                    })
                    db.insertOrThrow("role_state", null, ContentValues().apply {
                        put("role_id", roleId); put("schema_version", 1); put("updated_at", now)
                    })
                } else {
                    val ownerOk = db.rawQuery(
                        "SELECT account_id, delete_over_time FROM roles WHERE role_id=?",
                        arrayOf(roleId.toString())
                    ).use { c -> c.moveToFirst() && c.getLong(0) == accountId && c.getLong(1) == 0L }
                    check(ownerOk) { "场景展示角色归属或状态异常" }
                    db.update("roles", ContentValues().apply { put("level", 145); put("updated_at", now) }, "role_id=?", arrayOf(roleId.toString()))
                }
                val existing = db.rawQuery(
                    "SELECT item_id,item_sn FROM role_equipment WHERE role_id=? AND slot_id=? LIMIT 1",
                    arrayOf(roleId.toString(), fixture.slot.toString())
                ).use { c -> if (c.moveToFirst()) c.getLong(0) to c.getInt(1) else null }
                val itemId = if (existing != null) {
                    check(existing.second == fixture.itemSn) { "场景展示装备槽位与预期不一致：${fixture.name}" }
                    existing.first
                } else {
                    val bagItem = db.rawQuery(
                        "SELECT item_id FROM role_inventory WHERE role_id=? AND item_sn=? AND bag_type=1 AND page_id=0 AND item_count=1 LIMIT 1",
                        arrayOf(roleId.toString(), fixture.itemSn.toString())
                    ).use { if (it.moveToFirst()) it.getLong(0) else null }
                    val id = bagItem ?: nextGlobalItemId(db)
                    if (bagItem != null) db.delete("role_inventory", "role_id=? AND item_id=?", arrayOf(roleId.toString(), id.toString()))
                    db.insertOrThrow("role_equipment", null, ContentValues().apply {
                        put("item_id", id); put("role_id", roleId); put("slot_id", fixture.slot)
                        put("item_sn", fixture.itemSn); put("quality", 0); put("refine_level", 0)
                        put("bag_type", 1); put("page_id", 0); put("updated_at", now)
                    })
                    id
                }
                val position = db.rawQuery("SELECT 1 FROM role_position WHERE role_id=? LIMIT 1", arrayOf(roleId.toString())).use { it.moveToFirst() }
                val posValues = ContentValues().apply {
                    put("scene_sn", 301); put("x", fixture.x); put("y", 51.3000488f); put("z", 1155.0f); put("updated_at", now)
                }
                if (position) db.update("role_position", posValues, "role_id=?", arrayOf(roleId.toString()))
                else { posValues.put("role_id", roleId); db.insertOrThrow("role_position", null, posValues) }

                if (fixture.blood.isNotEmpty()) {
                    val root = JSONObject()
                    val items = JSONObject()
                    val item = JSONObject()
                    val values = JSONArray()
                    fixture.blood.forEach { values.put(it.toDouble()) }
                    item.put("BloodRefine", values); items.put(itemId.toString(), item); root.put("Items", items)
                    db.insertWithOnConflict("role_data", null, ContentValues().apply {
                        put("role_id", roleId); put("data_key", "magic_weapon_blood_refine")
                        put("value", root.toString()); put("updated_at", now)
                    }, SQLiteDatabase.CONFLICT_REPLACE)
                }
            }
            db.setTransactionSuccessful()
            return fixtures.mapNotNull { fixture ->
                db.rawQuery(
                    "SELECT role_id FROM roles WHERE account_id=? AND server_id=? AND role_name=? LIMIT 1",
                    arrayOf(accountId.toString(), DEFAULT_SERVER_ID.toString(), fixture.name)
                ).use { if (it.moveToFirst()) findRoleById(db, it.getLong(0)) else null }
            }
        } finally {
            db.endTransaction()
        }
    }

    /** Returns only the disabled internal fixture roles placed in the requested scene. */
    fun listSceneDummyRoles(sceneSn: Int): List<Role> {
        if (sceneSn <= 0) return emptyList()
        val ids = readableDatabase.rawQuery(
            """SELECT r.role_id FROM roles r
               JOIN accounts a ON a.account_id=r.account_id
               JOIN role_position p ON p.role_id=r.role_id
               WHERE a.client_uid='zx-scene-dummy-fixtures-v1' AND a.status=0
                 AND a.guest_device_hash IS NULL AND a.web_username IS NULL
                 AND r.delete_over_time=0 AND p.scene_sn=?
               ORDER BY r.role_id""",
            arrayOf(sceneSn.toString())
        ).use { c -> buildList { while (c.moveToNext()) add(c.getLong(0)) } }
        return ids.mapNotNull(::findRoleById)
    }

    fun findOrCreateGuestAccount(deviceIdentity: String): Account {
        require(deviceIdentity.isNotBlank() && deviceIdentity.length <= 256) { "设备身份无效" }
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(deviceIdentity.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val db = writableDatabase
        db.beginTransaction()
        try {
            val existing = db.rawQuery(
                "SELECT account_id, client_uid, status FROM accounts WHERE guest_device_hash = ? LIMIT 1",
                arrayOf(digest)
            ).use { cursor ->
                if (!cursor.moveToFirst()) null
                else Triple(cursor.getLong(0), cursor.getString(1), cursor.getInt(2))
            }
            if (existing != null) {
                check(existing.third == 1) { "设备测试账号已停用" }
                db.setTransactionSuccessful()
                return Account(existing.first, existing.second)
            }

            val random = java.security.SecureRandom()
            var uid: String? = null
            repeat(128) {
                if (uid != null) return@repeat
                val candidate = (100000 + random.nextInt(900000)).toString()
                val occupied = db.rawQuery(
                    "SELECT 1 FROM accounts WHERE client_uid = ? LIMIT 1", arrayOf(candidate)
                ).use { it.moveToFirst() }
                if (!occupied) uid = candidate
            }
            val assignedUid = uid ?: throw IllegalStateException("暂时无法分配测试 UID")
            val now = System.currentTimeMillis()
            val values = ContentValues().apply {
                put("client_uid", assignedUid)
                put("guest_device_hash", digest)
                put("created_at", now)
                put("last_login_at", now)
                put("status", 1)
            }
            val accountId = db.insertOrThrow("accounts", null, values)
            db.setTransactionSuccessful()
            return Account(accountId, assignedUid)
        } finally {
            db.endTransaction()
        }
    }

    fun listRoles(accountId: Long, serverId: Int = DEFAULT_SERVER_ID): List<Role> {
        val result = ArrayList<Role>()
        readableDatabase.rawQuery(
            """SELECT role_id, account_id, server_id, role_name, character_sn, profession, level, face_id, hair_id, character_diy, last_login_at, delete_over_time
               FROM roles WHERE account_id = ? AND server_id = ? ORDER BY role_id""",
            arrayOf(accountId.toString(), serverId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += Role(
                    cursor.getLong(0), cursor.getLong(1), cursor.getInt(2),
                    cursor.getString(3), cursor.getInt(4), cursor.getInt(5), cursor.getInt(6),
                    cursor.getInt(7), cursor.getInt(8), cursor.getString(9), cursor.getLong(10), cursor.getLong(11)
                )
            }
        }
        return result
    }

    /**
     * Compatibility bootstrap for the existing one-role protocol stub.
     * It creates one default role per account/server, then always reads it
     * back from SQLite so IDs remain stable across process restarts.
     */
    fun ensureDefaultRole(accountId: Long, serverId: Int = DEFAULT_SERVER_ID): Role {
        val now = System.currentTimeMillis()
        val db = writableDatabase
        db.beginTransaction()
        try {
            val existing = findRoleByName(db, accountId, serverId, DEFAULT_ROLE_NAME)
            if (existing != null) {
                val refreshed = findRoleById(db, existing.id) ?: existing
                db.setTransactionSuccessful()
                return refreshed
            }
            val values = ContentValues().apply {
                put("account_id", accountId)
                put("server_id", serverId)
                put("role_name", DEFAULT_ROLE_NAME)
                put("character_sn", DEFAULT_ROLE_SN)
                put("profession", DEFAULT_PROFESSION)
                put("level", 1)
                put("created_at", now)
                put("updated_at", now)
                put("last_login_at", now)
            }
            val id = db.insertOrThrow("roles", null, values)
            db.insertOrThrow("role_state", null, ContentValues().apply {
                put("role_id", id)
                put("schema_version", 1)
                put("updated_at", now)
            })
            val role = findRoleById(db, id) ?: error("角色创建后无法读取")
            db.setTransactionSuccessful()
            return role
        } finally {
            db.endTransaction()
        }
    }

    fun findOwnedRole(accountId: Long, roleId: Long, serverId: Int = DEFAULT_SERVER_ID): Role? =
        readableDatabase.rawQuery(
            """SELECT role_id, account_id, server_id, role_name, character_sn, profession, level, face_id, hair_id, character_diy, last_login_at, delete_over_time
               FROM roles WHERE role_id = ? AND account_id = ? AND server_id = ? LIMIT 1""",
            arrayOf(roleId.toString(), accountId.toString(), serverId.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) null else Role(
                cursor.getLong(0), cursor.getLong(1), cursor.getInt(2),
                cursor.getString(3), cursor.getInt(4), cursor.getInt(5), cursor.getInt(6),
                cursor.getInt(7), cursor.getInt(8), cursor.getString(9), cursor.getLong(10), cursor.getLong(11)
            )
        }

    /** Creates a client-requested character and commits it before reporting success. */
    fun createRole(
        accountId: Long,
        name: String,
        characterSn: Int,
        profession: Int,
        faceId: Int,
        hairId: Int,
        characterDiy: String
    ): Role? {
        // C# RoleDb.Create stores the supplied name verbatim and does not impose
        // additional name/CharacterSn validation at this layer.
        val safeName = name
        if (profession != characterSn) return null
        val now = System.currentTimeMillis()
        val db = writableDatabase
        db.beginTransaction()
        try {
            // Original C# RoleDb.NameExists checks the name globally, not per account/server.
            val duplicate = db.rawQuery(
                "SELECT 1 FROM roles WHERE role_name = ? LIMIT 1",
                arrayOf(safeName)
            ).use { it.moveToFirst() }
            if (duplicate) return null
            val values = ContentValues().apply {
                put("account_id", accountId)
                put("server_id", DEFAULT_SERVER_ID)
                put("role_name", safeName)
                put("character_sn", characterSn)
                put("profession", profession)
                put("level", 1)
                put("face_id", faceId)
                put("hair_id", hairId)
                put("character_diy", characterDiy)
                put("created_at", now)
                put("updated_at", now)
                put("last_login_at", now)
            }
            val id = db.insertOrThrow("roles", null, values)
            db.insertOrThrow("role_state", null, ContentValues().apply {
                put("role_id", id)
                put("schema_version", 1)
                put("updated_at", now)
            })
            val role = findRoleById(db, id) ?: error("角色创建后无法读取")
            db.setTransactionSuccessful()
            return role
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /** Starts the seven-day deletion grace period only for a role owned by this account. */
    fun markRoleDelete(accountId: Long, roleId: Long, overTime: Long): Boolean {
        val values = ContentValues().apply {
            put("delete_over_time", overTime)
            put("updated_at", System.currentTimeMillis())
        }
        return writableDatabase.update(
            "roles", values,
            "role_id = ? AND account_id = ? AND server_id = ? AND level >= 1 AND delete_over_time <= 0",
            arrayOf(roleId.toString(), accountId.toString(), DEFAULT_SERVER_ID.toString())
        ) == 1
    }

    /** Cancels a pending deletion for a role owned by this account. */
    fun cancelRoleDelete(accountId: Long, roleId: Long): Boolean {
        val values = ContentValues().apply {
            put("delete_over_time", 0)
            put("updated_at", System.currentTimeMillis())
        }
        return writableDatabase.update(
            "roles", values,
            "role_id = ? AND account_id = ? AND server_id = ? AND delete_over_time > 0",
            arrayOf(roleId.toString(), accountId.toString(), DEFAULT_SERVER_ID.toString())
        ) == 1
    }

    /** Permanently purges expired deletions; foreign keys cascade role state and inventory. */
    fun purgeExpiredDeletes(nowMs: Long): Int = writableDatabase.delete(
        "roles", "delete_over_time > 0 AND delete_over_time <= ?", arrayOf(nowMs.toString())
    )


    /** Creates the source-compatible CDK table if it is not present. */
    fun initGiftCodeTable() {
        writableDatabase.execSQL(
            """CREATE TABLE IF NOT EXISTS giftcodes (
                card TEXT PRIMARY KEY,
                created_at INTEGER NOT NULL,
                expire_at INTEGER NOT NULL,
                disabled INTEGER NOT NULL DEFAULT 0,
                used_by INTEGER NOT NULL DEFAULT 0,
                used_at INTEGER NOT NULL DEFAULT 0,
                note TEXT NOT NULL DEFAULT ''
            )"""
        )
    }

    /** Generates 1..500 ZX-prefixed codes, each valid for 1..365 days. */
    fun generateGiftCodes(count: Int, days: Int, note: String): List<GiftCode> {
        val made = ArrayList<GiftCode>()
        val now = System.currentTimeMillis()
        val expireAt = now + days.coerceIn(1, 365) * 86_400_000L
        val db = writableDatabase
        for (i in 0 until count.coerceIn(1, 500)) {
            try {
                val card = "ZX" + java.util.UUID.randomUUID().toString()
                    .replace("-", "").take(12).uppercase(java.util.Locale.ROOT)
                val values = ContentValues().apply {
                    put("card", card)
                    put("created_at", now)
                    put("expire_at", expireAt)
                    put("disabled", 0)
                    put("used_by", 0L)
                    put("used_at", 0L)
                    put("note", note)
                }
                db.insertOrThrow("giftcodes", null, values)
                made += GiftCode(card, now, expireAt, false, 0L, 0L, note)
            } catch (_: Exception) {
                // Source RoleDb.GcGenerate returns any rows generated before a failure.
                break
            }
        }
        return made
    }

    fun listGiftCodes(limit: Int): List<GiftCode> {
        val result = ArrayList<GiftCode>()
        readableDatabase.rawQuery(
            """SELECT card, created_at, expire_at, disabled, used_by, used_at, note
               FROM giftcodes ORDER BY created_at DESC LIMIT ?""",
            arrayOf(limit.coerceIn(1, 500).toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += GiftCode(
                    cursor.getString(0),
                    cursor.getLong(1),
                    cursor.getLong(2),
                    cursor.getLong(3) != 0L,
                    cursor.getLong(4),
                    cursor.getLong(5),
                    cursor.getString(6)
                )
            }
        }
        return result
    }

    fun disableGiftCode(card: String): Boolean {
        val values = ContentValues().apply { put("disabled", 1) }
        return writableDatabase.update("giftcodes", values, "card = ?", arrayOf(card)) > 0
    }

    /** One-time redemption marker; an empty string is success, matching RoleDb.GcRedeem. */
    fun redeemGiftCode(card: String, roleId: Long): String {
        val row = readableDatabase.rawQuery(
            "SELECT expire_at, disabled, used_by FROM giftcodes WHERE card = ?",
            arrayOf(card)
        ).use { cursor ->
            if (!cursor.moveToFirst()) return "卡号不存在"
            Triple(cursor.getLong(0), cursor.getLong(1), cursor.getLong(2))
        }
        if (row.second != 0L) return "卡号已禁用"
        if (row.third != 0L) return "卡号已被使用"
        if (row.first > 0L && row.first < System.currentTimeMillis()) return "卡号已过期"

        val values = ContentValues().apply {
            put("used_by", roleId)
            put("used_at", System.currentTimeMillis())
        }
        return if (writableDatabase.update(
                "giftcodes", values, "card = ? AND used_by = 0", arrayOf(card)
            ) > 0
        ) "" else "卡号已被使用"
    }

    fun markRoleLogin(roleId: Long) {
        val now = System.currentTimeMillis()
        writableDatabase.execSQL(
            "UPDATE roles SET last_login_at = ?, updated_at = ? WHERE role_id = ?",
            arrayOf(now, now, roleId)
        )
    }
    /**
     * Atomic port of Shop.cs::HandleShopBuy: charge currency, grant the configured item,
     * and increment the per-role goods purchase count in one SQLite transaction.
     * Result codes match SCShopBuy: 0 success, 1 invalid goods/count, 2 insufficient funds,
     * 3 purchase/stack limit, 4 level requirement (checked by the protocol handler).
     */
    fun purchaseShopGoods(
        roleId: Long, goodsSn: Int, count: Int, currencyKey: Int, unitPrice: Int,
        itemSn: Int, itemCount: Int, overlap: Int, itemQuality: Int, biggestNumber: Int
    ): ShopPurchaseResult {
        if (roleId <= 0L || goodsSn <= 0 || count !in 1..999 || currencyKey <= 0 ||
            unitPrice < 0 || itemSn <= 0 || itemCount <= 0 || overlap <= 0 || biggestNumber < 0) {
            return ShopPurchaseResult(1)
        }
        if (isClientMagicTreasure(itemSn) && (count != 1 || itemCount != 1)) {
            return ShopPurchaseResult(1)
        }
        val cost = runCatching { Math.multiplyExact(unitPrice.toLong(), count.toLong()) }.getOrNull()
            ?: return ShopPurchaseResult(1)
        val db = writableDatabase
        db.beginTransaction()
        try {
            val balance = db.rawQuery(
                "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
                arrayOf(roleId.toString(), currencyKey.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }
            val bought = db.rawQuery(
                "SELECT bought FROM role_shop_limit WHERE role_id = ? AND goods_sn = ? LIMIT 1",
                arrayOf(roleId.toString(), goodsSn.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else 0 }
            if (bought < 0 || bought.toLong() + count.toLong() > Int.MAX_VALUE.toLong() ||
                (biggestNumber > 0 && bought.toLong() + count.toLong() > biggestNumber.toLong())) {
                return ShopPurchaseResult(3, currencyKey, balance, boughtCount = bought)
            }
            val existing = if (isClientMagicTreasure(itemSn)) null else db.rawQuery(
                "SELECT item_id, item_count FROM role_inventory WHERE role_id = ? AND bag_type = 1 AND page_id = 0 AND item_sn = ? LIMIT 1",
                arrayOf(roleId.toString(), itemSn.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) to cursor.getInt(1) else null }
            val have = existing?.second ?: 0
            if (have.toLong() + itemCount.toLong() > overlap.toLong()) {
                return ShopPurchaseResult(3, currencyKey, balance, boughtCount = bought)
            }
            if (balance < cost) return ShopPurchaseResult(2, currencyKey, balance, boughtCount = bought)

            val now = System.currentTimeMillis()
            db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                put("role_id", roleId)
                put("currency_key", currencyKey)
                put("amount", balance - cost)
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)

            val inventoryChange = if (isClientMagicTreasure(itemSn)) {
                insertUniqueMagicWeaponItems(db, roleId, itemSn, 1, itemQuality, 1, 0, now).single()
            } else if (existing != null) {
                val nextCount = have + itemCount
                db.update("role_inventory", ContentValues().apply {
                    put("item_count", nextCount)
                    put("quality", itemQuality)
                    put("updated_at", now)
                }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), existing.first.toString()))
                InventoryChange(
                    InventoryItem(existing.first, itemSn, nextCount, 1, 0, itemQuality), isNew = false
                )
            } else {
                val nextId = nextGlobalItemId(db)
                db.insertOrThrow("role_inventory", null, ContentValues().apply {
                    put("item_id", nextId)
                    put("role_id", roleId)
                    put("bag_type", 1)
                    put("page_id", 0)
                    put("item_sn", itemSn)
                    put("item_count", itemCount)
                    put("quality", itemQuality)
                    put("updated_at", now)
                })
                InventoryChange(InventoryItem(nextId, itemSn, itemCount, 1, 0, itemQuality), isNew = true)
            }
            val nextBought = bought + count
            db.insertWithOnConflict("role_shop_limit", null, ContentValues().apply {
                put("role_id", roleId)
                put("goods_sn", goodsSn)
                put("bought", nextBought)
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return ShopPurchaseResult(0, currencyKey, balance - cost, inventoryChange, nextBought)
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return ShopPurchaseResult(1)
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Remove malformed rows from the learned-wrapper table before it is used as a
     * compare-and-swap snapshot. A zero/negative level is not a learned skill.
     */
    fun removeInvalidMagicLevels(roleId: Long): Int {
        if (roleId <= 0L) return 0
        return writableDatabase.delete(
            "role_magic",
            "role_id = ? AND (magic_sn <= 0 OR level <= 0)",
            arrayOf(roleId.toString())
        )
    }

    /** C# RoleDb.LoadMagic parity: preserve the exact learned-skill map, including absent keys. */
    fun listMagicLevels(roleId: Long): Map<Int, Int> =
        readableDatabase.rawQuery(
            "SELECT magic_sn, level FROM role_magic WHERE role_id = ?",
            arrayOf(roleId.toString())
        ).use { cursor ->
            buildMap {
                while (cursor.moveToNext()) put(cursor.getInt(0), cursor.getInt(1))
            }
        }

    /** True only when the role has an explicit learned-skill row; getMagicLevel's default is presentation-only. */
    fun hasMagicLevel(roleId: Long, magicSn: Int): Boolean {
        if (roleId <= 0L || magicSn <= 0) return false
        return readableDatabase.rawQuery(
            "SELECT 1 FROM role_magic WHERE role_id = ? AND magic_sn = ? LIMIT 1",
            arrayOf(roleId.toString(), magicSn.toString())
        ).use { it.moveToFirst() }
    }

    fun getMagicLevel(roleId: Long, magicSn: Int): Int = readableDatabase.rawQuery(
        "SELECT level FROM role_magic WHERE role_id = ? AND magic_sn = ? LIMIT 1",
        arrayOf(roleId.toString(), magicSn.toString())
    ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else 1 }

    /** Client learned-wrapper AdditionLevels, keyed by the original skillId. */
    fun listMagicAdditionLevels(roleId: Long): Map<Int, Int> =
        readableDatabase.rawQuery(
            "SELECT skill_id, addition_level FROM role_magic_addition WHERE role_id = ?",
            arrayOf(roleId.toString())
        ).use { cursor ->
            buildMap {
                while (cursor.moveToNext()) put(cursor.getInt(0), cursor.getInt(1))
            }
        }

    fun getMagicAdditionLevel(roleId: Long, skillId: Int): Int? {
        if (roleId <= 0L || skillId <= 0) return null
        return readableDatabase.rawQuery(
            "SELECT addition_level FROM role_magic_addition WHERE role_id = ? AND skill_id = ? LIMIT 1",
            arrayOf(roleId.toString(), skillId.toString())
        ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else null }
    }

    fun replaceMagicAdditionLevels(roleId: Long, values: Map<Int, Int>): Boolean {
        if (roleId <= 0L || values.any { (skillId, level) -> skillId <= 0 || level < 0 }) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("role_magic_addition", "role_id = ?", arrayOf(roleId.toString()))
            val now = System.currentTimeMillis()
            values.forEach { (skillId, level) ->
                db.insertOrThrow("role_magic_addition", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("skill_id", skillId)
                    put("addition_level", level)
                    put("updated_at", now)
                })
            }
            db.setTransactionSuccessful()
            return true
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Compare-and-swap both client learned-wrapper maps in one SQLite transaction.
     * This is the persistence boundary required by the 32942/32943 learning flow:
     * a stale request cannot partially update skill levels or AdditionLevels.
     */
    fun tryReplaceMagicLearningState(
        roleId: Long,
        expectedMagicLevels: Map<Int, Int>,
        nextMagicLevels: Map<Int, Int>,
        expectedAdditionLevels: Map<Int, Int>,
        nextAdditionLevels: Map<Int, Int>
    ): Boolean {
        if (roleId <= 0L ||
            expectedMagicLevels.any { (sn, level) -> sn <= 0 || level <= 0 } ||
            nextMagicLevels.any { (sn, level) -> sn <= 0 || level <= 0 } ||
            expectedAdditionLevels.any { (skillId, level) -> skillId <= 0 || level < 0 } ||
            nextAdditionLevels.any { (skillId, level) -> skillId <= 0 || level < 0 }) return false

        val db = writableDatabase
        db.beginTransaction()
        try {
            fun readMap(table: String, keyColumn: String, valueColumn: String): Map<Int, Int> =
                db.rawQuery(
                    "SELECT $keyColumn, $valueColumn FROM $table WHERE role_id = ?",
                    arrayOf(roleId.toString())
                ).use { cursor ->
                    buildMap {
                        while (cursor.moveToNext()) put(cursor.getInt(0), cursor.getInt(1))
                    }
                }

            if (readMap("role_magic", "magic_sn", "level") != expectedMagicLevels ||
                readMap("role_magic_addition", "skill_id", "addition_level") != expectedAdditionLevels) {
                return false
            }

            val now = System.currentTimeMillis()
            // Apply only the changed keys. In particular, untouched treasure-skill rows
            // must not be deleted/reinserted or have their timestamps rewritten.
            (expectedMagicLevels.keys - nextMagicLevels.keys).forEach { sn ->
                db.delete(
                    "role_magic",
                    "role_id = ? AND magic_sn = ?",
                    arrayOf(roleId.toString(), sn.toString())
                )
            }
            nextMagicLevels.forEach { (sn, level) ->
                if (expectedMagicLevels[sn] == level) return@forEach
                if (expectedMagicLevels.containsKey(sn)) {
                    db.update(
                        "role_magic",
                        ContentValues().apply {
                            put("level", level)
                            put("updated_at", now)
                        },
                        "role_id = ? AND magic_sn = ?",
                        arrayOf(roleId.toString(), sn.toString())
                    )
                } else {
                    db.insertOrThrow("role_magic", null, ContentValues().apply {
                        put("role_id", roleId)
                        put("magic_sn", sn)
                        put("level", level)
                        put("updated_at", now)
                    })
                }
            }
            (expectedAdditionLevels.keys - nextAdditionLevels.keys).forEach { skillId ->
                db.delete(
                    "role_magic_addition",
                    "role_id = ? AND skill_id = ?",
                    arrayOf(roleId.toString(), skillId.toString())
                )
            }
            nextAdditionLevels.forEach { (skillId, level) ->
                if (expectedAdditionLevels[skillId] == level) return@forEach
                if (expectedAdditionLevels.containsKey(skillId)) {
                    db.update(
                        "role_magic_addition",
                        ContentValues().apply {
                            put("addition_level", level)
                            put("updated_at", now)
                        },
                        "role_id = ? AND skill_id = ?",
                        arrayOf(roleId.toString(), skillId.toString())
                    )
                } else {
                    db.insertOrThrow("role_magic_addition", null, ContentValues().apply {
                        put("role_id", roleId)
                        put("skill_id", skillId)
                        put("addition_level", level)
                        put("updated_at", now)
                    })
                }
            }
            db.setTransactionSuccessful()
            return true
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    fun setMagicLevel(roleId: Long, magicSn: Int, level: Int): Boolean {
        if (roleId <= 0L || magicSn <= 0 || level <= 0) return false
        return writableDatabase.insertWithOnConflict(
            "role_magic", null, ContentValues().apply {
                put("role_id", roleId)
                put("magic_sn", magicSn)
                put("level", level)
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE
        ) != -1L
    }

    /**
     * Atomically charges all configured currencies and advances one magic level.
     * The expected-level check prevents duplicate/out-of-order upgrade requests.
     * A false result means no currency or level data was changed.
     */
    fun tryUpgradeMagic(
        roleId: Long,
        magicSn: Int,
        expectedLevel: Int,
        costs: Map<Int, Long>
    ): Boolean {
        if (roleId <= 0L || magicSn <= 0 || expectedLevel <= 0 ||
            costs.any { (key, amount) -> key <= 0 || amount < 0L }) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val currentLevel = db.rawQuery(
                "SELECT level FROM role_magic WHERE role_id = ? AND magic_sn = ? LIMIT 1",
                arrayOf(roleId.toString(), magicSn.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else null }
            // Never create a learned skill as a side effect of a level-up request.
            if (currentLevel == null || currentLevel != expectedLevel) return false

            for ((currencyKey, amount) in costs) {
                val balance = db.rawQuery(
                    "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
                    arrayOf(roleId.toString(), currencyKey.toString())
                ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }
                if (balance < amount) return false
            }

            val now = System.currentTimeMillis()
            for ((currencyKey, amount) in costs) {
                if (amount == 0L) continue
                val balance = db.rawQuery(
                    "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
                    arrayOf(roleId.toString(), currencyKey.toString())
                ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }
                db.insertWithOnConflict(
                    "role_currency", null, ContentValues().apply {
                        put("role_id", roleId)
                        put("currency_key", currencyKey)
                        put("amount", balance - amount)
                        put("updated_at", now)
                    }, SQLiteDatabase.CONFLICT_REPLACE
                )
            }
            db.insertWithOnConflict(
                "role_magic", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("magic_sn", magicSn)
                    put("level", expectedLevel + 1)
                    put("updated_at", now)
                }, SQLiteDatabase.CONFLICT_REPLACE
            )
            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
        }
    }

    data class FashionDataActivationResult(val activeFashionData: List<Int>, val inventoryChanges: List<InventoryChange>)

    /** Atomically unlocks one FashionData item and consumes its selected original-client material. */
    internal fun activateFashionData(roleId: Long, fashionSn: Int, cost: FashionSuitCatalog.Cost): FashionDataActivationResult? {
        if (roleId <= 0L || fashionSn <= 0 || cost.itemSn <= 0 || cost.count <= 0) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id=? AND data_key='fashion_state' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val state = if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val active = state.optJSONArray("ActiveFashionData") ?: JSONArray()
            val unlocked = (0 until active.length()).map { active.optInt(it) }.toMutableSet()
            if (fashionSn in unlocked) return null

            val rows = mutableListOf<InventoryItem>()
            db.rawQuery(
                "SELECT item_id,item_sn,item_count,bag_type,page_id,quality FROM role_inventory WHERE role_id=? AND item_sn=? ORDER BY item_id",
                arrayOf(roleId.toString(), cost.itemSn.toString())
            ).use { cursor ->
                while (cursor.moveToNext()) rows += InventoryItem(
                    cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                    cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                )
            }
            if (rows.sumOf { it.count.toLong() } < cost.count.toLong()) return null

            var remaining = cost.count
            val changes = mutableListOf<InventoryChange>()
            for (item in rows) {
                if (remaining <= 0) break
                val consumed = minOf(remaining, item.count)
                val next = item.count - consumed
                if (next == 0) {
                    db.delete("role_inventory", "role_id=? AND item_id=?",
                        arrayOf(roleId.toString(), item.itemId.toString()))
                } else {
                    db.update("role_inventory", ContentValues().apply {
                        put("item_count", next)
                        put("updated_at", System.currentTimeMillis())
                    }, "role_id=? AND item_id=?", arrayOf(roleId.toString(), item.itemId.toString()))
                }
                changes += InventoryChange(item.copy(count=next), false, next == 0)
                remaining -= consumed
            }
            unlocked += fashionSn
            val nextActive = JSONArray()
            unlocked.sorted().forEach { nextActive.put(it) }
            state.put("ActiveFashionData", nextActive)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", "fashion_state")
                put("value", state.toString())
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return FashionDataActivationResult(unlocked.sorted(), changes)
        } catch (_: Exception) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /** Atomically consumes the selected original-client fashion material and persists the unlocked suit. */
    internal fun activateFashion(roleId: Long, fashionSn: Int, cost: FashionSuitCatalog.Cost): FashionActivationResult? {
        if (roleId <= 0L || fashionSn <= 0 || cost.itemSn <= 0 || cost.count <= 0) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val rawState = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id=? AND data_key='fashion_state' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val state = if (rawState.isNullOrBlank()) JSONObject() else JSONObject(rawState)
            val active = state.optJSONArray("ActiveFashionSuit") ?: JSONArray()
            val unlocked = (0 until active.length()).map { active.optInt(it) }.toMutableSet()
            if (fashionSn in unlocked) return null

            val rows = mutableListOf<InventoryItem>()
            db.rawQuery(
                "SELECT item_id,item_sn,item_count,bag_type,page_id,quality FROM role_inventory WHERE role_id=? AND item_sn=? ORDER BY item_id",
                arrayOf(roleId.toString(), cost.itemSn.toString())
            ).use { cursor ->
                while (cursor.moveToNext()) rows += InventoryItem(
                    cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                    cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                )
            }
            if (rows.sumOf { it.count.toLong() } < cost.count.toLong()) return null

            var remaining = cost.count
            val changes = mutableListOf<InventoryChange>()
            for (item in rows) {
                if (remaining <= 0) break
                val consumed = minOf(remaining, item.count)
                val next = item.count - consumed
                if (next == 0) {
                    db.delete("role_inventory", "role_id=? AND item_id=?",
                        arrayOf(roleId.toString(), item.itemId.toString()))
                } else {
                    db.update("role_inventory", ContentValues().apply {
                        put("item_count", next)
                        put("updated_at", System.currentTimeMillis())
                    }, "role_id=? AND item_id=?", arrayOf(roleId.toString(), item.itemId.toString()))
                }
                changes += InventoryChange(item.copy(count=next), false, next == 0)
                remaining -= consumed
            }
            unlocked += fashionSn
            val nextActive = JSONArray()
            unlocked.sorted().forEach { nextActive.put(it) }
            state.put("ActiveFashionSuit", nextActive)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", "fashion_state")
                put("value", state.toString())
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return FashionActivationResult(fashionSn, unlocked.sorted(), changes)
        } catch (_: Exception) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Stores domain-specific role state as JSON, matching the reference server's
     * role_data(role_id, key, value) contract. Callers own JSON schema/versioning.
     */
    /**
     * C# EquipGrow 37408 parity. Material, currency, equipment refine level and
     * equip_grow history are committed in one SQLite transaction.
     * successRoll is supplied by the protocol layer so tests can cover both outcomes.
     */
    /** 37411: atomically consumes a gem and currency; a failed roll still consumes both. */
    internal fun inlayEquipmentGem(roleId: Long, itemId: Long, position: Int, gemSn: Int,
        config: EquipmentSlotDef, successRoll: Boolean): EquipmentGemInlayResult? {
        if (roleId <= 0L || itemId <= 0L || position <= 0 || gemSn <= 0 ||
            config.level <= 0 || config.currencyKey <= 0 || config.currencyAmount <= 0L) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val owned = db.rawQuery(
                "SELECT 1 FROM role_equipment WHERE role_id=? AND item_id=? UNION ALL SELECT 1 FROM role_inventory WHERE role_id=? AND item_id=? AND item_count=1 LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString(), roleId.toString(), itemId.toString())
            ).use { it.moveToFirst() }
            if (!owned) return null
            val raw = db.rawQuery("SELECT value FROM role_data WHERE role_id=? AND data_key='equip_grow' LIMIT 1",
                arrayOf(roleId.toString())).use { if (it.moveToFirst()) it.getString(0) else null }
            val root = if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val key = if (root.has("Slots")) "Slots" else if (root.has("slots")) "slots" else "Slots"
            val slots = root.optJSONObject(key) ?: JSONObject()
            val entry = slots.optJSONObject(position.toString()) ?: JSONObject()
            val gems = entry.optJSONArray("Gems") ?: entry.optJSONArray("gems") ?: JSONArray()
            if (gems.length() + 1 != config.level || (config.slotSn != position && config.slotSn != 0)) return null
            val balance = db.rawQuery("SELECT amount FROM role_currency WHERE role_id=? AND currency_key=? LIMIT 1",
                arrayOf(roleId.toString(), config.currencyKey.toString())).use { if (it.moveToFirst()) it.getLong(0) else 0L }
            val rows = mutableListOf<InventoryItem>()
            db.rawQuery("SELECT item_id,item_sn,item_count,bag_type,page_id,quality FROM role_inventory WHERE role_id=? AND item_sn=? ORDER BY item_id",
                arrayOf(roleId.toString(), gemSn.toString())).use { c ->
                while (c.moveToNext()) rows += InventoryItem(c.getLong(0),c.getInt(1),c.getInt(2),c.getInt(3),c.getInt(4),c.getInt(5))
            }
            val source = rows.firstOrNull { it.count > 0 }
            if (balance < config.currencyAmount || source == null) {
                db.setTransactionSuccessful()
                return EquipmentGemInlayResult(false,false,position,gemSn,emptyList(),config.currencyKey,balance)
            }
            val remain = source.count - 1
            if (remain == 0) db.delete("role_inventory","role_id=? AND item_id=?",arrayOf(roleId.toString(),source.itemId.toString()))
            else db.update("role_inventory",ContentValues().apply { put("item_count",remain); put("updated_at",System.currentTimeMillis()) },
                "role_id=? AND item_id=?",arrayOf(roleId.toString(),source.itemId.toString()))
            val nextBalance = balance - config.currencyAmount
            db.insertWithOnConflict("role_currency",null,ContentValues().apply {
                put("role_id",roleId); put("currency_key",config.currencyKey); put("amount",nextBalance); put("updated_at",System.currentTimeMillis())
            },SQLiteDatabase.CONFLICT_REPLACE)
            if (successRoll) {
                gems.put(gemSn); entry.put("Gems",gems)
                if (!entry.has("Refine") && entry.has("refine")) entry.put("Refine",entry.getInt("refine"))
                if (!entry.has("History") && entry.has("history")) entry.put("History",entry.getJSONArray("history"))
                slots.put(position.toString(),entry); root.put(key,slots)
                db.insertWithOnConflict("role_data",null,ContentValues().apply {
                    put("role_id",roleId); put("data_key","equip_grow"); put("value",root.toString()); put("updated_at",System.currentTimeMillis())
                },SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
            return EquipmentGemInlayResult(true,successRoll,position,gemSn,
                listOf(InventoryChange(source.copy(count=remain),false,remain==0)),config.currencyKey,nextBalance)
        } catch (_: Exception) { return null } finally { db.endTransaction() }
    }

    /** 37413: consumes the configured tool, removes the selected gem and returns it in one transaction. */
    internal fun removeEquipmentGem(roleId: Long, itemId: Long, position: Int, gemIndex: Int,
        removalItemSn: Int, removalCount: Int, returnedOverlap: Int, returnedQuality: Int): EquipmentGemRemovalResult? {
        if (roleId <= 0L || itemId <= 0L || position <= 0 || gemIndex < 0 ||
            removalItemSn <= 0 || removalCount <= 0 || returnedOverlap <= 0) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val owned = db.rawQuery(
                "SELECT 1 FROM role_equipment WHERE role_id=? AND item_id=? UNION ALL SELECT 1 FROM role_inventory WHERE role_id=? AND item_id=? AND item_count=1 LIMIT 1",
                arrayOf(roleId.toString(),itemId.toString(),roleId.toString(),itemId.toString())).use { it.moveToFirst() }
            if (!owned) return null
            val raw = db.rawQuery("SELECT value FROM role_data WHERE role_id=? AND data_key='equip_grow' LIMIT 1",
                arrayOf(roleId.toString())).use { if (it.moveToFirst()) it.getString(0) else null } ?: return null
            val root = JSONObject(raw)
            val key = if (root.has("Slots")) "Slots" else if (root.has("slots")) "slots" else return null
            val slots = root.optJSONObject(key) ?: return null
            val entry = slots.optJSONObject(position.toString()) ?: return null
            val gems = entry.optJSONArray("Gems") ?: entry.optJSONArray("gems") ?: return null
            if (gemIndex !in 0 until gems.length()) return null
            val removalRows = mutableListOf<InventoryItem>()
            db.rawQuery("SELECT item_id,item_sn,item_count,bag_type,page_id,quality FROM role_inventory WHERE role_id=? AND item_sn=? ORDER BY item_id",
                arrayOf(roleId.toString(),removalItemSn.toString())).use { c ->
                while (c.moveToNext()) removalRows += InventoryItem(c.getLong(0),c.getInt(1),c.getInt(2),c.getInt(3),c.getInt(4),c.getInt(5))
            }
            if (removalRows.sumOf { it.count.toLong() } < removalCount.toLong()) return null
            val gemSn = gems.getInt(gemIndex)
            if (gemSn <= 0) return null
            val changes = mutableListOf<InventoryChange>()
            var left = removalCount
            removalRows.forEach { item ->
                if (left <= 0) return@forEach
                val used = minOf(left,item.count); val remain = item.count-used
                if (remain == 0) db.delete("role_inventory","role_id=? AND item_id=?",arrayOf(roleId.toString(),item.itemId.toString()))
                else db.update("role_inventory",ContentValues().apply { put("item_count",remain); put("updated_at",System.currentTimeMillis()) },
                    "role_id=? AND item_id=?",arrayOf(roleId.toString(),item.itemId.toString()))
                changes += InventoryChange(item.copy(count=remain),false,remain==0); left -= used
            }
            gems.remove(gemIndex); entry.put("Gems",gems); slots.put(position.toString(),entry); root.put(key,slots)
            db.insertWithOnConflict("role_data",null,ContentValues().apply {
                put("role_id",roleId); put("data_key","equip_grow"); put("value",root.toString()); put("updated_at",System.currentTimeMillis())
            },SQLiteDatabase.CONFLICT_REPLACE)
            var remaining = 1
            val stacks = db.rawQuery("SELECT item_id,item_count FROM role_inventory WHERE role_id=? AND bag_type=1 AND page_id=0 AND item_sn=? AND quality=? ORDER BY item_id",
                arrayOf(roleId.toString(),gemSn.toString(),returnedQuality.toString())).use { c ->
                buildList { while(c.moveToNext()) add(c.getLong(0) to c.getInt(1)) }
            }
            val now = System.currentTimeMillis()
            stacks.forEach { (id,count) ->
                if (remaining <= 0) return@forEach
                val add = minOf(remaining,(returnedOverlap-count).coerceAtLeast(0))
                if (add > 0) {
                    val next = count+add
                    db.update("role_inventory",ContentValues().apply { put("item_count",next); put("updated_at",now) },
                        "role_id=? AND item_id=?",arrayOf(roleId.toString(),id.toString()))
                    changes += InventoryChange(InventoryItem(id,gemSn,next,1,0,returnedQuality),false)
                    remaining -= add
                }
            }
            splitInventoryCount(remaining,returnedOverlap).forEach { chunk ->
                val newId = nextGlobalItemId(db)
                db.insertOrThrow("role_inventory",null,ContentValues().apply {
                    put("item_id",newId); put("role_id",roleId); put("bag_type",1); put("page_id",0)
                    put("item_sn",gemSn); put("item_count",chunk); put("quality",returnedQuality); put("updated_at",now)
                })
                changes += InventoryChange(InventoryItem(newId,gemSn,chunk,1,0,returnedQuality),true)
            }
            db.setTransactionSuccessful()
            return EquipmentGemRemovalResult(gemSn,changes)
        } catch (_: Exception) { return null } finally { db.endTransaction() }
    }

    internal fun refineEquipment(
        roleId: Long,
        itemId: Long,
        position: Int,
        config: EquipmentRefineDef,
        successRoll: Boolean
    ): EquipmentRefineResult? {
        if (roleId <= 0L || itemId <= 0L || position <= 0 ||
            config.slotSn <= 0 || config.level <= 0 ||
            config.materialSn <= 0 || config.materialCount <= 0 ||
            config.currencyKey <= 0 || config.currencyAmount <= 0L) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val equipped = db.rawQuery(
                "SELECT item_sn, refine_level FROM role_equipment WHERE role_id = ? AND item_id = ? LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) to cursor.getInt(1) else null
            }
            val inventorySn = if (equipped == null) db.rawQuery(
                "SELECT item_sn, item_count FROM role_inventory WHERE role_id = ? AND item_id = ? LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { cursor ->
                if (cursor.moveToFirst() && cursor.getInt(1) == 1) cursor.getInt(0) else null
            } else null
            val itemSn = equipped?.first ?: inventorySn ?: return null

            val growRaw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'equip_grow' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
            val root = if (growRaw.isNullOrBlank()) JSONObject() else JSONObject(growRaw)
            val slotsKey = if (root.has("Slots")) "Slots" else if (root.has("slots")) "slots" else "Slots"
            val slots = root.optJSONObject(slotsKey) ?: JSONObject()
            val entry = slots.optJSONObject(position.toString()) ?: JSONObject()
            val history = entry.optJSONArray("History") ?: entry.optJSONArray("history") ?: JSONArray()
            val gems = entry.optJSONArray("Gems") ?: entry.optJSONArray("gems") ?: JSONArray()
            val current = entry.optInt("Refine", entry.optInt("refine", equipped?.second ?: 0))
            if (current + 1 != config.level) return null

            val balance = db.rawQuery(
                "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
                arrayOf(roleId.toString(), config.currencyKey.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }
            val materialRows = mutableListOf<InventoryItem>()
            db.rawQuery(
                "SELECT item_id, item_sn, item_count, bag_type, page_id, quality FROM role_inventory WHERE role_id = ? AND item_sn = ? ORDER BY item_id",
                arrayOf(roleId.toString(), config.materialSn.toString())
            ).use { cursor ->
                while (cursor.moveToNext()) materialRows += InventoryItem(
                    cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                    cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                )
            }
            if (balance < config.currencyAmount ||
                materialRows.sumOf { it.count.toLong() } < config.materialCount.toLong()) {
                db.setTransactionSuccessful()
                return EquipmentRefineResult(itemId, position, false, current, emptyList(),
                    config.currencyKey, balance)
            }

            var remainingMaterial = config.materialCount
            val materialChanges = mutableListOf<InventoryChange>()
            materialRows.forEach { item ->
                if (remainingMaterial <= 0) return@forEach
                val consumed = minOf(item.count, remainingMaterial)
                val remaining = item.count - consumed
                if (remaining == 0) {
                    db.delete("role_inventory", "role_id = ? AND item_id = ?",
                        arrayOf(roleId.toString(), item.itemId.toString()))
                } else {
                    db.update("role_inventory", ContentValues().apply {
                        put("item_count", remaining)
                        put("updated_at", System.currentTimeMillis())
                    }, "role_id = ? AND item_id = ?",
                        arrayOf(roleId.toString(), item.itemId.toString()))
                }
                materialChanges += InventoryChange(item.copy(count = remaining), false, remaining == 0)
                remainingMaterial -= consumed
            }
            val nextBalance = balance - config.currencyAmount
            db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                put("role_id", roleId)
                put("currency_key", config.currencyKey)
                put("amount", nextBalance)
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)

            val nextLevel = if (successRoll) current + 1
                else maxOf(0, current - config.reduceLevel.coerceAtLeast(0))
            if (equipped != null) {
                db.update("role_equipment", ContentValues().apply {
                    put("refine_level", nextLevel)
                    put("updated_at", System.currentTimeMillis())
                }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), itemId.toString()))
            }
            history.put(nextLevel)
            while (history.length() > 20) history.remove(0)
            entry.put("Refine", nextLevel)
            entry.put("Gems", gems)
            entry.put("History", history)
            slots.put(position.toString(), entry)
            root.put(slotsKey, slots)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", "equip_grow")
                put("value", root.toString())
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)

            db.setTransactionSuccessful()
            return EquipmentRefineResult(itemId, position, successRoll, nextLevel,
                materialChanges, config.currencyKey, nextBalance)
        } catch (_: Exception) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Initializes the source-compatible equip_random ledger for an equipped item.
     * The equipped-item check and ledger update share one SQLite transaction.
     */
    fun initializeEquipmentRandomAttr(roleId: Long, itemId: Long, keys: List<Int>, values: List<Int>): Boolean {
        if (roleId <= 0L || itemId <= 0L || keys.isEmpty() || keys.size != values.size ||
            keys.any { it <= 0 } || keys.size > 64) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val equipped = db.rawQuery(
                "SELECT 1 FROM role_equipment WHERE role_id = ? AND item_id = ? LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { it.moveToFirst() }
            if (!equipped) return false
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'equip_random' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val root = if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val items = root.optJSONObject("Items") ?: JSONObject()
            val entry = items.optJSONObject(itemId.toString()) ?: JSONObject()
            if (entry.optJSONArray("Keys") == null || entry.optJSONArray("Keys")!!.length() == 0) {
                entry.put("Keys", JSONArray(keys))
                entry.put("Confirmed", JSONArray(values))
                entry.put("Pending", JSONArray())
                entry.put("Rolls", 0)
            }
            items.put(itemId.toString(), entry)
            root.put("Items", items)
            root.put("CurrentItemId", itemId)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "equip_random")
                put("value", root.toString()); put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return true
        } catch (_: Exception) { return false } finally { db.endTransaction() }
    }

    /**
     * Atomically charges reroll materials/copper and writes the pending attribute set.
     * No inventory, currency, or ledger mutation survives unless every operation commits.
     */
    fun rerollEquipmentRandomAttr(
        roleId: Long, itemId: Long, keys: List<Int>, values: List<Int>,
        materialSn: Int, materialCount: Int, copperCost: Long
    ): Boolean {
        if (roleId <= 0L || itemId <= 0L || keys.isEmpty() || keys.size != values.size ||
            keys.any { it <= 0 } || keys.size > 64 || materialSn <= 0 || materialCount <= 0 || copperCost < 0L) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val equipped = db.rawQuery(
                "SELECT 1 FROM role_equipment WHERE role_id = ? AND item_id = ? LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { it.moveToFirst() }
            if (!equipped) return false
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'equip_random' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val root = if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val items = root.optJSONObject("Items") ?: JSONObject()
            val entry = items.optJSONObject(itemId.toString()) ?: JSONObject()
            val existingKeys = entry.optJSONArray("Keys") ?: JSONArray()
            val confirmed = entry.optJSONArray("Confirmed") ?: JSONArray()
            if (existingKeys.length() > 0 && existingKeys.length() != keys.size) return false

            val balance = db.rawQuery(
                "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = 1103 LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getLong(0) else 0L }
            if (balance < copperCost) return false
            val materials = mutableListOf<InventoryItem>()
            db.rawQuery(
                "SELECT item_id, item_sn, item_count, bag_type, page_id, quality FROM role_inventory WHERE role_id = ? AND item_sn = ? ORDER BY item_id",
                arrayOf(roleId.toString(), materialSn.toString())
            ).use { c -> while (c.moveToNext()) materials += InventoryItem(
                c.getLong(0), c.getInt(1), c.getInt(2), c.getInt(3), c.getInt(4), c.getInt(5)
            ) }
            if (materials.sumOf { it.count.toLong() } < materialCount.toLong()) return false
            var remaining = materialCount
            val now = System.currentTimeMillis()
            for (item in materials) {
                if (remaining == 0) break
                val used = minOf(item.count, remaining)
                val left = item.count - used
                if (left == 0) db.delete("role_inventory", "role_id = ? AND item_id = ?",
                    arrayOf(roleId.toString(), item.itemId.toString()))
                else db.update("role_inventory", ContentValues().apply {
                    put("item_count", left); put("updated_at", now)
                }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), item.itemId.toString()))
                remaining -= used
            }
            db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                put("role_id", roleId); put("currency_key", 1103); put("amount", balance - copperCost)
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            val rolls = entry.optInt("Rolls", 0)
            entry.put("Keys", if (existingKeys.length() == 0) JSONArray(keys) else existingKeys)
            entry.put("Confirmed", confirmed)
            entry.put("Pending", JSONArray(values))
            entry.put("Rolls", Math.addExact(rolls, 1))
            items.put(itemId.toString(), entry)
            root.put("Items", items)
            root.put("CurrentItemId", itemId)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "equip_random")
                put("value", root.toString()); put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return true
        } catch (_: Exception) { return false } finally { db.endTransaction() }
    }

    /** Confirms or discards the pending reroll without charging again. */
    fun confirmEquipmentRandomAttr(roleId: Long, itemId: Long, save: Boolean): Boolean {
        if (roleId <= 0L || itemId <= 0L) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'equip_random' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null } ?: return false
            val root = JSONObject(raw)
            val items = root.optJSONObject("Items") ?: return false
            val entry = items.optJSONObject(itemId.toString()) ?: return false
            val pending = entry.optJSONArray("Pending") ?: return false
            if (pending.length() == 0) return false
            if (save) {
                entry.put("Keys", entry.optJSONArray("Keys") ?: JSONArray())
                entry.put("Confirmed", JSONArray(pending.toString()))
            }
            entry.put("Pending", JSONArray())
            items.put(itemId.toString(), entry)
            root.put("Items", items)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "equip_random")
                put("value", root.toString()); put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return true
        } catch (_: Exception) { return false } finally { db.endTransaction() }
    }

    data class EquipmentInheritanceResult(
        val materialChanges: List<InventoryChange>,
        val copperBalance: Long,
        val destinationPosition: Int,
        val refineLevel: Int
    )

    /**
     * Atomic 37433 inheritance: charge the configured material and copper, copy
     * source growth/random ledgers to destination, and update the equipment row.
     * Element level is intentionally not migrated until its source ledger exists.
     */
    fun inheritEquipmentGrowth(
        roleId: Long, destinationItemId: Long, sourceItemId: Long,
        materialSn: Int, materialCount: Int, copperCost: Long
    ): EquipmentInheritanceResult? {
        if (roleId <= 0L || destinationItemId <= 0L || sourceItemId <= 0L ||
            destinationItemId == sourceItemId || materialSn <= 0 || materialCount <= 0 || copperCost < 0L) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            fun equipped(itemId: Long): LongArray? = db.rawQuery(
                "SELECT slot_id, refine_level FROM role_equipment WHERE role_id = ? AND item_id = ? LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { c -> if (c.moveToFirst()) longArrayOf(c.getLong(0), c.getLong(1)) else null }
            val destination = equipped(destinationItemId) ?: return null
            val source = equipped(sourceItemId) ?: return null
            val dstPos = destination[0].toInt()
            val srcPos = source[0].toInt()
            if (dstPos <= 0 || srcPos <= 0 || dstPos == srcPos) return null

            val growRaw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'equip_grow' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val grow = if (growRaw.isNullOrBlank()) JSONObject() else JSONObject(growRaw)
            val slots = grow.optJSONObject("Slots") ?: grow.optJSONObject("slots") ?: JSONObject()
            val sourceGrow = slots.optJSONObject(srcPos.toString())
            val sourceRefine = sourceGrow?.let { it.optInt("Refine", it.optInt("refine", source[1].toInt())) } ?: source[1].toInt()
            if (sourceRefine < 0) return null

            val copper = db.rawQuery(
                "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = 1103 LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getLong(0) else 0L }
            if (copper < copperCost) return null

            val materialRows = mutableListOf<InventoryItem>()
            db.rawQuery(
                "SELECT item_id, item_sn, item_count, bag_type, page_id, quality FROM role_inventory WHERE role_id = ? AND bag_type = 1 AND page_id = 0 AND item_sn = ? ORDER BY item_id",
                arrayOf(roleId.toString(), materialSn.toString())
            ).use { c -> while (c.moveToNext()) materialRows += InventoryItem(
                c.getLong(0), c.getInt(1), c.getInt(2), c.getInt(3), c.getInt(4), c.getInt(5)
            ) }
            if (materialRows.sumOf { it.count.toLong() } < materialCount.toLong()) return null

            val now = System.currentTimeMillis()
            var remaining = materialCount
            val changes = mutableListOf<InventoryChange>()
            for (item in materialRows) {
                if (remaining <= 0) break
                val used = minOf(item.count, remaining)
                val left = item.count - used
                if (left == 0) {
                    db.delete("role_inventory", "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), item.itemId.toString()))
                    changes += InventoryChange(item.copy(count = 0), false, true)
                } else {
                    db.update("role_inventory", ContentValues().apply {
                        put("item_count", left); put("updated_at", now)
                    }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), item.itemId.toString()))
                    changes += InventoryChange(item.copy(count = left), false, false)
                }
                remaining -= used
            }
            db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                put("role_id", roleId); put("currency_key", 1103); put("amount", copper - copperCost); put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)

            if (sourceGrow != null) {
                slots.put(dstPos.toString(), JSONObject(sourceGrow.toString()))
                grow.put("Slots", slots)
                db.insertWithOnConflict("role_data", null, ContentValues().apply {
                    put("role_id", roleId); put("data_key", "equip_grow"); put("value", grow.toString()); put("updated_at", now)
                }, SQLiteDatabase.CONFLICT_REPLACE)
            }
            val randomRaw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'equip_random' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            if (!randomRaw.isNullOrBlank()) {
                val random = JSONObject(randomRaw)
                val items = random.optJSONObject("Items") ?: JSONObject()
                val sourceEntry = items.optJSONObject(sourceItemId.toString())
                if (sourceEntry != null) {
                    val copied = JSONObject()
                    copied.put("Keys", JSONArray(sourceEntry.optJSONArray("Keys")?.toString() ?: "[]"))
                    copied.put("Confirmed", JSONArray(sourceEntry.optJSONArray("Confirmed")?.toString() ?: "[]"))
                    copied.put("Pending", JSONArray())
                    copied.put("Rolls", 0)
                    items.put(destinationItemId.toString(), copied)
                    random.put("Items", items)
                    random.put("CurrentItemId", destinationItemId)
                    db.insertWithOnConflict("role_data", null, ContentValues().apply {
                        put("role_id", roleId); put("data_key", "equip_random"); put("value", random.toString()); put("updated_at", now)
                    }, SQLiteDatabase.CONFLICT_REPLACE)
                }
            }
            db.update("role_equipment", ContentValues().apply {
                put("refine_level", sourceRefine); put("updated_at", now)
            }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), destinationItemId.toString()))
            db.setTransactionSuccessful()
            return EquipmentInheritanceResult(changes, copper - copperCost, dstPos, sourceRefine)
        } catch (_: Exception) {
            return null
        } finally {
            db.endTransaction()
        }
    }



    data class FashionGemResult(val gems: List<Int>, val enhanceLevel: Int, val inventoryChanges: List<InventoryChange>)

    fun inlayFashionGem(roleId: Long, fashionSn: Int, gemSn: Int, materialSn: Int, materialCount: Int): FashionGemResult? {
        if (roleId <= 0L || fashionSn <= 0 || gemSn <= 0 || materialCount < 0 || (materialCount > 0 && materialSn <= 0)) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery("SELECT value FROM role_data WHERE role_id=? AND data_key='fashion_gem' LIMIT 1", arrayOf(roleId.toString()))
                .use { if (it.moveToFirst()) it.getString(0) else null }
            val root = if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val gemsObject = root.optJSONObject("Gems") ?: JSONObject()
            val key = fashionSn.toString()
            val old = gemsObject.optJSONArray(key)
            val slots = IntArray(3) { i -> if (old != null && i < old.length()) old.optInt(i, 0) else 0 }
            val free = slots.indexOfFirst { it == 0 }
            if (free < 0) return null
            val required = linkedMapOf(gemSn to 1)
            if (materialCount > 0) required[materialSn] = (required[materialSn] ?: 0) + materialCount
            val changes = consumeInventoryInTransaction(db, roleId, required) ?: return null
            slots[free] = gemSn
            val saved = org.json.JSONArray()
            slots.forEach { saved.put(it) }
            gemsObject.put(key, saved)
            val enhance = root.optJSONObject("Enhance") ?: JSONObject()
            val level = maxOf(1, enhance.optInt(key, 0))
            enhance.put(key, level)
            root.put("Gems", gemsObject); root.put("Enhance", enhance)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "fashion_gem"); put("value", root.toString()); put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return FashionGemResult(slots.toList(), level, changes)
        } catch (_: Exception) { return null } finally { db.endTransaction() }
    }

    fun dumpFashionGem(roleId: Long, fashionSn: Int, slotIndex: Int, useItemSn: Int): FashionGemResult? {
        if (roleId <= 0L || fashionSn <= 0 || slotIndex !in 0..2 || useItemSn < 0) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery("SELECT value FROM role_data WHERE role_id=? AND data_key='fashion_gem' LIMIT 1", arrayOf(roleId.toString()))
                .use { if (it.moveToFirst()) it.getString(0) else null } ?: return null
            val root = JSONObject(raw)
            val gemsObject = root.optJSONObject("Gems") ?: return null
            val key = fashionSn.toString()
            val old = gemsObject.optJSONArray(key) ?: return null
            if (old.length() > 3) return null
            val slots = IntArray(3) { i -> if (i < old.length()) old.optInt(i, 0) else 0 }
            val gemSn = slots[slotIndex]
            if (gemSn <= 0) return null
            val changes = if (useItemSn > 0) consumeInventoryInTransaction(db, roleId, mapOf(useItemSn to 1)) ?: return null else mutableListOf()
            slots[slotIndex] = 0
            val saved = org.json.JSONArray()
            slots.forEach { saved.put(it) }
            gemsObject.put(key, saved); root.put("Gems", gemsObject)
            val now = System.currentTimeMillis()
            val newId = nextGlobalItemId(db)
            db.insertOrThrow("role_inventory", null, ContentValues().apply {
                put("item_id", newId); put("role_id", roleId); put("bag_type", 1); put("page_id", 0)
                put("item_sn", gemSn); put("item_count", 1); put("quality", 0); put("updated_at", now)
            })
            changes += InventoryChange(InventoryItem(newId, gemSn, 1, 1, 0, 0), true)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "fashion_gem"); put("value", root.toString()); put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return FashionGemResult(slots.toList(), maxOf(1, root.optJSONObject("Enhance")?.optInt(key, 0) ?: 0), changes)
        } catch (_: Exception) { return null } finally { db.endTransaction() }
    }

    private fun consumeInventoryInTransaction(db: SQLiteDatabase, roleId: Long, requiredItems: Map<Int, Int>): MutableList<InventoryChange>? {
        if (requiredItems.any { (sn, count) -> sn <= 0 || count < 0 }) return null
        val changes = mutableListOf<InventoryChange>()
        for ((sn, requested) in requiredItems) {
            if (requested == 0) continue
            val rows = mutableListOf<InventoryItem>()
            db.rawQuery("SELECT item_id,item_sn,item_count,bag_type,page_id,quality FROM role_inventory WHERE role_id=? AND item_sn=? ORDER BY item_id",
                arrayOf(roleId.toString(), sn.toString())).use { c ->
                while (c.moveToNext()) rows += InventoryItem(c.getLong(0), c.getInt(1), c.getInt(2), c.getInt(3), c.getInt(4), c.getInt(5))
            }
            if (rows.sumOf { it.count.toLong() } < requested.toLong()) return null
            var remaining = requested
            for (item in rows) {
                if (remaining <= 0) break
                val used = minOf(item.count, remaining); val left = item.count - used
                if (left == 0) db.delete("role_inventory", "role_id=? AND item_id=?", arrayOf(roleId.toString(), item.itemId.toString()))
                else db.update("role_inventory", ContentValues().apply { put("item_count", left); put("updated_at", System.currentTimeMillis()) },
                    "role_id=? AND item_id=?", arrayOf(roleId.toString(), item.itemId.toString()))
                changes += InventoryChange(item.copy(count = left), false, left == 0)
                remaining -= used
            }
        }
        return changes
    }

    data class EquipmentElementResult(
        val attempted: Boolean, val success: Boolean,
        val inventoryChanges: List<InventoryChange>,
        val currencyKey: Int, val currencyBalance: Long
    )

    /** Atomic source-port of FashionGem.cs 37417/37419 using role_data(fashion_gem). */
    fun appendEquipmentElement(
        roleId: Long, itemId: Long, elementSn: Int, materialSn: Int, materialCount: Int,
        currencyKey: Int, copperCost: Long, successRate: Int, successRoll: Boolean
    ): EquipmentElementResult? {
        if (roleId <= 0L || itemId <= 0L || elementSn <= 0 || materialSn <= 0 ||
            materialCount <= 0 || currencyKey <= 0 || copperCost < 0L || successRate !in 0..10000) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val equipped = db.rawQuery(
                "SELECT 1 FROM role_equipment WHERE role_id = ? AND item_id = ? LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { it.moveToFirst() }
            if (!equipped) return null
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'fashion_gem' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val root = if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val elements = root.optJSONObject("Elements") ?: JSONObject()
            if (elements.has(itemId.toString())) return null
            val balance = db.rawQuery(
                "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
                arrayOf(roleId.toString(), currencyKey.toString())
            ).use { if (it.moveToFirst()) it.getLong(0) else 0L }
            if (balance < copperCost) return null
            val rows = mutableListOf<InventoryItem>()
            db.rawQuery(
                "SELECT item_id, item_sn, item_count, bag_type, page_id, quality FROM role_inventory WHERE role_id = ? AND item_sn = ? ORDER BY item_id",
                arrayOf(roleId.toString(), materialSn.toString())
            ).use { c -> while (c.moveToNext()) rows += InventoryItem(
                c.getLong(0), c.getInt(1), c.getInt(2), c.getInt(3), c.getInt(4), c.getInt(5)
            ) }
            if (rows.sumOf { it.count.toLong() } < materialCount.toLong()) return null
            var remaining = materialCount
            val changes = mutableListOf<InventoryChange>()
            for (item in rows) {
                if (remaining <= 0) break
                val used = minOf(item.count, remaining)
                val left = item.count - used
                if (left == 0) db.delete("role_inventory", "role_id = ? AND item_id = ?",
                    arrayOf(roleId.toString(), item.itemId.toString()))
                else db.update("role_inventory", ContentValues().apply {
                    put("item_count", left); put("updated_at", System.currentTimeMillis())
                }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), item.itemId.toString()))
                changes += InventoryChange(item.copy(count = left), isNew = false, isDeleted = left == 0)
                remaining -= used
            }
            val now = System.currentTimeMillis()
            val nextBalance = balance - copperCost
            db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                put("role_id", roleId); put("currency_key", currencyKey)
                put("amount", nextBalance); put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            val success = successRoll
            if (success) {
                elements.put(itemId.toString(), elementSn)
                val levels = root.optJSONObject("ElementLevel") ?: JSONObject()
                levels.put(itemId.toString(), 1)
                root.put("ElementLevel", levels)
                root.put("Elements", elements)
                db.insertWithOnConflict("role_data", null, ContentValues().apply {
                    put("role_id", roleId); put("data_key", "fashion_gem")
                    put("value", root.toString()); put("updated_at", now)
                }, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
            return EquipmentElementResult(true, success, changes, currencyKey, nextBalance)
        } catch (_: Exception) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /** Atomic source-port of FashionGem.cs 37419. Failed removal preserves the element. */
    fun removeEquipmentElement(roleId: Long, itemId: Long, currencyKey: Int, removeCost: Long): EquipmentElementResult? {
        if (roleId <= 0L || itemId <= 0L || currencyKey <= 0 || removeCost < 0L) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val equipped = db.rawQuery(
                "SELECT 1 FROM role_equipment WHERE role_id = ? AND item_id = ? LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { it.moveToFirst() }
            if (!equipped) return null
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'fashion_gem' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null } ?: return null
            val root = JSONObject(raw)
            val elements = root.optJSONObject("Elements") ?: return null
            if (!elements.has(itemId.toString())) return null
            val balance = db.rawQuery(
                "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
                arrayOf(roleId.toString(), currencyKey.toString())
            ).use { if (it.moveToFirst()) it.getLong(0) else 0L }
            if (balance < removeCost) return null
            elements.remove(itemId.toString())
            root.put("Elements", elements)
            root.optJSONObject("ElementLevel")?.remove(itemId.toString())
            val next = balance - removeCost
            val now = System.currentTimeMillis()
            db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                put("role_id", roleId); put("currency_key", currencyKey)
                put("amount", next); put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "fashion_gem")
                put("value", root.toString()); put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return EquipmentElementResult(true, true, emptyList(), currencyKey, next)
        } catch (_: Exception) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    fun loadEquipmentRandomAttr(roleId: Long): String? = loadRoleData(roleId, "equip_random")

    fun loadRoleData(roleId: Long, key: String): String? {
        if (roleId <= 0L || key.isBlank() || key.length > 128) return null
        return readableDatabase.rawQuery(
            "SELECT value FROM role_data WHERE role_id = ? AND data_key = ? LIMIT 1",
            arrayOf(roleId.toString(), key)
        ).use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    }

    fun saveRoleData(roleId: Long, key: String, value: String): Boolean {
        if (roleId <= 0L || key.isBlank() || key.length > 128 || value.length > 256_000) return false
        val now = System.currentTimeMillis()
        return writableDatabase.insertWithOnConflict(
            "role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", key)
                put("value", value)
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE
        ) != -1L
    }

    /** Atomically persists the selected PK row and its cooldown timestamp. */
    fun savePkModeSelection(roleId: Long, selectedSn: Int, switchedAtMs: Long): Boolean {
        if (roleId <= 0L || selectedSn !in 1..8 || switchedAtMs <= 0L) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val now = System.currentTimeMillis()
            listOf(
                "pk_mode_selected" to selectedSn.toString(),
                "pk_mode_switched_at_ms" to switchedAtMs.toString()
            ).forEach { (key, value) ->
                val result = db.insertWithOnConflict("role_data", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("data_key", key)
                    put("value", value)
                    put("updated_at", now)
                }, SQLiteDatabase.CONFLICT_REPLACE)
                check(result != -1L) { "Unable to persist $key" }
            }
            db.setTransactionSuccessful()
            return true
        } catch (_: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    /** Atomically commits a role ledger mutation and its currency rewards (boss-solo sweep). */
    fun commitRoleDataAndCurrencyDeltas(
        roleId: Long,
        key: String,
        value: String,
        deltas: Map<Int, Long>
    ): Map<Int, Long>? {
        if (roleId <= 0L || key.isBlank() || key.length > 128 || value.length > 256_000 ||
            deltas.any { (currencyKey, delta) -> currencyKey <= 0 || delta <= 0L }) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val balances = linkedMapOf<Int, Long>()
            deltas.toSortedMap().forEach { (currencyKey, delta) ->
                val current = db.rawQuery(
                    "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
                    arrayOf(roleId.toString(), currencyKey.toString())
                ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }
                val next = Math.addExact(current, delta)
                val rowId = db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("currency_key", currencyKey)
                    put("amount", next)
                    put("updated_at", System.currentTimeMillis())
                }, SQLiteDatabase.CONFLICT_REPLACE)
                if (rowId == -1L) return null
                balances[currencyKey] = next
            }
            val ledgerRowId = db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", key)
                put("value", value)
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            if (ledgerRowId == -1L) return null
            db.setTransactionSuccessful()
            return balances
        } catch (_: ArithmeticException) {
            return null
        } catch (_: android.database.sqlite.SQLiteException) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Source-port of RoleDb.LoadShopLimit/SaveShopLimit. Counts are keyed by goods
     * SN and replaced atomically so a failed write cannot leave a partial purchase ledger.
     */
    fun loadShopLimit(roleId: Long): Map<Int, Int> {
        if (roleId <= 0L) return emptyMap()
        return readableDatabase.rawQuery(
            "SELECT goods_sn, bought FROM role_shop_limit WHERE role_id = ?",
            arrayOf(roleId.toString())
        ).use { cursor ->
            buildMap {
                while (cursor.moveToNext()) put(cursor.getInt(0), cursor.getInt(1))
            }
        }
    }

    fun saveShopLimit(roleId: Long, bought: Map<Int, Int>): Boolean {
        if (roleId <= 0L || bought.any { (goodsSn, count) -> goodsSn <= 0 || count < 0 }) return false
        val db = writableDatabase
        db.beginTransaction()
        return try {
            db.delete("role_shop_limit", "role_id = ?", arrayOf(roleId.toString()))
            val now = System.currentTimeMillis()
            bought.forEach { (goodsSn, count) ->
                db.insertOrThrow("role_shop_limit", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("goods_sn", goodsSn)
                    put("bought", count)
                    put("updated_at", now)
                })
            }
            db.setTransactionSuccessful()
            true
        } catch (_: Exception) {
            false
        } finally {
            db.endTransaction()
        }
    }

    /** Source-port of RoleDb.LoadServerData/SaveServerData for server-wide JSON state. */
    fun loadServerData(key: String): String? {
        if (key.isBlank() || key.length > 128) return null
        return readableDatabase.rawQuery(
            "SELECT value FROM server_data WHERE data_key = ? LIMIT 1",
            arrayOf(key)
        ).use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    }

    /**
     * Atomically commits the server-wide securities ledger and the role-currency deltas.
     * Negative deltas spend role currency; positive deltas grant it. A failed balance check
     * or serialization write rolls back both sides of the transfer.
     */
    fun commitSecuritiesTrade(roleId: Long, ledgerJson: String, currencyDeltas: Map<Int, Long>): Map<Int, Long>? {
        if (roleId <= 0L || ledgerJson.length > 256_000 ||
            currencyDeltas.keys.any { it <= 0 }) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val balances = linkedMapOf<Int, Long>()
            currencyDeltas.forEach { (key, delta) ->
                val current = getCurrency(roleId, key)
                val next = Math.addExact(current, delta)
                if (next < 0L) return null
                balances[key] = next
            }
            val now = System.currentTimeMillis()
            balances.forEach { (key, amount) ->
                db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("currency_key", key)
                    put("amount", amount)
                    put("updated_at", now)
                }, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.insertWithOnConflict("server_data", null, ContentValues().apply {
                put("data_key", "securities_trade")
                put("value", ledgerJson)
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return balances
        } catch (_: ArithmeticException) {
            return null
        } catch (_: android.database.sqlite.SQLiteException) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /** Atomically saves the global union ledger and charges the creator's copper. */
    fun commitUnionLedger(ledgerJson: String, creatorRoleId: Long? = null, copperCost: Long = 0L, nextUnionId: Long = 0L): Long? {
        if (ledgerJson.length > 256_000 || copperCost < 0L || nextUnionId < 0L ||
            (creatorRoleId == null && copperCost != 0L) ||
            (creatorRoleId != null && creatorRoleId <= 0L)) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            var balance = 0L
            if (creatorRoleId != null && copperCost > 0L) {
                val current = getCurrency(creatorRoleId, 1103)
                if (current < copperCost) return null
                balance = current - copperCost
                db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                    put("role_id", creatorRoleId)
                    put("currency_key", 1103)
                    put("amount", balance)
                    put("updated_at", System.currentTimeMillis())
                }, SQLiteDatabase.CONFLICT_REPLACE)
            } else if (creatorRoleId != null) {
                balance = getCurrency(creatorRoleId, 1103)
            }
            val now = System.currentTimeMillis()
            db.insertWithOnConflict("server_data", null, ContentValues().apply {
                put("data_key", "unions")
                put("value", ledgerJson)
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            if (nextUnionId > 0L) db.insertWithOnConflict("server_data", null, ContentValues().apply {
                put("data_key", "union_id")
                put("value", (nextUnionId - 1L).toString())
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return balance
        } catch (_: android.database.sqlite.SQLiteException) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    data class UnionAuctionMailOutbox(
        val itemId: Long, val roleId: Long, val itemSn: Int, val count: Int,
        val quality: Int, val paidAmount: Long, val createdAt: Long
    )

    /**
     * Removes due lots from the snapshot and inserts one durable mail-outbox row per winner
     * in the same SQLite transaction. item_id is the idempotency key.
     */
    internal fun commitUnionAuctionSettlement(
        ledgerJson: String, settlements: List<UnionAuctionSettlement>, nowSeconds: Long
    ): Boolean {
        if (ledgerJson.length > 256_000 || nowSeconds <= 0L || settlements.any {
                it.item.itemId <= 0L || it.winnerRoleId <= 0L || it.item.sn <= 0 ||
                    it.item.num <= 0 || it.paidAmount < 0L
            }) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val now = System.currentTimeMillis()
            db.insertWithOnConflict("server_data", null, ContentValues().apply {
                put("data_key", "union_auction"); put("value", ledgerJson); put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            settlements.forEach { settlement ->
                db.insertWithOnConflict("union_auction_mail_outbox", null, ContentValues().apply {
                    put("item_id", settlement.item.itemId)
                    put("role_id", settlement.winnerRoleId)
                    put("item_sn", settlement.item.sn)
                    put("item_count", settlement.item.num)
                    put("quality", settlement.item.quality)
                    put("paid_amount", settlement.paidAmount)
                    put("created_at", nowSeconds)
                    put("delivered_at", 0L)
                }, SQLiteDatabase.CONFLICT_IGNORE)
            }
            db.setTransactionSuccessful()
            return true
        } catch (_: android.database.sqlite.SQLiteException) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    fun pendingUnionAuctionMail(roleId: Long, limit: Int = 50): List<UnionAuctionMailOutbox> {
        if (roleId <= 0L) return emptyList()
        return readableDatabase.rawQuery(
            "SELECT item_id, role_id, item_sn, item_count, quality, paid_amount, created_at " +
                "FROM union_auction_mail_outbox WHERE role_id = ? AND delivered_at = 0 ORDER BY created_at, item_id LIMIT ?",
            arrayOf(roleId.toString(), limit.coerceIn(1, 200).toString())
        ).use { cursor -> buildList {
            while (cursor.moveToNext()) add(UnionAuctionMailOutbox(
                cursor.getLong(0), cursor.getLong(1), cursor.getInt(2), cursor.getInt(3),
                cursor.getInt(4), cursor.getLong(5), cursor.getLong(6)
            ))
        } }
    }

    /**
     * Moves durable auction outbox rows into reference MailBoxState JSON atomically.
     * Outbox completion and role_data(mail) update cannot split on crash.
     */
    /**
     * Source-port of MailOnLogin: send the opening gift only when the mailbox is empty
     * and WelcomeSent has never been set. The flag and mail row commit together.
     */
    fun ensureWelcomeMail(roleId: Long, nowSeconds: Long): Boolean {
        if (roleId <= 0L || nowSeconds <= 0L) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'mail' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val root = if (raw.isNullOrBlank()) org.json.JSONObject() else org.json.JSONObject(raw)
            val mails = root.optJSONArray("Mails") ?: org.json.JSONArray().also { root.put("Mails", it) }
            if (root.optBoolean("WelcomeSent", false) || mails.length() != 0) {
                db.setTransactionSuccessful()
                return false
            }
            var nextMailId = 1L
            for (i in 0 until mails.length()) {
                val id = mails.optJSONObject(i)?.optLong("Id", 0L) ?: 0L
                if (id >= nextMailId) nextMailId = id + 1L
            }
            val items = org.json.JSONArray().put(org.json.JSONObject()
                .put("Sn", 203479).put("Num", 3))
            mails.put(org.json.JSONObject()
                .put("Id", nextMailId)
                .put("Date", nowSeconds)
                .put("EndTime", nowSeconds + 30L * 86_400L)
                .put("Copper", 888)
                .put("Type", 1)
                .put("MailType", 1)
                .put("From", "系统")
                .put("Title", "开服贺礼")
                .put("Content", "欢迎来到 1区-梦起河阳，附件已备好，请及时领取。")
                .put("Read", false)
                .put("Claimed", false)
                .put("Items", items))
            root.put("WelcomeSent", true)
            root.put("Mails", mails)
            val saved = db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", "mail")
                put("value", root.toString())
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            check(saved != -1L) { "failed to persist welcome mail" }
            db.setTransactionSuccessful()
            return true
        } catch (_: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Atomically persists all union-mail recipient mailboxes and the union MailTimes counter.
     * The caller sends live socket notifications only after this transaction succeeds.
     */
    fun commitUnionMailDelivery(
        unionJson: String,
        unionMailJson: String,
        recipientMailboxes: Map<Long, String>
    ): Boolean {
        if (unionJson.length > 256_000 || unionMailJson.length > 256_000 ||
            recipientMailboxes.size > 500 ||
            recipientMailboxes.any { (roleId, mailbox) ->
                roleId <= 0L || mailbox.length > 256_000
            }) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val now = System.currentTimeMillis()
            recipientMailboxes.forEach { (roleId, mailbox) ->
                db.insertWithOnConflict("role_data", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("data_key", "mail")
                    put("value", mailbox)
                    put("updated_at", now)
                }, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.insertWithOnConflict("server_data", null, ContentValues().apply {
                put("data_key", "unions")
                put("value", unionJson)
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.insertWithOnConflict("server_data", null, ContentValues().apply {
                put("data_key", "union_mail")
                put("value", unionMailJson)
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return true
        } catch (_: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    fun deliverUnionAuctionOutboxToMail(roleId: Long, nowSeconds: Long): Int {
        if (roleId <= 0L || nowSeconds <= 0L) return 0
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'mail' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val root = if (raw.isNullOrBlank()) org.json.JSONObject() else org.json.JSONObject(raw)
            val mails = root.optJSONArray("Mails") ?: org.json.JSONArray().also { root.put("Mails", it) }
            var nextMailId = 1L
            for (i in 0 until mails.length()) {
                val id = mails.optJSONObject(i)?.optLong("Id", 0L) ?: 0L
                if (id >= nextMailId) nextMailId = id + 1L
            }
            val pending = db.rawQuery(
                "SELECT item_id, item_sn, item_count, quality, paid_amount FROM union_auction_mail_outbox " +
                    "WHERE role_id = ? AND delivered_at = 0 ORDER BY created_at, item_id LIMIT 100",
                arrayOf(roleId.toString())
            ).use { cursor -> buildList {
                while (cursor.moveToNext()) add(UnionAuctionMailOutbox(
                    cursor.getLong(0), roleId, cursor.getInt(1), cursor.getInt(2),
                    cursor.getInt(3), cursor.getLong(4), nowSeconds
                ))
            } }
            if (pending.isEmpty()) { db.setTransactionSuccessful(); return 0 }
            pending.forEach { row ->
                val items = org.json.JSONArray().put(org.json.JSONObject()
                    .put("Sn", row.itemSn).put("Num", row.count).put("Quality", row.quality))
                mails.put(org.json.JSONObject()
                    .put("Id", nextMailId++)
                    .put("Date", nowSeconds)
                    .put("EndTime", nowSeconds + 30L * 86_400L)
                    .put("Copper", 0)
                    .put("Type", 1)
                    .put("MailType", 1)
                    .put("From", "帮派拍卖")
                    .put("Title", "帮派拍卖成交")
                    .put("Content", "恭喜竞拍成功，物品已附在邮件中。成交帮贡：" + row.paidAmount)
                    .put("Read", false)
                    .put("Claimed", false)
                    .put("Items", items))
                val changed = db.update("union_auction_mail_outbox",
                    ContentValues().apply { put("delivered_at", nowSeconds) },
                    "item_id = ? AND role_id = ? AND delivered_at = 0",
                    arrayOf(row.itemId.toString(), roleId.toString()))
                check(changed == 1) { "auction outbox row changed during delivery" }
            }
            val saved = db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "mail"); put("value", root.toString())
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            check(saved != -1L) { "failed to persist auction mail" }
            db.setTransactionSuccessful()
            return pending.size
        } catch (_: Exception) {
            return 0
        } finally {
            db.endTransaction()
        }
    }

    data class MailClaimResult(
        val success: Boolean,
        val claimedMailIds: List<Long>,
        val items: List<InventoryChange>,
        val copper: Long
    )

    /** Atomically grants mail attachments/copper, marks mail claimed and persists mailbox. */
    fun claimMailAttachments(
        roleId: Long, mailIds: Set<Long>, itemOverlaps: Map<Int, Int>, nowSeconds: Long
    ): MailClaimResult {
        if (roleId <= 0L || mailIds.isEmpty() || mailIds.any { it <= 0L } || nowSeconds <= 0L)
            return MailClaimResult(false, emptyList(), emptyList(), 0L)
        val db = writableDatabase
        db.beginTransaction()
        try {
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'mail' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val root = if (raw.isNullOrBlank()) org.json.JSONObject() else org.json.JSONObject(raw)
            val mails = root.optJSONArray("Mails") ?: org.json.JSONArray()
            val selected = (0 until mails.length()).mapNotNull { mails.optJSONObject(it) }
                .filter { mailIds.contains(it.optLong("Id", 0L)) && !it.optBoolean("Claimed", false) }
            if (selected.isEmpty()) { db.setTransactionSuccessful(); return MailClaimResult(false, emptyList(), emptyList(), 0L) }
            val changes = mutableListOf<InventoryChange>()
            var copper = 0L
            selected.forEach { mail ->
                val attachments = mail.optJSONArray("Items") ?: org.json.JSONArray()
                for (i in 0 until attachments.length()) {
                    val item = attachments.optJSONObject(i) ?: continue
                    val sn = item.optInt("Sn", 0)
                    var remaining = item.optInt("Num", 0)
                    val quality = item.optInt("Quality", 0)
                    val overlap = itemOverlaps[sn] ?: 999
                    check(sn > 0 && remaining > 0 && overlap > 0) { "invalid mail attachment" }
                    if (isClientMagicTreasure(sn)) {
                        changes += insertUniqueMagicWeaponItems(
                            db, roleId, sn, remaining, quality, 1, 0, System.currentTimeMillis()
                        )
                        remaining = 0
                        continue
                    }
                    while (remaining > 0) {
                        val existing = db.rawQuery(
                            "SELECT item_id, item_count FROM role_inventory WHERE role_id = ? AND bag_type = 1 AND page_id = 0 AND item_sn = ? AND item_count < ? ORDER BY item_id LIMIT 1",
                            arrayOf(roleId.toString(), sn.toString(), overlap.toString())
                        ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) to cursor.getInt(1) else null }
                        if (existing != null) {
                            val add = minOf(remaining, overlap - existing.second)
                            val next = existing.second + add
                            db.update("role_inventory", ContentValues().apply {
                                put("item_count", next); put("quality", quality); put("updated_at", System.currentTimeMillis())
                            }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), existing.first.toString()))
                            val row = InventoryItem(existing.first, sn, next, 1, 0, quality)
                            changes += InventoryChange(row, false)
                            remaining -= add
                        } else {
                            val add = minOf(remaining, overlap)
                            val id = nextGlobalItemId(db)
                            db.insertOrThrow("role_inventory", null, ContentValues().apply {
                                put("item_id", id); put("role_id", roleId); put("bag_type", 1); put("page_id", 0)
                                put("item_sn", sn); put("item_count", add); put("quality", quality)
                                put("updated_at", System.currentTimeMillis())
                            })
                            changes += InventoryChange(InventoryItem(id, sn, add, 1, 0, quality), true)
                            remaining -= add
                        }
                    }
                }
                val amount = mail.optLong("Copper", 0L)
                check(amount >= 0L) { "negative mail currency" }
                if (amount > 0L) {
                    val current = db.rawQuery(
                        "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = 1103 LIMIT 1",
                        arrayOf(roleId.toString())
                    ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }
                    val next = Math.addExact(current, amount)
                    db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                        put("role_id", roleId); put("currency_key", 1103); put("amount", next)
                        put("updated_at", System.currentTimeMillis())
                    }, SQLiteDatabase.CONFLICT_REPLACE)
                    copper = Math.addExact(copper, amount)
                }
                mail.put("Read", true).put("Claimed", true)
            }
            val saved = db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "mail"); put("value", root.toString())
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            check(saved != -1L) { "failed to persist claimed mailbox" }
            db.setTransactionSuccessful()
            return MailClaimResult(true, selected.map { it.optLong("Id", 0L) }, changes, copper)
        } catch (_: Exception) {
            return MailClaimResult(false, emptyList(), emptyList(), 0L)
        } finally {
            db.endTransaction()
        }
    }

    /** Mark only after a real mail record has been durably written. */
    fun markUnionAuctionMailDelivered(itemId: Long, deliveredAt: Long): Boolean {
        if (itemId <= 0L || deliveredAt <= 0L) return false
        return writableDatabase.update("union_auction_mail_outbox",
            ContentValues().apply { put("delivered_at", deliveredAt) },
            "item_id = ? AND delivered_at = 0", arrayOf(itemId.toString())) == 1
    }

    /**
     * Atomically commits the union-auction snapshot and currency deltas for any set of roles.
     * Negative values charge bidders; positive values refund the previous leader. The auction
     * snapshot and every affected role balance either commit together or are all rolled back.
     */
    fun commitUnionAuction(ledgerJson: String, currencyDeltas: Map<Long, Long>): Map<Long, Long>? {
        if (ledgerJson.length > 256_000 || currencyDeltas.keys.any { it <= 0L }) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val balances = linkedMapOf<Long, Long>()
            currencyDeltas.toSortedMap().forEach { (roleId, delta) ->
                val current = getCurrency(roleId, 1106)
                val next = Math.addExact(current, delta)
                if (next < 0L) return null
                balances[roleId] = next
            }
            val now = System.currentTimeMillis()
            balances.forEach { (roleId, amount) ->
                db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("currency_key", 1106)
                    put("amount", amount)
                    put("updated_at", now)
                }, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.insertWithOnConflict("server_data", null, ContentValues().apply {
                put("data_key", "union_auction")
                put("value", ledgerJson)
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return balances
        } catch (_: ArithmeticException) {
            return null
        } catch (_: android.database.sqlite.SQLiteException) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /** Reads normalized drops and migrates the old JSON snapshot on first access. */
    fun loadSharedDropLedger(): String? {
        val count = readableDatabase.rawQuery("SELECT COUNT(*) FROM shared_drop_records", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val initialized = readableDatabase.rawQuery("SELECT 1 FROM shared_drop_meta WHERE meta_key = ?", arrayOf("initialized")).use { it.moveToFirst() }
        if (count == 0 && !initialized) {
            val legacy = loadServerData("shared_drops") ?: return null
            if (!saveSharedDropLedger(legacy)) return legacy
        }
        val rows = JSONArray()
        readableDatabase.rawQuery("SELECT payload FROM shared_drop_records ORDER BY drop_id", null).use { c -> while (c.moveToNext()) rows.put(JSONObject(c.getString(0))) }
        val nextId = readableDatabase.rawQuery("SELECT meta_value FROM shared_drop_meta WHERE meta_key = ?", arrayOf("next_id")).use { if (it.moveToFirst()) it.getString(0).toLongOrNull() ?: 1L else 1L }
        return JSONObject().put("nextId", nextId).put("records", rows).toString()
    }

    fun saveSharedDropLedger(encoded: String): Boolean = saveSharedDropLedgerBatch(encoded, emptyMap())

    /** Atomically replaces normalized drop rows and persists related server state. */
    fun saveSharedDropLedgerBatch(encoded: String, serverValues: Map<String, String>): Boolean {
        val root = try { JSONObject(encoded) } catch (_: Exception) { return false }
        val records = root.optJSONArray("records") ?: return false
        val nextId = root.optLong("nextId", 1L)
        if (nextId <= 0L || serverValues.any { it.key.isBlank() || it.key.length > 128 || it.value.length > 4_000_000 }) return false
        val parsed = LinkedHashMap<Long, String>()
        for (i in 0 until records.length()) {
            val row = records.optJSONObject(i) ?: return false
            val id = row.optLong("dropId", 0L)
            if (id <= 0L || parsed.put(id, row.toString()) != null) return false
        }
        val db = writableDatabase
        db.beginTransaction()
        try {
            // Keep the normalized table incremental: a single pickup or new drop must not
            // delete/reinsert every pending record (up to 5,000 rows) on each save.
            val existing = LinkedHashMap<Long, String>()
            db.rawQuery("SELECT drop_id, payload FROM shared_drop_records", null).use { cursor ->
                while (cursor.moveToNext()) existing[cursor.getLong(0)] = cursor.getString(1)
            }
            existing.keys.filter { it !in parsed }.forEach { id ->
                db.delete("shared_drop_records", "drop_id = ?", arrayOf(id.toString()))
            }
            parsed.forEach { (id, payload) ->
                if (existing[id] != payload) {
                    val rowId = db.insertWithOnConflict(
                        "shared_drop_records", null,
                        ContentValues().apply { put("drop_id", id); put("payload", payload) },
                        SQLiteDatabase.CONFLICT_REPLACE
                    )
                    if (rowId == -1L) throw android.database.sqlite.SQLiteException("failed to persist shared drop $id")
                }
            }
            db.insertWithOnConflict("shared_drop_meta", null, ContentValues().apply { put("meta_key", "next_id"); put("meta_value", nextId.toString()) }, SQLiteDatabase.CONFLICT_REPLACE)
            db.insertWithOnConflict("shared_drop_meta", null, ContentValues().apply { put("meta_key", "initialized"); put("meta_value", "1") }, SQLiteDatabase.CONFLICT_REPLACE)
            val now = System.currentTimeMillis()
            serverValues.forEach { (key, value) -> db.insertWithOnConflict("server_data", null, ContentValues().apply { put("data_key", key); put("value", value); put("updated_at", now) }, SQLiteDatabase.CONFLICT_REPLACE) }
            db.setTransactionSuccessful()
            return true
        } catch (_: Exception) { return false } finally { db.endTransaction() }
    }
    fun saveServerData(key: String, value: String): Boolean {
        if (key.isBlank() || key.length > 128 || value.length > 4_000_000) return false
        return writableDatabase.insertWithOnConflict(
            "server_data", null, ContentValues().apply {
                put("data_key", key)
                put("value", value)
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE
        ) != -1L
    }

    /**
     * Atomically persists related server ledgers in one SQLite transaction.
     * A failed write must not leave the drop record and party cursor out of sync.
     */
    fun saveServerDataBatch(values: Map<String, String>): Boolean {
        if (values.isEmpty() || values.any { (key, value) ->
                key.isBlank() || key.length > 128 || value.length > 4_000_000
            }) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val now = System.currentTimeMillis()
            for ((key, value) in values) {
                val rowId = db.insertWithOnConflict(
                    "server_data", null, ContentValues().apply {
                        put("data_key", key)
                        put("value", value)
                        put("updated_at", now)
                    }, SQLiteDatabase.CONFLICT_REPLACE
                )
                if (rowId == -1L) return false
            }
            db.setTransactionSuccessful()
            return true
        } catch (_: android.database.sqlite.SQLiteException) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    /** C# RoleDb.GetSceneSn: scene is stored independently from the last position. */
    fun getSceneSn(roleId: Long): Int = try {
        readableDatabase.rawQuery(
            "SELECT scene_sn FROM role_position WHERE role_id = ? LIMIT 1",
            arrayOf(roleId.toString())
        ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else DEFAULT_SCENE_SN }
    } catch (_: Exception) {
        DEFAULT_SCENE_SN
    }

    /**
     * C# RoleDb.GetPos: (0,0,0) is the create-character default, not a saved location.
     * The original test is x != 0 OR z != 0; Y alone does not make a position valid.
     */
    fun getPosition(roleId: Long): RolePosition? = try {
        readableDatabase.rawQuery(
            "SELECT role_id, x, y, z FROM role_position WHERE role_id = ? LIMIT 1",
            arrayOf(roleId.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) null else {
                val x = cursor.getFloat(1)
                val y = cursor.getFloat(2)
                val z = cursor.getFloat(3)
                if (hasSavedPosition(x, z)) RolePosition(cursor.getLong(0), x, y, z) else null
            }
        }
    } catch (_: Exception) {
        null
    }

    /** C# RoleDb.SavePosition updates coordinates only; it must not change scene_sn. */
    fun savePosition(roleId: Long, x: Float, y: Float, z: Float) {
        require(roleId > 0L && x.isFinite() && y.isFinite() && z.isFinite())
        val db = writableDatabase
        db.beginTransaction()
        try {
            val updated = db.update("role_position", ContentValues().apply {
                put("x", x); put("y", y); put("z", z)
                put("updated_at", System.currentTimeMillis())
            }, "role_id = ?", arrayOf(roleId.toString()))
            if (updated == 0) {
                db.insertOrThrow("role_position", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("scene_sn", DEFAULT_SCENE_SN)
                    put("x", x); put("y", y); put("z", z)
                    put("updated_at", System.currentTimeMillis())
                })
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /** C# RoleDb.SaveScene updates only the scene; coordinates remain untouched. */
    fun saveScene(roleId: Long, sceneSn: Int) {
        require(roleId > 0L && sceneSn > 0)
        val db = writableDatabase
        db.beginTransaction()
        try {
            val updated = db.update("role_position", ContentValues().apply {
                put("scene_sn", sceneSn)
                put("updated_at", System.currentTimeMillis())
            }, "role_id = ?", arrayOf(roleId.toString()))
            if (updated == 0) {
                db.insertOrThrow("role_position", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("scene_sn", sceneSn)
                    put("x", 0f); put("y", 0f); put("z", 0f)
                    put("updated_at", System.currentTimeMillis())
                })
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }


    data class MagicWeaponEnchantResult(
        val item: InventoryItem,
        val qiGuangSn: Int,
        val jobSkills: List<Pair<Int, Int>>
    )

    /**
     * Atomically consumes the source enchant material and currency and stores the selected
     * enchant marker for one owned magic treasure. Skill rolls are intentionally not fabricated.
     */
    internal fun consumeMagicWeaponEnchantCost(
        roleId: Long,
        itemId: Long,
        bagType: Int,
        rule: MagicWeaponEnchantCatalog.Rule
    ): MagicWeaponEnchantResult? {
        if (roleId <= 0L || itemId <= 0L || bagType !in 1..3) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val inventoryRow = if (bagType == 1) db.rawQuery(
                """SELECT item_sn,item_count,bag_type,page_id,quality
                   FROM role_inventory WHERE role_id=? AND item_id=? LIMIT 1""",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { c -> if (c.moveToFirst()) intArrayOf(c.getInt(0),c.getInt(1),c.getInt(2),c.getInt(3),c.getInt(4)) else null } else null
            val equippedSn = if (bagType == 3) db.rawQuery(
                """SELECT item_sn FROM role_equipment
                   WHERE role_id=? AND item_id=? AND slot_id=311 LIMIT 1""",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 } else 0
            val itemSn = inventoryRow?.get(0) ?: equippedSn
            if (!isClientMagicTreasure(itemSn) ||
                !MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(appContext, itemSn)) return null
            if (bagType == 1 && (inventoryRow == null || inventoryRow[2] != 1 || inventoryRow[1] != 1)) return null
            if (bagType == 3 && equippedSn != itemSn) return null

            val materialRows = mutableListOf<InventoryItem>()
            db.rawQuery(
                """SELECT item_id,item_sn,item_count,bag_type,page_id,quality
                   FROM role_inventory WHERE role_id=? AND item_sn=? AND bag_type=1 ORDER BY item_id""",
                arrayOf(roleId.toString(), rule.itemSn.toString())
            ).use { c -> while(c.moveToNext()) materialRows += InventoryItem(
                c.getLong(0),c.getInt(1),c.getInt(2),c.getInt(3),c.getInt(4),c.getInt(5)
            ) }
            if (materialRows.sumOf { it.count.toLong() } < rule.costNumber.toLong()) return null
            val balance = db.rawQuery(
                "SELECT amount FROM role_currency WHERE role_id=? AND currency_key=? LIMIT 1",
                arrayOf(roleId.toString(), rule.currencySn.toString())
            ).use { c -> if(c.moveToFirst()) c.getLong(0) else 0L }
            if (balance < rule.currencyAmount) return null

            val now = System.currentTimeMillis()
            var remaining = rule.costNumber
            for (material in materialRows) {
                if (remaining <= 0) break
                val used = minOf(remaining, material.count)
                val left = material.count - used
                if (left == 0) {
                    if (db.delete("role_inventory","role_id=? AND item_id=?",arrayOf(roleId.toString(),material.itemId.toString())) != 1) return null
                } else if (db.update("role_inventory",ContentValues().apply {
                    put("item_count",left); put("updated_at",now)
                },"role_id=? AND item_id=?",arrayOf(roleId.toString(),material.itemId.toString())) != 1) return null
                remaining -= used
            }
            db.insertWithOnConflict("role_currency",null,ContentValues().apply {
                put("role_id",roleId); put("currency_key",rule.currencySn)
                put("amount",balance-rule.currencyAmount); put("updated_at",now)
            },SQLiteDatabase.CONFLICT_REPLACE)

            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id=? AND data_key='magic_weapon_enchant' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { c -> if(c.moveToFirst()) c.getString(0) else null }
            val root = if(raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val items = root.optJSONObject("Items") ?: JSONObject()
            val itemState = items.optJSONObject(itemId.toString()) ?: JSONObject()
            // Preserve any existing skill data verbatim; the source skill-roll algorithm is
            // not yet established from client code and must not be guessed.
            itemState.put("QiGuangSn", rule.itemSn)
            items.put(itemId.toString(),itemState)
            root.put("Items",items)
            db.insertWithOnConflict("role_data",null,ContentValues().apply {
                put("role_id",roleId); put("data_key","magic_weapon_enchant")
                put("value",root.toString()); put("updated_at",now)
            },SQLiteDatabase.CONFLICT_REPLACE)

            val currentItem = if (bagType == 1) {
                val row = inventoryRow ?: return null
                InventoryItem(itemId,itemSn,row[1],row[2],row[3],row[4])
            } else {
                InventoryItem(itemId,itemSn,1,3,0,0)
            }
            val skillsJson = itemState.optJSONArray("JobSkillList") ?: JSONArray()
            val skills = buildList {
                for (i in 0 until skillsJson.length()) {
                    val pair = skillsJson.optJSONObject(i) ?: continue
                    add(pair.optInt("Key") to pair.optInt("Value"))
                }
            }
            db.setTransactionSuccessful()
            return MagicWeaponEnchantResult(currentItem,rule.itemSn,skills)
        } catch (_: Exception) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    data class EquippedItem(
        val itemId: Long,
        val roleId: Long,
        val slotId: Int,
        val itemSn: Int,
        val quality: Int,
        val refineLevel: Int
    )

    data class EquippedMagicWeaponSnapshot(
        val item: EquippedItem,
        val level: Int,
        val exp: Long,
        val energy: Long,
        val baseAttributes: List<Float>,
        val levelAttributes: List<Float>,
        val bloodRefine: List<Float>,
        val createSn: Int
    )

    /**
     * Build a remote-view snapshot from the target owner's equipped slot 311 only.
     * This intentionally never reads role_inventory, so peer detail cannot leak bag items.
     */
    fun listEquippedMagicWeaponSnapshots(roleId: Long, context: Context): List<EquippedMagicWeaponSnapshot> {
        if (roleId <= 0L) return emptyList()
        return listEquipment(roleId).asSequence()
            .filter {
                it.slotId == 311 && isClientMagicTreasure(it.itemSn) &&
                    MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(context, it.itemSn)
            }
            .map { equipped ->
                val state = magicWeaponEnergyState(roleId, equipped.itemId)
                val defaults = MagicWeaponEnergyCatalog.weaponDefaults(context, equipped.itemSn)
                EquippedMagicWeaponSnapshot(
                    item = equipped,
                    level = state.level.coerceIn(1, 31),
                    exp = state.exp.coerceAtLeast(0L),
                    energy = state.energy.coerceAtLeast(0L),
                    baseAttributes = defaults.baseAttributes,
                    levelAttributes = defaults.levelAttributes,
                    bloodRefine = magicWeaponBloodRefine(roleId, equipped.itemId),
                    createSn = defaults.createSn
                )
            }.toList()
    }

    fun listEquipment(roleId: Long): List<EquippedItem> = readableDatabase.rawQuery(
        "SELECT item_id, role_id, slot_id, item_sn, quality, refine_level FROM role_equipment WHERE role_id = ? ORDER BY slot_id",
        arrayOf(roleId.toString())
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(EquippedItem(
                cursor.getLong(0), cursor.getLong(1), cursor.getInt(2),
                cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
            ))
        }
    }

    /**
     * Read one AFK setting blob scoped to an owned magic-treasure instance.
     * The caller must still validate the enclosing network message and item association.
     */
    /** Role-scoped auto-battle presets; the client sends a repeated SettingsList, not item IDs. */
    fun loadAutoBattleSettings(roleId: Long): ByteArray? {
        if (roleId <= 0L) return null
        val encoded = loadRoleData(roleId, "auto_battle_settings") ?: return null
        return runCatching {
            android.util.Base64.decode(encoded, android.util.Base64.NO_WRAP)
        }.getOrNull()
    }

    /** Persist the complete client SettingsList wrapper after validating every nested DAfkSetting. */
    fun saveAutoBattleSettings(roleId: Long, payload: ByteArray): Boolean {
        if (roleId <= 0L || payload.size > 64_000) return false
        val settings = runCatching { GameTcpProtocolServer.Proto.readRepeatedBytesField(payload, 1) }
            .getOrNull() ?: return false
        if (settings.size > 32 || settings.any {
                runCatching { MagicTreasureAfkSettingCodec.decode(it) }.isFailure
            }) return false
        val encoded = android.util.Base64.encodeToString(payload, android.util.Base64.NO_WRAP)
        return saveRoleData(roleId, "auto_battle_settings", encoded)
    }

    fun loadAutoBattleUseIndex(roleId: Long): Int =
        loadRoleData(roleId, "auto_battle_use_index")?.toIntOrNull()?.takeIf { it in 0..255 } ?: 0

    fun saveAutoBattleUseIndex(roleId: Long, index: Int): Boolean {
        if (roleId <= 0L || index !in 0..255) return false
        return saveRoleData(roleId, "auto_battle_use_index", index.toString())
    }

    /** Read the persisted energy state for a magic weapon item instance. */
    fun magicWeaponEnergyState(roleId: Long, itemId: Long): MagicWeaponEnergyState {
        val raw = readableDatabase.rawQuery(
            "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'magic_weapon_energy' LIMIT 1",
            arrayOf(roleId.toString())
        ).use { if (it.moveToFirst()) it.getString(0) else null }
        val root = runCatching { if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw) }
            .getOrDefault(JSONObject())
        val item = root.optJSONObject("Items")?.optJSONObject(itemId.toString()) ?: JSONObject()
        return MagicWeaponEnergyState(
            item.optInt("Level", 1).coerceIn(1, 31),
            item.optLong("Energy", 0L).coerceAtLeast(0L),
            item.optLong("Exp", 0L).coerceAtLeast(0L)
        )
    }

    /** Read the nine persisted blood-refine values in original conf_MagicTreasure.baseAttrId order. */
    fun magicWeaponBloodRefine(roleId: Long, itemId: Long): List<Float> {
        if (roleId <= 0L || itemId <= 0L) return List(9) { 0f }
        val owned = readableDatabase.rawQuery(
            "SELECT 1 FROM role_inventory WHERE role_id=? AND item_id=? " +
                "UNION ALL SELECT 1 FROM role_equipment WHERE role_id=? AND item_id=? AND slot_id=311 LIMIT 1",
            arrayOf(roleId.toString(), itemId.toString(), roleId.toString(), itemId.toString())
        ).use { it.moveToFirst() }
        if (!owned) return List(9) { 0f }
        val raw = loadRoleData(roleId, "magic_weapon_blood_refine")
        val item = runCatching {
            JSONObject(raw.orEmpty()).optJSONObject("Items")?.optJSONObject(itemId.toString())
        }.getOrNull() ?: return List(9) { 0f }
        val values = item.optJSONArray("BloodRefine") ?: return List(9) { 0f }
        if (values.length() != 9) return List(9) { 0f }
        return (0 until 9).map { index -> values.optDouble(index, Double.NaN).toFloat() }
            .takeIf { it.all { value -> value.isFinite() && value >= 0f } } ?: List(9) { 0f }
    }

    /** Persist a source-ordered blood-refine snapshot only for an owned magic treasure item. */
    internal fun saveMagicWeaponBloodRefine(roleId: Long, itemId: Long, itemSn: Int, values: List<Float>): Boolean {
        if (roleId <= 0L || itemId <= 0L || !isClientMagicTreasure(itemSn) ||
            !MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(appContext, itemSn) ||
            values.size != 9 || values.any { !it.isFinite() || it < 0f }) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val owned = db.rawQuery(
                "SELECT item_sn FROM role_inventory WHERE role_id=? AND item_id=? AND bag_type=1 " +
                    "UNION ALL SELECT item_sn FROM role_equipment WHERE role_id=? AND item_id=? AND slot_id=311 LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString(), roleId.toString(), itemId.toString())
            ).use { cursor -> cursor.moveToFirst() && cursor.getInt(0) == itemSn }
            if (!owned) return false
            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id=? AND data_key='magic_weapon_blood_refine' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
            val root = if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val items = root.optJSONObject("Items") ?: JSONObject()
            val item = items.optJSONObject(itemId.toString()) ?: JSONObject()
            val array = JSONArray()
            values.forEach { array.put(it.toDouble()) }
            item.put("BloodRefine", array)
            items.put(itemId.toString(), item)
            root.put("Items", items)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "magic_weapon_blood_refine")
                put("value", root.toString()); put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE).takeIf { it != -1L } ?: return false
            db.setTransactionSuccessful()
            return true
        } catch (_: Exception) { return false }
        finally { db.endTransaction() }
    }

    data class MagicWeaponExpUseResult(
        val weapon: InventoryItem, val consumed: List<InventoryChange>,
        val levelAfter: Int, val expAfter: Long
    )

    data class MagicWeaponCastExpResult(
        val weapon: InventoryItem, val levelBefore: Int, val levelAfter: Int,
        val expBefore: Long, val expAfter: Long
    )

    /** Grant source-configured experience for one accepted intrinsic magic-weapon skill cast. */
    internal fun grantMagicWeaponCastExp(
        roleId: Long, weaponItemId: Long, weaponItemSn: Int, exp: Long,
        roleLevel: Int, levelRules: Map<Int, MagicWeaponLevelCatalog.Rule>
    ): MagicWeaponCastExpResult? {
        if (roleId <= 0L || weaponItemId <= 0L || exp <= 0L || roleLevel < 1 ||
            !isClientMagicTreasure(weaponItemSn) ||
            !MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(appContext, weaponItemSn) ||
            levelRules.keys != (1..31).toSet()) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val equippedSn = db.rawQuery(
                "SELECT item_sn FROM role_equipment WHERE role_id=? AND item_id=? AND slot_id=311 LIMIT 1",
                arrayOf(roleId.toString(), weaponItemId.toString())
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            if (equippedSn != weaponItemSn) return null

            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id=? AND data_key='magic_weapon_energy' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { c -> if (c.moveToFirst()) c.getString(0) else null }
            val root = if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val items = root.optJSONObject("Items") ?: JSONObject()
            val key = weaponItemId.toString()
            val state = items.optJSONObject(key) ?: JSONObject()
            val levelBefore = state.optInt("Level", 1).coerceIn(1, 31)
            val expBefore = state.optLong("Exp", 0L).coerceAtLeast(0L)
            var levelAfter = levelBefore
            var expAfter = Math.addExact(expBefore, exp)
            while (levelAfter < 31) {
                val next = levelRules[levelAfter + 1] ?: break
                if (roleLevel < next.playerLevel || expAfter < next.exp) break
                expAfter -= next.exp
                levelAfter++
            }
            state.put("Level", levelAfter)
            state.put("Exp", expAfter)
            items.put(key, state)
            root.put("Items", items)
            val now = System.currentTimeMillis()
            if (db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "magic_weapon_energy")
                put("value", root.toString()); put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE) == -1L) return null
            db.setTransactionSuccessful()
            return MagicWeaponCastExpResult(
                InventoryItem(weaponItemId, weaponItemSn, 1, 3, 0, 0),
                levelBefore, levelAfter, expBefore, expAfter
            )
        } catch (_: Exception) { return null }
        finally { db.endTransaction() }
    }

    internal fun consumeMagicWeaponExpItems(
        roleId: Long, weaponItemId: Long, bagType: Int, expByItemSn: Map<Int, Long>,
        levelRules: Map<Int, MagicWeaponLevelCatalog.Rule>
    ): MagicWeaponExpUseResult? {
        if (roleId <= 0L || weaponItemId <= 0L || bagType !in 1..3 ||
            expByItemSn.isEmpty() || expByItemSn.any { (sn, exp) -> sn <= 0 || exp <= 0L } ||
            levelRules.keys != (1..31).toSet()) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val inv = if (bagType == 1) db.rawQuery(
                "SELECT item_sn,item_count,bag_type,page_id,quality FROM role_inventory WHERE role_id=? AND item_id=? LIMIT 1",
                arrayOf(roleId.toString(), weaponItemId.toString())
            ).use { c -> if (c.moveToFirst()) intArrayOf(c.getInt(0),c.getInt(1),c.getInt(2),c.getInt(3),c.getInt(4)) else null } else null
            val eqSn = if (bagType == 3) db.rawQuery(
                "SELECT item_sn FROM role_equipment WHERE role_id=? AND item_id=? AND slot_id=311 LIMIT 1",
                arrayOf(roleId.toString(), weaponItemId.toString())
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 } else 0
            val weaponSn = inv?.get(0) ?: eqSn
            if (!isClientMagicTreasure(weaponSn) ||
                !MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(appContext, weaponSn)) return null
            if (bagType == 1 && (inv == null || inv[2] != 1 || inv[1] != 1)) return null
            if (bagType == 3 && eqSn != weaponSn) return null

            val materials = mutableListOf<InventoryItem>()
            for (sn in expByItemSn.keys) db.rawQuery(
                "SELECT item_id,item_sn,item_count,bag_type,page_id,quality FROM role_inventory WHERE role_id=? AND item_sn=? AND bag_type=1 ORDER BY item_id",
                arrayOf(roleId.toString(), sn.toString())
            ).use { c -> while (c.moveToNext()) materials += InventoryItem(c.getLong(0),c.getInt(1),c.getInt(2),c.getInt(3),c.getInt(4),c.getInt(5)) }
            val totalExp = materials.sumOf { Math.multiplyExact(it.count.toLong(), expByItemSn[it.itemSn] ?: 0L) }
            if (totalExp <= 0L) return null

            val raw = db.rawQuery("SELECT value FROM role_data WHERE role_id=? AND data_key='magic_weapon_energy' LIMIT 1",
                arrayOf(roleId.toString())).use { c -> if (c.moveToFirst()) c.getString(0) else null }
            val root = if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val items = root.optJSONObject("Items") ?: JSONObject()
            val state = items.optJSONObject(weaponItemId.toString()) ?: JSONObject()
            var levelAfter = state.optInt("Level", 1).coerceIn(1, 31)
            var expAfter = Math.addExact(state.optLong("Exp", 0L).coerceAtLeast(0L), totalExp)
            val roleLevel = db.rawQuery(
                "SELECT level FROM roles WHERE role_id=? LIMIT 1", arrayOf(roleId.toString())
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            if (roleLevel < 1) return null
            // Level-up thresholds and PlayerLv gates are copied from conf_MagicTreasureLevel.
            while (levelAfter < 31) {
                val next = levelRules[levelAfter + 1] ?: break
                if (roleLevel < next.playerLevel || expAfter < next.exp) break
                expAfter -= next.exp
                levelAfter++
            }
            val changes = mutableListOf<InventoryChange>()
            for (material in materials) {
                if (db.delete("role_inventory","role_id=? AND item_id=?",arrayOf(roleId.toString(),material.itemId.toString())) != 1) return null
                changes += InventoryChange(material.copy(count=0), false, true)
            }
            state.put("Level", levelAfter)
            state.put("Exp", expAfter)
            items.put(weaponItemId.toString(), state)
            root.put("Items", items)
            db.insertWithOnConflict("role_data",null,ContentValues().apply {
                put("role_id",roleId); put("data_key","magic_weapon_energy")
                put("value",root.toString()); put("updated_at",System.currentTimeMillis())
            },SQLiteDatabase.CONFLICT_REPLACE).takeIf { it != -1L } ?: return null
            val weapon = if (bagType == 1) {
                val row = inv ?: return null
                InventoryItem(weaponItemId,weaponSn,row[1],row[2],row[3],row[4])
            } else InventoryItem(weaponItemId,weaponSn,1,3,0,0)
            db.setTransactionSuccessful()
            return MagicWeaponExpUseResult(weapon,changes,levelAfter,expAfter)
        } catch (_: Exception) { return null }
        finally { db.endTransaction() }
    }

    /**
     * Consume a recovery item and persist energy on the currently equipped magic weapon
     * (slot 311) in the same SQLite transaction. The client sends no target ID; the
     * original client resolves its current active slot 311 weapon locally.
     */
    fun consumeInventoryItemAndRestoreMagicWeaponEnergy(
        roleId: Long,
        consumableItemId: Long,
        count: Int,
        weaponItemId: Long,
        weaponItemSn: Int,
        restorePerItem: Long,
        maxEnergyByLevel: Map<Int, Long>
    ): MagicWeaponEnergyUseResult? {
        if (roleId <= 0L || consumableItemId <= 0L || count <= 0 ||
            weaponItemId <= 0L || !isClientMagicTreasure(weaponItemSn) ||
            !MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(appContext, weaponItemSn) ||
            restorePerItem <= 0L || maxEnergyByLevel.isEmpty()) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val inventory = db.rawQuery(
                """SELECT item_sn, item_count, bag_type, page_id, quality
                   FROM role_inventory WHERE role_id = ? AND item_id = ? LIMIT 1""",
                arrayOf(roleId.toString(), consumableItemId.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst()) null else intArrayOf(
                    cursor.getInt(0), cursor.getInt(1), cursor.getInt(2),
                    cursor.getInt(3), cursor.getInt(4)
                )
            } ?: return null
            val itemSn = inventory[0]
            val ownedCount = inventory[1]
            if (itemSn !in 203661..203666 || count > ownedCount || inventory[2] != 1) return null

            val equippedSn = db.rawQuery(
                """SELECT item_sn FROM role_equipment
                   WHERE role_id = ? AND slot_id = 311 AND item_id = ? LIMIT 1""",
                arrayOf(roleId.toString(), weaponItemId.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else 0 }
            if (equippedSn != weaponItemSn) return null

            val raw = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'magic_weapon_energy' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val root = if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            val items = root.optJSONObject("Items") ?: JSONObject()
            val weaponKey = weaponItemId.toString()
            val weaponState = items.optJSONObject(weaponKey) ?: JSONObject()
            val level = weaponState.optInt("Level", 1).coerceIn(1, 31)
            val maxEnergy = maxEnergyByLevel[level] ?: return null
            val currentEnergy = weaponState.optLong("Energy", 0L).coerceIn(0L, maxEnergy)
            if (currentEnergy >= maxEnergy) return null

            val requestedRestore = runCatching { Math.multiplyExact(restorePerItem, count.toLong()) }
                .getOrDefault(Long.MAX_VALUE)
            val energyAfter = currentEnergy + minOf(requestedRestore, maxEnergy - currentEnergy)
            val newCount = ownedCount - count
            val now = System.currentTimeMillis()
            if (newCount == 0) {
                if (db.delete(
                    "role_inventory", "role_id = ? AND item_id = ?",
                    arrayOf(roleId.toString(), consumableItemId.toString())
                ) != 1) return null
            } else {
                if (db.update(
                    "role_inventory", ContentValues().apply {
                        put("item_count", newCount); put("updated_at", now)
                    }, "role_id = ? AND item_id = ?",
                    arrayOf(roleId.toString(), consumableItemId.toString())
                ) != 1) return null
            }

            weaponState.put("Level", level)
            weaponState.put("Energy", energyAfter)
            items.put(weaponKey, weaponState)
            root.put("Items", items)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", "magic_weapon_energy")
                put("value", root.toString())
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            val consumedItem = InventoryItem(
                consumableItemId, itemSn, newCount, inventory[2], inventory[3], inventory[4]
            )
            return MagicWeaponEnergyUseResult(
                InventoryChange(consumedItem, isNew = false, isDeleted = newCount == 0),
                weaponItemId, level, energyAfter, maxEnergy
            )
        } catch (_: Exception) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /** C# RoleDb.SaveEquip parity: replace the complete equipped-slot snapshot atomically. */
    fun replaceEquipment(roleId: Long, items: List<EquippedItem>): Boolean {
        if (!hasValidEquipmentSnapshot(roleId, items)) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("role_equipment", "role_id = ?", arrayOf(roleId.toString()))
            val now = System.currentTimeMillis()
            items.forEach { item ->
                db.insertOrThrow("role_equipment", null, ContentValues().apply {
                    put("item_id", item.itemId)
                    put("role_id", roleId)
                    put("slot_id", item.slotId)
                    put("item_sn", item.itemSn)
                    put("quality", item.quality)
                    put("refine_level", item.refineLevel)
                    put("updated_at", now)
                })
                db.insertWithOnConflict("role_equipment_item_state", null, ContentValues().apply {
                    put("role_id", roleId); put("item_id", item.itemId)
                    put("refine_level", item.refineLevel); put("updated_at", now)
                }, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
            return true
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Atomically moves one non-stackable inventory equipment instance into a slot.
     * Replaced equipment is returned to the same inventory with its persistent item ID.
     */
    fun equipInventoryItem(roleId: Long, itemId: Long, itemSn: Int, slotId: Int): List<EquippedItem>? {
        if (roleId <= 0L || itemId <= 0L || itemSn <= 0 || slotId <= 0) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val inventory = db.rawQuery(
                "SELECT item_count, bag_type, page_id, quality, item_sn FROM role_inventory WHERE role_id = ? AND item_id = ? LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst()) null else intArrayOf(cursor.getInt(0), cursor.getInt(1), cursor.getInt(2), cursor.getInt(3), cursor.getInt(4))
            } ?: return null
            // Never trust a client-supplied item SN: bind it to the owned persistent inventory row.
            if (inventory[4] != itemSn) return null
            // Only the main bag can equip. Warehouse/other pages must be moved first.
            if (inventory[1] != 1 || inventory[2] != 0) return null
            // Equipment instances are unique; never split a stack or silently lose its identity.
            if (inventory[0] != 1) return null
            // Repair-safe invariant: an item instance may occupy at most one equipment slot.
            val alreadyEquipped = db.rawQuery(
                "SELECT 1 FROM role_equipment WHERE role_id = ? AND item_id = ? LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { it.moveToFirst() }
            if (alreadyEquipped) return null

            val old = db.rawQuery(
                "SELECT item_id, item_sn, quality, bag_type, page_id, refine_level FROM role_equipment WHERE role_id = ? AND slot_id = ? LIMIT 1",
                arrayOf(roleId.toString(), slotId.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst()) null else longArrayOf(cursor.getLong(0), cursor.getInt(1).toLong(), cursor.getInt(2).toLong(), cursor.getInt(3).toLong(), cursor.getInt(4).toLong(), cursor.getInt(5).toLong())
            }
            if (old != null) {
                db.insertWithOnConflict("role_equipment_item_state", null, ContentValues().apply {
                    put("role_id", roleId); put("item_id", old[0])
                    put("refine_level", old[5].toInt()); put("updated_at", System.currentTimeMillis())
                }, SQLiteDatabase.CONFLICT_REPLACE)
                db.delete("role_equipment", "role_id = ? AND slot_id = ?", arrayOf(roleId.toString(), slotId.toString()))
                db.insertOrThrow("role_inventory", null, ContentValues().apply {
                    put("item_id", old[0]); put("role_id", roleId)
                    put("bag_type", old[3].toInt()); put("page_id", old[4].toInt())
                    put("item_sn", old[1].toInt()); put("item_count", 1)
                    put("quality", old[2].toInt()); put("updated_at", System.currentTimeMillis())
                })
            }
            val removed = db.delete("role_inventory", "role_id = ? AND item_id = ? AND item_count = 1",
                arrayOf(roleId.toString(), itemId.toString()))
            if (removed != 1) return null
            val savedRefineLevel = db.rawQuery(
                "SELECT refine_level FROM role_equipment_item_state WHERE role_id = ? AND item_id = ? LIMIT 1",
                arrayOf(roleId.toString(), itemId.toString())
            ).use { if (it.moveToFirst()) it.getInt(0) else 0 }
            db.insertOrThrow("role_equipment", null, ContentValues().apply {
                put("item_id", itemId); put("role_id", roleId); put("slot_id", slotId)
                put("item_sn", itemSn); put("quality", inventory[3])
                put("refine_level", savedRefineLevel); put("bag_type", inventory[1]); put("page_id", inventory[2]); put("updated_at", System.currentTimeMillis())
            })
            db.setTransactionSuccessful()
            return listEquipment(roleId)
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /** Atomically returns selected equipped instances to the bag; empty slots are ignored. */
    fun unequipSlots(roleId: Long, slotIds: Collection<Int>): List<EquippedItem>? {
        if (roleId <= 0L || slotIds.isEmpty() || slotIds.size > 32 ||
            slotIds.any { it <= 0 } || slotIds.distinct().size != slotIds.size) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            for (slotId in slotIds.distinct()) {
                val item = db.rawQuery(
                    "SELECT item_id, item_sn, quality, bag_type, page_id, refine_level FROM role_equipment WHERE role_id = ? AND slot_id = ? LIMIT 1",
                    arrayOf(roleId.toString(), slotId.toString())
                ).use { cursor ->
                    if (!cursor.moveToFirst()) null else longArrayOf(cursor.getLong(0), cursor.getInt(1).toLong(), cursor.getInt(2).toLong(), cursor.getInt(3).toLong(), cursor.getInt(4).toLong(), cursor.getInt(5).toLong())
                } ?: continue
                db.insertWithOnConflict("role_equipment_item_state", null, ContentValues().apply {
                    put("role_id", roleId); put("item_id", item[0])
                    put("refine_level", item[5].toInt()); put("updated_at", System.currentTimeMillis())
                }, SQLiteDatabase.CONFLICT_REPLACE)
                db.delete("role_equipment", "role_id = ? AND slot_id = ?", arrayOf(roleId.toString(), slotId.toString()))
                db.insertOrThrow("role_inventory", null, ContentValues().apply {
                    put("item_id", item[0]); put("role_id", roleId)
                    put("bag_type", item[3].toInt()); put("page_id", item[4].toInt())
                    put("item_sn", item[1].toInt()); put("item_count", 1)
                    put("quality", item[2].toInt()); put("updated_at", System.currentTimeMillis())
                })
            }
            db.setTransactionSuccessful()
            return listEquipment(roleId)
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    fun listInventory(roleId: Long): List<InventoryItem> = readableDatabase.rawQuery(
        "SELECT item_id, item_sn, item_count, bag_type, page_id, quality FROM role_inventory WHERE role_id = ? ORDER BY item_id",
        arrayOf(roleId.toString())
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) add(InventoryItem(
                cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
            ))
        }
    }

    /**
     * C# RoleDb.SaveBag parity: replace the complete bag snapshot atomically while
     * preserving each item instance ID. Repeated item SNs are valid separate rows.
     */
    fun replaceInventory(roleId: Long, items: List<InventoryItem>): Boolean {
        if (!hasUniqueInventoryItemIds(items) ||
            items.any { isClientMagicTreasure(it.itemSn) && it.count != 1 }) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("role_inventory", "role_id = ?", arrayOf(roleId.toString()))
            val now = System.currentTimeMillis()
            items.forEach { item ->
                db.insertOrThrow("role_inventory", null, ContentValues().apply {
                    put("item_id", item.itemId)
                    put("role_id", roleId)
                    put("bag_type", item.bagType)
                    put("page_id", item.pageId)
                    put("item_sn", item.itemSn)
                    put("item_count", item.count)
                    put("quality", item.quality)
                    put("updated_at", now)
                })
            }
            db.setTransactionSuccessful()
            return true
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    /** Read-only audit of role 1's original magic-treasure instance; never repairs or mutates it. */
    private fun logRoleOneMagicTreasureState(roleId: Long) {
        if (roleId != 1L) return
        val db = readableDatabase
        val inventory = db.rawQuery(
            "SELECT item_id, item_sn, item_count, bag_type, page_id, quality FROM role_inventory WHERE role_id=? AND item_sn=70013111 ORDER BY item_id",
            arrayOf(roleId.toString())
        ).use { c ->
            buildList {
                while (c.moveToNext()) add(
                    "id=${c.getLong(0)},sn=${c.getInt(1)},count=${c.getInt(2)},bag=${c.getInt(3)},page=${c.getInt(4)},quality=${c.getInt(5)}"
                )
            }
        }
        val equipped = db.rawQuery(
            "SELECT item_id, item_sn, slot_id, quality, refine_level FROM role_equipment WHERE role_id=? AND item_sn=70013111 ORDER BY slot_id",
            arrayOf(roleId.toString())
        ).use { c ->
            buildList {
                while (c.moveToNext()) add(
                    "id=${c.getLong(0)},sn=${c.getInt(1)},slot=${c.getInt(2)},quality=${c.getInt(3)},refine=${c.getInt(4)}"
                )
            }
        }
        val equipmentItemStates = db.rawQuery(
            "SELECT s.item_id, s.refine_level FROM role_equipment_item_state s " +
                "INNER JOIN role_equipment e ON e.role_id=s.role_id AND e.item_id=s.item_id " +
                "WHERE s.role_id=? AND e.item_sn=70013111 ORDER BY s.item_id",
            arrayOf(roleId.toString())
        ).use { c ->
            buildList { while (c.moveToNext()) add("id=${c.getLong(0)},refine=${c.getInt(1)}") }
        }
        val grantExists = db.rawQuery(
            "SELECT 1 FROM inventory_grants WHERE role_id=? AND grant_key='role-1-magic-treasure-main-70013111-v1' LIMIT 1",
            arrayOf(roleId.toString())
        ).use { it.moveToFirst() }
        val energyRaw = db.rawQuery(
            "SELECT value FROM role_data WHERE role_id=? AND data_key='magic_weapon_energy' LIMIT 1",
            arrayOf(roleId.toString())
        ).use { if (it.moveToFirst()) it.getString(0) else null }
        val bloodRaw = db.rawQuery(
            "SELECT value FROM role_data WHERE role_id=? AND data_key='magic_weapon_blood_refine' LIMIT 1",
            arrayOf(roleId.toString())
        ).use { if (it.moveToFirst()) it.getString(0) else null }
        val energyItems = runCatching {
            JSONObject(energyRaw.orEmpty()).optJSONObject("Items")?.let { obj ->
                buildList { val keys=obj.keys(); while(keys.hasNext()) add(keys.next()) }
            }.orEmpty()
        }.getOrDefault(emptyList())
        val bloodItems = runCatching {
            JSONObject(bloodRaw.orEmpty()).optJSONObject("Items")?.let { obj ->
                buildList { val keys=obj.keys(); while(keys.hasNext()) add(keys.next()) }
            }.orEmpty()
        }.getOrDefault(emptyList())
        android.util.Log.i(
            "ZXMagicTreasureAudit",
            "roleId=1 itemSn=70013111 grantLedger=$grantExists inventory=${inventory.joinToString(";")} " +
                "equipment=${equipped.joinToString(";")} equipmentItemStates=${equipmentItemStates.joinToString(";")} " +
                "energyItemKeys=${energyItems.joinToString(",")} bloodRefineItemKeys=${bloodItems.joinToString(",")}"
        )
    }

    /**
     * C# State.cs -> LoadPlayerState parity: seed missing copper/silver balances,
     * but grant the five-item starter medicine only to a genuinely fresh role.
     */
    fun ensureStarterInventory(roleId: Long) {
        val existingCurrencies = listCurrencies(roleId)
        val defaults = starterCurrencyDefaults(existingCurrencies)
        defaults.filter { (key, amount) -> existingCurrencies[key] != amount }
            .forEach { (key, amount) -> setCurrency(roleId, key, amount) }

        // Protocol test account: grant each currency by its own currency_key.
        // A keyed map prevents duplicate entries for the same currency type.
        // Keep values within the signed 32-bit client range and restrict this to role_id=1.
        if (roleId == 1L) {
            val testCurrenciesByType = linkedMapOf(
                1103 to 500_000_000L, // copper
                1101 to 500_000_000L  // silver
            )
            testCurrenciesByType.forEach { (currencyType, amount) ->
                setCurrency(roleId, currencyType, amount)
            }

            // Explicitly requested role-1 magic-treasure test kit. Each grant is
            // ledger-protected so reconnects never duplicate the treasure/materials.
            addInventoryItems(
                roleId, 70013111, 1, 0, 1,
                grantKey = "role-1-magic-treasure-main-70013111-v1"
            )
            // Repair the role-1 main treasure if an older build left the grant ledger
            // behind after deleting the actual item instance. Check both inventory and
            // equipment so a legitimately equipped instance is never duplicated/replaced.
            val hasMainTreasureInstance = readableDatabase.rawQuery(
                "SELECT 1 FROM role_inventory WHERE role_id=? AND item_sn=70013111 " +
                    "UNION ALL SELECT 1 FROM role_equipment WHERE role_id=? AND item_sn=70013111 LIMIT 1",
                arrayOf(roleId.toString(), roleId.toString())
            ).use { it.moveToFirst() }
            val mainTreasureRepair = if (hasMainTreasureInstance) {
                "present"
            } else {
                val restored = addInventoryItem(roleId, 70013111, 1, 0, 1)
                if (restored != null) "restored:itemId=${restored.item.itemId}" else "restore_failed"
            }
            android.util.Log.i(
                "ZXMagicTreasureAudit",
                "roleId=1 mainTreasureConsistency=$mainTreasureRepair"
            )
            // The magic-treasure system occupies three real equipment positions:
            // 31 = main treasure, 32 = first attachment, 33 = second attachment.
            // Use the universal level-1 items from the original equipment config.
            listOf(20013211, 20013311).forEach { itemSn ->
                addInventoryItems(
                    roleId, itemSn, 1, 0, 1,
                    grantKey = "role-1-magic-treasure-attachment-$itemSn-v1"
                )
            }
            // Enchant consumables are separate from the three wearable equipment pieces.
            (203680..203685).forEach { itemSn ->
                addInventoryItems(
                    roleId, itemSn, 10, 0, 999,
                    grantKey = "role-1-magic-treasure-enchant-material-$itemSn-v1"
                )
            }
            // Original conf_Item: addMagicTreasureEXP items (500 / 5,500 EXP).
            listOf(203659, 203660).forEach { itemSn ->
                addInventoryItems(
                    roleId, itemSn, 10, 0, 999,
                    grantKey = "role-1-magic-treasure-exp-material-$itemSn-v1"
                )
            }
            // Original conf_MagicTreasureBloodRef: nine dedicated blood-refine
            // materials, one for each source attribute ID 131/141/11/711/1261/1281/1301/1271/1291.
            // Keep these distinct from enchant and EXP materials; grant once to role 1.
            (203826..203834).forEach { itemSn ->
                addInventoryItems(
                    roleId, itemSn, 10, 0, 999,
                    grantKey = "role-1-magic-treasure-blood-refine-material-$itemSn-v1"
                )
            }
            // Existing role-1 databases may already have the v1 grant ledger from
            // an earlier server build. Top up each blood-refine material to 10 once,
            // without duplicating materials already present in the bag.
            (203826..203834).forEach { itemSn ->
                val currentCount = listInventory(roleId)
                    .filter { it.itemSn == itemSn && it.bagType == 1 }
                    .sumOf { it.count }
                val missingCount = (10 - currentCount).coerceAtLeast(0)
                if (missingCount > 0) {
                    addInventoryItems(
                        roleId, itemSn, missingCount, 0, 999,
                        grantKey = "role-1-magic-treasure-blood-refine-material-$itemSn-topup-v2"
                    )
                }
            }
        }

        logRoleOneMagicTreasureState(roleId)
        val inventoryEmpty = listInventory(roleId).isEmpty()
        // Role 1 is a currency-only protocol test character: do not issue equipment,
        // starter medicine, or any other inventory item to it.
        if (roleId != 1L && shouldGrantStarterMedicine(existingCurrencies, inventoryEmpty)) {
            addInventoryItem(roleId, 203479, 5, 0, 999)
        }
    }

    /** Magic treasures are per-instance objects: each copy needs its own persistent itemId. */
    private fun insertUniqueMagicWeaponItems(
        db: SQLiteDatabase, roleId: Long, itemSn: Int, count: Int,
        quality: Int, bagType: Int, pageId: Int, now: Long
    ): List<InventoryChange> {
        require(isClientMagicTreasure(itemSn) && count > 0)
        return buildList {
            repeat(count) {
                val itemId = nextGlobalItemId(db)
                db.insertOrThrow("role_inventory", null, ContentValues().apply {
                    put("item_id", itemId)
                    put("role_id", roleId)
                    put("bag_type", bagType)
                    put("page_id", pageId)
                    put("item_sn", itemSn)
                    put("item_count", 1)
                    put("quality", quality)
                    put("updated_at", now)
                })
                add(InventoryChange(InventoryItem(itemId, itemSn, 1, bagType, pageId, quality), true))
            }
        }
    }

    fun addInventoryItem(
        roleId: Long, itemSn: Int, count: Int, quality: Int, overlap: Int,
        bagType: Int = 1, pageId: Int = 0
    ): InventoryChange? {
        if (count <= 0 || overlap <= 0) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            if (isClientMagicTreasure(itemSn)) {
                if (count != 1) return null
                val unique = insertUniqueMagicWeaponItems(
                    db, roleId, itemSn, 1, quality, bagType, pageId, System.currentTimeMillis()
                ).single()
                db.setTransactionSuccessful()
                return unique
            }
            val existing = db.rawQuery(
                "SELECT item_id, item_count FROM role_inventory WHERE role_id = ? AND bag_type = ? AND page_id = ? AND item_sn = ? LIMIT 1",
                arrayOf(roleId.toString(), bagType.toString(), pageId.toString(), itemSn.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) to cursor.getInt(1) else null }
            val now = System.currentTimeMillis()
            val change = if (existing != null) {
                val nextCount = minOf(overlap, existing.second + count)
                if (nextCount <= existing.second) return null
                db.update("role_inventory", ContentValues().apply {
                    put("item_count", nextCount)
                    put("quality", quality)
                    put("updated_at", now)
                }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), existing.first.toString()))
                InventoryChange(InventoryItem(existing.first, itemSn, nextCount, bagType, pageId, quality), false)
            } else {
                val id = nextGlobalItemId(db)
                db.insertOrThrow("role_inventory", null, ContentValues().apply {
                    put("item_id", id)
                    put("role_id", roleId)
                    put("bag_type", bagType)
                    put("page_id", pageId)
                    put("item_sn", itemSn)
                    put("item_count", minOf(overlap, count))
                    put("quality", quality)
                    put("updated_at", now)
                })
                InventoryChange(InventoryItem(id, itemSn, minOf(overlap, count), bagType, pageId, quality), true)
            }
            db.setTransactionSuccessful()
            return change
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Adds the full item count while respecting source-configured stack limits.
     * Existing stacks of the same quality are filled first; any remainder is split
     * into additional inventory rows in the same SQLite transaction.
     */
    fun addInventoryItems(
        roleId: Long, itemSn: Int, count: Int, quality: Int, overlap: Int,
        bagType: Int = 1, pageId: Int = 0, grantKey: String? = null
    ): List<InventoryChange>? {
        if (count <= 0 || overlap <= 0 || grantKey?.let { it.isBlank() || it.length > 128 } == true) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            if (grantKey != null) {
                val priorRoleId = db.rawQuery(
                    "SELECT role_id FROM inventory_grants WHERE grant_key = ? LIMIT 1",
                    arrayOf(grantKey)
                ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else null }
                if (priorRoleId != null) {
                    if (priorRoleId != roleId) return null
                    db.setTransactionSuccessful()
                    return emptyList()
                }
                db.insertOrThrow("inventory_grants", null, ContentValues().apply {
                    put("grant_key", grantKey)
                    put("role_id", roleId)
                    put("created_at", System.currentTimeMillis())
                })
            }
            val now = System.currentTimeMillis()
            if (isClientMagicTreasure(itemSn)) {
                val uniqueItems = insertUniqueMagicWeaponItems(db, roleId, itemSn, count, quality, bagType, pageId, now)
                db.setTransactionSuccessful()
                return uniqueItems
            }
            var remaining = count
            val changes = mutableListOf<InventoryChange>()
            val existing = db.rawQuery(
                "SELECT item_id, item_count FROM role_inventory WHERE role_id = ? AND bag_type = ? AND page_id = ? AND item_sn = ? AND quality = ? ORDER BY item_id",
                arrayOf(roleId.toString(), bagType.toString(), pageId.toString(), itemSn.toString(), quality.toString())
            ).use { cursor ->
                buildList {
                    while (cursor.moveToNext()) add(cursor.getLong(0) to cursor.getInt(1))
                }
            }
            for ((itemId, currentCount) in existing) {
                if (remaining <= 0) break
                val added = minOf(remaining, (overlap - currentCount).coerceAtLeast(0))
                if (added <= 0) continue
                val nextCount = currentCount + added
                db.update("role_inventory", ContentValues().apply {
                    put("item_count", nextCount)
                    put("updated_at", now)
                }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), itemId.toString()))
                changes += InventoryChange(
                    InventoryItem(itemId, itemSn, nextCount, bagType, pageId, quality),
                    false
                )
                remaining -= added
            }
            splitInventoryCount(remaining, overlap).forEach { chunk ->
                val nextId = nextGlobalItemId(db)
                db.insertOrThrow("role_inventory", null, ContentValues().apply {
                    put("item_id", nextId)
                    put("role_id", roleId)
                    put("bag_type", bagType)
                    put("page_id", pageId)
                    put("item_sn", itemSn)
                    put("item_count", chunk)
                    put("quality", quality)
                    put("updated_at", now)
                })
                changes += InventoryChange(
                    InventoryItem(nextId, itemSn, chunk, bagType, pageId, quality),
                    true
                )
            }
            db.setTransactionSuccessful()
            return changes
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /**
     * C# EquipGrow.HandleEquipGrow(37404): consume one unit for each requested item instance,
     * then credit only configured RecoverValue. Inventory and currency commit atomically.
     */
    fun decomposeEquipment(
        roleId: Long,
        itemIds: List<Long>,
        recoveryValues: Map<Int, Pair<Int, Long>>
    ): EquipmentDecomposeResult? {
        if (roleId <= 0L) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val requestedIds = itemIds.filter { it > 0L }.take(64)
            val requestedItems = requestedIds.mapNotNull { itemId ->
                db.rawQuery(
                    "SELECT item_id, item_sn, item_count, bag_type, page_id, quality FROM role_inventory WHERE role_id = ? AND item_id = ? LIMIT 1",
                    arrayOf(roleId.toString(), itemId.toString())
                ).use { cursor ->
                    if (!cursor.moveToFirst()) null else InventoryItem(
                        cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                        cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                    )
                }
            }
            // The currently bundled recovery table is a subset of the original items.tsv.
            // Never consume an item whose source recovery row is not yet available in the APK.
            if (requestedItems.any { it.count > 0 && it.itemSn !in recoveryValues }) {
                val copper = db.rawQuery(
                    "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = 1103 LIMIT 1",
                    arrayOf(roleId.toString())
                ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }
                db.setTransactionSuccessful()
                return EquipmentDecomposeResult(emptyList(), 1103, 0L, copper)
            }
            val changes = mutableListOf<InventoryChange>()
            var currencyKey = 1103
            var total = 0L
            requestedIds.forEach { itemId ->
                val item = db.rawQuery(
                    "SELECT item_id, item_sn, item_count, bag_type, page_id, quality FROM role_inventory WHERE role_id = ? AND item_id = ? LIMIT 1",
                    arrayOf(roleId.toString(), itemId.toString())
                ).use { cursor ->
                    if (!cursor.moveToFirst()) null else InventoryItem(
                        cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                        cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                    )
                } ?: return@forEach
                if (item.count <= 0) return@forEach
                val remaining = item.count - 1
                if (remaining == 0) {
                    db.delete("role_inventory", "role_id = ? AND item_id = ?",
                        arrayOf(roleId.toString(), itemId.toString()))
                } else {
                    db.update("role_inventory", ContentValues().apply {
                        put("item_count", remaining)
                        put("updated_at", System.currentTimeMillis())
                    }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), itemId.toString()))
                }
                changes += InventoryChange(item.copy(count = remaining), false, remaining == 0)
                val recovery = recoveryValues[item.itemSn]
                if (recovery != null && recovery.second > 0L) {
                    currencyKey = recovery.first.takeIf { it > 0 } ?: 1103
                    total = Math.addExact(total, recovery.second)
                }
            }
            val balance = if (total > 0L) {
                val current = db.rawQuery(
                    "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
                    arrayOf(roleId.toString(), currencyKey.toString())
                ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }
                val next = Math.addExact(current, total)
                db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("currency_key", currencyKey)
                    put("amount", next)
                    put("updated_at", System.currentTimeMillis())
                }, SQLiteDatabase.CONFLICT_REPLACE)
                next
            } else {
                db.rawQuery(
                    "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
                    arrayOf(roleId.toString(), currencyKey.toString())
                ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }
            }
            db.setTransactionSuccessful()
            return EquipmentDecomposeResult(changes, currencyKey, total, balance)
        } finally {
            db.endTransaction()
        }
    }


    /**
     * Atomically consumes all configured production materials and grants the output item.
     * The caller must validate the source recipe and character level before invoking this method.
     */
    fun produceInventoryItems(
        roleId: Long,
        recipeSn: Int,
        requirements: Map<Int, Int>,
        productSn: Int,
        productCount: Int,
        overlap: Int,
        quality: Int = 0
    ): List<InventoryChange>? {
        if (roleId <= 0L || recipeSn <= 0 || requirements.isEmpty() || productSn <= 0 ||
            productCount <= 0 || overlap <= 0 || quality < 0 ||
            requirements.any { (sn, count) -> sn <= 0 || count <= 0 }) return null
        val normalized = requirements.toSortedMap()
        val db = writableDatabase
        db.beginTransaction()
        try {
            val materialRows = linkedMapOf<Int, List<InventoryItem>>()
            for ((itemSn, requiredCount) in normalized) {
                val rows = db.rawQuery(
                    "SELECT item_id, item_sn, item_count, bag_type, page_id, quality FROM role_inventory WHERE role_id = ? AND bag_type = 1 AND page_id = 0 AND item_sn = ? ORDER BY item_id",
                    arrayOf(roleId.toString(), itemSn.toString())
                ).use { cursor ->
                    buildList {
                        while (cursor.moveToNext()) add(InventoryItem(
                            cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                            cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                        ))
                    }
                }
                if (rows.sumOf { it.count.toLong() } < requiredCount.toLong()) return null
                materialRows[itemSn] = rows
            }
            val existingOutputCount = db.rawQuery(
                "SELECT COALESCE(SUM(item_count), 0) FROM role_inventory WHERE role_id = ? AND bag_type = 1 AND page_id = 0 AND item_sn = ?",
                arrayOf(roleId.toString(), productSn.toString())
            ).use { cursor -> cursor.moveToFirst(); cursor.getLong(0) }
            if (!isClientMagicTreasure(productSn) &&
                existingOutputCount + productCount.toLong() > overlap.toLong()) return null

            val now = System.currentTimeMillis()
            val changes = mutableListOf<InventoryChange>()
            for ((itemSn, requiredCount) in normalized) {
                var remaining = requiredCount
                for (item in materialRows.getValue(itemSn)) {
                    if (remaining <= 0) break
                    val consumed = minOf(remaining, item.count)
                    val left = item.count - consumed
                    if (left == 0) {
                        db.delete("role_inventory", "role_id = ? AND item_id = ?",
                            arrayOf(roleId.toString(), item.itemId.toString()))
                        changes += InventoryChange(item.copy(count = 0), false, true)
                    } else {
                        db.update("role_inventory", ContentValues().apply {
                            put("item_count", left)
                            put("updated_at", now)
                        }, "role_id = ? AND item_id = ?",
                            arrayOf(roleId.toString(), item.itemId.toString()))
                        changes += InventoryChange(item.copy(count = left), false, false)
                    }
                    remaining -= consumed
                }
                check(remaining == 0) { "Production material changed during transaction" }
            }

            if (isClientMagicTreasure(productSn)) {
                changes += insertUniqueMagicWeaponItems(db, roleId, productSn, productCount, quality, 1, 0, now)
                // Do not merge instance-based magic treasures into a stack.
            } else {
            // The original server indexes its bag by item SN only (Session.Items[sn]),
            // not by (SN, quality). Reuse that one slot even if imported data carries
            // a stale quality value; the current conf_Item quality is authoritative.
            val output = db.rawQuery(
                "SELECT item_id, item_count FROM role_inventory WHERE role_id = ? AND bag_type = 1 AND page_id = 0 AND item_sn = ? ORDER BY item_id LIMIT 1",
                arrayOf(roleId.toString(), productSn.toString())
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getLong(0) to cursor.getInt(1) else null
            }
            if (output != null) {
                val nextCount = output.second + productCount
                check(nextCount <= overlap)
                db.update("role_inventory", ContentValues().apply {
                    put("item_count", nextCount)
                    put("quality", quality)
                    put("updated_at", now)
                }, "role_id = ? AND item_id = ?",
                    arrayOf(roleId.toString(), output.first.toString()))
                changes += InventoryChange(
                    InventoryItem(output.first, productSn, nextCount, 1, 0, quality), false, false
                )
            } else {
                val itemId = nextGlobalItemId(db)
                db.insertOrThrow("role_inventory", null, ContentValues().apply {
                    put("item_id", itemId)
                    put("role_id", roleId)
                    put("bag_type", 1)
                    put("page_id", 0)
                    put("item_sn", productSn)
                    put("item_count", productCount)
                    put("quality", quality)
                    put("updated_at", now)
                })
                changes += InventoryChange(
                    InventoryItem(itemId, productSn, productCount, 1, 0, quality), true, false
                )
            }
            }
            // Persist the source C# produce_log fields in the same transaction as material
            // consumption and product delivery, so a crash cannot split the inventory and ledger.
            val previousLog = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'produce_log' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
            val log = previousLog?.let { JSONObject(it) } ?: JSONObject()
            val nextProduceCount = Math.addExact(log.optInt("ProduceCount", 0), 1)
            log.put("ProduceCount", nextProduceCount)
                .put("LastSn", recipeSn)
                .put("LastCount", productCount)
                .put("LastAt", now / 1000L)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId)
                put("data_key", "produce_log")
                put("value", log.toString())
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)

            db.setTransactionSuccessful()
            return changes
        } catch (_: android.database.sqlite.SQLiteException) {
            return null
        } finally {
            db.endTransaction()
        }
    }


    data class ItemExchangeGrant(val itemSn: Int, val count: Int, val quality: Int, val overlap: Int)
    data class ItemExchangeTransactionResult(
        val newCount: Int,
        val inventoryChanges: List<InventoryChange>,
        val currencyBalances: Map<Int, Long>
    )

    /**
     * Atomically applies an exchange or personal-buy claim. The counter, material
     * consumption, currency changes and all reward grants commit or roll back together.
     * counterField is "times" (exchangeSn) or "buys" (actSn:index).
     */
    fun transactItemExchange(
        roleId: Long,
        counterField: String,
        counterKey: String,
        requestedCount: Int,
        maxCount: Int,
        materialCounts: Map<Int, Int>,
        grants: List<ItemExchangeGrant>
    ): ItemExchangeTransactionResult? {
        if (roleId <= 0L || counterField !in setOf("times", "buys") ||
            counterKey.isBlank() || counterKey.length > 64 ||
            requestedCount !in 1..100 || maxCount <= 0 || grants.isEmpty() ||
            materialCounts.any { (sn, count) -> sn <= 0 || count <= 0 } ||
            grants.any { it.itemSn <= 0 || it.count <= 0 || it.quality < 0 || it.overlap <= 0 }) return null

        val db = writableDatabase
        db.beginTransaction()
        try {
            val prior = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'item_exchange' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val state = prior?.let { JSONObject(it) } ?: JSONObject()
            val storageField = if (counterField == "times") "Times" else "Buys"
            val counters = state.optJSONObject(storageField) ?: state.optJSONObject(counterField) ?: JSONObject()
            val current = counters.optInt(counterKey, 0)
            val next = Math.addExact(current, requestedCount)
            if (current < 0 || next > maxCount) return null

            val normalizedMaterials = materialCounts.toSortedMap()
            val inventoryMaterials = linkedMapOf<Int, List<InventoryItem>>()
            val currencyBalances = linkedMapOf<Int, Long>()
            for ((sn, perUse) in normalizedMaterials) {
                val required = Math.multiplyExact(perUse, requestedCount)
                if (sn in 1100..1199) {
                    val balance = db.rawQuery(
                        "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
                        arrayOf(roleId.toString(), sn.toString())
                    ).use { if (it.moveToFirst()) it.getLong(0) else 0L }
                    if (balance < required.toLong()) return null
                    currencyBalances[sn] = balance
                } else {
                    val rows = db.rawQuery(
                        """SELECT item_id, item_sn, item_count, bag_type, page_id, quality
                           FROM role_inventory WHERE role_id = ? AND bag_type = 1 AND page_id = 0 AND item_sn = ?
                           ORDER BY item_id""",
                        arrayOf(roleId.toString(), sn.toString())
                    ).use { cursor ->
                        buildList {
                            while (cursor.moveToNext()) add(InventoryItem(
                                cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                                cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                            ))
                        }
                    }
                    if (rows.sumOf { it.count.toLong() } < required.toLong()) return null
                    inventoryMaterials[sn] = rows
                }
            }

            val now = System.currentTimeMillis()
            val changes = mutableListOf<InventoryChange>()
            for ((sn, perUse) in normalizedMaterials) {
                val required = Math.multiplyExact(perUse, requestedCount)
                if (sn in 1100..1199) {
                    val nextBalance = currencyBalances.getValue(sn) - required.toLong()
                    db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                        put("role_id", roleId); put("currency_key", sn)
                        put("amount", nextBalance); put("updated_at", now)
                    }, SQLiteDatabase.CONFLICT_REPLACE)
                    currencyBalances[sn] = nextBalance
                } else {
                    var remaining = required
                    for (item in inventoryMaterials.getValue(sn)) {
                        if (remaining <= 0) break
                        val consumed = minOf(remaining, item.count)
                        val left = item.count - consumed
                        if (left == 0) {
                            db.delete("role_inventory", "role_id = ? AND item_id = ?",
                                arrayOf(roleId.toString(), item.itemId.toString()))
                            changes += InventoryChange(item.copy(count = 0), false, true)
                        } else {
                            db.update("role_inventory", ContentValues().apply {
                                put("item_count", left); put("updated_at", now)
                            }, "role_id = ? AND item_id = ?",
                                arrayOf(roleId.toString(), item.itemId.toString()))
                            changes += InventoryChange(item.copy(count = left), false, false)
                        }
                        remaining -= consumed
                    }
                    check(remaining == 0) { "Exchange material changed during transaction" }
                }
            }

            // Match StrongHold.cs::ShGrant + State.cs::GiveItem exactly: each award row
            // is granted once per requested exchange, in source order. The bag is keyed
            // by item SN only; an existing stack is capped, while a newly-created stack
            // receives the requested count as-is. Do not split one GiveItem call into stacks.
            repeat(requestedCount) {
                for (grant in grants) {
                    val itemSn = grant.itemSn
                    val quality = grant.quality
                    if (itemSn in 1100..1199) {
                        val old = db.rawQuery(
                            "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
                            arrayOf(roleId.toString(), itemSn.toString())
                        ).use { if (it.moveToFirst()) it.getLong(0) else 0L }
                        val nextBalance = Math.addExact(old, grant.count.toLong())
                        db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                            put("role_id", roleId); put("currency_key", itemSn)
                            put("amount", nextBalance); put("updated_at", now)
                        }, SQLiteDatabase.CONFLICT_REPLACE)
                        currencyBalances[itemSn] = nextBalance
                    } else if (isClientMagicTreasure(itemSn)) {
                        changes += insertUniqueMagicWeaponItems(
                            db, roleId, itemSn, grant.count, quality, 1, 0, now
                        )
                    } else {
                        val existing = db.rawQuery(
                            """SELECT item_id, item_count FROM role_inventory
                               WHERE role_id = ? AND bag_type = 1 AND page_id = 0 AND item_sn = ?
                               ORDER BY item_id""",
                            arrayOf(roleId.toString(), itemSn.toString())
                        ).use { cursor ->
                            buildList { while (cursor.moveToNext()) add(cursor.getLong(0) to cursor.getInt(1)) }
                        }
                        if (existing.isNotEmpty()) {
                            val itemId = existing.first().first
                            val existingCount = existing.sumOf { it.second.toLong() }
                                .coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                            val updated = giveItemNextCount(existingCount, grant.count, grant.overlap)
                            db.update("role_inventory", ContentValues().apply {
                                put("item_count", updated); put("quality", quality); put("updated_at", now)
                            }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), itemId.toString()))
                            changes += InventoryChange(
                                InventoryItem(itemId, itemSn, updated, 1, 0, quality), false
                            )
                            existing.drop(1).forEach { (duplicateId, _) ->
                                db.delete("role_inventory", "role_id = ? AND item_id = ?",
                                    arrayOf(roleId.toString(), duplicateId.toString()))
                                changes += InventoryChange(
                                    InventoryItem(duplicateId, itemSn, 0, 1, 0, quality), false, true
                                )
                            }
                        } else {
                            val itemId = nextGlobalItemId(db)
                            db.insertOrThrow("role_inventory", null, ContentValues().apply {
                                put("item_id", itemId); put("role_id", roleId); put("bag_type", 1)
                                put("page_id", 0); put("item_sn", itemSn); put("item_count", grant.count)
                                put("quality", quality); put("updated_at", now)
                            })
                            changes += InventoryChange(
                                InventoryItem(itemId, itemSn, grant.count, 1, 0, quality), true
                            )
                        }
                    }
                }
            }

            counters.put(counterKey, next)
            state.remove(counterField)
            state.put(storageField, counters)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "item_exchange")
                put("value", state.toString()); put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return ItemExchangeTransactionResult(next, changes, currencyBalances)
        } catch (_: android.database.sqlite.SQLiteException) {
            return null
        } catch (_: org.json.JSONException) {
            return null
        } catch (_: ArithmeticException) {
            return null
        } finally {
            db.endTransaction()
        }
    }

    /** Consumes by persistent itemId; also accepts itemSn for older clients/scripts. */
    fun consumeInventoryItem(roleId: Long, requestedId: Long, count: Int): InventoryChange? {
        if (count <= 0) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            fun find(where: String, args: Array<String>): InventoryItem? = db.rawQuery(
                "SELECT item_id, item_sn, item_count, bag_type, page_id, quality FROM role_inventory WHERE role_id = ? AND $where LIMIT 1",
                arrayOf(roleId.toString(), *args)
            ).use { cursor ->
                if (!cursor.moveToFirst()) null else InventoryItem(
                    cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                    cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                )
            }
            val item = find("item_id = ?", arrayOf(requestedId.toString()))
                ?: (if (requestedId in 1..Int.MAX_VALUE.toLong()) find("item_sn = ?", arrayOf(requestedId.toString())) else null)
                ?: return null
            if (item.count < count) return null
            val remaining = item.count - count
            val change = if (remaining == 0) {
                db.delete("role_inventory", "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), item.itemId.toString()))
                InventoryChange(item.copy(count = 0), false, true)
            } else {
                db.update("role_inventory", ContentValues().apply {
                    put("item_count", remaining)
                    put("updated_at", System.currentTimeMillis())
                }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), item.itemId.toString()))
                InventoryChange(item.copy(count = remaining), false, false)
            }
            db.setTransactionSuccessful()
            return change
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Atomically consumes NPC-sale inventory rows, credits copper, and updates role_data/npc_shop.
     * The reference server stores the same sale ledger beside the inventory and currency state.
     */
    fun sellNpcItems(
        roleId: Long,
        requests: List<Pair<Long, Int>>,
        recoveryValues: Map<Int, Long>,
        nowSeconds: Long,
        qualityValues: Map<Int, Int> = emptyMap()
    ): NpcSaleBatchResult? {
        if (roleId <= 0L) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val ledgerJson = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'npc_shop' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            var ledger = NpcShopLedger.decode(ledgerJson)
            val changes = ArrayList<InventoryChange>()
            var total = 0L
            requests.forEach { (itemId, requestedCount) ->
                val count = if (requestedCount > 0) requestedCount else 1
                if (itemId <= 0L) return@forEach
                val item = db.rawQuery(
                    "SELECT item_id, item_sn, item_count, bag_type, page_id, quality FROM role_inventory WHERE role_id = ? AND item_id = ? LIMIT 1",
                    arrayOf(roleId.toString(), itemId.toString())
                ).use { cursor ->
                    if (!cursor.moveToFirst()) null else InventoryItem(
                        cursor.getLong(0), cursor.getInt(1), cursor.getInt(2),
                        cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)
                    )
                } ?: return@forEach
                if (item.count < count) return@forEach
                val sourceQuality = qualityValues[item.itemSn] ?: item.quality
                val unit = recoveryValues[item.itemSn] ?: NpcShopRules.unitPrice(0L, sourceQuality)
                val proceeds = try { Math.multiplyExact(unit, count.toLong()) } catch (_: ArithmeticException) { return null }
                total = try { Math.addExact(total, proceeds) } catch (_: ArithmeticException) { return null }
                val remaining = item.count - count
                val change = if (remaining == 0) {
                    db.delete("role_inventory", "role_id = ? AND item_id = ?",
                        arrayOf(roleId.toString(), item.itemId.toString()))
                    InventoryChange(item.copy(count = 0), false, true)
                } else {
                    db.update("role_inventory", ContentValues().apply {
                        put("item_count", remaining)
                        put("updated_at", System.currentTimeMillis())
                    }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), item.itemId.toString()))
                    InventoryChange(item.copy(count = remaining), false, false)
                }
                changes.add(change)
                ledger = NpcShopRules.mergeSale(
                    ledger, item.itemId, item.itemSn, count, unit, nowSeconds, sourceQuality
                )
            }
            val currentCopper = db.rawQuery(
                "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = 1103 LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getLong(0) else 0L }
            val nextCopper = try { Math.addExact(currentCopper, total) } catch (_: ArithmeticException) { return null }
            if (changes.isNotEmpty()) {
                db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                    put("role_id", roleId); put("currency_key", 1103); put("amount", nextCopper)
                    put("updated_at", System.currentTimeMillis())
                }, SQLiteDatabase.CONFLICT_REPLACE)
                db.insertWithOnConflict("role_data", null, ContentValues().apply {
                    put("role_id", roleId); put("data_key", "npc_shop"); put("value", ledger.encode())
                    put("updated_at", System.currentTimeMillis())
                }, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
            return NpcSaleBatchResult(changes, total, nextCopper)
        } finally {
            db.endTransaction()
        }
    }

    /** Atomically checks the sale ledger, restores the item, debits copper, and decrements the ledger. */
    fun restoreNpcSale(
        roleId: Long,
        itemId: Long,
        count: Int,
        overlap: Int,
        nowSeconds: Long
    ): NpcRestoreResult? {
        if (roleId <= 0L || itemId <= 0L || count <= 0 || overlap <= 0) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val ledgerJson = db.rawQuery(
                "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'npc_shop' LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            val ledger = NpcShopLedger.decode(ledgerJson)
            val restored = NpcShopRules.restore(ledger, itemId, count, nowSeconds) ?: return null
            val (nextLedger, detail) = restored
            val (row, cost) = detail
            val copper = db.rawQuery(
                "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = 1103 LIMIT 1",
                arrayOf(roleId.toString())
            ).use { if (it.moveToFirst()) it.getLong(0) else 0L }
            if (copper < cost) return null
            if (isClientMagicTreasure(row.itemSn) && count != 1) return null
            val existing = if (isClientMagicTreasure(row.itemSn)) null else db.rawQuery(
                "SELECT item_id, item_count FROM role_inventory WHERE role_id = ? AND bag_type = 1 AND page_id = 0 AND item_sn = ? LIMIT 1",
                arrayOf(roleId.toString(), row.itemSn.toString())
            ).use { if (it.moveToFirst()) it.getLong(0) to it.getInt(1) else null }
            val ownedCount = db.rawQuery(
                "SELECT COALESCE(SUM(item_count), 0) FROM role_inventory WHERE role_id = ? AND item_sn = ?",
                arrayOf(roleId.toString(), row.itemSn.toString())
            ).use { it.moveToFirst(); it.getLong(0) }
            if (ownedCount + count.toLong() > overlap.toLong()) return null
            val now = System.currentTimeMillis()
            val change = if (isClientMagicTreasure(row.itemSn)) {
                insertUniqueMagicWeaponItems(db, roleId, row.itemSn, 1, row.quality, 1, 0, now).single()
            } else if (existing != null) {
                val nextCount = existing.second + count
                db.update("role_inventory", ContentValues().apply {
                    put("item_count", nextCount); put("quality", row.quality); put("updated_at", now)
                }, "role_id = ? AND item_id = ?", arrayOf(roleId.toString(), existing.first.toString()))
                InventoryChange(InventoryItem(existing.first, row.itemSn, nextCount, 1, 0, row.quality), false)
            } else {
                val newId = nextGlobalItemId(db)
                db.insertOrThrow("role_inventory", null, ContentValues().apply {
                    put("item_id", newId); put("role_id", roleId); put("bag_type", 1); put("page_id", 0)
                    put("item_sn", row.itemSn); put("item_count", count); put("quality", row.quality)
                    put("updated_at", now)
                })
                InventoryChange(InventoryItem(newId, row.itemSn, count, 1, 0, row.quality), true)
            }
            val nextCopper = copper - cost
            db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                put("role_id", roleId); put("currency_key", 1103); put("amount", nextCopper); put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.insertWithOnConflict("role_data", null, ContentValues().apply {
                put("role_id", roleId); put("data_key", "npc_shop"); put("value", nextLedger.encode()); put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return NpcRestoreResult(change, cost, nextCopper)
        } finally {
            db.endTransaction()
        }
    }

    /** C# RoleDb.LoadCurrency parity: return only persisted keys, without synthetic defaults. */
    fun listCurrencies(roleId: Long): Map<Int, Long> =
        readableDatabase.rawQuery(
            "SELECT currency_key, amount FROM role_currency WHERE role_id = ?",
            arrayOf(roleId.toString())
        ).use { cursor ->
            buildMap {
                while (cursor.moveToNext()) put(cursor.getInt(0), cursor.getLong(1))
            }
        }

    fun getCurrency(roleId: Long, currencyKey: Int): Long = readableDatabase.rawQuery(
        "SELECT amount FROM role_currency WHERE role_id = ? AND currency_key = ? LIMIT 1",
        arrayOf(roleId.toString(), currencyKey.toString())
    ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }

    fun setCurrency(roleId: Long, currencyKey: Int, value: Long) {
        val db = writableDatabase
        db.insertWithOnConflict("role_currency", null, ContentValues().apply {
            put("role_id", roleId)
            put("currency_key", currencyKey)
            put("amount", value.coerceAtLeast(0L))
            put("updated_at", System.currentTimeMillis())
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    /** C# RoleDb.SaveCurrency parity: atomically replace every currency key for a role. */
    fun replaceCurrency(roleId: Long, values: Map<Int, Long>): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("role_currency", "role_id = ?", arrayOf(roleId.toString()))
            val now = System.currentTimeMillis()
            values.forEach { (key, amount) ->
                db.insertOrThrow("role_currency", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("currency_key", key)
                    put("amount", amount)
                    put("updated_at", now)
                })
            }
            db.setTransactionSuccessful()
            return true
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    data class CurrencyExchangeResult(val sourceBalance: Long, val targetBalance: Long)

    /** Atomically spends one currency and grants another, matching Exchange.cs::HandleExchange. */
    fun exchangeCurrency(
        roleId: Long, sourceKey: Int, targetKey: Int, amountToPay: Long, amountToGrant: Long
    ): CurrencyExchangeResult? {
        if (roleId <= 0L || sourceKey <= 0 || targetKey <= 0 ||
            amountToPay <= 0L || amountToGrant <= 0L) return null
        val db = writableDatabase
        db.beginTransaction()
        try {
            val source = getCurrency(roleId, sourceKey)
            if (source < amountToPay) return null
            val target = if (sourceKey == targetKey) source - amountToPay else getCurrency(roleId, targetKey)
            val newSource = source - amountToPay
            val newTarget = Math.addExact(target, amountToGrant)
            db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                put("role_id", roleId)
                put("currency_key", sourceKey)
                put("amount", if (sourceKey == targetKey) newTarget else newSource)
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            if (sourceKey != targetKey) {
                db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                    put("role_id", roleId)
                    put("currency_key", targetKey)
                    put("amount", newTarget)
                    put("updated_at", System.currentTimeMillis())
                }, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
            return if (sourceKey == targetKey) CurrencyExchangeResult(newTarget, newTarget)
                else CurrencyExchangeResult(newSource, newTarget)
        } finally {
            db.endTransaction()
        }
    }

    fun addCurrency(roleId: Long, currencyKey: Int, delta: Long): Long {
        if (delta <= 0L) return getCurrency(roleId, currencyKey)
        val db = writableDatabase
        db.beginTransaction()
        try {
            val current = getCurrency(roleId, currencyKey)
            val next = current + delta
            db.insertWithOnConflict("role_currency", null, ContentValues().apply {
                put("role_id", roleId)
                put("currency_key", currencyKey)
                put("amount", next)
                put("updated_at", System.currentTimeMillis())
            }, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
            return next
        } finally {
            db.endTransaction()
        }
    }

    /** C# RoleDb.SaveMagic parity: atomically replace the complete learned-magic map. */
    fun replaceMagic(roleId: Long, levels: Map<Int, Int>): Boolean {
        // Learned skills must always have a positive wrapper SN and level.
        // Reject invalid snapshots before replaceIntRoleMap deletes existing rows.
        if (roleId <= 0L || levels.any { (magicSn, level) -> magicSn <= 0 || level <= 0 }) {
            return false
        }
        return replaceIntRoleMap("role_magic", "magic_sn", "level", roleId, levels)
    }

    /** C# RoleDb.SaveShopLimit parity: atomically replace the complete shop-limit map. */
    fun replaceShopLimits(roleId: Long, bought: Map<Int, Int>): Boolean {
        if (!isValidShopLimitSnapshot(roleId, bought)) return false
        return replaceIntRoleMap("role_shop_limit", "goods_sn", "bought", roleId, bought)
    }

    private fun replaceIntRoleMap(
        table: String, keyColumn: String, valueColumn: String,
        roleId: Long, values: Map<Int, Int>
    ): Boolean {
        require(table == "role_magic" || table == "role_shop_limit")
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(table, "role_id = ?", arrayOf(roleId.toString()))
            val now = System.currentTimeMillis()
            values.forEach { (key, value) ->
                db.execSQL(
                    "INSERT INTO $table(role_id, $keyColumn, $valueColumn, updated_at) VALUES(?, ?, ?, ?)",
                    arrayOf(roleId, key, value, now)
                )
            }
            db.setTransactionSuccessful()
            return true
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    /** Initializes the first main quest once per role; existing progress is never overwritten. */
    fun ensureQuestState(roleId: Long, firstQuestSn: Int = 10001): QuestState {
        val now = System.currentTimeMillis()
        writableDatabase.execSQL(
            """INSERT OR IGNORE INTO role_quest(role_id, quest_sn, quest_state, progress, accept_time, updated_at)
               VALUES(?, ?, 1, 0, ?, ?)""",
            arrayOf(roleId, firstQuestSn, now / 1000L, now)
        )
        return getQuestState(roleId) ?: QuestState(roleId, firstQuestSn, 1, 0, now / 1000L)
    }

    fun getQuestState(roleId: Long): QuestState? = readableDatabase.rawQuery(
        "SELECT role_id, quest_sn, quest_state, progress, accept_time FROM role_quest WHERE role_id = ? LIMIT 1",
        arrayOf(roleId.toString())
    ).use { cursor ->
        if (!cursor.moveToFirst()) null else QuestState(
            cursor.getLong(0), cursor.getInt(1), cursor.getInt(2), cursor.getInt(3), cursor.getLong(4)
        )
    }

    fun saveQuestState(roleId: Long, questSn: Int, state: Int, progress: Int, acceptTimeSeconds: Long): QuestState {
        val now = System.currentTimeMillis()
        writableDatabase.insertWithOnConflict(
            "role_quest", null, ContentValues().apply {
                put("role_id", roleId)
                put("quest_sn", questSn)
                put("quest_state", state)
                put("progress", progress)
                put("accept_time", acceptTimeSeconds)
                put("updated_at", now)
            }, SQLiteDatabase.CONFLICT_REPLACE
        )
        return QuestState(roleId, questSn, state, progress, acceptTimeSeconds)
    }

    /** Finds a role by ID without assuming ownership; used to distinguish reconnect error codes. */
    fun findRoleById(roleId: Long): Role? {
        if (roleId <= 0L) return null
        return readableDatabase.rawQuery(
            """SELECT role_id, account_id, server_id, role_name, character_sn, profession, level, face_id, hair_id, character_diy, last_login_at, delete_over_time
               FROM roles WHERE role_id = ? LIMIT 1""",
            arrayOf(roleId.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) null else Role(
                cursor.getLong(0), cursor.getLong(1), cursor.getInt(2),
                cursor.getString(3), cursor.getInt(4), cursor.getInt(5), cursor.getInt(6),
                cursor.getInt(7), cursor.getInt(8), cursor.getString(9), cursor.getLong(10), cursor.getLong(11)
            )
        }
    }

    /** Reads the canonical C# RoleDb.SaveProgress fields without integer conversion. */
    fun getRoleProgress(roleId: Long): RoleProgress? = readableDatabase.rawQuery(
        "SELECT level, xp, hp, mp FROM roles WHERE role_id = ? LIMIT 1",
        arrayOf(roleId.toString())
    ).use { cursor ->
        if (!cursor.moveToFirst()) null else RoleProgress(
            cursor.getInt(0), cursor.getFloat(1), cursor.getFloat(2), cursor.getFloat(3)
        )
    }

    /** Atomic port of RoleDb.SaveProgress(level, xp, hp, mp). */
    fun saveRoleProgress(roleId: Long, level: Int, xp: Float, hp: Float, mp: Float): Boolean {
        if (roleId <= 0L || level < 1 || !xp.isFinite() || !hp.isFinite() || !mp.isFinite() ||
            xp < 0f || hp < 0f || mp < 0f) return false
        return writableDatabase.update("roles", ContentValues().apply {
            put("level", level)
            put("xp", xp)
            put("hp", hp)
            put("mp", mp)
            put("updated_at", System.currentTimeMillis())
        }, "role_id = ?", arrayOf(roleId.toString())) == 1
    }

    /** Persists level/XP on reward without truncating the fractional XP component. */
    fun saveRoleExperience(roleId: Long, level: Int, xp: Float): Boolean {
        if (roleId <= 0L || level < 1 || !xp.isFinite() || xp < 0f) return false
        return writableDatabase.update("roles", ContentValues().apply {
            put("level", level)
            put("xp", xp)
            put("updated_at", System.currentTimeMillis())
        }, "role_id = ?", arrayOf(roleId.toString())) == 1
    }

    fun updateRoleLevel(roleId: Long, level: Int) {
        writableDatabase.update("roles", ContentValues().apply {
            put("level", level.coerceAtLeast(1))
            put("updated_at", System.currentTimeMillis())
        }, "role_id = ?", arrayOf(roleId.toString()))
    }

    private fun findRoleByName(
        db: SQLiteDatabase,
        accountId: Long,
        serverId: Int,
        name: String
    ): Role? = db.rawQuery(
        """SELECT role_id, account_id, server_id, role_name, character_sn, profession, level, face_id, hair_id, character_diy, last_login_at, delete_over_time
           FROM roles WHERE account_id = ? AND server_id = ? AND role_name = ? LIMIT 1""",
        arrayOf(accountId.toString(), serverId.toString(), name)
    ).use { cursor ->
        if (!cursor.moveToFirst()) null else Role(
            cursor.getLong(0), cursor.getLong(1), cursor.getInt(2),
            cursor.getString(3), cursor.getInt(4), cursor.getInt(5), cursor.getInt(6),
            cursor.getInt(7), cursor.getInt(8), cursor.getString(9), cursor.getLong(10), cursor.getLong(11)
        )
    }

    private fun findRoleById(db: SQLiteDatabase, id: Long): Role? =
        db.rawQuery(
            """SELECT role_id, account_id, server_id, role_name, character_sn, profession, level, face_id, hair_id, character_diy, last_login_at, delete_over_time
               FROM roles WHERE role_id = ? LIMIT 1""",
            arrayOf(id.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) null else Role(
                cursor.getLong(0), cursor.getLong(1), cursor.getInt(2),
                cursor.getString(3), cursor.getInt(4), cursor.getInt(5), cursor.getInt(6),
                cursor.getInt(7), cursor.getInt(8), cursor.getString(9), cursor.getLong(10), cursor.getLong(11)
            )
        }
}
