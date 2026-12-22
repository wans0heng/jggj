package net.zxgl.testserver

import android.content.Context

/** Runtime projection of item effects from the original client's SQLite configuration. */
internal object ItemEffectCatalog {
    data class FixedAwardReward(val itemSn: Int, val count: Int, val quality: Int, val overlap: Int)

    fun restoresFullHp(context: Context, itemSn: Int): Boolean =
        ItemRecoveryCatalog.useEffects(context, itemSn).contains("*do_hp_full")

    fun restoresFullMp(context: Context, itemSn: Int): Boolean =
        ItemRecoveryCatalog.useEffects(context, itemSn).contains("*do_mp_full")

    /**
     * Resolve do_award -> conf_Award and grant only unambiguous, fully fixed positive item rows.
     * Negative IDs, group references, random drops, currencies, formulas and special arrays are
     * deliberately rejected until their client semantics are implemented.
     */
    fun fixedAward(context: Context, itemSn: Int): List<FixedAwardReward> {
        val effect = ItemRecoveryCatalog.useEffects(context, itemSn)
        val effectIndex = effect.indexOf("do_award")
        if (effectIndex < 0) return emptyList()
        val awardSn = effect.getOrNull(effectIndex + 2)?.toIntOrNull()?.takeIf { it > 0 }
            ?: return emptyList()
        val award = OriginalClientConfigCatalog.row(context, "conf_Award", "sn=?",
            arrayOf(awardSn.toString())) ?: return emptyList()

        fun longValue(name: String): Long? = when (val value = award[name]) {
            is Number -> value.toLong()
            is String -> value.toLongOrNull()
            else -> null
        }
        fun zeroText(name: String): Boolean {
            val value = award[name] ?: return true
            if (value is Number) return value.toDouble() == 0.0
            val text = value.toString().trim()
            return text.isEmpty() || text.toDoubleOrNull() == 0.0
        }
        fun emptyIntArray(name: String): Boolean {
            val blob = award[name] as? ByteArray ?: return false
            return runCatching { ItemRecoveryCatalog.decodeIntArray(blob).isEmpty() }.getOrDefault(false)
        }

        if (longValue("randomType") != 0L || longValue("awardType") != 0L ||
            longValue("sureIGroupId") != 0L || longValue("produce") != 0L ||
            longValue("companionProduce") != 0L) return emptyList()

        val currencyFields = listOf("roleExp", "money", "lilian", "bindDiamonds",
            "diamonds", "silver", "mountExp")
        if (currencyFields.any { !zeroText(it) }) return emptyList()

        for (index in 1..50) {
            val randomId = longValue("randomItemId$index") ?: return emptyList()
            val randomNum = longValue("randomItemNum$index") ?: return emptyList()
            if (randomId != 0L || randomNum != 0L || !zeroText("dropRate$index")) return emptyList()
        }
        for (field in listOf("dropmaxNum", "rareItem1", "rareItem2", "rareQuality",
                "leaderItem", "specialAward")) {
            if (!emptyIntArray(field)) return emptyList()
        }

        val rewards = mutableListOf<FixedAwardReward>()
        val qualities = ItemRecoveryCatalog.qualityValues(context)
        for (index in 1..10) {
            val rewardId = longValue("sureItemId$index") ?: return emptyList()
            val amountText = award["sureItemNum$index"]?.toString()?.trim().orEmpty()
            if (rewardId == 0L) {
                if (amountText.isNotEmpty() && amountText != "0") return emptyList()
                continue
            }
            if (rewardId !in 1..Int.MAX_VALUE.toLong()) return emptyList()
            val amount = amountText.toIntOrNull()?.takeIf { it > 0 } ?: return emptyList()
            val rewardSn = rewardId.toInt()
            if (OriginalClientConfigCatalog.item(context, rewardSn) == null) return emptyList()
            val overlap = ItemRecoveryCatalog.overlapOrNull(context, rewardSn) ?: return emptyList()
            rewards += FixedAwardReward(rewardSn, amount, qualities[rewardSn] ?: 0, overlap)
        }
        return rewards.takeIf { it.isNotEmpty() } ?: emptyList()
    }

    /** Returns only source-verified addTitle item mappings. */
    fun unlockTitle(context: Context, itemSn: Int): Int {
        val effect = ItemRecoveryCatalog.useEffects(context, itemSn)
        val index = effect.indexOf("addTitle")
        return effect.getOrNull(index + 1)?.toIntOrNull()?.takeIf { it > 0 } ?: 0
    }
}
