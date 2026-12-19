package net.zxgl.testserver

import org.json.JSONArray
import org.json.JSONObject

internal data class NpcSaleRecord(
    val itemId: Long,
    val itemSn: Int,
    val count: Int,
    val unitPrice: Long,
    val soldAt: Long,
    val quality: Int = 0
)

internal data class NpcShopLedger(
    val sold: List<NpcSaleRecord> = emptyList(),
    val saleCount: Int = 0,
    val restoreCount: Int = 0,
    val lastRestoreAt: Long = 0L
) {
    fun encode(): String = JSONObject().apply {
        put("sold", JSONArray().also { array ->
            sold.forEach { row ->
                array.put(JSONObject().apply {
                    put("itemId", row.itemId)
                    put("sn", row.itemSn)
                    put("num", row.count)
                    put("unit", row.unitPrice)
                    put("at", row.soldAt)
                    put("quality", row.quality)
                })
            }
        })
        put("saleCount", saleCount)
        put("restoreCount", restoreCount)
        put("lastRestoreAt", lastRestoreAt)
    }.toString()

    companion object {
        fun decode(json: String?): NpcShopLedger {
            if (json.isNullOrBlank()) return NpcShopLedger()
            return runCatching {
                val root = JSONObject(json)
                val array = root.optJSONArray("sold") ?: JSONArray()
                val rows = buildList {
                    for (i in 0 until array.length()) {
                        val row = array.optJSONObject(i) ?: continue
                        val id = row.optLong("itemId")
                        val sn = row.optInt("sn")
                        val count = row.optInt("num")
                        val unit = row.optLong("unit")
                        if (id > 0 && sn > 0 && count > 0 && unit >= 0) {
                            add(NpcSaleRecord(id, sn, count, unit, row.optLong("at"), row.optInt("quality")))
                        }
                    }
                }
                NpcShopLedger(
                    rows,
                    root.optInt("saleCount").coerceAtLeast(0),
                    root.optInt("restoreCount").coerceAtLeast(0),
                    root.optLong("lastRestoreAt").coerceAtLeast(0L)
                )
            }.getOrDefault(NpcShopLedger())
        }
    }
}

internal object NpcShopRules {
    fun unitPrice(recoverValue: Long, quality: Int): Long =
        if (recoverValue > 0L) recoverValue else quality.coerceAtLeast(1).toLong()

    fun mergeSale(
        ledger: NpcShopLedger,
        itemId: Long,
        itemSn: Int,
        count: Int,
        unitPrice: Long,
        soldAt: Long,
        quality: Int = 0
    ): NpcShopLedger {
        if (itemId <= 0 || itemSn <= 0 || count <= 0 || unitPrice < 0) return ledger
        val rows = ledger.sold.toMutableList()
        val index = rows.indexOfFirst { it.itemId == itemId }
        if (index >= 0) {
            val old = rows[index]
            rows[index] = old.copy(
                count = (old.count.toLong() + count).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                unitPrice = unitPrice,
                soldAt = soldAt,
                quality = quality
            )
        } else {
            rows.add(NpcSaleRecord(itemId, itemSn, count, unitPrice, soldAt, quality))
        }
        return ledger.copy(sold = rows, saleCount = (ledger.saleCount + 1).coerceAtMost(Int.MAX_VALUE))
    }

    fun restore(
        ledger: NpcShopLedger,
        itemId: Long,
        count: Int,
        now: Long
    ): Pair<NpcShopLedger, Pair<NpcSaleRecord, Long>>? {
        if (itemId <= 0 || count <= 0) return null
        val row = ledger.sold.firstOrNull { it.itemId == itemId && it.count >= count } ?: return null
        val cost = row.unitPrice * count.toLong()
        if (row.unitPrice > 0 && cost / row.unitPrice != count.toLong()) return null
        val rows = ledger.sold.mapNotNull {
            if (it.itemId != itemId) it
            else if (it.count == count) null
            else it.copy(count = it.count - count)
        }
        return ledger.copy(
            sold = rows,
            restoreCount = (ledger.restoreCount + 1).coerceAtMost(Int.MAX_VALUE),
            lastRestoreAt = now
        ) to (row to cost)
    }
}
