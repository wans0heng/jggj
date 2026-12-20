package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

internal data class EquipmentRefineDef(
    val sn: Int,
    val slotSn: Int,
    val useLevel: Int,
    val tier: Int,
    val level: Int,
    val successRate: Int,
    val reduceLevel: Int,
    val materialSn: Int,
    val materialCount: Int,
    val currencyKey: Int,
    val currencyAmount: Long
)

/**
 * Reads the original conf_EquipmentRefineN.tsv from the selected game resource tree.
 * No synthetic fallback rates/materials are supplied: missing or malformed source data
 * disables refinement rather than allowing a guessed success.
 */
internal object EquipmentRefineCatalog {
    private const val RELATIVE_PATH = "data/all_conf/conf_EquipmentRefineN.tsv"

    @Volatile private var cachedPath: String? = null
    @Volatile private var cachedRows: Map<Triple<Int, Int, Int>, EquipmentRefineDef>? = null

    fun find(context: Context, slotSn: Int, level: Int, tier: Int): EquipmentRefineDef? {
        if (slotSn <= 0 || level <= 0 || tier <= 0) return null
        val rows = load(context) ?: return null
        return rows[Triple(slotSn, level, tier)]
    }

    fun resolve(context: Context, slotSn: Int, level: Int, tier: Int): EquipmentRefineDef? {
        if (slotSn <= 0 || level <= 0 || tier <= 0) return null
        return resolve(load(context) ?: return null, slotSn, level, tier)
    }

    internal fun resolve(rows: Map<Triple<Int, Int, Int>, EquipmentRefineDef>,
        slotSn: Int, level: Int, tier: Int): EquipmentRefineDef? =
        rows[Triple(slotSn, level, tier)]
            ?: rows[Triple(slotSn, level, 1)]
            ?: rows[Triple(1, level, tier)]
            ?: rows.values.firstOrNull { it.level == level }

    private fun load(context: Context): Map<Triple<Int, Int, Int>, EquipmentRefineDef>? {
        val file = ResourceCatalog.findFile(context, RELATIVE_PATH)
        val assetPath = "data/conf_EquipmentRefineN.tsv.gz.b64"
        val path = file?.canonicalPath ?: "asset:$assetPath"
        cachedRows?.takeIf { cachedPath == path }?.let { return it }
        return synchronized(this) {
            cachedRows?.takeIf { cachedPath == path } ?: run {
                val text = if (file != null) file.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    else readCompressedAsset(context, assetPath)
                val parsed = parse(text)
                cachedPath = path
                cachedRows = parsed
                parsed
            }
        }
    }

    private fun readCompressedAsset(context: Context, path: String): String {
        val encoded = context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val compressed = Base64.decode(encoded, Base64.DEFAULT)
        return GZIPInputStream(ByteArrayInputStream(compressed)).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    internal fun parse(text: String): Map<Triple<Int, Int, Int>, EquipmentRefineDef> {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        require(lines.isNotEmpty()) { "Equipment refine catalog is empty" }
        val header = lines.first().removePrefix("#").split('\t').map { it.trim() }
        val required = listOf(
            "sn", "slotSn", "useLevel", "tier", "level", "successRate",
            "reduceLevel", "upgradeMateriaId", "upgradeMateriaMoney"
        )
        val indexes = required.associateWith { name ->
            header.indexOf(name).also { require(it >= 0) { "Missing equipment refine column $name" } }
        }
        val result = linkedMapOf<Triple<Int, Int, Int>, EquipmentRefineDef>()
        lines.drop(1).forEachIndexed { index, line ->
            val fields = line.split('\t')
            fun value(name: String): String =
                fields.getOrNull(indexes.getValue(name))?.trim()
                    ?: error("Missing $name at equipment refine row ${index + 2}")
            val sn = value("sn").toInt()
            val slot = value("slotSn").toInt()
            val useLevel = value("useLevel").toInt()
            val tier = value("tier").toInt()
            val level = value("level").toInt()
            val rate = value("successRate").toInt()
            val reduce = value("reduceLevel").toInt()
            val material = parseIntArray(value("upgradeMateriaId"))
            val money = parseIntArray(value("upgradeMateriaMoney"))
            require(sn > 0 && slot > 0 && useLevel >= 0 && tier > 0 && level > 0)
            require(rate in 0..10000 && reduce >= 0)
            require(material.size == 2 && material[0] > 0 && material[1] > 0) {
                "Invalid upgradeMateriaId at equipment refine row ${index + 2}"
            }
            require(money.size == 2 && money[0] > 0 && money[1] > 0) {
                "Invalid upgradeMateriaMoney at equipment refine row ${index + 2}"
            }
            val key = Triple(slot, level, tier)
            // Legacy GameConf assigns by (slot, level, tier); later source rows overwrite earlier useLevel variants.
            result[key] = EquipmentRefineDef(
                sn, slot, useLevel, tier, level, rate, reduce,
                material[0], material[1], money[0], money[1].toLong()
            )
        }
        require(result.isNotEmpty()) { "Equipment refine catalog has no valid rows" }
        return result
    }

    private fun parseIntArray(raw: String): List<Int> {
        require(raw.startsWith("[") && raw.endsWith("]")) { "Expected integer array: $raw" }
        return raw.substring(1, raw.length - 1).split(',').filter { it.isNotBlank() }.map {
            it.trim().toInt()
        }
    }
}
