package net.zxgl.testserver

import android.content.Context

/**
 * Equipment attribute activation is intentionally disabled.
 *
 * The current server must not infer character-stat keys from the original client's
 * equipment panel mapping or from baseAttrSectionMin. Keep equipment ownership,
 * slot synchronization and model appearance independent from stat activation.
 *
 * Re-enable only after an independently verified server-side attribute schema and
 * combat/UI contract have been documented and tested.
 */
internal object EquipmentAttributeCatalog {
    /**
     * No equipment attribute bonuses are currently applied to server character stats.
     * The context and equipped items are retained in the signature to avoid changing
     * existing call sites while the stat schema is being independently investigated.
     */
    fun bonus(context: Context, equipped: List<GameDatabase.EquippedItem>): Map<Int, Float> =
        emptyMap()

    /** Kept for focused tests and callers that aggregate a supplied catalog. */
    internal fun bonusFor(
        itemSns: List<Int>,
        catalog: Map<Int, Map<Int, Float>>
    ): Map<Int, Float> = emptyMap()
}
