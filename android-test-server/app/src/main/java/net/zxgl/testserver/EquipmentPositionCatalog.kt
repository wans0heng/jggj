package net.zxgl.testserver

import android.content.Context

/** Maps client equipment slot IDs (11/21/...) to conf_Equipment.pos types (1..6). */
internal object EquipmentPositionCatalog {
    private val paths = listOf(
        "all_conf/conf_EquipmentPos.tsv",
        "data/all_conf/conf_EquipmentPos.tsv",
        "ZxGame/data/all_conf/conf_EquipmentPos.tsv",
        "conf_EquipmentPos.tsv"
    )

    // Verified against 源码/ZxGame/data/all_conf/conf_EquipmentPos.tsv.
    // The slot map is tiny and stable, so keep the canonical mapping available
    // when the optional external resource directory has not been configured.
    private val bundledFallback = linkedMapOf(
        11 to 1, 21 to 2, 31 to 3, 41 to 4, 51 to 5, 61 to 6, 62 to 6,
        211 to 21, 221 to 22, 231 to 23, 241 to 24, 251 to 25,
        311 to 31, 321 to 32, 331 to 33, 411 to 41, 421 to 42,
        431 to 43, 441 to 44, 451 to 45, 461 to 46, 511 to 51
    )

    @Volatile private var cacheKey: String? = null
    @Volatile private var cache: Map<Int, Int> = emptyMap()

    private fun load(context: Context): Map<Int, Int> {
        val file = paths.firstNotNullOfOrNull { ResourceCatalog.findFile(context, it) }
            ?: return bundledFallback
        val key = "${file.canonicalPath}:${file.length()}:${file.lastModified()}"
        if (cacheKey != key) synchronized(this) {
            if (cacheKey != key) {
                cache = file.bufferedReader(Charsets.UTF_8).use { parse(it.readText()) }
                cacheKey = key
            }
        }
        return cache
    }

    fun equipmentType(context: Context, clientSlot: Int): Int? =
        load(context)[clientSlot]

    /** All client slot SNs, including currently empty slots required by equip-slot selection. */
    fun allClientSlotIds(context: Context): Set<Int> = load(context).keys

    fun clientSlotForType(context: Context, equipmentType: Int): Int? =
        uniqueClientSlotForType(load(context), equipmentType)

    internal fun uniqueClientSlotForType(mapping: Map<Int, Int>, equipmentType: Int): Int? =
        mapping.entries.filter { it.value == equipmentType }.singleOrNull()?.key

    internal fun parse(text: String): Map<Int, Int> {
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

    internal fun fallbackForTest(): Map<Int, Int> = bundledFallback.toMap()
}
