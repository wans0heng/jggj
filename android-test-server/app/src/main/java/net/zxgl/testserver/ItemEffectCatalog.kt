package net.zxgl.testserver

import android.content.Context

/**
 * Small runtime projection of ZxGame/data/items.tsv.
 * Values are copied from the supplied source archive's items.tsv hp_heal column.
 */
internal object ItemEffectCatalog {
    @Volatile private var loaded = false
    private val hpHealByItemSn = mutableMapOf<Int, Int>()

    @Synchronized
    private fun load(context: Context) {
        if (loaded) return
        context.applicationContext.assets.open("data/item_hp_heal.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.drop(1).forEach { line ->
                val fields = line.split('\t')
                if (fields.size >= 2) {
                    val itemSn = fields[0].toIntOrNull()
                    val hpHeal = fields[1].toIntOrNull()
                    if (itemSn != null && hpHeal != null && hpHeal > 0) {
                        hpHealByItemSn[itemSn] = hpHeal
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
}
