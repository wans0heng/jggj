package net.zxgl.testserver

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import java.io.File
import java.security.MessageDigest

/**
 * One-time, transactional importer for the original ZxGame RoleDb schema.
 *
 * The source database is opened read-only by the caller. Keep its -wal/-shm
 * files beside the database while opening it so committed WAL pages are visible.
 * Existing target rows are never overwritten.
 */
internal object LegacySqliteImporter {
    private const val IMPORT_MARKER = "legacy_csharp_sqlite_v2_sha256"
    private const val LEGACY_COUNT_MARKER = "legacy_csharp_sqlite_v1"

    data class Result(
        val importedRoles: Int,
        val importedInventoryRows: Int,
        val importedCurrencyRows: Int,
        val alreadyImported: Boolean
    )

    fun importFile(sourceFile: File, target: SQLiteDatabase, nowMillis: Long): Result {
        require(sourceFile.isFile) { "Legacy database file does not exist" }
        val source = SQLiteDatabase.openDatabase(
            sourceFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY
        )
        return try {
            import(source, target, nowMillis)
        } finally {
            source.close()
        }
    }

    fun import(source: SQLiteDatabase, target: SQLiteDatabase, nowMillis: Long): Result {
        target.beginTransaction()
        try {
            require(tableExists(source, "roles")) { "Legacy roles table is missing" }
            require(tableExists(source, "role_bag")) { "Legacy role_bag table is missing" }
            require(tableExists(source, "role_currency")) { "Legacy role_currency table is missing" }

            // Debug, Release and publish databases can have equal row counts but different
            // player state. Fingerprint every source table consumed by this importer, not just counts.
            val sourceFingerprint = sourceFingerprint(source)
            val oldCountOnlyMarker = target.rawQuery(
                "SELECT value FROM server_data WHERE data_key = ? LIMIT 1",
                arrayOf(LEGACY_COUNT_MARKER)
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            check(oldCountOnlyMarker == null) {
                "This database was imported with a count-only marker; its source snapshot cannot be verified safely"
            }
            val priorMarker = target.rawQuery(
                "SELECT value FROM server_data WHERE data_key = ? LIMIT 1",
                arrayOf(IMPORT_MARKER)
            ).use { if (it.moveToFirst()) it.getString(0) else null }
            if (priorMarker != null) {
                check(priorMarker == sourceFingerprint) {
                    "A different legacy database snapshot was already imported; refusing to skip or merge it"
                }
                target.setTransactionSuccessful()
                return Result(0, 0, 0, true)
            }

            val roleIds = linkedMapOf<Long, Long>()
            var inventoryRows = 0
            var currencyRows = 0
            // Early Release snapshots predate roles.scene_sn. Preserve their original
            // behavior by importing those characters into the default starting scene 301.
            val sceneColumn = if (columnExists(source, "roles", "scene_sn")) "scene_sn" else "301 AS scene_sn"
            source.rawQuery(
                """SELECT id, uid, name, profession_sn, level, xp, hp, mp,
                          create_time, last_login, pos_x, pos_y, pos_z, $sceneColumn
                   FROM roles ORDER BY id""", null
            ).use { rows ->
                while (rows.moveToNext()) {
                    val oldId = rows.long("id")
                    val oldUid = rows.string("uid")
                    val uid = if (oldUid.isBlank()) "legacy-role:$oldId" else oldUid
                    val roleName = rows.string("name")
                    require(roleName.isNotBlank()) { "Legacy role $oldId has an empty name" }

                    val accountValues = ContentValues().apply {
                        put("client_uid", uid)
                        put("created_at", rows.long("create_time", nowMillis))
                        put("last_login_at", rows.long("last_login", nowMillis))
                    }
                    target.insertWithOnConflict("accounts", null, accountValues, SQLiteDatabase.CONFLICT_IGNORE)
                    val accountId = target.rawQuery(
                        "SELECT account_id FROM accounts WHERE client_uid = ? LIMIT 1",
                        arrayOf(uid)
                    ).use { c ->
                        check(c.moveToFirst()) { "Unable to resolve legacy account for role $oldId" }
                        c.getLong(0)
                    }

                    val roleValues = ContentValues().apply {
                        put("role_id", oldId)
                        put("account_id", accountId)
                        put("server_id", 1)
                        put("role_name", roleName)
                        put("character_sn", rows.int("profession_sn", 1))
                        put("profession", rows.int("profession_sn", 1))
                        put("level", rows.int("level", 1))
                        put("xp", rows.float("xp", 0f))
                        put("hp", rows.float("hp", 150f))
                        put("mp", rows.float("mp", 120f))
                        put("created_at", rows.long("create_time", nowMillis))
                        put("updated_at", rows.long("last_login", nowMillis))
                        put("last_login_at", rows.long("last_login", nowMillis))
                    }
                    target.insertWithOnConflict("roles", null, roleValues, SQLiteDatabase.CONFLICT_IGNORE)
                    val newId = target.rawQuery(
                        "SELECT role_id FROM roles WHERE role_id = ? AND account_id = ? AND server_id = 1 AND role_name = ? LIMIT 1",
                        arrayOf(oldId.toString(), accountId.toString(), roleName)
                    ).use { c ->
                        check(c.moveToFirst()) { "Legacy role id collision or failed import for role $oldId ($roleName)" }
                        c.getLong(0)
                    }
                    // Keep original role IDs so server_data JSON references remain valid.
                    roleIds[oldId] = newId

                    val position = ContentValues().apply {
                        put("role_id", newId)
                        put("scene_sn", rows.int("scene_sn", 301))
                        put("x", rows.float("pos_x", 0f))
                        put("y", rows.float("pos_y", 0f))
                        put("z", rows.float("pos_z", 0f))
                        put("updated_at", nowMillis)
                    }
                    target.insertOrThrow("role_position", null, position)
                }
            }

            for ((oldRoleId, newRoleId) in roleIds) {
                source.rawQuery(
                    "SELECT item_id, sn, num, bag_type FROM role_bag WHERE role_id = ?",
                    arrayOf(oldRoleId.toString())
                ).use { rows ->
                    while (rows.moveToNext()) {
                        val values = ContentValues().apply {
                            put("role_id", newRoleId)
                            put("item_id", rows.long("item_id"))
                            put("item_sn", rows.int("sn"))
                            put("item_count", rows.int("num"))
                            put("bag_type", rows.int("bag_type", 1))
                            put("page_id", 0)
                            put("quality", 0)
                            put("updated_at", nowMillis)
                        }
                        if (target.insertOrThrow("role_inventory", null, values) != -1L) {
                            inventoryRows++
                        }
                    }
                }
                source.rawQuery(
                    "SELECT key, value FROM role_currency WHERE role_id = ?",
                    arrayOf(oldRoleId.toString())
                ).use { rows ->
                    while (rows.moveToNext()) {
                        val values = ContentValues().apply {
                            put("role_id", newRoleId)
                            put("currency_key", rows.int("key"))
                            put("amount", rows.long("value"))
                            put("updated_at", nowMillis)
                        }
                        if (target.insertOrThrow("role_currency", null, values) != -1L) {
                            currencyRows++
                        }
                    }
                }
                copyRoleData(source, target, oldRoleId, newRoleId, nowMillis)
                copyRoleQuest(source, target, oldRoleId, newRoleId, nowMillis)
                copyRoleEquipment(source, target, oldRoleId, newRoleId, nowMillis)
                copyRoleMagic(source, target, oldRoleId, newRoleId, nowMillis)
                copyRoleShopLimits(source, target, oldRoleId, newRoleId, nowMillis)
                copyRoleDelete(source, target, oldRoleId, newRoleId)
            }
            copyGiftCodes(source, target)
            copyServerData(source, target, nowMillis)

            val marker = ContentValues().apply {
                put("data_key", IMPORT_MARKER)
                put("value", sourceFingerprint)
                put("updated_at", nowMillis)
            }
            target.insertOrThrow("server_data", null, marker)
            target.setTransactionSuccessful()
            return Result(roleIds.size, inventoryRows, currencyRows, false)
        } finally {
            target.endTransaction()
        }
    }

    private fun copyRoleData(source: SQLiteDatabase, target: SQLiteDatabase, oldId: Long, newId: Long, now: Long) {
        if (!tableExists(source, "role_data")) return
        source.rawQuery("SELECT key, value FROM role_data WHERE role_id = ?", arrayOf(oldId.toString())).use { c ->
            while (c.moveToNext()) {
                val v = ContentValues().apply {
                    put("role_id", newId); put("data_key", c.string("key"))
                    put("value", c.string("value")); put("updated_at", now)
                }
                target.insertOrThrow("role_data", null, v)
            }
        }
    }

    private fun copyRoleQuest(source: SQLiteDatabase, target: SQLiteDatabase, oldId: Long, newId: Long, now: Long) {
        if (!tableExists(source, "role_quest")) return
        source.rawQuery("SELECT quest_sn, state, progress, accept_time FROM role_quest WHERE role_id = ?", arrayOf(oldId.toString())).use { c ->
            if (c.moveToFirst()) {
                val v = ContentValues().apply {
                    put("role_id", newId); put("quest_sn", c.int("quest_sn"))
                    put("quest_state", c.int("state")); put("progress", c.int("progress"))
                    put("accept_time", c.long("accept_time")); put("updated_at", now)
                }
                target.insertOrThrow("role_quest", null, v)
            }
        }
    }

    private fun copyRoleEquipment(source: SQLiteDatabase, target: SQLiteDatabase, oldId: Long, newId: Long, now: Long) {
        if (!tableExists(source, "role_equip")) return
        source.rawQuery("SELECT pos, item_id, sn FROM role_equip WHERE role_id = ?", arrayOf(oldId.toString())).use { c ->
            while (c.moveToNext()) {
                val v = ContentValues().apply {
                    put("role_id", newId); put("slot_id", c.int("pos")); put("item_id", c.long("item_id"))
                    put("item_sn", c.int("sn")); put("quality", 0); put("refine_level", 0)
                    put("bag_type", 1); put("page_id", 0); put("updated_at", now)
                }
                target.insertOrThrow("role_equipment", null, v)
            }
        }
    }

    private fun copyRoleMagic(source: SQLiteDatabase, target: SQLiteDatabase, oldId: Long, newId: Long, now: Long) {
        if (!tableExists(source, "role_magic")) return
        source.rawQuery("SELECT magic_sn, level FROM role_magic WHERE role_id = ?", arrayOf(oldId.toString())).use { c ->
            while (c.moveToNext()) {
                val magicSn = c.int("magic_sn")
                val level = c.int("level")
                // role_magic stores learned wrappers only; zero/invalid legacy rows
                // are not learned skills and must not enter the live character state.
                if (magicSn <= 0 || level <= 0) continue
                val v = ContentValues().apply {
                    put("role_id", newId); put("magic_sn", magicSn)
                    put("level", level); put("updated_at", now)
                }
                target.insertOrThrow("role_magic", null, v)
            }
        }
    }

    private fun copyRoleShopLimits(source: SQLiteDatabase, target: SQLiteDatabase, oldId: Long, newId: Long, now: Long) {
        if (!tableExists(source, "role_shop_limit")) return
        source.rawQuery("SELECT goods_sn, bought FROM role_shop_limit WHERE role_id = ?", arrayOf(oldId.toString())).use { c ->
            while (c.moveToNext()) {
                val v = ContentValues().apply {
                    put("role_id", newId); put("goods_sn", c.int("goods_sn"))
                    put("bought", c.int("bought")); put("updated_at", now)
                }
                target.insertOrThrow("role_shop_limit", null, v)
            }
        }
    }

    private fun copyRoleDelete(source: SQLiteDatabase, target: SQLiteDatabase, oldId: Long, newId: Long) {
        if (!tableExists(source, "role_delete")) return
        source.rawQuery("SELECT over_time FROM role_delete WHERE role_id = ?", arrayOf(oldId.toString())).use { c ->
            if (c.moveToFirst()) {
                val v = ContentValues().apply { put("role_id", newId); put("delete_over_time", c.long("over_time")) }
                target.update("roles", v, "role_id = ?", arrayOf(newId.toString()))
            }
        }
    }

    private fun copyGiftCodes(source: SQLiteDatabase, target: SQLiteDatabase) {
        if (!tableExists(source, "giftcodes")) return
        source.rawQuery("SELECT card, created_at, expire_at, disabled, used_by, used_at, note FROM giftcodes", null).use { c ->
            while (c.moveToNext()) {
                val values = ContentValues().apply {
                    put("card", c.string("card")); put("created_at", c.long("created_at"))
                    put("expire_at", c.long("expire_at")); put("disabled", c.int("disabled"))
                    put("used_by", c.long("used_by")); put("used_at", c.long("used_at"))
                    put("note", c.string("note"))
                }
                target.insertOrThrow("giftcodes", null, values)
            }
        }
    }
    private fun copyServerData(source: SQLiteDatabase, target: SQLiteDatabase, now: Long) {
        if (!tableExists(source, "server_data")) return
        source.rawQuery("SELECT key, value FROM server_data", null).use { c ->
            while (c.moveToNext()) {
                val v = ContentValues().apply {
                    put("data_key", c.string("key")); put("value", c.string("value")); put("updated_at", now)
                }
                target.insertOrThrow("server_data", null, v)
            }
        }
    }

    private fun sourceFingerprint(source: SQLiteDatabase): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val tables = listOf(
            "roles", "role_bag", "role_currency", "role_data", "role_quest",
            "role_equip", "role_magic", "role_shop_limit", "role_delete",
            "giftcodes", "server_data"
        )
        fun update(value: String) {
            digest.update(value.toByteArray(Charsets.UTF_8))
            digest.update(0)
        }
        tables.forEach { table ->
            update(table)
            if (!tableExists(source, table)) {
                update("<missing>")
                return@forEach
            }
            source.rawQuery("SELECT * FROM `$table`", null).use { cursor ->
                cursor.columnNames.forEach(::update)
                val rows = ArrayList<String>()
                while (cursor.moveToNext()) {
                    val row = StringBuilder()
                    for (index in 0 until cursor.columnCount) {
                        val value = when (cursor.getType(index)) {
                            Cursor.FIELD_TYPE_NULL -> "<null>"
                            Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(index).toString()
                            Cursor.FIELD_TYPE_FLOAT -> java.lang.Double.toHexString(cursor.getDouble(index))
                            Cursor.FIELD_TYPE_STRING -> cursor.getString(index) ?: ""
                            Cursor.FIELD_TYPE_BLOB -> java.util.Base64.getEncoder().encodeToString(cursor.getBlob(index))
                            else -> throw IllegalStateException("Unsupported SQLite value type")
                        }
                        row.append(value.length).append(':').append(value).append('|')
                    }
                    rows.add(row.toString())
                }
                // Sort row encodings so harmless SQLite row-order differences do not alter the digest.
                rows.sort()
                rows.forEach(::update)
            }
        }
        return digest.digest().joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }

    private fun SQLiteDatabase.countRows(table: String, where: String? = null): Int {
        require(table.matches(Regex("[A-Za-z_][A-Za-z0-9_]*")))
        val sql = "SELECT COUNT(*) FROM $table" + (where?.let { " WHERE $it" } ?: "")
        return rawQuery(sql, null).use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }

    private fun columnExists(db: SQLiteDatabase, table: String, column: String): Boolean {
        require(table.matches(Regex("[A-Za-z_][A-Za-z0-9_]*")))
        var found = false
        db.rawQuery("PRAGMA table_info(`$table`)", null).use { cursor ->
            while (cursor.moveToNext()) {
                if (cursor.getString(1) == column) found = true
            }
        }
        return found
    }

    private fun tableExists(db: SQLiteDatabase, name: String): Boolean =
        db.rawQuery("SELECT 1 FROM sqlite_master WHERE type='table' AND name=?", arrayOf(name))
            .use { it.moveToFirst() }

    private fun Cursor.string(name: String): String = getString(getColumnIndexOrThrow(name)) ?: ""
    private fun Cursor.long(name: String, fallback: Long = 0L): Long {
        val i = getColumnIndex(name); return if (i < 0 || isNull(i)) fallback else getLong(i)
    }
    private fun Cursor.int(name: String, fallback: Int = 0): Int {
        val i = getColumnIndex(name); return if (i < 0 || isNull(i)) fallback else getInt(i)
    }
    private fun Cursor.float(name: String, fallback: Float = 0f): Float {
        val i = getColumnIndex(name); return if (i < 0 || isNull(i)) fallback else getFloat(i)
    }
}
