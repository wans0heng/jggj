package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal data class MagicCostRow(
    val sn: Int, val groupId: Int, val level: Int,
    val magicId: Int, val costKey: Int, val costValue: Long
)

/** Reads level-up costs from the original client's conf_MagicUpgradeGroup.lvCost BLOB. */
internal object MagicCostCatalog {
    private const val SOURCE_TABLE = "conf_MagicUpgradeGroup"
    private const val EXPECTED_CONFIG_ROWS = 440
    private const val EXPECTED_COST_ROWS = 878

    @Volatile private var loaded = false
    private val byGroup = mutableMapOf<Int, List<MagicCostRow>>()
    private val keyToGroup = mutableMapOf<Int, Int>()

    internal fun decodeLvCost(value: ByteArray, rowSn: Int): List<Pair<Int, Long>> {
        require(value.size >= 4 && value.size % 4 == 0) {
            "Original $SOURCE_TABLE.lvCost is truncated for SN=$rowSn"
        }
        val buffer = ByteBuffer.wrap(value).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        require(count >= 0 && count % 2 == 0 && value.size == 4 + count * 4) {
            "Original $SOURCE_TABLE.lvCost has invalid int-array count=$count for SN=$rowSn"
        }
        val result = ArrayList<Pair<Int, Long>>(count / 2)
        repeat(count / 2) {
            val itemSn = buffer.int
            val amount = buffer.int
            require(itemSn > 0 && amount >= 0) {
                "Original $SOURCE_TABLE.lvCost has invalid cost pair ($itemSn,$amount) for SN=$rowSn"
            }
            result += itemSn to amount.toLong()
        }
        return result
    }

    @Synchronized private fun load(context: Context) {
        if (loaded) return
        val rows = mutableListOf<MagicCostRow>()
        var configCount = 0
        OriginalClientConfigCatalog.query(
            context, SOURCE_TABLE, arrayOf("sn", "level", "group", "magicId", "lvCost")
        ).use { cursor ->
            val snIndex = cursor.getColumnIndexOrThrow("sn")
            val levelIndex = cursor.getColumnIndexOrThrow("level")
            val groupIndex = cursor.getColumnIndexOrThrow("group")
            val magicIndex = cursor.getColumnIndexOrThrow("magicId")
            val costIndex = cursor.getColumnIndexOrThrow("lvCost")
            while (cursor.moveToNext()) {
                configCount++
                val sn = cursor.getInt(snIndex)
                val level = cursor.getInt(levelIndex)
                val group = cursor.getInt(groupIndex)
                val magicId = cursor.getInt(magicIndex)
                require(sn > 0 && level > 0 && group > 0 && magicId > 0) {
                    "Invalid original $SOURCE_TABLE identity at row SN=$sn"
                }
                require(!cursor.isNull(costIndex)) {
                    "Original $SOURCE_TABLE.lvCost is NULL for SN=$sn"
                }
                val blob = cursor.getBlob(costIndex)
                decodeLvCost(blob, sn).forEach { (costKey, amount) ->
                    rows += MagicCostRow(sn, group, level, magicId, costKey, amount)
                }
                keyToGroup[sn] = group
                keyToGroup[group] = group
                keyToGroup[magicId] = group
            }
        }
        require(configCount == EXPECTED_CONFIG_ROWS) {
            "Original $SOURCE_TABLE row count mismatch: expected=$EXPECTED_CONFIG_ROWS actual=$configCount"
        }
        require(rows.size == EXPECTED_COST_ROWS) {
            "Original $SOURCE_TABLE decoded cost-row count mismatch: expected=$EXPECTED_COST_ROWS actual=${rows.size}"
        }
        rows.groupBy { it.groupId }.forEach { (group, values) -> byGroup[group] = values }
        loaded = true
    }

    fun group(context: Context, magicSn: Int): Int {
        load(context)
        return keyToGroup[magicSn] ?: 0
    }

    fun rows(context: Context, group: Int): List<MagicCostRow> {
        load(context)
        return byGroup[group].orEmpty()
    }

    /** Only explicit source rows define a cost; no guessed copper fallback is applied. */
    fun costsForLevel(rows: List<MagicCostRow>, level: Int): Map<Int, Long> =
        rows.asSequence().filter { it.level == level && it.costValue > 0L }
            .groupBy { it.costKey }
            .mapValues { (_, entries) -> entries.sumOf { it.costValue } }
}
