package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

internal data class ItemRecoveryConfig(
    val overlap: Int,
    val recoverKey: Int,
    val recoverValue: Long,
    val quality: Int
)

object ItemRecoveryCatalog {
    @Volatile private var cached: Map<Int, ItemRecoveryConfig>? = null

    private fun loadConfigs(context: Context): Map<Int, ItemRecoveryConfig> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: run {
                val encoded = context.assets.open("data/item_recovery_catalog.tsv.gz.b64")
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                val bytes = Base64.decode(encoded, Base64.DEFAULT)
                val text = GZIPInputStream(ByteArrayInputStream(bytes))
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                parse(text).also { cached = it }
            }
        }
    }

    /** Exact source-derived NPC sale unit price: RecoverValue when positive, else max(1, Quality). */
    fun load(context: Context): Map<Int, Long> = loadConfigs(context).mapValues { (_, row) ->
        if (row.recoverValue > 0L) row.recoverValue else row.quality.coerceAtLeast(1).toLong()
    }

    fun qualityValues(context: Context): Map<Int, Int> =
        loadConfigs(context).mapValues { it.value.quality }

    fun overlap(context: Context, itemSn: Int): Int =
        loadConfigs(context)[itemSn]?.overlap ?: 999

    internal fun parse(text: String): Map<Int, ItemRecoveryConfig> = buildMap {
        text.lineSequence().drop(1).filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
            val p = line.split('\t')
            if (p.size < 5) return@forEach
            val sn = p[0].toIntOrNull() ?: return@forEach
            val overlap = p[1].toIntOrNull() ?: return@forEach
            val recoverKey = p[2].toIntOrNull() ?: return@forEach
            val recoverValue = p[3].toLongOrNull() ?: return@forEach
            val quality = p[4].toIntOrNull() ?: return@forEach
            if (sn > 0 && overlap > 0 && recoverValue >= 0L && quality >= 0) {
                put(sn, ItemRecoveryConfig(overlap, recoverKey, recoverValue, quality))
            }
        }
    }
}
