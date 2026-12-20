package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

data class ShopGoods(
    val goodsSn: Int,
    val itemSn: Int,
    val currency: Int,
    val onePointNum: Int,
    val price: Int,
    val bind: Int,
    val biggestNumber: Int,
    val minLevel: Int,
    val itemOverlap: Int,
    val itemQuality: Int
)

object ShopGoodsCatalog {
    @Volatile private var cached: Map<Int, ShopGoods>? = null

    fun load(context: Context): Map<Int, ShopGoods> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: run {
                val assetPath = "data/shop_goods.tsv.gz.b64"
                val text = try {
                    val encoded = context.assets.open(assetPath)
                        .bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val bytes = Base64.decode(encoded, Base64.DEFAULT)
                    GZIPInputStream(ByteArrayInputStream(bytes))
                        .bufferedReader(Charsets.UTF_8).use { it.readText() }
                } catch (ex: Exception) {
                    throw IllegalStateException("商店配置压缩资源读取失败：$assetPath；${ex.javaClass.simpleName}: ${ex.message}", ex)
                }
                parse(text).also { cached = it }
            }
        }
    }

    internal fun parse(text: String): Map<Int, ShopGoods> = buildMap {
        text.lineSequence().drop(1).filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
            val p = line.split('\t')
            if (p.size < 10) return@forEach
            val row = ShopGoods(
                goodsSn = p[0].toIntOrNull() ?: return@forEach,
                itemSn = p[1].toIntOrNull() ?: return@forEach,
                currency = p[2].toIntOrNull() ?: return@forEach,
                onePointNum = (p[3].toIntOrNull() ?: 0).coerceAtLeast(1),
                price = p[4].toIntOrNull() ?: return@forEach,
                bind = p[5].toIntOrNull() ?: 0,
                biggestNumber = p[6].toIntOrNull() ?: 0,
                minLevel = p[7].toIntOrNull() ?: 0,
                itemOverlap = (p[8].toIntOrNull() ?: 999).coerceAtLeast(1),
                itemQuality = p[9].toIntOrNull() ?: 0
            )
            if (row.goodsSn > 0 && row.itemSn > 0 && row.currency > 0 && row.price >= 0) {
                put(row.goodsSn, row)
            }
        }
    }
}
