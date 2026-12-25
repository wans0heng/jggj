package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

internal data class MagicCostRow(
    val sn: Int, val groupId: Int, val level: Int,
    val magicId: Int, val costKey: Int, val costValue: Long
)

/** Loads the source-exported magic_cost.tsv table (gzip + Base64 asset). */
internal object MagicCostCatalog {
    @Volatile private var loaded = false
    private val byGroup = mutableMapOf<Int, List<MagicCostRow>>()
    private val keyToGroup = mutableMapOf<Int, Int>()

    @Synchronized private fun load(context: Context) {
        if (loaded) return
        val encoded = context.applicationContext.assets.open("data/magic_cost.tsv.gz.b64")
            .bufferedReader(Charsets.US_ASCII).use { it.readText().trim() }
        val decoded = Base64.decode(encoded, Base64.DEFAULT)
        val text = GZIPInputStream(ByteArrayInputStream(decoded)).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val rows = mutableListOf<MagicCostRow>()
        text.lineSequence().drop(1).filter { it.isNotBlank() }.forEach { line ->
            val f = line.split('\t')
            if (f.size >= 7) {
                val sn = f[0].toIntOrNull() ?: return@forEach
                val group = f[1].toIntOrNull() ?: return@forEach
                val level = f[2].toIntOrNull() ?: return@forEach
                val magicId = f[3].toIntOrNull() ?: return@forEach
                val key = f[5].toIntOrNull() ?: return@forEach
                val value = f[6].toLongOrNull() ?: return@forEach
                if (sn <= 0 || group <= 0 || level <= 0 || key <= 0 || value < 0L) return@forEach
                rows += MagicCostRow(sn, group, level, magicId, key, value)
                keyToGroup[sn] = group
                keyToGroup[group] = group
                keyToGroup[magicId] = group
            }
        }
        require(rows.size == 878) { "magic_cost.tsv row count mismatch: ${rows.size}" }
        rows.groupBy { it.groupId }.forEach { (group, values) -> byGroup[group] = values }
        loaded = true
    }

    fun group(context: Context, magicSn: Int): Int {
        load(context)
        return keyToGroup[magicSn] ?: 0
    }

    fun rows(context: Context, group: Int): List<MagicCostRow> {
        load(context)
        return byGroup[group].orEmpty()
    }

    /**
     * Mirrors ZxGame/Magic.cs::HandleMagicLevelup exactly:
     * configured positive rows are charged by currency key; explicit zero-cost
     * rows are free; only a completely absent level falls back to 100 * level copper.
     */
    fun costsForLevel(rows: List<MagicCostRow>, level: Int): Map<Int, Long> {
        val levelRows = rows.filter { it.level == level }
        if (levelRows.isEmpty()) {
            return if (rows.none { it.level == level }) mapOf(1103 to 100L * level) else emptyMap()
        }
        return levelRows.filter { it.costValue > 0L }
            .groupBy { it.costKey }
            .mapValues { (_, entries) -> entries.sumOf { it.costValue } }
    }
}
