package net.zxgl.testserver

import android.content.Context
import org.json.JSONObject

/**
 * Projects conf_Equipment.baseAttr valueId keys into EProp attribute keys.
 *
 * The source-key -> EProp mapping is cross-checked against conf_Attribute.valueId
 * and EProp.cs. PercentId-only/test keys are intentionally not guessed.
 */
internal object EquipmentAttributeCatalog {
    private val SOURCE_TO_ATTRIBUTE = mapOf(
        11 to 10, 21 to 20, 31 to 30, 41 to 40, 51 to 50, 61 to 60,
        71 to 70, 81 to 80, 91 to 90, 101 to 100, 111 to 110, 121 to 120,
        131 to 130, 141 to 140, 151 to 150, 161 to 160, 171 to 170, 181 to 180,
        191 to 190, 201 to 200, 211 to 210, 221 to 220, 231 to 230, 241 to 240,
        251 to 250, 261 to 260, 271 to 270, 281 to 280, 291 to 290, 301 to 300,
        311 to 310, 321 to 320, 331 to 330, 341 to 340, 351 to 350, 361 to 360,
        371 to 370, 381 to 380, 391 to 390, 401 to 400, 411 to 410, 421 to 420,
        431 to 430, 441 to 440, 451 to 450, 461 to 460, 471 to 470, 481 to 480,
        491 to 490, 501 to 500, 511 to 510, 521 to 520, 531 to 530, 541 to 540,
        551 to 550, 561 to 560, 571 to 570, 581 to 580, 591 to 590, 601 to 600,
        611 to 610, 621 to 620, 631 to 630, 641 to 640, 651 to 650, 661 to 660,
        671 to 670, 711 to 710, 721 to 720, 731 to 730, 741 to 740, 751 to 750,
        761 to 760, 771 to 770, 781 to 780, 791 to 790, 801 to 800, 811 to 810,
        821 to 820, 831 to 830, 841 to 840, 851 to 850, 861 to 860, 871 to 870,
        881 to 880, 891 to 890, 901 to 900, 911 to 910, 921 to 920, 931 to 930,
        941 to 940, 951 to 950, 961 to 960, 971 to 970, 981 to 980, 991 to 990,
        1001 to 1000, 1011 to 1010, 1021 to 1020, 1031 to 1030, 1041 to 1040,
        1051 to 1050, 1061 to 1060, 1071 to 1070, 1081 to 1080, 1091 to 1090,
        1101 to 1100, 1111 to 1110, 1121 to 1120, 1131 to 1130, 1141 to 1140,
        1151 to 1150, 1161 to 1160, 1171 to 1170, 1181 to 1180, 1191 to 1190,
        1201 to 1200, 1211 to 1210, 1221 to 1220, 1231 to 1230, 1241 to 1240,
        1251 to 1250, 1261 to 1260, 1271 to 1270, 1281 to 1280, 1291 to 1290,
        1301 to 1300, 1311 to 1310, 1321 to 1320, 1671 to 1670, 3111 to 3110
    )

    internal fun attributeKey(sourceKey: Int): Int? = SOURCE_TO_ATTRIBUTE[sourceKey]

    /**
     * Aggregates base config attributes plus only the confirmed random attributes
     * stored for currently equipped item IDs. Pending rerolls never affect stats.
     */
    fun bonus(
        context: Context,
        equipped: List<GameDatabase.EquippedItem>,
        randomLedger: String? = null
    ): Map<Int, Float> {
        val base = bonusFor(equipped.mapNotNull { EquipmentCatalog.get(context, it.itemSn) })
        val random = bonusFromLedger(randomLedger, equipped)
        val merged = linkedMapOf<Int, Float>()
        base.forEach { (key, value) -> merged[key] = value }
        random.forEach { (key, value) -> merged[key] = (merged[key] ?: 0f) + value }
        return merged
    }

    internal fun bonusFromLedger(
        raw: String?,
        equipped: List<GameDatabase.EquippedItem>
    ): Map<Int, Float> {
        if (raw.isNullOrBlank() || equipped.isEmpty()) return emptyMap()
        return runCatching {
            val items = JSONObject(raw).optJSONObject("Items") ?: return emptyMap()
            val result = linkedMapOf<Int, Float>()
            equipped.forEach { item ->
                val entry = items.optJSONObject(item.itemId.toString()) ?: return@forEach
                val keys = entry.optJSONArray("Keys") ?: return@forEach
                val confirmed = entry.optJSONArray("Confirmed") ?: return@forEach
                val count = minOf(keys.length(), confirmed.length())
                for (index in 0 until count) {
                    val attributeKey = SOURCE_TO_ATTRIBUTE[keys.optInt(index)] ?: continue
                    val value = confirmed.optDouble(index, Double.NaN)
                    if (!value.isFinite()) continue
                    result[attributeKey] = (result[attributeKey] ?: 0f) + value.toFloat()
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    internal fun bonusFor(equipment: List<EquipmentDef>): Map<Int, Float> {
        val result = linkedMapOf<Int, Float>()
        equipment.forEach { item ->
            val count = minOf(item.baseAttr.size, item.baseAttrSectionMin.size)
            for (index in 0 until count) {
                val attributeKey = SOURCE_TO_ATTRIBUTE[item.baseAttr[index]] ?: continue
                val value = item.baseAttrSectionMin[index]
                result[attributeKey] = (result[attributeKey] ?: 0f) + value
            }
        }
        return result
    }

    /** Merges equipment bonuses into the same snapshot used by 61351 and 60013. */
    internal fun merge(
        base: List<Pair<Int, Float?>>,
        bonus: Map<Int, Float>
    ): List<Pair<Int, Float?>> {
        val result = linkedMapOf<Int, Float?>()
        base.forEach { (key, value) ->
            val addition = bonus[key] ?: 0f
            result[key] = if (value == null && addition == 0f) null else (value ?: 0f) + addition
        }
        bonus.forEach { (key, value) ->
            if (key !in result) result[key] = value
        }
        return result.entries.map { it.key to it.value }
    }
}
