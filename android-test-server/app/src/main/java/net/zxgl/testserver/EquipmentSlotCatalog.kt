package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

internal data class EquipmentSlotDef(
    val sn: Int,
    val slotSn: Int,
    val useLevel: Int,
    val level: Int,
    val successRate: Int,
    val currencyKey: Int,
    val currencyAmount: Long,
    val luckItems: List<Int>,
    val luckCounts: List<Int>,
    val luckResults: List<Int>,
    val removeCosts: List<Int>,
    val removeCostCounts: List<Int>
) {
    fun removalCount(itemSn: Int): Int? {
        val index = removeCosts.indexOf(itemSn)
        return removeCostCounts.getOrNull(index)?.takeIf { index >= 0 && it > 0 }
    }
}

/** Source-backed parser for conf_EquipmentSlotN; missing config never gets a free fallback. */
internal object EquipmentSlotCatalog {
    private const val RELATIVE_PATH = "data/all_conf/conf_EquipmentSlotN.tsv"
    @Volatile private var cachedPath: String? = null
    @Volatile private var cachedRows: Map<Pair<Int, Int>, EquipmentSlotDef>? = null
    @Volatile private var cachedRemovalCosts: Map<Int, Int>? = null

    fun find(context: Context, slotSn: Int, level: Int): EquipmentSlotDef? {
        if (slotSn < 0 || level <= 0) return null
        val rows = load(context) ?: return null
        return rows[slotSn to level]
    }

    fun removalCount(context: Context, itemSn: Int): Int? {
        if (itemSn <= 0) return null
        load(context) ?: return null
        return cachedRemovalCosts?.get(itemSn)
    }

    private fun load(context: Context): Map<Pair<Int, Int>, EquipmentSlotDef>? {
        val file = ResourceCatalog.findFile(context, RELATIVE_PATH)
        val assetPath = "data/conf_EquipmentSlotN.tsv.gz.b64"
        val path = file?.canonicalPath ?: "asset:$assetPath"
        cachedRows?.takeIf { cachedPath == path }?.let { return it }
        return synchronized(this) {
            cachedRows?.takeIf { cachedPath == path } ?: run {
                val raw = if (file != null) file.readText(Charsets.UTF_8) else readCompressedAsset(context, assetPath)
                val parsed = parse(raw)
                cachedPath = path
                cachedRows = parsed
                cachedRemovalCosts = parseRemovalCosts(raw)
                parsed
            }
        }
    }

    private fun readCompressedAsset(context: Context, path: String): String {
        val encoded = context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val compressed = Base64.decode(encoded, Base64.DEFAULT)
        return GZIPInputStream(ByteArrayInputStream(compressed)).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    /** C# EquipGrow scans RawConf rows in source order and takes the first matching item. */
    internal fun parseRemovalCosts(text: String): Map<Int, Int> {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) return emptyMap()
        val header = lines.first().removePrefix("#").split('\t').map { it.trim() }
        val costsIndex = header.indexOf("removeCost")
        val countsIndex = header.indexOf("removeCostNum")
        require(costsIndex >= 0 && countsIndex >= 0)
        val result = linkedMapOf<Int, Int>()
        lines.drop(1).forEach { line ->
            val fields = line.split('\t')
            val costs = parseIntArray(fields.getOrNull(costsIndex)?.trim() ?: return@forEach)
            val counts = parseIntArray(fields.getOrNull(countsIndex)?.trim() ?: return@forEach)
            costs.forEachIndexed { index, itemSn ->
                val count = counts.getOrNull(index) ?: 0
                if (itemSn > 0 && count > 0) result.putIfAbsent(itemSn, count)
            }
        }
        return result
    }

    internal fun parse(text: String): Map<Pair<Int, Int>, EquipmentSlotDef> {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        require(lines.isNotEmpty()) { "Equipment slot catalog is empty" }
        val header = lines.first().removePrefix("#").split('\t').map { it.trim() }
        val required = listOf("sn", "slotSn", "useLevel", "level", "successRate", "costMoney",
            "luckItem", "luckNumber", "luckResult", "removeCost", "removeCostNum")
        val indexes = required.associateWith { name ->
            header.indexOf(name).also { require(it >= 0) { "Missing equipment slot column $name" } }
        }
        val result = linkedMapOf<Pair<Int, Int>, EquipmentSlotDef>()
        lines.drop(1).forEachIndexed { index, line ->
            val fields = line.split('\t')
            fun value(name: String): String =
                fields.getOrNull(indexes.getValue(name))?.trim()
                    ?: error("Missing $name at equipment slot row ${index + 2}")
            val sn = value("sn").toInt()
            val slot = value("slotSn").toInt()
            val useLevel = value("useLevel").toInt()
            val level = value("level").toInt()
            val rate = value("successRate").toInt()
            val money = parseIntArray(value("costMoney"))
            val luckItems = parseIntArray(value("luckItem"))
            val luckCounts = parseIntArray(value("luckNumber"))
            val luckResults = parseIntArray(value("luckResult"))
            val removeCosts = parseIntArray(value("removeCost"))
            val removeCounts = parseIntArray(value("removeCostNum"))
            require(sn > 0 && slot >= 0 && useLevel >= 0 && level > 0 && rate in 0..10000)
            require(money.size == 2 && money[0] > 0 && money[1] > 0)
            require(luckItems.size == luckCounts.size && luckItems.size == luckResults.size)
            require(removeCosts.isNotEmpty() && removeCosts.size == removeCounts.size)
            require(removeCosts.all { it > 0 } && removeCounts.all { it > 0 })
            val key = slot to level
            // Legacy GameConf assigns by (slot, level); later source rows overwrite earlier useLevel variants.
            result[key] = EquipmentSlotDef(
                sn, slot, useLevel, level, rate, money[0], money[1].toLong(),
                luckItems, luckCounts, luckResults, removeCosts, removeCounts
            )
        }
        require(result.isNotEmpty()) { "Equipment slot catalog has no valid rows" }
        return result
    }

    private fun parseIntArray(raw: String): List<Int> {
        require(raw.startsWith("[") && raw.endsWith("]")) { "Expected integer array: $raw" }
        val body = raw.substring(1, raw.length - 1).trim()
        if (body.isEmpty()) return emptyList()
        return body.split(',').map { it.trim().toInt() }
    }
}
