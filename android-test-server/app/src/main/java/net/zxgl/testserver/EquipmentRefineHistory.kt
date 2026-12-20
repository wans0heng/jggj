package net.zxgl.testserver

import org.json.JSONObject

/**
 * 37406/37407 equipment refine history contract.
 *
 * The legacy server stores up to the latest 20 resulting refine levels per equipment
 * position under role_data["equip_grow"]. Accept both System.Text.Json's default
 * PascalCase property names and the lower-case schema used by the Android server.
 */
internal object EquipmentRefineHistory {
    fun gemCount(serialized: String?, position: Int): Int {
        if (serialized.isNullOrBlank() || position < 0) return 0
        return runCatching {
            val root = JSONObject(serialized)
            val slots = root.optJSONObject("Slots") ?: root.optJSONObject("slots") ?: return 0
            val entry = slots.optJSONObject(position.toString()) ?: return 0
            val gems = entry.optJSONArray("Gems") ?: entry.optJSONArray("gems") ?: return 0
            gems.length().coerceIn(0, 100)
        }.getOrDefault(0)
    }

    fun gemAt(serialized: String?, position: Int, index: Int): Int? {
        if (serialized.isNullOrBlank() || position < 0 || index < 0) return null
        return runCatching {
            val root = JSONObject(serialized)
            val slots = root.optJSONObject("Slots") ?: root.optJSONObject("slots") ?: return null
            val entry = slots.optJSONObject(position.toString()) ?: return null
            val gems = entry.optJSONArray("Gems") ?: entry.optJSONArray("gems") ?: return null
            if (index !in 0 until gems.length()) null else gems.optInt(index).takeIf { it > 0 }
        }.getOrNull()
    }

    fun refineLevel(serialized: String?, position: Int): Int {
        if (serialized.isNullOrBlank() || position < 0) return 0
        return runCatching {
            val root = JSONObject(serialized)
            val slots = root.optJSONObject("Slots") ?: root.optJSONObject("slots") ?: return 0
            val entry = slots.optJSONObject(position.toString()) ?: return 0
            entry.optInt("Refine", entry.optInt("refine", 0)).coerceIn(0, 100)
        }.getOrDefault(0)
    }

    fun read(serialized: String?, position: Int): List<Int> {
        if (serialized.isNullOrBlank() || position < 0) return emptyList()
        return runCatching {
            val root = JSONObject(serialized)
            val slots = root.optJSONObject("Slots") ?: root.optJSONObject("slots") ?: return emptyList()
            val entry = slots.optJSONObject(position.toString()) ?: return emptyList()
            val raw = entry.optJSONArray("History") ?: entry.optJSONArray("history") ?: return emptyList()
            buildList {
                for (index in 0 until raw.length()) {
                    val level = raw.optInt(index, Int.MIN_VALUE)
                    if (level in 0..100) add(level)
                }
            }.takeLast(20)
        }.getOrDefault(emptyList())
    }

    /** SCGetAllRefineHistory: f1=position, repeated f2={f1=success,f2=level,f3=0,f4=false}. */
    fun response(position: Int, history: List<Int>): ByteArray {
        val out = ProtoWriter()
        out.int32(1, position.coerceAtLeast(0))
        history.takeLast(20).forEach { level ->
            val item = ProtoWriter().apply {
                bool(1, level > 0)
                int32(2, level.coerceIn(0, 100))
                int32(3, 0)
                bool(4, false)
            }.toByteArray()
            out.bytes(2, item)
        }
        return out.toByteArray()
    }

    private class ProtoWriter {
        private val output = java.io.ByteArrayOutputStream()
        fun int32(field: Int, value: Int) = varint(((field shl 3)).toLong()).also { varint(value.toLong()) }
        fun bool(field: Int, value: Boolean) = int32(field, if (value) 1 else 0)
        fun bytes(field: Int, value: ByteArray) {
            varint(((field shl 3) or 2).toLong())
            varint(value.size.toLong())
            output.write(value)
        }
        private fun varint(input: Long) {
            var value = input
            while (value and -128L != 0L) {
                output.write(((value and 0x7fL) or 0x80L).toInt())
                value = value ushr 7
            }
            output.write(value.toInt())
        }
        fun toByteArray(): ByteArray = output.toByteArray()
    }
}
