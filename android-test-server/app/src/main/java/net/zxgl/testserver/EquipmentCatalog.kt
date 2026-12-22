package net.zxgl.testserver

import android.content.Context

internal data class EquipmentDef(
    val sn: Int,
    val pos: Int,
    val useLevel: Int,
    val profession: Int,
    val quality: Int,
    val sex: Int,
    val tier: Int,
    val baseAttr: List<Int> = emptyList(),
    val baseAttrSectionMin: List<Float> = emptyList(),
    val baseAttrSectionMax: List<Float> = emptyList()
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
                    ServerLog.add(context, "完整装备配置已加载：${source.canonicalPath}，装备记录 ${it.size} 条")
                }
        } else {
            val root = ResourceCatalog.rootPath(context)?.canonicalPath ?: "未设置资源目录"
            ServerLog.add(context, "装备配置错误：未找到完整 conf_Equipment.tsv；资源根目录=$root；已检查路径=${SOURCE_PATHS.joinToString()}。当前仅有APK精简表，不能提供完整装备属性")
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

    private fun parseIntArray(raw: String?): List<Int> {
        val value = raw.orEmpty().trim()
        if (value.isEmpty() || value == "[]") return emptyList()
        require(value.startsWith("[") && value.endsWith("]")) { "Invalid equipment integer array: $value" }
        val body = value.substring(1, value.length - 1).trim()
        if (body.isEmpty()) return emptyList()
        return body.split(',').map { token ->
            token.trim().toIntOrNull() ?: error("Invalid equipment integer array value: $token")
        }
    }

    private fun parseFloatArray(raw: String?): List<Float> {
        val value = raw.orEmpty().trim()
        if (value.isEmpty() || value == "[]") return emptyList()
        require(value.startsWith("[") && value.endsWith("]")) { "Invalid equipment float array: $value" }
        val body = value.substring(1, value.length - 1).trim()
        if (body.isEmpty()) return emptyList()
        return body.split(',').map { token ->
            val parsed = token.trim().toFloatOrNull()
                ?: error("Invalid equipment float array value: $token")
            require(parsed.isFinite()) { "Non-finite equipment attribute value: $token" }
            parsed
        }
    }

    private fun parseAttributeArrays(
        fields: List<String>,
        keyIndex: Int,
        minIndex: Int,
        maxIndex: Int,
        rowLabel: String
    ): Triple<List<Int>, List<Float>, List<Float>> {
        val keys = fields.getOrNull(keyIndex)?.let(::parseIntArray).orEmpty()
        val mins = fields.getOrNull(minIndex)?.let(::parseFloatArray).orEmpty()
        val maxs = fields.getOrNull(maxIndex)?.let(::parseFloatArray).orEmpty()
        if (keys.isNotEmpty() || mins.isNotEmpty() || maxs.isNotEmpty()) {
            require(keys.size == mins.size && keys.size == maxs.size) {
                "conf_Equipment attribute array length mismatch at $rowLabel: keys=${keys.size}, min=${mins.size}, max=${maxs.size}"
            }
        }
        return Triple(keys, mins, maxs)
    }

    internal fun parseSourceEquipmentConfig(text: String): Map<Int, EquipmentDef> {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        require(lines.isNotEmpty()) { "Original equipment config is empty" }
        val header = lines.first().removePrefix("#").split('\t').map { it.trim() }
        fun column(name: String) = header.indexOf(name).also { require(it >= 0) { "Missing conf_Equipment column: $name" } }
        fun optionalColumn(name: String) = header.indexOf(name)
        val snIndex = column("sn")
        val posIndex = column("pos")
        val levelIndex = column("useLevel")
        val professionIndex = column("profession")
        val qualityIndex = column("quality")
        val sexIndex = column("sex")
        val tierIndex = column("tier")
        val keysIndex = optionalColumn("baseAttr")
        val minIndex = optionalColumn("baseAttrSectionMin")
        val maxIndex = optionalColumn("baseAttrSectionMax")
        val result = linkedMapOf<Int, EquipmentDef>()
        lines.drop(1).forEachIndexed { index, line ->
            val fields = line.split('\t')
            fun value(at: Int, name: String): Int =
                fields.getOrNull(at)?.trim()?.toIntOrNull()
                    ?: error("Invalid conf_Equipment $name at row ${index + 2}")
            val sn = value(snIndex, "sn")
            val pos = value(posIndex, "pos")
            if (sn <= 0 || pos <= 0) return@forEachIndexed
            require(sn !in result) { "Duplicate conf_Equipment SN $sn at row ${index + 2}" }
            val (keys, mins, maxs) = parseAttributeArrays(fields, keysIndex, minIndex, maxIndex, "row ${index + 2}")
            result[sn] = EquipmentDef(
                sn, pos, value(levelIndex, "useLevel"),
                value(professionIndex, "profession"), value(qualityIndex, "quality"),
                value(sexIndex, "sex"), value(tierIndex, "tier"), keys, mins, maxs
            )
        }
        return result
    }

    internal fun parseBundledEquipmentTsv(text: String): Map<Int, EquipmentDef> {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) return emptyMap()
        val header = lines.first().removePrefix("#").split('\t').map { it.trim() }
        fun column(name: String) = header.indexOf(name).also { require(it >= 0) { "Missing bundled equipment column: $name" } }
        fun optionalColumn(name: String) = header.indexOf(name)
        val indexes = listOf("sn", "pos", "use_level", "profession", "quality", "sex", "tier").map(::column)
        val result = linkedMapOf<Int, EquipmentDef>()
        lines.drop(1).forEachIndexed { index, line ->
            val fields = line.split('\t')
            val values = indexes.map { at ->
                fields.getOrNull(at)?.trim()?.toIntOrNull()
                    ?: error("Invalid bundled equipment value at row ${index + 2}")
            }
            if (values[0] > 0 && values[1] > 0) {
                require(values[0] !in result) { "Duplicate bundled equipment SN ${values[0]} at row ${index + 2}" }
                val (keys, mins, maxs) = parseAttributeArrays(
                    fields, optionalColumn("base_attr"), optionalColumn("base_attr_min"),
                    optionalColumn("base_attr_max"), "bundled row ${index + 2}"
                )
                result[values[0]] = EquipmentDef(
                    values[0], values[1], values[2], values[3], values[4], values[5], values[6],
                    keys, mins, maxs
                )
            }
        }
        return result
    }
}
