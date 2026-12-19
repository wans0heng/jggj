package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

object ItemRecoveryCatalog {
    @Volatile private var cached: Map<Int, Long>? = null

    fun load(context: Context): Map<Int, Long> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: run {
                val encoded = context.assets.open("data/shop_item_recovery.tsv.gz.b64")
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                val bytes = Base64.decode(encoded, Base64.DEFAULT)
                val text = GZIPInputStream(ByteArrayInputStream(bytes))
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                parse(text).also { cached = it }
            }
        }
    }

    internal fun parse(text: String): Map<Int, Long> = buildMap {
        text.lineSequence().drop(1).filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
            val p = line.split('\t')
            if (p.size < 2) return@forEach
            val sn = p[0].toIntOrNull() ?: return@forEach
            val value = p[1].toLongOrNull() ?: return@forEach
            if (sn > 0 && value > 0L) put(sn, value)
        }
    }
}
