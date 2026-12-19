package net.zxgl.testserver

import org.json.JSONArray
import org.json.JSONObject

internal data class UnionAuctionParams(
    val itemTimeoutMinutes: Int = 4_320,
    val bidTimeMinutes: Int = 20,
    val maxBidCount: Int = 2,
    val markupPercentages: List<Int> = listOf(10, 20, 30, 50, 100),
    val contributionCurrency: Int = 1106,
    val basePriceByItemSn: Map<Int, Int> = emptyMap()
)

internal data class UnionAuctionItem(
    val itemId: Long,
    val unionId: Long,
    val sn: Int,
    val num: Int,
    val quality: Int,
    val basePrice: Int,
    val inTime: Long,
    var bidder: Long = 0L,
    var price: Int = 0,
    var bidTime: Long = 0L,
    var paidRole: Long = 0L,
    var paidAmount: Long = 0L
)

internal data class UnionAuctionSettlement(
    val item: UnionAuctionItem,
    val winnerRoleId: Long,
    val paidAmount: Long
)

internal data class UnionAuctionBidResult(
    val errorCode: Int,
    val item: UnionAuctionItem? = null,
    val spendAmount: Long = 0L,
    val refundRoleId: Long = 0L,
    val refundAmount: Long = 0L
)

/**
 * Source-port of UnionAuction.cs rules. Mutations must be serialized by the caller and
 * committed with role contribution balances in one durable transaction.
 *
 * Items are never auto-created from guessed drops: the original source has no authoritative
 * auction-listing source. The addItem entry point is reserved for a verified drop/reward hook.
 */
internal class UnionAuctionLedger private constructor(
    private var nextItemId: Long,
    private val items: MutableList<UnionAuctionItem>
) {
    constructor() : this(1L, mutableListOf())

    fun nextIdValue(): Long = nextItemId

    fun activeItems(unionId: Long, nowMs: Long, params: UnionAuctionParams = UnionAuctionParams()): List<UnionAuctionItem> =
        items.filter { it.unionId == unionId && nowMs <= deadline(it, params) }.map { it.copy() }

    fun addItem(
        unionId: Long, sn: Int, num: Int, quality: Int, basePrice: Int, nowMs: Long
    ): UnionAuctionItem? {
        if (unionId <= 0L || sn <= 0 || num <= 0 || basePrice < 0 || nowMs <= 0L) return null
        val item = UnionAuctionItem(nextItemId++, unionId, sn, num, quality.coerceAtLeast(0),
            basePrice, nowMs)
        items += item
        return item.copy()
    }

    fun bid(
        unionId: Long,
        roleId: Long,
        itemId: Long,
        price: Int,
        nowBidder: Long,
        contributionBalance: Long,
        nowMs: Long,
        params: UnionAuctionParams = UnionAuctionParams()
    ): UnionAuctionBidResult {
        val item = items.firstOrNull { it.itemId == itemId && it.unionId == unionId }
            ?: return UnionAuctionBidResult(1)
        if (nowMs > deadline(item, params)) return UnionAuctionBidResult(1)
        if (nowBidder != item.bidder) return UnionAuctionBidResult(7)
        if (item.bidder == roleId) return UnionAuctionBidResult(6)
        if (!isValidPrice(item, price, params)) return UnionAuctionBidResult(4)
        val activeBidCount = items.count { it.bidder == roleId && nowMs <= deadline(it, params) }
        if (activeBidCount >= params.maxBidCount) return UnionAuctionBidResult(5)
        if (price <= 0 || contributionBalance < price.toLong()) return UnionAuctionBidResult(3)

        val previousRole = item.paidRole
        val previousAmount = item.paidAmount
        item.bidder = roleId
        item.price = price
        item.bidTime = nowMs
        item.paidRole = roleId
        item.paidAmount = price.toLong()
        return UnionAuctionBidResult(
            errorCode = 0,
            item = item.copy(),
            spendAmount = price.toLong(),
            refundRoleId = previousRole,
            refundAmount = previousAmount
        )
    }

    /** Remove timed-out lots; only winning lots become delivery settlements. */
    fun settleDue(nowMs: Long, params: UnionAuctionParams = UnionAuctionParams()): List<UnionAuctionSettlement> {
        val due = items.filter { nowMs > deadline(it, params) }
        items.removeAll { nowMs > deadline(it, params) }
        return due.filter { it.bidder > 0L }.map {
            UnionAuctionSettlement(it.copy(), it.bidder, it.paidAmount)
        }
    }

    fun encode(): String = JSONObject().put("nextItemId", nextItemId).put("Items", JSONArray().apply {
        items.forEach { item ->
            put(JSONObject()
                .put("ItemId", item.itemId).put("UnionId", item.unionId)
                .put("Sn", item.sn).put("Num", item.num).put("Quality", item.quality)
                .put("BasePrice", item.basePrice).put("InTime", item.inTime)
                .put("Bidder", item.bidder).put("Price", item.price).put("BidTime", item.bidTime)
                .put("PaidRole", item.paidRole).put("PaidAmount", item.paidAmount))
        }
    }).toString()

    private fun deadline(item: UnionAuctionItem, params: UnionAuctionParams): Long {
        val base = if (item.bidTime > 0L) item.bidTime else item.inTime
        val minutes = if (item.bidTime > 0L) params.bidTimeMinutes else params.itemTimeoutMinutes
        return base + minutes.coerceAtLeast(0).toLong() * 60_000L
    }

    private fun isValidPrice(item: UnionAuctionItem, price: Int, params: UnionAuctionParams): Boolean {
        val base = if (item.price > 0) item.price else (params.basePriceByItemSn[item.sn] ?: item.basePrice)
        if (base <= 0 || price <= 0) return false
        return params.markupPercentages.any { markup ->
            val expected = (base.toFloat() * (1f + markup / 100f)).toInt()
            kotlin.math.abs(price.toLong() - expected.toLong()) <= 1L
        }
    }

    companion object {
        fun decode(raw: String?): UnionAuctionLedger {
            if (raw.isNullOrBlank()) return UnionAuctionLedger()
            return try {
                val root = JSONObject(raw)
                val rows = mutableListOf<UnionAuctionItem>()
                val array = root.optJSONArray("Items") ?: root.optJSONArray("items") ?: JSONArray()
                for (i in 0 until array.length()) {
                    val row = array.optJSONObject(i) ?: continue
                    val itemId = row.optLong("ItemId", row.optLong("itemId"))
                    val unionId = row.optLong("UnionId", row.optLong("unionId"))
                    val sn = row.optInt("Sn", row.optInt("sn"))
                    val num = row.optInt("Num", row.optInt("num"))
                    val inTime = row.optLong("InTime", row.optLong("inTime"))
                    if (itemId <= 0L || unionId <= 0L || sn <= 0 || num <= 0 || inTime <= 0L) continue
                    rows += UnionAuctionItem(
                        itemId, unionId, sn, num,
                        row.optInt("Quality", row.optInt("quality")),
                        row.optInt("BasePrice", row.optInt("basePrice")),
                        inTime,
                        row.optLong("Bidder", row.optLong("bidder")),
                        row.optInt("Price", row.optInt("price")),
                        row.optLong("BidTime", row.optLong("bidTime")),
                        row.optLong("PaidRole", row.optLong("paidRole")),
                        row.optLong("PaidAmount", row.optLong("paidAmount"))
                    )
                }
                val next = maxOf(root.optLong("nextItemId", 1L), (rows.maxOfOrNull { it.itemId } ?: 0L) + 1L)
                UnionAuctionLedger(next, rows)
            } catch (_: Exception) {
                UnionAuctionLedger()
            }
        }
    }
}
