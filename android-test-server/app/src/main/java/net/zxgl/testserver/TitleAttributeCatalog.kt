package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Reads title attribute arrays from the exact, integrity-checked original client SQLite.
 * Only equipped (equipProp*) attributes are combat bonuses; defaultProp* are collection
 * display attributes and are deliberately not added to role combat stats.
 */
internal object TitleAttributeCatalog {
    fun bonus(context: Context, titleSn: Int): Map<Int, Float> {
        if (titleSn <= 0) return emptyMap()
        val row = OriginalClientConfigCatalog.row(
            context, "conf_TitleContent", "sn=?", arrayOf(titleSn.toString())
        ) ?: return emptyMap()
        val types = decodeIntArray(row["equipPropType"] as? ByteArray) ?: return emptyMap()
        val values = decodeIntArray(row["equipPropValue"] as? ByteArray) ?: return emptyMap()
        if (types.isEmpty() || types.size != values.size) return emptyMap()
        val result = linkedMapOf<Int, Float>()
        types.indices.forEach { index ->
            val key = EquipmentAttributeCatalog.attributeKey(types[index]) ?: return@forEach
            val value = values[index]
            if (value == 0) return@forEach
            result[key] = (result[key] ?: 0f) + value.toFloat()
        }
        return result
    }

    private fun decodeIntArray(raw: ByteArray?): IntArray? {
        if (raw == null || raw.size < 4 || raw.size % 4 != 0) return null
        val buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        if (count < 0 || count > 64 || raw.size != 4 + count * 4) return null
        return IntArray(count) { buffer.int }
    }
}
