package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Projects the original conf_LevelAttribute row for a character archetype and level.
 * AttributeValue is a length-prefixed array of IEEE-754 float32 values.
 */
internal object LevelAttributeCatalog {
    fun attributes(context: Context, level: Int, characterSn: Int): Map<Int, Float> {
        if (level <= 0 || characterSn < 0) return emptyMap()
        OriginalClientConfigCatalog.query(
            context,
            "conf_LevelAttribute",
            arrayOf("AttributeID", "AttributeValue"),
            "Level=? AND Character=?",
            arrayOf(level.toString(), characterSn.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) return emptyMap()
            val ids = decodeIntArray(cursor.getBlob(0)) ?: return emptyMap()
            val values = decodeFloatArray(cursor.getBlob(1)) ?: return emptyMap()
            return project(ids, values)
        }
    }

    internal fun project(ids: IntArray, values: FloatArray): Map<Int, Float> {
        if (ids.isEmpty() || ids.size != values.size) return emptyMap()
        val result = linkedMapOf<Int, Float>()
        ids.indices.forEach { index ->
            val key = EquipmentAttributeCatalog.attributeKey(ids[index]) ?: return@forEach
            val value = values[index]
            if (!value.isFinite()) return@forEach
            result[key] = (result[key] ?: 0f) + value
        }
        return result
    }

    private fun decodeIntArray(raw: ByteArray?): IntArray? {
        if (raw == null || raw.size < 4 || raw.size % 4 != 0) return null
        val buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        if (count < 0 || count > 128 || raw.size != 4 + count * 4) return null
        return IntArray(count) { buffer.int }
    }

    private fun decodeFloatArray(raw: ByteArray?): FloatArray? {
        if (raw == null || raw.size < 4 || raw.size % 4 != 0) return null
        val buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        if (count < 0 || count > 128 || raw.size != 4 + count * 4) return null
        return FloatArray(count) { buffer.float }
    }
}
