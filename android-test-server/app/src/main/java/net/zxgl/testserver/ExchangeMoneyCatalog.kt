package net.zxgl.testserver

import android.content.Context

internal data class ExchangeMoneyRule(
    val sn: Int,
    val exchangeCurrency: Int,
    val needCurrency: Int,
    val multiple: Int
)

internal object ExchangeMoneyCatalog {
    @Volatile private var cached: Map<Int, ExchangeMoneyRule>? = null

    fun load(context: Context): Map<Int, ExchangeMoneyRule> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: context.assets.open("data/exchange_money.tsv").bufferedReader(Charsets.UTF_8).use { reader ->
                parse(reader.readText()).also { cached = it }
            }
        }
    }

    internal fun parse(text: String): Map<Int, ExchangeMoneyRule> = buildMap {
        text.lineSequence().drop(1).filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
            val p = line.split('\t')
            if (p.size < 4) return@forEach
            val sn = p[0].toIntOrNull() ?: return@forEach
            val exchange = p[1].toIntOrNull() ?: return@forEach
            val need = p[2].toIntOrNull() ?: return@forEach
            val multiple = p[3].toIntOrNull() ?: return@forEach
            if (sn > 0 && exchange > 0 && need > 0 && multiple > 0) {
                put(sn, ExchangeMoneyRule(sn, exchange, need, multiple))
            }
        }
    }
}
