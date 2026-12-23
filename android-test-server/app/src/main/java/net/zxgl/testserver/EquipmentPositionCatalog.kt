package net.zxgl.testserver

import android.content.Context

/** Maps client equipment slot IDs (11/21/...) to conf_Equipment.pos types (1..6). */
internal object EquipmentPositionCatalog {
    @Volatile private var cacheKey: String? = null
    @Volatile private var cache: Map<Int, Int> = emptyMap()

    private fun load(context: Context): Map<Int, Int> {
        // This asset is extracted at build time from original-equipment-resources.zip.
        // It is the exact client table, not a manually duplicated server fallback.
        val file = ResourceCatalog.findFile(context, "all_conf/conf_EquipmentPos.tsv")
        if (file != null) {
            val key = "${file.canonicalPath}:${file.length()}:${file.lastModified()}"
            if (cacheKey != key) synchronized(this) {
                if (cacheKey != key) {
                    cache = file.bufferedReader(Charsets.UTF_8).use { parse(it.readText()) }
                    cacheKey = key
                }
            }
            return cache
        }
        val key = "bundled-original-client-conf_EquipmentPos"
        if (cacheKey != key) synchronized(this) {
            if (cacheKey != key) {
                cache = context.applicationContext.assets.open("all_conf/conf_EquipmentPos.tsv")
                    .bufferedReader(Charsets.UTF_8).use { parse(it.readText()) }
                cacheKey = key
            }
        }
        return cache
    }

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
\n}
