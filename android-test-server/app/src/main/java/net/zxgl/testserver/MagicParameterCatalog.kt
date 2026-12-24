package net.zxgl.testserver

import android.content.Context

/**
 * Authoritative game parameters read from the original client's conf_Param table.
 * Values are never duplicated as server-side constants.
 */
internal object MagicParameterCatalog {
    private const val SOURCE_TABLE = "conf_Param"
    private const val EXPECTED_ROWS = 2567

    @Volatile private var loaded = false
    private val values = mutableMapOf<String, String>()

    @Synchronized
    private fun load(context: Context) {
        if (loaded) return
        check(OriginalClientConfigCatalog.count(context, SOURCE_TABLE) == EXPECTED_ROWS.toLong()) {
            "Original conf_Param row count mismatch"
        }
        val parsed = mutableMapOf<String, String>()
        OriginalClientConfigCatalog.query(context, SOURCE_TABLE, arrayOf("sn", "value")).use { cursor ->
            val keyColumn = cursor.getColumnIndexOrThrow("sn")
            val valueColumn = cursor.getColumnIndexOrThrow("value")
            while (cursor.moveToNext()) {
                val key = cursor.getString(keyColumn)?.trim().orEmpty()
                val value = cursor.getString(valueColumn)?.trim().orEmpty()
                require(key.isNotEmpty()) { "Original conf_Param contains an empty key" }
                require(parsed.put(key, value) == null) { "Duplicate original conf_Param key: $key" }
            }
        }
        values.clear()
        values.putAll(parsed)
        loaded = true
    }

    fun intValue(context: Context, key: String): Int {
        load(context)
        val raw = values[key] ?: error("Original conf_Param is missing required key: $key")
        return raw.toIntOrNull()
            ?: error("Original conf_Param value is not an integer: $key=$raw")
    }
}
