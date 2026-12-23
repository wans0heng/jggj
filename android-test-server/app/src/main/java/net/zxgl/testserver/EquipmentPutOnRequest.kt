package net.zxgl.testserver

/**
 * Validates the parallel repeated fields of CSPutOnEquipment (37402).
 * A null slot list means the client omitted field 2; otherwise it must align
 * one-to-one with field 1. Entries are never compacted independently.
 */
internal data class EquipmentPutOnRequestEntry(
    val itemId: Long,
    val requestedSlot: Int?
)

internal object EquipmentPutOnRequest {
    /** The client may send either the dedicated slot ID (311) or its equipType (31). */
    fun isMagicWeaponSlotCompatible(requestedSlot: Int?): Boolean =
        requestedSlot == null || requestedSlot == 311 || requestedSlot == 31

    fun parse(itemIds: List<Long>, requestedSlots: List<Int>): List<EquipmentPutOnRequestEntry>? {
        if (itemIds.isEmpty() || itemIds.size > 32) return null
        if (itemIds.any { it <= 0L } || itemIds.distinct().size != itemIds.size) return null
        if (requestedSlots.isNotEmpty() && requestedSlots.size != itemIds.size) return null
        if (requestedSlots.any { it <= 0 } || requestedSlots.distinct().size != requestedSlots.size) return null
        return itemIds.mapIndexed { index, itemId ->
            EquipmentPutOnRequestEntry(itemId, requestedSlots.getOrNull(index))
        }
    }
}
