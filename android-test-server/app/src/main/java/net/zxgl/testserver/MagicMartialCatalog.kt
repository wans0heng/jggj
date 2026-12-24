package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Raw, validated views of the client's martial-arts grouping and unlock rules.
 * The catalog deliberately preserves source enum values: their gameplay meaning
 * must be established from client protocol/IL before server behavior is attached.
 */
internal data class MagicGroupDefinition(
    val sn: Int,
    val allMagicIds: List<Int>,
    val arrangeIds: List<Int>,
    val magicIds: List<Int>,
    val justArrangeIds: List<Int>,
    val evilArrangeIds: List<Int>
)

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
        OriginalClientConfigCatalog.query(
            context, GROUP_TABLE,
            arrayOf("sn", "magicAll", "magicArrange", "magics", "magicJustArrange", "magicEvilArrange")
        ).use { cursor ->
            val snColumn = cursor.getColumnIndexOrThrow("sn")
            val blobColumns = listOf("magicAll", "magicArrange", "magics", "magicJustArrange", "magicEvilArrange")
                .associateWith { cursor.getColumnIndexOrThrow(it) }
            while (cursor.moveToNext()) {
                val sn = cursor.getInt(snColumn)
                require(sn > 0 && blobColumns.values.none { cursor.isNull(it) }) {
                    "Invalid original $GROUP_TABLE row SN=$sn"
                }
                fun ids(column: String): List<Int> =
                    decodeIntArray(cursor.getBlob(blobColumns.getValue(column)), "$GROUP_TABLE.$column SN=$sn")
                val definition = MagicGroupDefinition(
                    sn = sn,
                    allMagicIds = ids("magicAll"),
                    arrangeIds = ids("magicArrange"),
                    magicIds = ids("magics"),
                    justArrangeIds = ids("magicJustArrange"),
                    evilArrangeIds = ids("magicEvilArrange")
                )
                require(definition.magicIds.isNotEmpty() && definition.allMagicIds.isNotEmpty()) {
                    "$GROUP_TABLE has an empty core group SN=$sn"
                }
                require(parsedGroups.put(sn, definition) == null) {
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
        parsedGroups.values.forEach { group ->
            // Every ID in all five original client arrays was decoded and verified
            // against the 264 source unlock rows; keep this as a startup invariant.
            val referenced = group.allMagicIds + group.arrangeIds + group.magicIds +
                group.justArrangeIds + group.evilArrangeIds
            require(referenced.all { it in parsedUnlocks }) {
                "Original $GROUP_TABLE SN=${group.sn} references an absent $UNLOCK_TABLE entry"
            }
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

    /**
     * A martial unlock SN is not automatically a wrapper SN. This returns only
     * exact-SN joins against the client's wrapper catalog, never guessed mappings.
     */
    fun directlyMappedWrappers(context: Context): List<Pair<MagicUnlockDefinition, MagicDefinition>> {
        load(context)
        return unlocks.values.mapNotNull { row ->
            MagicCatalog.get(context, row.sn)?.let { row to it }
        }
    }

    /** Exact-SN joins that also have an executable combat definition. */
    fun directlyMappedCombatSkills(
        context: Context
    ): List<Triple<MagicUnlockDefinition, MagicDefinition, MagicCombatDefinition>> =
        directlyMappedWrappers(context).mapNotNull { (unlock, wrapper) ->
            MagicCombatCatalog.get(context, unlock.sn)?.let { Triple(unlock, wrapper, it) }
        }
}
