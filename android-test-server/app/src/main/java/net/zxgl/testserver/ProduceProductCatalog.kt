package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

internal data class ProduceProductConfig(val sn: Int, val overlap: Int, val quality: Int)

/** Product limits/quality projected from the canonical conf_Item.tsv rows referenced by production recipes. */
internal object ProduceProductCatalog {
    private const val HEADER = "# sn\toverlapNum\titemQuality"
    private const val EXPECTED_ROWS = 1828

    @Volatile private var cached: Map<Int, ProduceProductConfig>? = null

    fun load(context: Context): Map<Int, ProduceProductConfig> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: run {
                val encoded = context.assets.open("data/produce_products.tsv.gz.b64")
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                val compressed = Base64.decode(encoded, Base64.DEFAULT)
                val source = GZIPInputStream(ByteArrayInputStream(compressed))
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                parse(source).also { cached = it }
            }
        }
    }

    internal fun parse(text: String, expectedRows: Int = EXPECTED_ROWS): Map<Int, ProduceProductConfig> = buildMap {
        val lines = text.trimEnd('\n', '\r').lineSequence().toList()
        require(lines.firstOrNull() == HEADER) { "Unexpected production product catalog header" }
        require(lines.size == expectedRows + 1) {
            "Expected header plus $expectedRows production products, got ${(lines.size - 1).coerceAtLeast(0)}"
        }
        lines.drop(1).forEachIndexed { index, line ->
            val row = index + 2
            require(line.isNotBlank() && !line.startsWith("#")) { "Unexpected product row $row" }
            val p = line.split('\t')
            require(p.size == 3) { "Production product row $row must have 3 columns" }
            val sn = p[0].toIntOrNull() ?: error("Invalid product SN at row $row")
            val overlap = p[1].toIntOrNull() ?: error("Invalid product overlap at row $row")
            val quality = p[2].toIntOrNull() ?: error("Invalid product quality at row $row")
            require(sn > 0 && overlap > 0 && quality >= 0) { "Invalid product values at row $row" }
            require(!containsKey(sn)) { "Duplicate production product SN $sn" }
            put(sn, ProduceProductConfig(sn, overlap, quality))
        }
        require(size == expectedRows) { "Expected $expectedRows unique production products, got $size" }
    }
}
