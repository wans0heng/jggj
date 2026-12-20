package net.zxgl.testserver

import android.content.Context

internal data class EquipmentDef(
    val sn: Int, val pos: Int, val useLevel: Int,
    val profession: Int, val quality: Int, val sex: Int, val tier: Int
)

/** Runtime lookup of the verified starter equipment rows shipped with this test server. */
internal object EquipmentCatalog {
    @Volatile private var loaded = false
    private val bySn = mutableMapOf<Int, EquipmentDef>()

    @Synchronized private fun load(context: Context) {
        if (loaded) return
        context.applicationContext.assets.open("data/equipment.tsv")
            .bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.drop(1).forEach { line ->
                    val f = line.split('\t')
                    if (f.size >= 7) {
                        val v = f.take(7).map { it.toIntOrNull() }
                        if (v.all { it != null }) {
                            val n = v.map { it!! }
                            if (n[0] > 0 && n[1] > 0) bySn[n[0]] =
                                EquipmentDef(n[0], n[1], n[2], n[3], n[4], n[5], n[6])
                        }
                    }
                }
            }
        loaded = true
    }

    fun get(context: Context, sn: Int): EquipmentDef? {
        load(context)
        return bySn[sn]
    }
}
