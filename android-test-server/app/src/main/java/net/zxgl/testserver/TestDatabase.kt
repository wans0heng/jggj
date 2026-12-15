package net.zxgl.testserver

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class TestDatabase(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "zx-test-server.db", null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 2
        fun schemaVersion(): Int = DATABASE_VERSION
        private const val TABLE_CHARACTERS = "characters"
        private const val TABLE_ZONES = "zones"
        private const val DEFAULT_ACCOUNT = "local-test-account"
        private const val DEFAULT_ZONE_NAME = "诛仙归来首区"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE $TABLE_CHARACTERS (
                id TEXT PRIMARY KEY NOT NULL,
                account_id TEXT NOT NULL,
                name TEXT NOT NULL,
                char_level INTEGER NOT NULL DEFAULT 1,
                class_id TEXT NOT NULL DEFAULT 'unknown',
                map_id TEXT NOT NULL DEFAULT 'starter',
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                UNIQUE(account_id, name)
            )""".trimIndent()
        )
        db.execSQL("CREATE INDEX idx_characters_account ON $TABLE_CHARACTERS(account_id)")
        db.execSQL(
            """CREATE TABLE $TABLE_ZONES (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                status TEXT NOT NULL
            )""".trimIndent()
        )
        db.insertOrThrow(TABLE_ZONES, null, ContentValues().apply {
            put("id", 1)
            put("name", DEFAULT_ZONE_NAME)
            put("status", "online")
        })
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Rename the existing default zone in place; preserve characters and all other data.
            db.execSQL("UPDATE $TABLE_ZONES SET name = ? WHERE id = 1", arrayOf(DEFAULT_ZONE_NAME))
        }
    }

    fun getZones(): JSONArray {
        val result = JSONArray()
        readableDatabase.query(TABLE_ZONES, arrayOf("id", "name", "status"), null, null, null, null, "id ASC")
            .use { cursor ->
                while (cursor.moveToNext()) {
                    result.put(JSONObject()
                        .put("id", cursor.getInt(0))
                        .put("name", cursor.getString(1))
                        .put("status", cursor.getString(2)))
                }
            }
        return result
    }

    fun getCharacters(accountId: String? = null): JSONArray {
        val result = JSONArray()
        val selection = if (accountId.isNullOrBlank()) null else "account_id = ?"
        val args = accountId?.let { arrayOf(it) }
        readableDatabase.query(
            TABLE_CHARACTERS,
            arrayOf("id", "account_id", "name", "char_level", "class_id", "map_id", "created_at", "updated_at"),
            selection, args, null, null, "created_at DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) result.put(cursorToJson(cursor))
        }
        return result
    }

    fun getCharacter(id: String): JSONObject? {
        readableDatabase.query(
            TABLE_CHARACTERS,
            arrayOf("id", "account_id", "name", "char_level", "class_id", "map_id", "created_at", "updated_at"),
            "id = ?", arrayOf(id), null, null, null, "1"
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursorToJson(cursor) else null
        }
    }

    @Synchronized
    fun createCharacter(input: JSONObject): JSONObject {
        val name = input.optString("name", "").trim()
        require(name.isNotEmpty()) { "角色名称不能为空" }
        require(name.length <= 24) { "角色名称不能超过24个字符" }
        val level = input.optInt("level", 1)
        require(level in 1..999) { "角色等级必须在1到999之间" }
        val accountId = input.optString("accountId", DEFAULT_ACCOUNT).trim().ifBlank { DEFAULT_ACCOUNT }
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        val values = ContentValues().apply {
            put("id", id)
            put("account_id", accountId)
            put("name", name)
            put("char_level", level)
            put("class_id", input.optString("classId", "unknown").ifBlank { "unknown" })
            put("map_id", input.optString("mapId", "starter").ifBlank { "starter" })
            put("created_at", now)
            put("updated_at", now)
        }
        writableDatabase.insertOrThrow(TABLE_CHARACTERS, null, values)
        return getCharacter(id) ?: error("角色写入后无法读取")
    }

    @Synchronized
    fun updateCharacter(id: String, input: JSONObject): JSONObject? {
        val existing = getCharacter(id) ?: return null
        val name = input.optString("name", existing.optString("name")).trim()
        require(name.isNotEmpty()) { "角色名称不能为空" }
        require(name.length <= 24) { "角色名称不能超过24个字符" }
        val level = if (input.has("level")) input.optInt("level", 1) else existing.optInt("level", 1)
        require(level in 1..999) { "角色等级必须在1到999之间" }
        val values = ContentValues().apply {
            put("name", name)
            put("char_level", level)
            put("class_id", input.optString("classId", existing.optString("classId")))
            put("map_id", input.optString("mapId", existing.optString("mapId")))
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.update(TABLE_CHARACTERS, values, "id = ?", arrayOf(id))
        return getCharacter(id)
    }

    @Synchronized
    fun deleteCharacter(id: String): Boolean =
        writableDatabase.delete(TABLE_CHARACTERS, "id = ?", arrayOf(id)) > 0

    fun getStatsText(): String {
        val db = readableDatabase
        val characters = countRows(db, TABLE_CHARACTERS)
        val zones = countRows(db, TABLE_ZONES)
        return "数据库：zx-test-server.db（SQLite）\n角色数量：$characters\n区服数量：$zones\n数据保存在本机 APP 私有目录，卸载 APP 会清除。"
    }

    private fun countRows(db: SQLiteDatabase, table: String): Int {
        db.rawQuery("SELECT COUNT(*) FROM $table", null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    private fun cursorToJson(cursor: android.database.Cursor): JSONObject =
        JSONObject()
            .put("id", cursor.getString(0))
            .put("accountId", cursor.getString(1))
            .put("name", cursor.getString(2))
            .put("level", cursor.getInt(3))
            .put("classId", cursor.getString(4))
            .put("mapId", cursor.getString(5))
            .put("createdAt", cursor.getLong(6))
            .put("updatedAt", cursor.getLong(7))
}
