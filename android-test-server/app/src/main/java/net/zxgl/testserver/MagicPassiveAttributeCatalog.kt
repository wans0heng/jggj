package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Projects source-defined additive passives only from the role's current job into the combat attribute snapshot. */
internal object MagicPassiveAttributeCatalog {
    internal data class PassiveEffect(val sn: Int, val type: Int, val attributeIds: IntArray, val values: FloatArray)

    fun bonuses(context: Context, learned: Map<Int, Int>, allowedJob: Int): Map<Int, Float> {
        if (learned.isEmpty() || allowedJob !in 1..4) return emptyMap()
        val result = linkedMapOf<Int, Float>()
        learned.forEach { (storedSn, learnedLevel) ->
            if (learnedLevel <= 0) return@forEach
            val stored = MagicCatalog.get(context, storedSn) ?: return@forEach
            val exact = MagicCatalog.getBySkillIdAndLevel(context, stored.skillId, learnedLevel)
                ?: return@forEach
            val wrapper = OriginalClientConfigCatalog.row(
                context, "conf_MagicWrapper", "sn=?", arrayOf(exact.sn.toString())
            ) ?: return@forEach
            // Treasure formulas reference job-specific passive attributes (3120..3160).
            // Only project a passive when its source wrapper belongs to this role's
            // current basic job; never leak another profession's passive into combat.
            val wrapperJob = (wrapper["job"] as? Number)?.toInt() ?: return@forEach
            if (wrapperJob != allowedJob) return@forEach
            val passiveSns = decodeIntArray(wrapper["passiveSkills"] as? ByteArray) ?: return@forEach
            passiveSns.forEach { passiveSn ->
                val row = OriginalClientConfigCatalog.row(
                    context, "conf_MagicPassiveEffect", "sn=?", arrayOf(passiveSn.toString())
                ) ?: return@forEach
                val type = (row["type"] as? Number)?.toInt() ?: return@forEach
                // Type 0 is the source's direct additive attribute effect. Other types
                // have trigger/transform semantics and must not be treated as flat bonuses.
                if (type != 0) return@forEach
                val ids = decodeIntArray(row["attrId"] as? ByteArray) ?: return@forEach
                val values = decodeFloatArray(row["attrBaseValue"] as? ByteArray) ?: return@forEach
                if (ids.size != values.size) return@forEach
                ids.indices.forEach { index ->
                    val key = EquipmentAttributeCatalog.attributeKey(ids[index]) ?: return@forEach
                    val value = values[index]
                    if (value.isFinite()) result[key] = (result[key] ?: 0f) + value
                }
            }
        }
        return result
    }

    internal fun decodeIntArray(raw: ByteArray?): IntArray? {
        if (raw == null || raw.size < 4 || raw.size % 4 != 0) return null
        val buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        if (count < 0 || count > 128 || raw.size != 4 + count * 4) return null
        return IntArray(count) { buffer.int }
    }

    internal fun decodeFloatArray(raw: ByteArray?): FloatArray? {
        if (raw == null || raw.size < 4 || raw.size % 4 != 0) return null
        val buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        if (count < 0 || count > 128 || raw.size != 4 + count * 4) return null
        return FloatArray(count) { buffer.float }
    }
}
