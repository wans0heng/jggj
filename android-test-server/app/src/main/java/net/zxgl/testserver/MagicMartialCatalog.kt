package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Raw, validated views of the client's martial-arts grouping and unlock rules.
 * The catalog deliberately preserves source enum values: their gameplay meaning
 * must be established from client protocol/IL before server behavior is attached.
 */
internal data class MagicGroupDefinition(val sn: Int, val magicIds: List<Int>)

internal data class MagicUnlockDefinition(
    val sn: Int,
    val martialId: Int,
    val assemble: Int,
    val unlockType: Int,
    val unlockLevel: Int,
    val snMapping: Int,
    val skillLevelMax: Int,
    val bindGodWeaponUnit: Int
)

internal object MagicMartialCatalog {
    private const val GROUP_TABLE = "conf_MagicGroup"
    private const val UNLOCK_TABLE = "conf_MagicUnlock"
    private const val EXPECTED_GROUP_ROWS = 5
    private const val EXPECTED_UNLOCK_ROWS = 264

    @Volatile private var loaded = false
    private val groups = linkedMapOf<Int, MagicGroupDefinition>()
    private val unlocks = linkedMapOf<Int, MagicUnlockDefinition>()

    /** Client serialized int[]: little-endian count followed by exactly count int32 values. */
    internal fun decodeIntArray(blob: ByteArray, source: String): List<Int> {
        require(blob.size >= 4 && blob.size % 4 == 0) { "$source is truncated" }
        val buffer = ByteBuffer.wrap(blob).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        require(count >= 0 && blob.size == 4 + count * 4) {
            "$source has invalid int-array count=$count"
        }
        return List(count) { buffer.int }.also { values ->
            require(values.all { it > 0 }) { "$source contains a non-positive id" }
        }
    }

    @Synchronized private fun load(context: Context) {
        if (loaded) return

        val parsedGroups = linkedMapOf<Int, MagicGroupDefinition>()
        OriginalClientConfigCatalog.query(context, GROUP_TABLE, arrayOf("sn", "magics")).use { cursor ->
            val snColumn = cursor.getColumnIndexOrThrow("sn")
            val magicsColumn = cursor.getColumnIndexOrThrow("magics")
            while (cursor.moveToNext()) {
                val sn = cursor.getInt(snColumn)
                require(sn > 0 && !cursor.isNull(magicsColumn)) {
                    "Invalid original $GROUP_TABLE row SN=$sn"
                }
                val ids = decodeIntArray(cursor.getBlob(magicsColumn), "$GROUP_TABLE.magics SN=$sn")
                require(ids.isNotEmpty()) { "$GROUP_TABLE has an empty martial group SN=$sn" }
                require(parsedGroups.put(sn, MagicGroupDefinition(sn, ids)) == null) {
                    "Duplicate original $GROUP_TABLE SN=$sn"
                }
            }
        }
        require(parsedGroups.size == EXPECTED_GROUP_ROWS) {
            "Original $GROUP_TABLE row count mismatch: expected=$EXPECTED_GROUP_ROWS actual=${parsedGroups.size}"
        }

        val parsedUnlocks = linkedMapOf<Int, MagicUnlockDefinition>()
        OriginalClientConfigCatalog.query(
            context, UNLOCK_TABLE,
            arrayOf("sn", "MartialId", "assemble", "unlockType", "unlockLv",
                "snMaping", "skilllvmax", "bindGodWeaponunit")
        ).use { cursor ->
            val columns = listOf("sn", "MartialId", "assemble", "unlockType", "unlockLv",
                "snMaping", "skilllvmax", "bindGodWeaponunit").associateWith {
                cursor.getColumnIndexOrThrow(it)
            }
            while (cursor.moveToNext()) {
                val row = MagicUnlockDefinition(
                    sn = cursor.getInt(columns.getValue("sn")),
                    martialId = cursor.getInt(columns.getValue("MartialId")),
                    assemble = cursor.getInt(columns.getValue("assemble")),
                    unlockType = cursor.getInt(columns.getValue("unlockType")),
                    unlockLevel = cursor.getInt(columns.getValue("unlockLv")),
                    snMapping = cursor.getInt(columns.getValue("snMaping")),
                    skillLevelMax = cursor.getInt(columns.getValue("skilllvmax")),
                    bindGodWeaponUnit = cursor.getInt(columns.getValue("bindGodWeaponunit"))
                )
                require(row.sn > 0 && row.martialId >= 0 && row.assemble in 0..1 &&
                    row.unlockType > 0 && row.unlockLevel >= 0 && row.snMapping >= 0 &&
                    row.skillLevelMax > 0 && row.bindGodWeaponUnit in 0..1) {
                    "Invalid original $UNLOCK_TABLE row SN=${row.sn}"
                }
                require(parsedUnlocks.put(row.sn, row) == null) {
                    "Duplicate original $UNLOCK_TABLE SN=${row.sn}"
                }
            }
        }
        require(parsedUnlocks.size == EXPECTED_UNLOCK_ROWS) {
            "Original $UNLOCK_TABLE row count mismatch: expected=$EXPECTED_UNLOCK_ROWS actual=${parsedUnlocks.size}"
        }

        groups.putAll(parsedGroups)
        unlocks.putAll(parsedUnlocks)
        loaded = true
    }

    fun group(context: Context, sn: Int): MagicGroupDefinition? {
        load(context)
        return groups[sn]
    }

    fun groups(context: Context): List<MagicGroupDefinition> {
        load(context)
        return groups.values.toList()
    }

    fun unlock(context: Context, sn: Int): MagicUnlockDefinition? {
        load(context)
        return unlocks[sn]
    }

    fun unlocks(context: Context): List<MagicUnlockDefinition> {
        load(context)
        return unlocks.values.toList()
    }
}
