package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Lossless, client-authoritative rows from conf_MagicUpgradeGroup.
 * lvCost remains a decoded integer vector; its gameplay meaning is deliberately
 * not inferred here until the matching client calculation is fully reproduced.
 */
internal data class MagicUpgradeGroupDefinition(
    val sn: Int,
    val level: Int,
    val group: Int,
    val magicId: Int,
    val upgradeLimit: Int,
    val lvCost: List<Int>,
    val basePower: Int,
    val addedPower: Int,
    val magicPassiveSn: Int
)

internal object MagicUpgradeGroupCatalog {
    private const val TABLE = "conf_MagicUpgradeGroup"
    private const val EXPECTED_ROWS = 440

    @Volatile private var loaded = false
    private val bySn = linkedMapOf<Int, MagicUpgradeGroupDefinition>()

    internal fun decodeCostArray(blob: ByteArray, source: String): List<Int> {
        require(blob.size >= 4 && blob.size % 4 == 0) { "$source is truncated" }
        val buffer = ByteBuffer.wrap(blob).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        require(count >= 0 && blob.size == 4 + count * 4) {
            "$source has invalid vector count=$count"
        }
        return List(count) { buffer.int }
    }

    @Synchronized private fun load(context: Context) {
        if (loaded) return
        val parsed = linkedMapOf<Int, MagicUpgradeGroupDefinition>()
        OriginalClientConfigCatalog.query(
            context, TABLE,
            arrayOf("sn", "level", "group", "magicId", "upgradeLimit", "lvCost",
                "basePower", "addedPower", "magicPassiveSn")
        ).use { cursor ->
            val columns = listOf("sn", "level", "group", "magicId", "upgradeLimit",
                "lvCost", "basePower", "addedPower", "magicPassiveSn")
                .associateWith { cursor.getColumnIndexOrThrow(it) }
            while (cursor.moveToNext()) {
                val sn = cursor.getInt(columns.getValue("sn"))
                val costColumn = columns.getValue("lvCost")
                require(sn > 0 && !cursor.isNull(costColumn)) {
                    "Invalid original $TABLE row SN=$sn"
                }
                val row = MagicUpgradeGroupDefinition(
                    sn = sn,
                    level = cursor.getInt(columns.getValue("level")),
                    group = cursor.getInt(columns.getValue("group")),
                    magicId = cursor.getInt(columns.getValue("magicId")),
                    upgradeLimit = cursor.getInt(columns.getValue("upgradeLimit")),
                    lvCost = decodeCostArray(cursor.getBlob(costColumn), "$TABLE.lvCost SN=$sn"),
                    basePower = cursor.getInt(columns.getValue("basePower")),
                    addedPower = cursor.getInt(columns.getValue("addedPower")),
                    magicPassiveSn = cursor.getInt(columns.getValue("magicPassiveSn"))
                )
                require(row.level > 0 && row.group > 0 && row.magicId > 0 &&
                    row.upgradeLimit >= 0 && row.lvCost.isNotEmpty()) {
                    "Invalid original $TABLE values SN=$sn"
                }
                require(parsed.put(sn, row) == null) { "Duplicate original $TABLE SN=$sn" }
            }
        }
        require(parsed.size == EXPECTED_ROWS) {
            "Original $TABLE row count mismatch: expected=$EXPECTED_ROWS actual=${parsed.size}"
        }
        bySn.putAll(parsed)
        loaded = true
    }

    fun rows(context: Context): List<MagicUpgradeGroupDefinition> {
        load(context)
        return bySn.values.toList()
    }

    fun get(context: Context, sn: Int): MagicUpgradeGroupDefinition? {
        load(context)
        return bySn[sn]
    }
}
