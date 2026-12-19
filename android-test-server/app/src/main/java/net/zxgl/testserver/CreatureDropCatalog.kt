package net.zxgl.testserver

import android.content.Context
import java.io.ByteArrayInputStream
import java.util.Base64
import java.util.zip.GZIPInputStream
import kotlin.random.Random

internal data class CreatureDropItem(val itemSn: Int, val itemCount: Int, val quality: Int = 0, val overlap: Int = 999)

internal class CreatureDropCatalog private constructor(
    private val creatures: Map<Int, CreatureRule>,
    private val slotsByAward: Map<Int, List<AwardSlot>>,
    private val itemsByGroup: Map<Int, List<WeightedItem>>
) {
    private data class CreatureRule(
        val awardSn: Int,
        val dropWeight: Long,
        val probability: Long,
        val totalProbability: Long,
        val randomType: Int,
        val awardType: Int
    )
    private data class AwardSlot(val groupId: Int, val dropRate: Long, val itemCount: Int)
    private data class WeightedItem(val itemSn: Int, val itemCount: Int, val baseWeight: Long, val quality: Int, val overlap: Int)
    private data class ItemMeta(val quality: Int, val overlap: Int)

    fun roll(creatureSn: Int, globalRatePercent: Int, random: Random = Random.Default): List<CreatureDropItem> =
        rollWith(creatureSn, globalRatePercent) { bound -> random.nextLong(bound) }

    internal fun rollWith(
        creatureSn: Int,
        globalRatePercent: Int,
        nextLong: (Long) -> Long
    ): List<CreatureDropItem> {
        val rule = creatures[creatureSn] ?: return emptyList()
        if (rule.awardSn <= 0 || rule.awardType != 1 || rule.totalProbability <= 0L) return emptyList()
        if (!chance(rule.probability, rule.totalProbability, nextLong)) return emptyList()
        if (!chance(rule.dropWeight, 10_000L, nextLong)) return emptyList()
        if (!chance(globalRatePercent.coerceIn(0, 100).toLong(), 100L, nextLong)) return emptyList()

        val slots = slotsByAward[rule.awardSn].orEmpty()
        if (slots.isEmpty()) return emptyList()
        return when (rule.randomType) {
            // randomType=0: one weighted slot is selected from the award row.
            0 -> {
                val selected = weightedSlot(slots, rule.totalProbability, nextLong) ?: return emptyList()
                listOfNotNull(rollGroup(selected, nextLong))
            }
            // randomType=1: every slot is an independent probability roll; repeated
            // group IDs are intentional and represent multiple possible item drops.
            1 -> slots.mapNotNull { slot ->
                if (chance(slot.dropRate, rule.totalProbability, nextLong)) rollGroup(slot, nextLong) else null
            }
            else -> emptyList()
        }
    }

    private fun chance(numerator: Long, denominator: Long, nextLong: (Long) -> Long): Boolean {
        if (denominator <= 0L || numerator <= 0L) return false
        if (numerator >= denominator) return true
        return nextLong(denominator) < numerator
    }

    private fun weightedSlot(
        slots: List<AwardSlot>,
        denominator: Long,
        nextLong: (Long) -> Long
    ): AwardSlot? {
        if (denominator <= 0L) return null
        val draw = nextLong(denominator)
        var cumulative = 0L
        slots.forEach { slot ->
            if (slot.dropRate > 0L) {
                cumulative += slot.dropRate
                if (draw < cumulative) return slot
            }
        }
        return null
    }

    private fun rollGroup(slot: AwardSlot, nextLong: (Long) -> Long): CreatureDropItem? {
        val candidates = itemsByGroup[slot.groupId].orEmpty().filter { it.itemSn > 0 && it.baseWeight > 0L }
        val total = candidates.sumOf { it.baseWeight }
        if (total <= 0L) return null
        val draw = nextLong(total)
        var cumulative = 0L
        for (item in candidates) {
            cumulative += item.baseWeight
            if (draw < cumulative) {
                return CreatureDropItem(item.itemSn, (item.itemCount * slot.itemCount).coerceAtLeast(1), item.quality, item.overlap)
            }
        }
        return null
    }

    companion object {
        fun load(context: Context): CreatureDropCatalog = try {
            fromTsv(
                readCompressedAsset(context, "data/creature_drop.tsv.gz.b64"),
                readCompressedAsset(context, "data/award_drop_slots.tsv.gz.b64"),
                readCompressedAsset(context, "data/award_rand.tsv.gz.b64"),
                readCompressedAsset(context, "data/drop_item_meta.tsv.gz.b64")
            )
        } catch (_: Exception) {
            empty()
        }

        private fun readCompressedAsset(context: Context, name: String): String {
            val encoded = context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val compressed = Base64.getMimeDecoder().decode(encoded)
            return GZIPInputStream(ByteArrayInputStream(compressed)).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }

        internal fun fromTsv(creatureText: String, slotText: String, randText: String, itemMetaText: String = ""): CreatureDropCatalog {
            val creatures = creatureText.lineSequence().mapNotNull { line ->
                if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
                val p = line.split('\t')
                if (p.size < 11) return@mapNotNull null
                val sn = p[0].toIntOrNull() ?: return@mapNotNull null
                sn to CreatureRule(
                    p[2].toIntOrNull() ?: 0, p[3].toLongOrNull() ?: 0L,
                    p[7].toLongOrNull() ?: 0L, p[8].toLongOrNull() ?: 0L,
                    p[9].toIntOrNull() ?: 0, p[10].toIntOrNull() ?: 0
                )
            }.toMap()
            val slots = slotText.lineSequence().mapNotNull { line ->
                if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
                val p = line.split('\t')
                if (p.size < 4) return@mapNotNull null
                val award = p[0].toIntOrNull() ?: return@mapNotNull null
                val slot = AwardSlot(
                    p[2].toIntOrNull() ?: return@mapNotNull null,
                    p[3].toLongOrNull() ?: 0L,
                    p.getOrNull(4)?.toIntOrNull() ?: 1
                )
                award to slot
            }.groupBy({ it.first }, { it.second })
            val itemMeta = itemMetaText.lineSequence().mapNotNull { line ->
                if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
                val p = line.split('\t')
                if (p.size < 3) return@mapNotNull null
                val itemSn = p[0].toIntOrNull() ?: return@mapNotNull null
                itemSn to ItemMeta(
                    quality = p[2].toIntOrNull()?.coerceIn(0, 5) ?: 0,
                    overlap = p[1].toIntOrNull()?.coerceAtLeast(1) ?: 999
                )
            }.toMap()
            val items = randText.lineSequence().mapNotNull { line ->
                if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
                val p = line.split('\t')
                if (p.size < 3) return@mapNotNull null
                val group = p[0].toIntOrNull() ?: return@mapNotNull null
                val itemSn = p[1].toIntOrNull() ?: 0
                val meta = itemMeta[itemSn] ?: ItemMeta(quality = 0, overlap = 999)
                group to WeightedItem(
                    itemSn,
                    p.getOrNull(2)?.toIntOrNull() ?: 1,
                    p.getOrNull(3)?.toLongOrNull() ?: 0L,
                    meta.quality,
                    meta.overlap
                )
            }.groupBy({ it.first }, { it.second })
            return CreatureDropCatalog(creatures, slots, items)
        }

        private fun empty() = CreatureDropCatalog(emptyMap(), emptyMap(), emptyMap())
    }
}
