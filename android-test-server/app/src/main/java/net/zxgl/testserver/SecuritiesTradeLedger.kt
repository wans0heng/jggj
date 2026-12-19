package net.zxgl.testserver

import org.json.JSONArray
import org.json.JSONObject

internal data class SecuritiesTradeParams(
    val unlockLevel: Int = 1,
    val taxRate: Int = 1000,
    val maxExchangeCount: Int = 1000,
    val maxPrice: Int = 10_000_000,
    val maxTradeInfo: Int = 8,
    val passwordMaxLength: Int = 10,
    val orderDurationSeconds: Long = 86_400L,
    val recordTimeSeconds: Long = 2_592_000L,
    val moneyType1: Int = 1101,
    val moneyType2: Int = 1103
)

internal data class SecuritiesFundsRequest(val moneyType: Int, val count: Long)
internal data class SecuritiesDepth(val price: Int, val amount: Int)
internal data class SecuritiesOperationRecord(
    val orderId: Long, val orderType: Int, val amount: Int, val price: Int,
    val status: Int, val happenTime: Long
)
internal data class SecuritiesDealRecord(
    val orderId: Long, val orderType: Int, val amount: Int, val dealPrice: Int,
    val charges: Long, val dealTime: Long
)
internal data class SecuritiesOrder(
    val orderId: Long, val roleId: Long, val happenTime: Long, val frozen: Long,
    val orderType: Int, val amount: Int, val price: Int, var status: Int
)
internal data class SecuritiesAccount(
    var silverIngots: Long = 0L,
    var copperAmount: Long = 0L,
    var password: String = "",
    var pwdUnlocked: Boolean = true,
    var noPasswordThisLogin: Boolean = false
)
internal data class SecuritiesFundsResult(
    val errorCode: Int,
    val silverIngots: Long,
    val copperAmount: Long,
    val spend: Map<Int, Long> = emptyMap(),
    val grant: Map<Int, Long> = emptyMap()
)
internal data class SecuritiesOrderResult(
    val errorCode: Int, val copperAmount: Long, val silverIngots: Long,
    val order: SecuritiesOrder? = null
)

/**
 * Source port of ZxGame/SecuritiesTrade.cs. Callers serialize access and persist encode()
 * through server_data("securities_trade"). Automatic matching and timeout settlement are
 * intentionally absent: the original server source explicitly has no authoritative rules.
 */
internal class SecuritiesTradeLedger private constructor(
    private var nextOrderId: Long,
    private val accounts: MutableMap<Long, SecuritiesAccount>,
    private val orders: MutableList<SecuritiesOrder>
) {
    constructor() : this(1L, linkedMapOf(), mutableListOf())

    fun account(roleId: Long): SecuritiesAccount =
        accounts.getOrPut(roleId) { SecuritiesAccount() }.copy()

    fun deposit(
        roleId: Long, level: Int, requests: List<SecuritiesFundsRequest>,
        roleCurrencies: Map<Int, Long>, params: SecuritiesTradeParams
    ): SecuritiesFundsResult {
        val a = accounts.getOrPut(roleId) { SecuritiesAccount() }
        if (level < params.unlockLevel || !a.pwdUnlocked || !validRequests(requests, params)) {
            return fundsError(a)
        }
        val totals = requests.groupBy { it.moneyType }.mapValues { (_, values) ->
            values.fold(0L) { sum, item -> Math.addExact(sum, item.count) }
        }
        if (totals.any { (type, count) -> (roleCurrencies[type] ?: 0L) < count }) return fundsError(a)
        // Caller must perform all Spend operations before calling this commit method.
        totals.forEach { (type, count) ->
            when (type) {
                params.moneyType1 -> a.silverIngots = Math.addExact(a.silverIngots, count)
                params.moneyType2 -> a.copperAmount = Math.addExact(a.copperAmount, count)
            }
        }
        return SecuritiesFundsResult(0, a.silverIngots, a.copperAmount, spend = totals)
    }

    fun withdraw(
        roleId: Long, level: Int, requests: List<SecuritiesFundsRequest>,
        params: SecuritiesTradeParams
    ): SecuritiesFundsResult {
        val a = accounts.getOrPut(roleId) { SecuritiesAccount() }
        if (level < params.unlockLevel || !a.pwdUnlocked || !validRequests(requests, params)) return fundsError(a)
        val totals = requests.groupBy { it.moneyType }.mapValues { (_, values) ->
            values.fold(0L) { sum, item -> Math.addExact(sum, item.count) }
        }
        if ((totals[params.moneyType1] ?: 0L) > a.silverIngots ||
            (totals[params.moneyType2] ?: 0L) > a.copperAmount) return fundsError(a)
        a.silverIngots -= totals[params.moneyType1] ?: 0L
        a.copperAmount -= totals[params.moneyType2] ?: 0L
        return SecuritiesFundsResult(0, a.silverIngots, a.copperAmount, grant = totals)
    }

    fun setPassword(roleId: Long, password: String, params: SecuritiesTradeParams): Int {
        if (password.isEmpty() || (params.passwordMaxLength > 0 && password.length > params.passwordMaxLength)) return 1
        val a = accounts.getOrPut(roleId) { SecuritiesAccount() }
        a.password = password
        a.pwdUnlocked = false
        a.noPasswordThisLogin = false
        return 0
    }

    fun unlock(roleId: Long, password: String, noPasswordThisLogin: Boolean): Pair<Boolean, Int> {
        val a = accounts.getOrPut(roleId) { SecuritiesAccount() }
        if (a.password.isNotEmpty() && a.password != password) return false to 1
        a.pwdUnlocked = true
        a.noPasswordThisLogin = noPasswordThisLogin
        return noPasswordThisLogin to 0
    }

    fun placeOrder(
        roleId: Long, amount: Int, price: Int, type: Int, nowSeconds: Long,
        params: SecuritiesTradeParams
    ): SecuritiesOrderResult {
        val a = accounts.getOrPut(roleId) { SecuritiesAccount() }
        if ((type != 1 && type != 2) || amount <= 0 || price <= 0 || !a.pwdUnlocked ||
            (params.maxExchangeCount > 0 && amount.toLong() > params.maxExchangeCount.toLong() * 100L) ||
            (params.maxPrice > 0 && price > params.maxPrice)) return orderError(a)
        val frozen = if (type == 1) amount.toLong() else Math.multiplyExact(amount.toLong(), price.toLong())
        if (if (type == 1) a.silverIngots < frozen else a.copperAmount < frozen) return orderError(a)
        if (type == 1) a.silverIngots -= frozen else a.copperAmount -= frozen
        val order = SecuritiesOrder(nextOrderId++, roleId, nowSeconds, frozen, type, amount, price, 1)
        orders += order
        return SecuritiesOrderResult(0, a.copperAmount, a.silverIngots, order.copy())
    }

    fun cancelOrder(roleId: Long, orderId: Long): SecuritiesOrderResult {
        val a = accounts.getOrPut(roleId) { SecuritiesAccount() }
        val order = orders.firstOrNull { it.orderId == orderId && it.roleId == roleId && it.status == 1 }
            ?: return orderError(a)
        if (order.orderType == 1) a.silverIngots = Math.addExact(a.silverIngots, order.frozen)
        else a.copperAmount = Math.addExact(a.copperAmount, order.frozen)
        order.status = 3
        return SecuritiesOrderResult(0, a.copperAmount, a.silverIngots, order.copy())
    }

    fun depth(orderType: Int, maxLevels: Int): List<SecuritiesDepth> =
        orders.asSequence().filter { it.status == 1 && it.orderType == orderType }
            .groupBy { it.price }
            .map { (price, rows) -> SecuritiesDepth(price, rows.sumOf { it.amount.toLong() }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()) }
            .sortedByDescending { it.price }
            .take(maxLevels.coerceAtLeast(0)).toList()

    fun operationRecords(roleId: Long, nowSeconds: Long, keepSeconds: Long): List<SecuritiesOperationRecord> {
        val cutoff = nowSeconds - keepSeconds.coerceAtLeast(0L)
        return orders.asSequence().filter { it.roleId == roleId && it.happenTime >= cutoff }
            .sortedByDescending { it.happenTime }
            .map { SecuritiesOperationRecord(it.orderId, it.orderType, it.amount, it.price, it.status, it.happenTime) }
            .toList()
    }

    /** No source-authoritative matching implementation exists; deal records remain empty. */
    fun dealRecords(@Suppress("UNUSED_PARAMETER") roleId: Long): List<SecuritiesDealRecord> = emptyList()

    fun encode(): String {
        val root = JSONObject().put("version", 1).put("nextOrderId", nextOrderId)
        val accountArray = JSONArray()
        accounts.forEach { (roleId, a) ->
            accountArray.put(JSONObject().put("roleId", roleId).put("silverIngots", a.silverIngots)
                .put("copperAmount", a.copperAmount).put("password", a.password)
                .put("pwdUnlocked", a.pwdUnlocked).put("noPasswordThisLogin", a.noPasswordThisLogin))
        }
        val orderArray = JSONArray()
        orders.forEach { o ->
            orderArray.put(JSONObject().put("orderId", o.orderId).put("roleId", o.roleId)
                .put("happenTime", o.happenTime).put("frozen", o.frozen).put("orderType", o.orderType)
                .put("amount", o.amount).put("price", o.price).put("status", o.status))
        }
        return root.put("accounts", accountArray).put("orders", orderArray).toString()
    }

    private fun validRequests(requests: List<SecuritiesFundsRequest>, p: SecuritiesTradeParams): Boolean =
        requests.isNotEmpty() && requests.all {
            (it.moneyType == p.moneyType1 || it.moneyType == p.moneyType2) && it.count > 0L
        }

    private fun fundsError(a: SecuritiesAccount) =
        SecuritiesFundsResult(1, a.silverIngots, a.copperAmount)

    private fun orderError(a: SecuritiesAccount) =
        SecuritiesOrderResult(1, a.copperAmount, a.silverIngots)

    companion object {
        fun decode(raw: String?): SecuritiesTradeLedger {
            if (raw.isNullOrBlank()) return SecuritiesTradeLedger()
            return try {
                val root = JSONObject(raw)
                val accounts = linkedMapOf<Long, SecuritiesAccount>()
                val accountArray = root.optJSONArray("accounts") ?: JSONArray()
                for (i in 0 until accountArray.length()) {
                    val row = accountArray.optJSONObject(i) ?: continue
                    val roleId = row.optLong("roleId")
                    if (roleId <= 0L) continue
                    accounts[roleId] = SecuritiesAccount(
                        row.optLong("silverIngots"), row.optLong("copperAmount"),
                        row.optString("password"), row.optBoolean("pwdUnlocked", true),
                        row.optBoolean("noPasswordThisLogin")
                    )
                }
                val orders = mutableListOf<SecuritiesOrder>()
                val orderArray = root.optJSONArray("orders") ?: JSONArray()
                for (i in 0 until orderArray.length()) {
                    val row = orderArray.optJSONObject(i) ?: continue
                    val id = row.optLong("orderId")
                    val roleId = row.optLong("roleId")
                    if (id <= 0L || roleId <= 0L) continue
                    orders += SecuritiesOrder(id, roleId, row.optLong("happenTime"), row.optLong("frozen"),
                        row.optInt("orderType"), row.optInt("amount"), row.optInt("price"), row.optInt("status"))
                }
                SecuritiesTradeLedger(root.optLong("nextOrderId", 1L).coerceAtLeast(1L), accounts, orders)
            } catch (_: Exception) {
                SecuritiesTradeLedger()
            }
        }
    }
}
