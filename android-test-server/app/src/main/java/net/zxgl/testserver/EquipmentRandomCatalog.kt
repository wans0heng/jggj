package net.zxgl.testserver

import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

internal data class EquipmentRandomPool(val keys: List<Int>, val values: List<Int>)
internal data class EquipmentRandomCost(val materialSn: Int, val materialCount: Int, val copper: Long)

/**
 * Exact current EquipRandom.cs behavior: first position row, first attribute row
 * in that group, tier-clamped AttributeValue1..5. This intentionally does not
 * invent quality/level weighting that the active C# handler does not execute.
 *
 * The two embedded tables are copied from the supplied Debug all_conf TSV files.
 */
internal object EquipmentRandomCatalog {
    private const val ATTRIBUTE_GZIP_B64 = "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"
    private const val ATTRIBUTE_SET_GZIP_B64 = "H4sIAAAAAAAC/72Vz06EQAzGz+UpTLxymHZmYPYJjAdNzB48bPaAkShZhZUdEn17K1BwOZEAk1D+fHT6S74p5fbmUsK5uhS+qMp9CZn3dfHS+PyurpozC19N9lH4n/HFY/N59fCcF+9+VJ66fFbfWO5XP2T1aUy5f+3W+Pzb78sIQQEqpUDDAY9wsErxmZWYOEx/xVYVJeFwndrKSHEXug2ruuMIZCKS+oarxsTprqu5KkULJW0psY5NX8le1V6PaICAlvmGCd9Owqr/GB1ZwSy1bw4sEdiaLs4Bp+xiADOdYEKYuRNYaDPxDxnATUThhLATSWjB/dTgNh2RaASw6YxEK5hgQxIT4M9gYStyuWnY6S65CFNBLe7GmUAnwFUbciZ8xzu57X9bDYRNu5Jw4ARrSyLg4RVgRJIeQCFmJJkBF3pI/gLidVyNygoAAA=="

    @Volatile private var cached: Pair<List<List<String>>, List<List<String>>>? = null

    fun pool(positionSn: Int, tier: Int): EquipmentRandomPool? {
        val (sets, attributes) = tables()
        val group = sets.firstOrNull { it.getOrNull(1)?.toIntOrNull() == positionSn }
            ?.getOrNull(2)?.toIntOrNull() ?: return null
        val row = attributes.firstOrNull { it.getOrNull(1)?.toIntOrNull() == group } ?: return null
        val keys = parseIntArray(row.getOrNull(4) ?: return null)
        val values = parseIntArray(row.getOrNull(4 + tier.coerceIn(1, 5)) ?: return null)
        val count = minOf(keys.size, values.size)
        if (count == 0) return null
        return EquipmentRandomPool(keys.take(count), values.take(count))
    }

    fun resetCost(): EquipmentRandomCost? {
        val (_, attributes) = tables()
        val row = attributes.firstOrNull() ?: return null
        val items = parseIntArray(row.getOrNull(10) ?: return null)
        val nums = parseIntArray(row.getOrNull(11) ?: return null)
        var materialSn = 0
        var materialCount = 0
        var copper = 0L
        for (i in 0 until minOf(items.size, nums.size)) {
            if (items[i] == 1103) copper += nums[i].toLong()
            else { materialSn = items[i]; materialCount = nums[i] }
        }
        return EquipmentRandomCost(materialSn, materialCount, copper)
    }

    private fun tables(): Pair<List<List<String>>, List<List<String>>> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: run {
                val setText = decompress(ATTRIBUTE_SET_GZIP_B64)
                val attrText = decompress(ATTRIBUTE_GZIP_B64)
                val result = parse(setText) to parse(attrText)
                cached = result
                result
            }
        }
    }

    private fun decompress(value: String): String {
        val bytes = Base64.decode(value, Base64.DEFAULT)
        return GZIPInputStream(ByteArrayInputStream(bytes)).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private fun parse(text: String): List<List<String>> = text.lineSequence()
        .filter { it.isNotBlank() && !it.startsWith("#") }
        .map { it.split('\t') }
        .toList()

    private fun parseIntArray(raw: String): List<Int> {
        require(raw.startsWith("[") && raw.endsWith("]"))
        return raw.substring(1, raw.length - 1).split(',').filter { it.isNotBlank() }.map { it.trim().toInt() }
    }
}
