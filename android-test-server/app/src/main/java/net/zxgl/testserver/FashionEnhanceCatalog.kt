package net.zxgl.testserver

import android.content.Context

/** Source-ordered level-1 material lookup in conf_FashionEnhance.tsv. */
internal object FashionEnhanceCatalog {
    data class MaterialCost(val itemSn: Int, val count: Int)
    fun resolve(context: Context, fashionSn: Int): MaterialCost? {
        if (fashionSn <= 0) return null
        val file = ResourceCatalog.findFile(context, "data/all_conf/conf_FashionEnhance.tsv") ?: return null
        return runCatching { parseLevelOneMaterial(file.readText(Charsets.UTF_8), fashionSn) }.getOrNull()
    }
    internal fun parseLevelOneMaterial(text: String, fashionSn: Int): MaterialCost? {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) return null
        val h = lines.first().removePrefix("#").split('\t').map { it.trim() }
        val gi=h.indexOf("enhanceGroup"); val li=h.indexOf("level"); val ii=h.indexOf("enhanceItemSn"); val ni=h.indexOf("enhanceItemNum")
        if (listOf(gi,li,ii,ni).any { it < 0 }) return null
        for (line in lines.drop(1)) {
            val f=line.split('\t')
            if (f.getOrNull(gi)?.trim()?.toIntOrNull()!=fashionSn || f.getOrNull(li)?.trim()?.toIntOrNull()!=1) continue
            val items=parseArray(f.getOrNull(ii) ?: return null); val counts=parseArray(f.getOrNull(ni) ?: return null)
            if (items.isEmpty()) return MaterialCost(0,0)
            val item=items[0]; val count=counts.firstOrNull() ?: 1
            if (item<=0 || count<=0) return null
            return MaterialCost(item,count)
        }
        return null
    }
    private fun parseArray(raw:String):List<Int> {
        val s=raw.trim()
        if (!s.startsWith("[") || !s.endsWith("]")) return emptyList()
        val body=s.substring(1,s.length-1).trim()
        if (body.isEmpty()) return emptyList()
        return body.split(',').mapNotNull { it.trim().toIntOrNull() }
    }
}
