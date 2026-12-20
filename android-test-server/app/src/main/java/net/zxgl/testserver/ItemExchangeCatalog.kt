package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

internal data class ItemExchangeRule(
    val sn: Int,
    val exchangeGroup: Int,
    val materialCounts: Map<Int, Int>,
    val awardSn: Int,
    val maxTimes: Int
)

internal data class PersonalDirectBuyRule(
    val sn: Int,
    val awardSns: List<Int>,
    val giftSns: List<Int>,
    val limitNums: List<Int>
)

internal data class AwardFixEntry(val groupId: Int, val itemSn: Int, val count: Int)

/** Strict source-table parsers for ItemExchange.cs. No inferred activity mapping or fallback rows. */
internal object ItemExchangeCatalog {
    private const val EXCHANGE_HEADER = "# sn\texchangeGroup\titemSn\titemNum\tawardSn\tgameType\tgameNum"
    private const val DIRECT_HEADER = "# sn\tday\tname\tdayGroupNum\tawardSn\tGiftSn\tlimitNum\tawardNameSn\ttitleIcon\ttitleText\tbuyType"
    private const val AWARD_HEADER = "# sn\tgroupId\titemid\tnum\tformula\tshow\titemEffType"

    @Volatile private var exchanges: Map<Int, ItemExchangeRule>? = null
    @Volatile private var directs: Map<Int, PersonalDirectBuyRule>? = null
    @Volatile private var awards: Map<Int, List<AwardFixEntry>>? = null

    private fun read(context: Context, name: String): String {
        val encoded = context.assets.open("data/$name.tsv.gz.b64")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val bytes = Base64.decode(encoded, Base64.DEFAULT)
        return GZIPInputStream(ByteArrayInputStream(bytes))
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    fun loadExchanges(context: Context): Map<Int, ItemExchangeRule> =
        exchanges ?: synchronized(this) {
            exchanges ?: parseExchanges(read(context, "conf_ItemExchangeAward")).also { exchanges = it }
        }

    fun loadDirectBuys(context: Context): Map<Int, PersonalDirectBuyRule> =
        directs ?: synchronized(this) {
            directs ?: parseDirectBuys(read(context, "conf_DayDirectBuy")).also { directs = it }
        }

    fun loadAwards(context: Context): Map<Int, List<AwardFixEntry>> =
        awards ?: synchronized(this) {
            awards ?: parseAwards(read(context, "conf_AwardFix_ItemExchange"), expectedRows = 777).also { awards = it }
        }

    internal fun parseExchanges(source: String, expectedRows: Int = 737): Map<Int, ItemExchangeRule> =
        parseRows(source, EXCHANGE_HEADER, expectedRows, 7).associate { (line, f) ->
            val sn = f[0].toIntStrict("exchange sn", line)
            val group = f[1].toIntStrict("exchange group", line)
            val sns = f[2].intArray("itemSn", line)
            val nums = f[3].intArray("itemNum", line)
            require(sn > 0 && group > 0 && sns.isNotEmpty() && sns.size == nums.size) {
                "Invalid exchange material mapping at row $line"
            }
            val materials = linkedMapOf<Int, Int>()
            sns.indices.forEach { i ->
                val item = kotlin.math.abs(sns[i])
                val count = nums[i]
                require(item > 0 && count > 0) { "Invalid exchange material at row $line" }
                materials[item] = Math.addExact(materials.getOrDefault(item, 0), count)
            }
            val award = f[4].toIntStrict("awardSn", line)
            val max = f[6].toIntStrict("gameNum", line)
            require(award > 0 && max >= 0) { "Invalid exchange award/limit at row $line" }
            sn to ItemExchangeRule(sn, group, materials, award, max)
        }.also { require(it.size == expectedRows) { "Duplicate exchange SN" } }

    internal fun parseDirectBuys(source: String, expectedRows: Int = 193): Map<Int, PersonalDirectBuyRule> =
        parseRows(source, DIRECT_HEADER, expectedRows, 11).associate { (line, f) ->
            val sn = f[0].toIntStrict("direct buy sn", line)
            val awards = f[4].intArray("awardSn", line)
            val gifts = f[5].intArray("GiftSn", line)
            val limits = f[6].intArray("limitNum", line)
            require(sn > 0 && awards.isNotEmpty() && awards.size == gifts.size && awards.size == limits.size) {
                "Invalid direct-buy tier arrays at row $line"
            }
            require(awards.all { it > 0 } && limits.all { it >= 0 }) { "Invalid direct-buy award/limit at row $line" }
            sn to PersonalDirectBuyRule(sn, awards, gifts, limits)
        }.also { require(it.size == expectedRows) { "Duplicate direct-buy SN" } }

    /** Resolve source AwardFix rows to grants only when every ordinary item has a verified stack limit. */
    internal fun resolveGrants(
        awardSn: Int,
        awards: Map<Int, List<AwardFixEntry>>,
        overlaps: Map<Int, Int>,
        qualities: Map<Int, Int>
    ): List<GameDatabase.ItemExchangeGrant>? {
        if (awardSn <= 0) return null
        val entries = awards[awardSn]?.takeIf { it.isNotEmpty() } ?: return null
        val grants = mutableListOf<GameDatabase.ItemExchangeGrant>()
        for (entry in entries) {
            if (entry.itemSn in 1100..1199) {
                grants += GameDatabase.ItemExchangeGrant(entry.itemSn, entry.count, 0, 1)
            } else {
                val overlap = overlaps[entry.itemSn]?.takeIf { it > 0 } ?: return null
                grants += GameDatabase.ItemExchangeGrant(
                    entry.itemSn, entry.count, qualities[entry.itemSn] ?: 0, overlap
                )
            }
        }
        return grants.takeIf { it.isNotEmpty() }
    }

    internal fun parseAwards(source: String, expectedRows: Int = 9299): Map<Int, List<AwardFixEntry>> {
        val grouped = linkedMapOf<Int, MutableList<AwardFixEntry>>()
        parseRows(source, AWARD_HEADER, expectedRows, 7).forEach { (line, f) ->
            val group = f[1].toIntStrict("groupId", line)
            val rawItem = f[2].toIntStrict("itemid", line)
            val count = f[3].toIntStrict("num", line)
            if (group > 0 && rawItem != 0 && count > 0) {
                val item = kotlin.math.abs(rawItem)
                grouped.getOrPut(group) { mutableListOf() }.add(AwardFixEntry(group, item, count))
            }
        }
        return grouped.mapValues { it.value.toList() }
    }

    private fun parseRows(source: String, header: String, expectedRows: Int, columns: Int): List<Pair<Int, List<String>>> {
        val lines = source.trimEnd('\n', '\r').lineSequence().toList()
        require(lines.firstOrNull() == header) { "Unexpected source table header" }
        require(lines.size == expectedRows + 1) {
            "Expected $expectedRows data rows, got ${(lines.size - 1).coerceAtLeast(0)}"
        }
        return lines.drop(1).mapIndexed { index, line ->
            val row = index + 2
            val fields = line.split('\t')
            require(fields.size == columns) { "Expected $columns columns at row $row, got ${fields.size}" }
            row to fields
        }
    }

    private fun String.toIntStrict(label: String, row: Int): Int =
        toIntOrNull() ?: error("Invalid $label at row $row")

    private fun String.intArray(label: String, row: Int): List<Int> {
        val value = trim()
        require(value.startsWith("[") && value.endsWith("]")) { "Invalid $label array at row $row" }
        val body = value.substring(1, value.length - 1).trim()
        if (body.isEmpty()) return emptyList()
        return body.split(',').map { it.trim().toIntOrNull() ?: error("Invalid $label value at row $row") }
    }
}
