package net.zxgl.testserver

/**
 * Validates the parallel repeated fields of CSPutOnEquipment (37402).
 * A null or zero slot means the client could not resolve a slot locally;
 * the server resolves it from the item's authoritative equipment metadata.
 * Entries are never compacted independently.
 */
internal data class EquipmentPutOnRequestEntry(
    val itemId: Long,
    val requestedSlot: Int?
)

internal object EquipmentPutOnRequest {
    /** Field 2 is the client slot SN from conf_EquipmentPos; 31 is equipType, not slot SN. */
    fun isMagicWeaponSlotCompatible(requestedSlot: Int?): Boolean =
        requestedSlot == null || requestedSlot == 311

    fun parse(itemIds: List<Long>, requestedSlots: List<Int>): List<EquipmentPutOnRequestEntry>? {
        if (itemIds.isEmpty() || itemIds.size > 32) return null
        if (itemIds.any { it <= 0L } || itemIds.distinct().size != itemIds.size) return null
        if (requestedSlots.isNotEmpty() && requestedSlots.size != itemIds.size) return null
        if (requestedSlots.any { it < 0 } || requestedSlots.filter { it > 0 }.distinct().size != requestedSlots.count { it > 0 }) return null
        return itemIds.mapIndexed { index, itemId ->
            val slot = requestedSlots.getOrNull(index)
            EquipmentPutOnRequestEntry(itemId, slot?.takeIf { it > 0 })
        }
    }
}
