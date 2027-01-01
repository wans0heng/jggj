package net.zxgl.testserver

import android.content.Context
import android.database.Cursor
import java.util.concurrent.ConcurrentHashMap

/**
 * One-shot source-row audit for skill casts. The combat TSV intentionally projects only
 * cooldown/cost/attack fields; this audit preserves every original conf_Magic and
 * conf_MagicWrapper column so target/effect/Aura semantics can be recovered without guessing.
 */
internal object MagicRuntimeConfigAudit {
    private val emitted = ConcurrentHashMap.newKeySet<Int>()

    fun logOnce(context: Context, magicSn: Int, emit: (String) -> Unit) {
        if (magicSn <= 0 || !emitted.add(magicSn)) return
        try {
            val wrapper = OriginalClientConfigCatalog.row(
                context, "conf_MagicWrapper", "sn=?", arrayOf(magicSn.toString())
            )
            val magic = OriginalClientConfigCatalog.row(
                context, "conf_Magic", "sn=?", arrayOf(magicSn.toString())
            )
            emit("原始技能配置全字段：sn=$magicSn wrapper=${format(wrapper)} magic=${format(magic)}")
        } catch (error: Exception) {
            emit("原始技能配置全字段读取失败：sn=$magicSn error=${error.javaClass.simpleName}:${error.message}")
        }
    }

    private fun format(row: Map<String, Any?>?): String {
        if (row == null) return "missing"
        return row.entries.joinToString(prefix = "{", postfix = "}") { (key, value) ->
            val rendered = when (value) {
                null -> "null"
                is ByteArray -> "blob[${value.size}]=" +
                    value.take(48).joinToString("") { "%02x".format(it.toInt() and 0xff) } +
                    if (value.size > 48) "..." else ""
                is String -> value.replace("\n", "\\n").take(160)
                else -> value.toString().take(160)
            }
            "$key=$rendered"
        }
    }
}
