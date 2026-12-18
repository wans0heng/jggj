package net.zxgl.testserver

import android.content.Context

/** Exact panel-key bonuses from conf_Equipment.baseAttrSectionMin for starter equipment. */
internal object EquipmentAttributeCatalog {
    @Volatile private var loaded = false
    private val byItemSn = mutableMapOf<Int, Map<Int, Float>>()

    @Synchronized private fun load(context: Context) {
        if (loaded) return
        context.applicationContext.assets.open("data/equipment_attributes.tsv")
            .bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.drop(1).forEach { line ->
                    val f = line.split('\t')
                    if (f.size >= 3) {
                        val sn = f[0].toIntOrNull() ?: return@forEach
                        val key = f[1].toIntOrNull() ?: return@forEach
                        val value = f[2].toFloatOrNull() ?: return@forEach
                        val old = byItemSn[sn].orEmpty()
                        byItemSn[sn] = old + (key to (old[key] ?: 0f) + value)
                    }
                }
            }
        loaded = true
    }

    fun bonus(context: Context, equipped: List<GameDatabase.EquippedItem>): Map<Int, Float> {
        load(context)
        val result = mutableMapOf<Int, Float>()
        equipped.forEach { item ->
            byItemSn[item.itemSn].orEmpty().forEach { (key, value) ->
                result[key] = (result[key] ?: 0f) + value
            }
        }
        return result
    }
}
