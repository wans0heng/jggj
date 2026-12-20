package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

internal data class ItemRecoveryConfig(
    val overlap: Int,
    val recoverKey: Int,
    val recoverValue: Long,
    val quality: Int,
    val hpHeal: Int = 0
)

object ItemRecoveryCatalog {
    @Volatile private var cached: Map<Int, ItemRecoveryConfig>? = null

    private fun loadConfigs(context: Context): Map<Int, ItemRecoveryConfig> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: run {
                val sourceText = runCatching {
                    val encoded = context.assets.open("data/item_recovery_catalog.tsv.gz.b64")
                        .bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val bytes = Base64.decode(encoded, Base64.DEFAULT)
                    GZIPInputStream(ByteArrayInputStream(bytes))
                        .bufferedReader(Charsets.UTF_8).use { it.readText() }
                }.getOrElse {
                    val encoded = context.assets.open("data/shop_item_recovery.tsv.gz.b64")
                        .bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val bytes = Base64.decode(encoded, Base64.DEFAULT)
                    GZIPInputStream(ByteArrayInputStream(bytes))
                        .bufferedReader(Charsets.UTF_8).use { it.readText() }
                }
                val parsed = if (sourceText.lineSequence().firstOrNull()?.contains("overlap") == true) {
                    parse(sourceText)
                } else {
                    parseLegacyRecovery(sourceText)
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
        loadConfigs(context).mapNotNull { (sn, row) ->
            if (row.quality > 0) sn to row.quality else null
        }.toMap()

    /** C# EquipGrow.HandleEquipGrow(37404): decomposition pays RecoverValue only. */
    fun decomposeValue(context: Context, itemSn: Int): Pair<Int, Long>? =
        loadConfigs(context)[itemSn]?.let { row ->
            (row.recoverKey.takeIf { it > 0 } ?: 1103) to row.recoverValue
        }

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

    internal fun parseFullSourceItems(text: String): Map<Int, ItemRecoveryConfig> {
        val parsed = parse(text)
        require(parsed.size == 2991) { "Expected 2991 unique source item rows" }
        require(text.lineSequence().firstOrNull()?.contains("hp_heal") == true) {
            "Full source item table is missing hp_heal column"
        }
        return parsed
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
