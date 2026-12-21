package net.zxgl.testserver

import android.content.Context

/**
 * Runtime projection of source conf_Item use effects and hp_heal values.
 * Full-recovery IDs are maintained in item_full_restore.tsv from the supplied source archive.
 */
internal object ItemEffectCatalog {
    data class FixedAwardReward(val itemSn: Int, val count: Int, val quality: Int, val overlap: Int)
    data class TimedRecovery(val resource: String, val instant: Int, val tick: Int, val intervalMs: Long, val durationMs: Long)

    @Volatile private var loaded = false
    private val hpHealByItemSn = mutableMapOf<Int, Int>()
    private val fullHpItems = mutableSetOf<Int>()
    private val fullMpItems = mutableSetOf<Int>()
    private val fixedAwards = mutableMapOf<Int, MutableList<FixedAwardReward>>()
    private val titleUnlocks = mutableMapOf<Int, Int>()
    private val timedRecoveryByItemSn = mutableMapOf<Int, TimedRecovery>()

    @Synchronized
    private fun load(context: Context) {
        if (loaded) return
        runCatching {
            context.applicationContext.assets.open("data/item_hp_heal.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.drop(1).forEach { line ->
                    val fields = line.split('\t')
                    if (fields.size >= 2) {
                        val itemSn = fields[0].toIntOrNull()
                        val hpHeal = fields[1].toIntOrNull()
                        if (itemSn != null && hpHeal != null && hpHeal > 0) hpHealByItemSn[itemSn] = hpHeal
                    }
                }
            }
        }
        context.applicationContext.assets.open("data/item_full_restore.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.drop(1).forEach { line ->
                val fields = line.split('\t')
                if (fields.size >= 2) {
                    val sn = fields[0].toIntOrNull() ?: return@forEach
                    when (fields[1]) {
                        "hp_full" -> fullHpItems.add(sn)
                        "mp_full" -> fullMpItems.add(sn)
                    }
                }
            }
        }
        context.applicationContext.assets.open("data/item_fixed_award.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.drop(1).forEach { line ->
                val fields = line.split('\t')
                if (fields.size >= 5) {
                    val itemSn = fields[0].toIntOrNull() ?: return@forEach
                    val rewardSn = fields[1].toIntOrNull() ?: return@forEach
                    val count = fields[2].toIntOrNull() ?: return@forEach
                    val quality = fields[3].toIntOrNull() ?: return@forEach
                    val overlap = fields[4].toIntOrNull() ?: return@forEach
                    if (itemSn > 0 && rewardSn > 0 && count > 0 && quality >= 0 && overlap > 0) {
                        fixedAwards.getOrPut(itemSn) { mutableListOf() }
                            .add(FixedAwardReward(rewardSn, count, quality, overlap))
                    }
                }
            }
        }
        context.applicationContext.assets.open("data/item_timed_recovery.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.drop(1).forEach { line ->
                val fields = line.split('\t')
                if (fields.size >= 6) {
                    val sn = fields[0].toIntOrNull() ?: return@forEach
                    val resource = fields[1]
                    val instant = fields[2].toIntOrNull() ?: return@forEach
                    val tick = fields[3].toIntOrNull() ?: return@forEach
                    val interval = fields[4].toLongOrNull() ?: return@forEach
                    val duration = fields[5].toLongOrNull() ?: return@forEach
                    if (sn > 0 && resource in setOf("hp", "mp") && instant >= 0 && tick > 0 &&
                        interval > 0L && duration >= interval) {
                        timedRecoveryByItemSn[sn] = TimedRecovery(resource, instant, tick, interval, duration)
                    }
                }
            }
        }
        context.applicationContext.assets.open("data/item_title_unlock.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.drop(1).forEach { line ->
                val fields = line.split('\t')
                if (fields.size >= 2) {
                    val itemSn = fields[0].toIntOrNull() ?: return@forEach
                    val titleSn = fields[1].toIntOrNull() ?: return@forEach
                    if (itemSn > 0 && titleSn > 0) titleUnlocks[itemSn] = titleSn
                }
            }
        }
        loaded = true
    }

    fun hpHeal(context: Context, itemSn: Int): Int {
        val sourceValue = runCatching { ItemRecoveryCatalog.hpHeal(context, itemSn) }.getOrDefault(0)
        if (sourceValue > 0) return sourceValue
        load(context)
        return hpHealByItemSn[itemSn] ?: 0
    }

    fun restoresFullHp(context: Context, itemSn: Int): Boolean {
        load(context)
        return itemSn in fullHpItems
    }

    fun restoresFullMp(context: Context, itemSn: Int): Boolean {
        load(context)
        return itemSn in fullMpItems
    }

    /** Only fixed, positive-item-only award definitions are enabled; random/currency groups remain rejected. */
    fun fixedAward(context: Context, itemSn: Int): List<FixedAwardReward> {
        load(context)
        return fixedAwards[itemSn]?.toList() ?: emptyList()
    }

    /** Returns only source-verified addTitle item mappings. */
    fun unlockTitle(context: Context, itemSn: Int): Int {
        load(context)
        return titleUnlocks[itemSn] ?: 0
    }

    fun timedRecovery(context: Context, itemSn: Int): TimedRecovery? {
        load(context)
        return timedRecoveryByItemSn[itemSn]
    }
}
