package net.zxgl.testserver

import android.content.Context

internal data class EquipmentDef(
    val sn: Int, val pos: Int, val useLevel: Int,
    val profession: Int, val quality: Int, val sex: Int, val tier: Int
)

/**
 * Reads the complete original conf_Equipment table from the configured resource directory.
 * The small APK asset remains a safe fallback for offline starter testing only.
 */
internal object EquipmentCatalog {
    private val SOURCE_PATHS = listOf(
        "all_conf/conf_Equipment.tsv",
        "data/all_conf/conf_Equipment.tsv",
        "ZxGame/data/all_conf/conf_Equipment.tsv",
        "conf_Equipment.tsv",
        "data/conf_Equipment.tsv"
    )
    private const val MIN_COMPLETE_ROWS = 6_000
    @Volatile private var loadedKey: String? = null
    private val bySn = mutableMapOf<Int, EquipmentDef>()

    @Synchronized private fun load(context: Context) {
        val source = SOURCE_PATHS.firstNotNullOfOrNull { ResourceCatalog.findFile(context, it) }
        val key = source?.let { "${it.canonicalPath}:${it.length()}:${it.lastModified()}" } ?: "apk:data/equipment.tsv"
        if (loadedKey == key) return
        val parsed = if (source != null) {
            source.bufferedReader(Charsets.UTF_8).use { parseSourceEquipmentConfig(it.readText()) }
                .also {
                    require(it.size >= MIN_COMPLETE_ROWS) {
                        "Original equipment config is incomplete: expected at least $MIN_COMPLETE_ROWS rows, found ${it.size}"
                    }
                }
        } else {
            ServerLog.add(context, "装备配置警告：未在 all_conf/conf_Equipment.tsv、data/all_conf/conf_Equipment.tsv、conf_Equipment.tsv、data/conf_Equipment.tsv 找到完整配置，暂用 APK 内置精简装备表")
            context.applicationContext.assets.open("data/equipment.tsv")
                .bufferedReader(Charsets.UTF_8).use { reader ->
                    val lines = reader.readLines()
                    if (lines.isEmpty()) emptyMap() else parseBundledEquipmentTsv(lines.joinToString("\n"))
                }
        }
        bySn.clear()
        bySn.putAll(parsed)
        loadedKey = key
    }

    fun get(context: Context, sn: Int): EquipmentDef? {
        load(context)
        return bySn[sn]
    }

    internal fun parseSourceEquipmentConfig(text: String): Map<Int, EquipmentDef> {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        require(lines.isNotEmpty()) { "Original equipment config is empty" }
        val header = lines.first().removePrefix("#").split('\t').map { it.trim() }
        fun column(name: String) = header.indexOf(name).also { require(it >= 0) { "Missing conf_Equipment column: $name" } }
        val snIndex = column("sn")
        val posIndex = column("pos")
        val levelIndex = column("useLevel")
        val professionIndex = column("profession")
        val qualityIndex = column("quality")
        val sexIndex = column("sex")
        val tierIndex = column("tier")
        val result = linkedMapOf<Int, EquipmentDef>()
        lines.drop(1).forEachIndexed { index, line ->
            val fields = line.split('\t')
            fun value(at: Int, name: String): Int =
                fields.getOrNull(at)?.trim()?.toIntOrNull()
                    ?: error("Invalid conf_Equipment $name at row ${index + 2}")
            val sn = value(snIndex, "sn")
            val pos = value(posIndex, "pos")
            if (sn <= 0 || pos <= 0) return@forEachIndexed
            result[sn] = EquipmentDef(
                sn, pos, value(levelIndex, "useLevel"),
                value(professionIndex, "profession"), value(qualityIndex, "quality"),
                value(sexIndex, "sex"), value(tierIndex, "tier")
            )
        }
        return result
    }

    internal fun parseBundledEquipmentTsv(text: String): Map<Int, EquipmentDef> {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) return emptyMap()
        val header = lines.first().removePrefix("#").split('\t').map { it.trim() }
        fun column(name: String) = header.indexOf(name).also { require(it >= 0) { "Missing bundled equipment column: $name" } }
        val indexes = listOf("sn", "pos", "use_level", "profession", "quality", "sex", "tier").map(::column)
        val result = linkedMapOf<Int, EquipmentDef>()
        lines.drop(1).forEachIndexed { index, line ->
            val fields = line.split('\t')
            val values = indexes.map { at ->
                fields.getOrNull(at)?.trim()?.toIntOrNull()
                    ?: error("Invalid bundled equipment value at row ${index + 2}")
            }
            if (values[0] > 0 && values[1] > 0) {
                result[values[0]] = EquipmentDef(
                    values[0], values[1], values[2], values[3], values[4], values[5], values[6]
                )
            }
        }
        return result
    }
}
