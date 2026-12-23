package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Source-verified projection of the original client's conf_MagicTreasureBloodRef.
 *
 * Client request: CSBloodRefine (39205), fields itemId/bagType/costItemSn.
 * Client response: SCBloodRefine (39206), field 1 is the refreshed DItem.
 *
 * The count-dependent probability arrays are preserved verbatim. Their runtime
 * interpretation must be verified against the original server algorithm before
 * any random roll or resource consumption is enabled.
 */
internal object MagicWeaponBloodRefineCatalog {
    data class Rule(
        val sn: Int,
        val costItemSn: Int,
        val costItemCount: Int,
        val currencySn: Int,
        val currencyAmount: Int,
        val successRate: Int,
        val bloodRefCount: List<Int>,
        val bloodRefCountAddRate: List<Int>,
        val attributeId: Int,
        val attributeRateAddMin: Float,
        val attributeRateAddMax: Float
    )

    private val rules = listOf(
        Rule(1, 203826, 1, 1103, 10000, 5000, listOf(1,10,50,100,200), listOf(5000,1000,500,100,0), 131, 0.032f, 0.095f),
        Rule(2, 203827, 1, 1103, 10000, 5000, listOf(1,10,50,100,200), listOf(5000,1000,500,100,0), 141, 0.075f, 0.225f),
        Rule(3, 203828, 1, 1103, 10000, 5000, listOf(1,10,50,100,200), listOf(5000,1000,500,100,0), 11, 0.148f, 0.445f),
        Rule(4, 203829, 1, 1103, 10000, 5000, listOf(1,10,50,100,200), listOf(5000,1000,500,100,0), 711, 0.096f, 0.288f),
        Rule(5, 203830, 1, 1103, 10000, 5000, listOf(1,10,50,100,200), listOf(5000,1000,500,100,0), 1261, 0.018f, 0.055f),
        Rule(6, 203831, 1, 1103, 10000, 5000, listOf(1,10,50,100,200), listOf(5000,1000,500,100,0), 1281, 0.018f, 0.055f),
        Rule(7, 203832, 1, 1103, 10000, 5000, listOf(1,10,50,100,200), listOf(5000,1000,500,100,0), 1301, 0.018f, 0.055f),
        Rule(8, 203833, 1, 1103, 10000, 5000, listOf(1,10,50,100,200), listOf(5000,1000,500,100,0), 1271, 0.018f, 0.055f),
        Rule(9, 203834, 1, 1103, 10000, 5000, listOf(1,10,50,100,200), listOf(5000,1000,500,100,0), 1291, 0.018f, 0.055f)
    )

    fun get(costItemSn: Int): Rule? = rules.firstOrNull { it.costItemSn == costItemSn }

    fun all(): List<Rule> = rules

    /**
     * Resolves the client-side cap from conf_MagicTreasure.bloodRefAttrRateMax.
     * The arrays are keyed by baseAttrId; never assume the nine values' position
     * is the same as a material SN or EProp key.
     */
    fun maxAttributeValue(context: Context, treasureSn: Int, attributeId: Int): Float? {
        if (treasureSn <= 0 || attributeId <= 0) return null
        val row = OriginalClientConfigCatalog.row(
            context, "conf_MagicTreasure", "sn=?", arrayOf(treasureSn.toString())
        ) ?: return null
        val ids = decodeIntArray(row["baseAttrId"] as? ByteArray) ?: return null
        val caps = decodeFloatArray(row["bloodRefAttrRateMax"] as? ByteArray) ?: return null
        return capFor(ids.toList(), caps.toList(), attributeId)
    }

    internal fun capFor(attributeIds: List<Int>, caps: List<Float>, attributeId: Int): Float? {
        if (attributeIds.isEmpty() || attributeIds.size != caps.size || attributeId <= 0) return null
        val index = attributeIds.indexOf(attributeId)
        if (index < 0) return null
        val cap = caps[index]
        return cap.takeIf { it.isFinite() && it >= 0f }
    }

    private fun decodeIntArray(raw: ByteArray?): IntArray? {
        if (raw == null || raw.size < 4 || raw.size % 4 != 0) return null
        val buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        if (count < 0 || count > 64 || raw.size != 4 + count * 4) return null
        return IntArray(count) { buffer.int }
    }

    private fun decodeFloatArray(raw: ByteArray?): FloatArray? {
        if (raw == null || raw.size < 4 || raw.size % 4 != 0) return null
        val buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        if (count < 0 || count > 64 || raw.size != 4 + count * 4) return null
        return FloatArray(count) { buffer.float }
    }

    /** Verify every hardcoded rule against the pinned original-client SQLite source. */
    fun matchesOriginalClientSource(context: Context): Boolean {
        if (OriginalClientConfigCatalog.count(context, "conf_MagicTreasureBloodRef") != rules.size.toLong()) return false
        return rules.all { rule ->
            val row = OriginalClientConfigCatalog.row(
                context, "conf_MagicTreasureBloodRef", "sn=?", arrayOf(rule.sn.toString())
            ) ?: return@all false
            val costMoney = decodeIntArray(row["costMoney"] as? ByteArray)?.toList() ?: return@all false
            val bloodRefCount = decodeIntArray(row["bloodRefCount"] as? ByteArray)?.toList() ?: return@all false
            val countRates = decodeIntArray(row["bloodRefCountAddRate"] as? ByteArray)?.toList() ?: return@all false
            val attributeIds = decodeIntArray(row["attrId"] as? ByteArray)?.toList() ?: return@all false
            val minRates = decodeFloatArray(row["attrRateAddMin"] as? ByteArray)?.toList() ?: return@all false
            val maxRates = decodeFloatArray(row["attrRateAddMax"] as? ByteArray)?.toList() ?: return@all false
            row["costItem"] == rule.costItemSn.toLong() &&
                row["costNumber"] == rule.costItemCount.toLong() &&
                costMoney == listOf(rule.currencySn, rule.currencyAmount) &&
                row["successRate"] == rule.successRate.toLong() &&
                bloodRefCount == rule.bloodRefCount &&
                countRates == rule.bloodRefCountAddRate &&
                attributeIds == listOf(rule.attributeId) &&
                minRates.size == 1 && maxRates.size == 1 &&
                kotlin.math.abs(minRates.single() - rule.attributeRateAddMin) < 0.00001f &&
                kotlin.math.abs(maxRates.single() - rule.attributeRateAddMax) < 0.00001f
        }
    }

    fun isValidRuleSet(): Boolean {
        if (rules.size != 9 || rules.map { it.costItemSn }.distinct().size != rules.size) return false
        return rules.all { rule ->
            rule.sn > 0 && rule.costItemCount > 0 && rule.currencySn > 0 &&
                rule.currencyAmount > 0 && rule.successRate in 0..10000 &&
                rule.bloodRefCount.size == rule.bloodRefCountAddRate.size &&
                rule.bloodRefCount.zipWithNext().all { (a,b) -> a < b } &&
                rule.attributeId > 0 && rule.attributeRateAddMin > 0f &&
                rule.attributeRateAddMax >= rule.attributeRateAddMin &&
                rule.attributeRateAddMax.isFinite()
        }
    }
}
