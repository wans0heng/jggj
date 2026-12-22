package net.zxgl.testserver

import android.content.Context
import java.security.MessageDigest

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
 * This catalog has exactly one authoritative source; missing data disables equipment lookup.
 */
internal object EquipmentCatalog {
    // One authoritative source only. No filename/path probing and no APK fallback.
    private const val SOURCE_PATH = "all_conf/conf_Equipment.tsv"
    // Pinned to the exact original TSV extracted from 源码/ZxGame/data/all_conf/conf_Equipment.tsv.
    private const val EXPECTED_BYTES = 7_923_313L
    private const val EXPECTED_ROWS = 20_068
    private const val EXPECTED_SHA256 = "7906c156acb90848dc50388571ef35235a37837d89a7d98cab7eecb81121ac6e"
    @Volatile private var loadedKey: String? = null
    private val bySn = mutableMapOf<Int, EquipmentDef>()

    @Synchronized private fun load(context: Context) {
        val source = ResourceCatalog.findFile(context, SOURCE_PATH)
        val key = source?.let { "${it.canonicalPath}:${it.length()}:${it.lastModified()}" } ?: "bundled:$SOURCE_PATH"
        if (loadedKey == key) return
        val bytes = source?.readBytes() ?: runCatching {
            context.assets.open(SOURCE_PATH).use { it.readBytes() }
        }.getOrNull()
        val parsed = if (bytes != null) {
            require(bytes.size.toLong() == EXPECTED_BYTES) {
                "Original equipment config size mismatch: expected $EXPECTED_BYTES bytes, found ${bytes.size}"
            }
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
                .joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
            require(digest == EXPECTED_SHA256) {
                "Original equipment config SHA-256 mismatch: expected $EXPECTED_SHA256, found $digest"
            }
            parseSourceEquipmentConfig(bytes.toString(Charsets.UTF_8)).also {
                require(it.size == EXPECTED_ROWS) {
                    "Original equipment config row count mismatch: expected $EXPECTED_ROWS, found ${it.size}"
                }
                ServerLog.add(context, "完整装备配置校验通过：${source?.canonicalPath ?: "APK assets/$SOURCE_PATH"}，${bytes.size} bytes，SHA-256=$digest，装备记录 ${it.size} 条")
            }
        } else {
            val root = ResourceCatalog.rootPath(context)?.canonicalPath ?: "未设置资源目录"
            ServerLog.add(context, "装备配置错误：唯一权威资源 $SOURCE_PATH 不存在于资源根目录或APK assets；资源根目录=$root。装备读取不可用")
            emptyMap()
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


}
