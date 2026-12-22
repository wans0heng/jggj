package net.zxgl.testserver

import android.content.Context

/** Maps client equipment slot IDs (11/21/.../62) to conf_Equipment.pos types (1..6). */
internal object EquipmentPositionCatalog {
    private val paths = listOf(
        "all_conf/conf_EquipmentPos.tsv",
        "data/all_conf/conf_EquipmentPos.tsv",
        "ZxGame/data/all_conf/conf_EquipmentPos.tsv",
        "conf_EquipmentPos.tsv"
    )
    @Volatile private var cacheKey: String? = null
    @Volatile private var cache: Map<Int, Int> = emptyMap()

    fun equipmentType(context: Context, clientSlot: Int): Int? {
        val file = paths.firstNotNullOfOrNull { ResourceCatalog.findFile(context, it) } ?: return null
        val key = "${file.canonicalPath}:${file.length()}:${file.lastModified()}"
        if (cacheKey != key) synchronized(this) {
            if (cacheKey != key) {
                cache = file.bufferedReader(Charsets.UTF_8).use { parse(it.readText()) }
                cacheKey = key
            }
        }
        return cache[clientSlot]
    }

    fun clientSlotForType(context: Context, equipmentType: Int): Int? {\n        val file = paths.firstNotNullOfOrNull { ResourceCatalog.findFile(context, it) } ?: return null\n        val key = "${file.canonicalPath}:${file.length()}:${file.lastModified()}"\n        if (cacheKey != key) synchronized(this) {\n            if (cacheKey != key) {\n                cache = file.bufferedReader(Charsets.UTF_8).use { parse(it.readText()) }\n                cacheKey = key\n            }\n        }\n        return cache.entries.filter { it.value == equipmentType }.singleOrNull()?.key\n    }\n\n    internal fun parse(text: String): Map<Int, Int> {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        require(lines.isNotEmpty()) { "conf_EquipmentPos is empty" }
        val header = lines.first().removePrefix("#").split('\t').map { it.trim() }
        fun index(name: String) = header.indexOf(name).also {
            require(it >= 0) { "Missing conf_EquipmentPos column: $name" }
        }
        val snIndex = index("sn")
        val typeIndex = index("equipType")
        val result = linkedMapOf<Int, Int>()
        lines.drop(1).forEachIndexed { row, line ->
            val fields = line.split('\t')
            val slot = fields.getOrNull(snIndex)?.trim()?.toIntOrNull()
                ?: error("Invalid conf_EquipmentPos sn at row ${row + 2}")
            val type = fields.getOrNull(typeIndex)?.trim()?.toIntOrNull()
                ?: error("Invalid conf_EquipmentPos equipType at row ${row + 2}")
            require(slot > 0 && type > 0) { "Invalid conf_EquipmentPos row ${row + 2}" }
            require(slot !in result) { "Duplicate conf_EquipmentPos sn $slot" }
            result[slot] = type
        }
        require(result.isNotEmpty()) { "conf_EquipmentPos has no valid rows" }
        return result
    }
}
