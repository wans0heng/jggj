package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal data class TitleAttributeBonuses(
    val fixed: Map<Int, Float>,
    val percent: Map<Int, Float>
)

/**
 * Resolves title equipPropType through the original conf_Attribute table:
 * valueId is fixed; percentId modifies its corresponding base attribute.
 * Percentage values use the game's 1/10000 scale.
 */
internal object TitleAttributeCatalog {
    fun bonuses(context: Context, titleSn: Int): TitleAttributeBonuses {
        if (titleSn <= 0) return TitleAttributeBonuses(emptyMap(), emptyMap())
        val row = OriginalClientConfigCatalog.row(
            context, "conf_TitleContent", "sn=?", arrayOf(titleSn.toString())
        ) ?: return TitleAttributeBonuses(emptyMap(), emptyMap())
        val types = decodeIntArray(row["equipPropType"] as? ByteArray)
            ?: return TitleAttributeBonuses(emptyMap(), emptyMap())
        val values = decodeIntArray(row["equipPropValue"] as? ByteArray)
            ?: return TitleAttributeBonuses(emptyMap(), emptyMap())
        if (types.isEmpty() || types.size != values.size)
            return TitleAttributeBonuses(emptyMap(), emptyMap())

        val fixedTargets = HashMap<Int, Int>()
        val percentTargets = HashMap<Int, Int>()
        OriginalClientConfigCatalog.query(
            context, "conf_Attribute", arrayOf("sn", "valueId", "percentId")
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val baseKey = cursor.getInt(0)
                val fixedId = cursor.getInt(1)
                val percentId = cursor.getInt(2)
                if (fixedId > 0) fixedTargets[fixedId] = baseKey
                if (percentId > 0) percentTargets[percentId] = baseKey
            }
        }

        val fixed = linkedMapOf<Int, Float>()
        val percent = linkedMapOf<Int, Float>()
        types.indices.forEach { index ->
            val type = types[index]
            val value = values[index].toFloat()
            if (value == 0f) return@forEach
            val fixedKey = fixedTargets[type]
            if (fixedKey != null) {
                fixed[fixedKey] = (fixed[fixedKey] ?: 0f) + value
                return@forEach
            }
            val percentKey = percentTargets[type] ?: return@forEach
            percent[percentKey] = (percent[percentKey] ?: 0f) + value
        }
        return TitleAttributeBonuses(fixed, percent)
    }

    private fun decodeIntArray(raw: ByteArray?): IntArray? {
        if (raw == null || raw.size < 4 || raw.size % 4 != 0) return null
        val buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        if (count < 0 || count > 64 || raw.size != 4 + count * 4) return null
        return IntArray(count) { buffer.int }
    }
}

internal object TitleAttributeMath {
    const val PERCENT_SCALE = 10_000f

    fun applyPercent(
        base: List<Pair<Int, Float?>>,
        percent: Map<Int, Float>
    ): List<Pair<Int, Float?>> {
        val result = linkedMapOf<Int, Float?>().apply {
            base.forEach { (key, value) -> put(key, value) }
        }
        percent.forEach { (key, value) ->
            result[key] = (result[key] ?: 0f) * (1f + value / PERCENT_SCALE)
        }
        return result.entries.map { it.key to it.value }
    }
}
