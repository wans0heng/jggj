package net.zxgl.testserver

import android.content.Context

/**
 * Runtime projection of source conf_Item use effects and hp_heal values.
 * Effect metadata is read from the original client's conf_Item SQLite useEffect arrays.
 */
internal object ItemEffectCatalog {
    data class FixedAwardReward(val itemSn: Int, val count: Int, val quality: Int, val overlap: Int)

    @Volatile private var loaded = false
    private val fixedAwards = mutableMapOf<Int, MutableList<FixedAwardReward>>()

    @Synchronized
    private fun load(context: Context) {
        if (loaded) return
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
        loaded = true
    }


    fun restoresFullHp(context: Context, itemSn: Int): Boolean {
        return ItemRecoveryCatalog.useEffects(context, itemSn).contains("*do_hp_full")
    }

    fun restoresFullMp(context: Context, itemSn: Int): Boolean {
        return ItemRecoveryCatalog.useEffects(context, itemSn).contains("*do_mp_full")
    }

    /** Only fixed, positive-item-only award definitions are enabled; random/currency groups remain rejected. */
    fun fixedAward(context: Context, itemSn: Int): List<FixedAwardReward> {
        load(context)
        return fixedAwards[itemSn]?.toList() ?: emptyList()
    }

    /** Returns only source-verified addTitle item mappings. */
    fun unlockTitle(context: Context, itemSn: Int): Int {
        val effect = ItemRecoveryCatalog.useEffects(context, itemSn)
        val index = effect.indexOf("addTitle")
        return effect.getOrNull(index + 1)?.toIntOrNull()?.takeIf { it > 0 } ?: 0
    }

}
