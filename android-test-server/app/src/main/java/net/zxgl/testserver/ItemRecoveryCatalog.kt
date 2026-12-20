package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import android.util.Log
import java.io.FileNotFoundException
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

internal data class ItemRecoveryConfig(
    val overlap: Int,
    val recoverKey: Int,
    val recoverValue: Long,
    val quality: Int,
    val hpHeal: Int = 0,
    val name: String = "",
    val itemType: Int = 0,
    val directUse: Int = 0
)

object ItemRecoveryCatalog {
    @Volatile private var cached: Map<Int, ItemRecoveryConfig>? = null

    internal fun readCompressedAsset(context: Context, path: String): String {
        try {
            val encoded = context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val bytes = Base64.decode(encoded, Base64.DEFAULT)
            return GZIPInputStream(ByteArrayInputStream(bytes)).bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (ex: FileNotFoundException) {
            // Keep this exception type: loadConfigs uses it to select the next available item catalog.
            throw ex
        } catch (ex: Exception) {
            // Corrupt Base64/GZIP and malformed data must still fail loudly.
            throw IllegalStateException("物品属性配置压缩资源读取失败：$path；${ex.javaClass.simpleName}: ${ex.message}", ex)
        }
    }

    private fun loadConfigs(context: Context): Map<Int, ItemRecoveryConfig> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: run {
                // Only a genuinely absent asset may select a compatibility path. Corrupt Base64/GZIP
                // or malformed complete catalogs must fail loudly instead of silently downgrading.
                val functionalSource = try {
                    readCompressedAsset(context, "data/items_functional.tsv.gz.b64")
                } catch (_: FileNotFoundException) {
                    null
                }
                val fullSource = try {
                    readCompressedAsset(context, "data/items_full.tsv.gz.b64")
                } catch (_: FileNotFoundException) {
                    null
                }
                val parsed = if (fullSource != null) {
                    parseFullSourceItems(fullSource)
                } else if (functionalSource != null) {
                    parseFunctionalItems(functionalSource)
                } else {
                    Log.e("ItemRecoveryCatalog", "Complete 2991-row item catalog assets are missing; legacy fallback is incomplete")
                    val sourceText = try {
                        readCompressedAsset(context, "data/item_recovery_catalog.tsv.gz.b64")
                    } catch (_: FileNotFoundException) {
                        readCompressedAsset(context, "data/shop_item_recovery.tsv.gz.b64")
                    }
                    if (sourceText.lineSequence().firstOrNull()?.contains("overlap") == true) parse(sourceText)
                    else parseLegacyRecovery(sourceText)
                }
                parsed.also { cached = it }
            }
        }
    }

    /** Exact source-derived NPC sale unit price: RecoverValue when positive, else max(1, Quality). */
    fun load(context: Context): Map<Int, Long> = loadConfigs(context).mapValues { (_, row) ->
        if (row.recoverValue > 0L) row.recoverValue else row.quality.coerceAtLeast(1).toLong()
    }

    fun hpHeal(context: Context, itemSn: Int): Int = loadConfigs(context)[itemSn]?.hpHeal ?: 0

    fun qualityValues(context: Context): Map<Int, Int> =
        qualityValues(loadConfigs(context))

    internal fun qualityValues(rows: Map<Int, ItemRecoveryConfig>): Map<Int, Int> =
        rows.mapNotNull { (sn, row) ->
            if (row.quality > 0) sn to row.quality else null
        }.toMap()

    /** C# EquipGrow.HandleEquipGrow(37404): decomposition pays RecoverValue only. */
    fun decomposeValue(context: Context, itemSn: Int): Pair<Int, Long>? =
        loadConfigs(context)[itemSn]?.let { row ->
            (row.recoverKey.takeIf { it > 0 } ?: 1103) to row.recoverValue
        }

    /** Strict stack limit for reward delivery; unlike overlap(), never invents a 999 fallback. */
    fun overlapOrNull(context: Context, itemSn: Int): Int? =
        loadConfigs(context)[itemSn]?.overlap?.takeIf { it > 0 }
            ?: ShopGoodsCatalog.load(context).values.firstOrNull { it.itemSn == itemSn }
                ?.itemOverlap?.takeIf { it > 0 }

    fun overlap(context: Context, itemSn: Int): Int =
        loadConfigs(context)[itemSn]?.overlap
            ?: ShopGoodsCatalog.load(context).values.firstOrNull { it.itemSn == itemSn }?.itemOverlap
            ?: 999

    private fun parseLegacyRecovery(text: String): Map<Int, ItemRecoveryConfig> = buildMap {
        text.lineSequence().drop(1).filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
            val p = line.split('\t')
            if (p.size < 2) return@forEach
            val sn = p[0].toIntOrNull() ?: return@forEach
            val value = p[1].toLongOrNull() ?: return@forEach
            if (sn > 0 && value > 0L) put(sn, ItemRecoveryConfig(999, 1103, value, 0))
        }
    }

    internal fun parseFunctionalItems(text: String): Map<Int, ItemRecoveryConfig> = buildMap {
        val lines = text.lineSequence().filter { it.isNotEmpty() }.toList()
        require(lines.firstOrNull() == "sn\toverlap\trecover_key\trecover_value\tquality\thp_heal") {
            "Unexpected functional item catalog header"
        }
        require(lines.size == 2992) {
            "Expected header plus 2991 functional item rows, got ${(lines.size - 1).coerceAtLeast(0)}"
        }
        lines.drop(1).forEachIndexed { index, line ->
            val p = line.split('\t')
            require(p.size == 6) { "Functional item row ${index + 2} must have 6 columns" }
            val sn = p[0].toIntOrNull() ?: error("Invalid item SN at row ${index + 2}")
            val overlap = p[1].toIntOrNull() ?: error("Invalid overlap at row ${index + 2}")
            val recoverKey = p[2].toIntOrNull() ?: error("Invalid recover key at row ${index + 2}")
            val recoverValue = p[3].toLongOrNull() ?: error("Invalid recover value at row ${index + 2}")
            val quality = p[4].toIntOrNull() ?: error("Invalid quality at row ${index + 2}")
            val hpHeal = p[5].toIntOrNull() ?: error("Invalid hp heal at row ${index + 2}")
            require(sn > 0 && overlap > 0 && recoverValue >= 0L && quality >= 0 && hpHeal >= 0) {
                "Invalid functional item values at row ${index + 2}"
            }
            require(!containsKey(sn)) { "Duplicate item SN $sn" }
            put(sn, ItemRecoveryConfig(overlap, recoverKey, recoverValue, quality, hpHeal))
        }
        require(size == 2991) { "Expected 2991 unique functional item SNs, got $size" }
    }

    internal fun parseFullSourceItems(text: String): Map<Int, ItemRecoveryConfig> = buildMap {
        val lines = text.trimEnd('\n', '\r').lineSequence().toList()
        require(lines.firstOrNull() == "# sn\tname\toverlap\trecover_key\trecover_value\ttype\tquality\thp_heal\tdirect_use") {
            "Unexpected full source items.tsv header"
        }
        require(lines.size == 2992) {
            "Expected header plus 2991 source item rows, got ${(lines.size - 1).coerceAtLeast(0)}"
        }
        lines.drop(1).forEachIndexed { index, line ->
            require(line.isNotBlank() && !line.startsWith("#")) { "Unexpected blank/comment item row ${index + 2}" }
            val p = line.split('\t')
            require(p.size == 9) { "Expected 9 item columns at row ${index + 2}, got ${p.size}" }
            val sn = p[0].toIntOrNull() ?: error("Invalid item SN at row ${index + 2}")
            val overlap = p[2].toIntOrNull() ?: error("Invalid item overlap at row ${index + 2}")
            val recoverKey = p[3].toIntOrNull() ?: error("Invalid recover key at row ${index + 2}")
            val recoverValue = p[4].toLongOrNull() ?: error("Invalid recover value at row ${index + 2}")
            val itemType = p[5].toIntOrNull() ?: error("Invalid item type at row ${index + 2}")
            val quality = p[6].toIntOrNull() ?: error("Invalid item quality at row ${index + 2}")
            val hpHeal = p[7].toIntOrNull() ?: error("Invalid item hp heal at row ${index + 2}")
            val directUse = p[8].toIntOrNull() ?: error("Invalid direct_use at row ${index + 2}")
            require(sn > 0 && overlap > 0 && recoverValue >= 0L && itemType >= 0 && quality >= 0 && hpHeal >= 0 && directUse >= 0) {
                "Invalid source item values at row ${index + 2}"
            }
            require(!containsKey(sn)) { "Duplicate item SN $sn" }
            put(sn, ItemRecoveryConfig(overlap, recoverKey, recoverValue, quality, hpHeal, p[1], itemType, directUse))
        }
        require(size == 2991) { "Expected 2991 unique source item rows, got $size" }
    }

    internal fun parse(text: String): Map<Int, ItemRecoveryConfig> = buildMap {
        text.lineSequence().drop(1).filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
            val p = line.split('\t')
            if (p.size < 5) return@forEach
            val sn = p[0].toIntOrNull() ?: return@forEach
            val overlap = p[1].toIntOrNull() ?: return@forEach
            val recoverKey = p[2].toIntOrNull() ?: return@forEach
            val recoverValue = p[3].toLongOrNull() ?: return@forEach
            val quality = p[4].toIntOrNull() ?: return@forEach
            val hpHeal = p.getOrNull(5)?.toIntOrNull() ?: 0
            if (sn > 0 && overlap > 0 && recoverValue >= 0L && quality >= 0 && hpHeal >= 0) {
                require(!containsKey(sn)) { "Duplicate item SN $sn" }
                put(sn, ItemRecoveryConfig(overlap, recoverKey, recoverValue, quality, hpHeal))
            }
        }
    }
}
