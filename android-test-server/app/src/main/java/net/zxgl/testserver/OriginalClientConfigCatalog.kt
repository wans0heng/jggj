package net.zxgl.testserver

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import java.io.File
import java.security.MessageDigest

/**
 * Read-only access to the exact SQLite TextAsset extracted from the original client APK.
 * The packaged database is copied once to app-private storage because SQLiteDatabase opens files.
 */
internal object OriginalClientConfigCatalog {
    private const val ASSET = "data/original-client-config.sqlite"
    private const val EXPECTED_SHA256 = "beb71af2fc40ce7a349567740abc30b589da4842d622831d1ad5a0784c342092"
    private const val DB_NAME = "original-client-config.sqlite"

    @Volatile private var cached: SQLiteDatabase? = null

    @Synchronized
    fun database(context: Context): SQLiteDatabase {
        cached?.takeIf { it.isOpen }?.let { return it }
        val target = File(context.applicationContext.filesDir, DB_NAME)
        if (!target.isFile || sha256(target) != EXPECTED_SHA256) {
            val temporary = File(target.parentFile, "$DB_NAME.tmp")
            context.applicationContext.assets.open(ASSET).use { input ->
                temporary.outputStream().use { output -> input.copyTo(output) }
            }
            require(sha256(temporary) == EXPECTED_SHA256) {
                "Original client SQLite SHA-256 mismatch; refusing non-authoritative configuration"
            }
            check(temporary.renameTo(target) || temporary.copyTo(target, overwrite = true).exists()) {
                "Unable to install original client SQLite resource"
            }
            temporary.delete()
        }
        val db = SQLiteDatabase.openDatabase(target.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        try {
            db.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                check(cursor.moveToFirst() && cursor.getString(0) == "ok") {
                    "Original client SQLite integrity check failed"
                }
            }
            check(count(db, "conf_Item") == 4562L) { "Original conf_Item row count mismatch" }
            check(count(db, "conf_Equipment") == 7147L) { "Original conf_Equipment row count mismatch" }
            // Skill-system tables are checked against the extracted original-client audit.
            check(count(db, "conf_Param") == 2567L) { "Original conf_Param row count mismatch" }
            check(count(db, "conf_MagicWrapper") == 2554L) { "Original conf_MagicWrapper row count mismatch" }
            check(count(db, "conf_Magic") == 2305L) { "Original conf_Magic row count mismatch" }
            check(count(db, "conf_MagicGroup") == 5L) { "Original conf_MagicGroup row count mismatch" }
            check(count(db, "conf_MagicUnlock") == 264L) { "Original conf_MagicUnlock row count mismatch" }
            check(count(db, "conf_MagicUpgradeGroup") == 440L) { "Original conf_MagicUpgradeGroup row count mismatch" }
            check(count(db, "conf_Levelup") == 200L) { "Original conf_Levelup row count mismatch" }
            check(count(db, "conf_TransJob") == 21L) { "Original conf_TransJob row count mismatch" }
            check(count(db, "conf_MagicTreasure") == 18L) { "Original conf_MagicTreasure row count mismatch" }
            check(count(db, "conf_MagicTreasureEnchant") == 6L) { "Original conf_MagicTreasureEnchant row count mismatch" }
            check(count(db, "conf_MagicTreasureBloodRef") == 9L) { "Original conf_MagicTreasureBloodRef row count mismatch" }
            check(count(db, "conf_MagicTreasureSkillPool") == 5L) { "Original conf_MagicTreasureSkillPool row count mismatch" }
        } catch (error: Throwable) {
            db.close()
            throw error
        }
        cached = db
        return db
    }

    fun count(context: Context, table: String): Long = count(database(context), table)

    private fun count(db: SQLiteDatabase, table: String): Long {
        require(table.matches(Regex("[A-Za-z0-9_]+"))) { "Invalid SQLite table name" }
        db.rawQuery("SELECT COUNT(*) FROM `$table`", null).use { cursor ->
            check(cursor.moveToFirst())
            return cursor.getLong(0)
        }
    }

    fun query(context: Context, table: String, columns: Array<String>, selection: String? = null,
              selectionArgs: Array<String>? = null): Cursor {
        require(table.matches(Regex("[A-Za-z0-9_]+"))) { "Invalid SQLite table name" }
        columns.forEach { require(it.matches(Regex("[A-Za-z0-9_]+"))) { "Invalid SQLite column name" } }
        // Quote every validated identifier: client config schemas contain reserved names such as `group`.
        val quotedColumns = columns.map { "\"$it\"" }.toTypedArray()
        return database(context).query(table, quotedColumns, selection, selectionArgs, null, null, null)
    }

    fun item(context: Context, itemSn: Int): Map<String, Any?>? =
        row(context, "conf_Item", "sn=?", arrayOf(itemSn.toString()))

    fun equipment(context: Context, equipmentSn: Int): Map<String, Any?>? =
        row(context, "conf_Equipment", "sn=?", arrayOf(equipmentSn.toString()))

    fun row(context: Context, table: String, selection: String, args: Array<String>): Map<String, Any?>? {
        require(table.matches(Regex("[A-Za-z0-9_]+")))
        require(selection == "sn=?")
        database(context).query(table, null, selection, args, null, null, null).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return buildMap {
                for (index in 0 until cursor.columnCount) {
                    val name = cursor.getColumnName(index)
                    put(name, when (cursor.getType(index)) {
                        Cursor.FIELD_TYPE_NULL -> null
                        Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(index)
                        Cursor.FIELD_TYPE_FLOAT -> cursor.getDouble(index)
                        Cursor.FIELD_TYPE_STRING -> cursor.getString(index)
                        Cursor.FIELD_TYPE_BLOB -> cursor.getBlob(index)
                        else -> null
                    })
                }
            }
        }
    }


    /**
     * Runtime audit of the original client's skill tables. We deliberately discover
     * columns from SQLite rather than guessing an icon/wrapper column name.
     */
    fun auditSkillConfigReferences(context: Context, skillIds: Set<Int>): String {
        if (skillIds.isEmpty()) return "skillIds=[]"
        val tables = listOf("conf_Magic", "conf_MagicWrapper")
        return tables.joinToString(" || ") { table ->
            database(context).rawQuery("SELECT * FROM `$table`", null).use { cursor ->
                val columns = (0 until cursor.columnCount).map(cursor::getColumnName)
                val matches = mutableListOf<String>()
                while (cursor.moveToNext() && matches.size < 12) {
                    val values = (0 until cursor.columnCount).mapNotNull { index ->
                        val value = when (cursor.getType(index)) {
                            Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(index).toString()
                            Cursor.FIELD_TYPE_FLOAT -> cursor.getDouble(index).toString()
                            Cursor.FIELD_TYPE_STRING -> cursor.getString(index)
                            else -> null
                        } ?: return@mapNotNull null
                        val numeric = value.toIntOrNull()
                        if (numeric != null && numeric in skillIds) "${columns[index]}=$value" else null
                    }
                    if (values.isNotEmpty()) matches += values.joinToString(",")
                }
                "$table columns=[${columns.joinToString(",")}] matches=[${matches.joinToString(";")}]"
            }
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }
}
