package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

internal data class ProduceItemRecipe(
    val sn: Int,
    val materialCounts: Map<Int, Int>,
    val optionalItems: List<Int>,
    val awardSn: Int,
    val minimumLevel: Int,
    val vocationNum: Int,
    val gender: Int,
    val type: Int,
    val partNum: Int
)

/** Strict parser for the canonical ZxGame conf_ProduceItem.tsv table. */
internal object ProduceItemCatalog {
    private const val HEADER = "# sn\titemSn\titemNum\toptionalItem\tawardSn\tLV\tvocationNum\tgender\ttype\tpartNum"
    private const val EXPECTED_ROWS = 2072

    @Volatile private var cached: Map<Int, ProduceItemRecipe>? = null

    fun load(context: Context): Map<Int, ProduceItemRecipe> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: run {
                val encoded = context.assets.open("data/conf_ProduceItem.tsv.gz.b64")
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                val compressed = Base64.decode(encoded, Base64.DEFAULT)
                val source = GZIPInputStream(ByteArrayInputStream(compressed))
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                parse(source).also { cached = it }
            }
        }
    }

    internal fun parse(text: String, expectedRows: Int = EXPECTED_ROWS): Map<Int, ProduceItemRecipe> = buildMap {
        val lines = text.trimEnd('\n', '\r').lineSequence().toList()
        require(lines.firstOrNull() == HEADER) { "Unexpected conf_ProduceItem.tsv header" }
        require(lines.size == expectedRows + 1) {
            "Expected header plus $expectedRows production recipes, got ${(lines.size - 1).coerceAtLeast(0)}"
        }
        lines.drop(1).forEachIndexed { index, line ->
            val rowNumber = index + 2
            require(line.isNotBlank() && !line.startsWith("#")) { "Unexpected blank/comment recipe row $rowNumber" }
            val p = line.split('\t')
            require(p.size == 10) { "Production recipe row $rowNumber must have 10 columns" }
            fun number(column: Int, label: String): Int =
                p[column].toIntOrNull() ?: error("Invalid $label at production row $rowNumber")
            fun array(column: Int, label: String): List<Int> {
                val raw = p[column].trim()
                require(raw.startsWith("[") && raw.endsWith("]")) { "Invalid $label array at row $rowNumber" }
                val inner = raw.substring(1, raw.length - 1).trim()
                if (inner.isEmpty()) return emptyList()
                return inner.split(',').map { token ->
                    token.trim().toIntOrNull() ?: error("Invalid $label value at row $rowNumber")
                }
            }
            val sn = number(0, "recipe SN")
            val materialSns = array(1, "itemSn")
            val materialNums = array(2, "itemNum")
            val optionalItems = array(3, "optionalItem")
            val awardSn = number(4, "awardSn")
            val level = number(5, "LV")
            val vocationNum = number(6, "vocationNum")
            val gender = number(7, "gender")
            val type = number(8, "type")
            val partNum = number(9, "partNum")
            require(sn > 0 && awardSn > 0 && level >= 0 && vocationNum >= 0 &&
                gender >= 0 && type >= 0 && partNum >= 0) { "Invalid production recipe values at row $rowNumber" }
            require(materialSns.isNotEmpty() && materialSns.size == materialNums.size) {
                "Production recipe material arrays mismatch at row $rowNumber"
            }
            require(materialSns.all { it > 0 } && materialNums.all { it > 0 } && optionalItems.all { it > 0 }) {
                "Production recipe contains non-positive item values at row $rowNumber"
            }
            val requirements = linkedMapOf<Int, Int>()
            materialSns.indices.forEach { i ->
                val snValue = materialSns[i]
                requirements[snValue] = Math.addExact(requirements[snValue] ?: 0, materialNums[i])
            }
            require(!containsKey(sn)) { "Duplicate production recipe SN $sn" }
            put(sn, ProduceItemRecipe(sn, requirements, optionalItems, awardSn, level, vocationNum, gender, type, partNum))
        }
        require(size == expectedRows) { "Expected $expectedRows unique production recipe SNs, got $size" }
    }
}
