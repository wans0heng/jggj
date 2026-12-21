package net.zxgl.testserver

import android.content.Context

/**
 * Runtime projection of source conf_Item use effects and hp_heal values.
 * Full-recovery IDs are maintained in item_full_restore.tsv from the supplied source archive.
 */
internal object ItemEffectCatalog {
    @Volatile private var loaded = false
    private val hpHealByItemSn = mutableMapOf<Int, Int>()
    private val fullHpItems = mutableSetOf<Int>()
    private val fullMpItems = mutableSetOf<Int>()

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
}
