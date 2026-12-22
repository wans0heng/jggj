package net.zxgl.testserver

/** Strict validation for CSTakeOffEquipment (37403) repeated slot IDs. */
internal object EquipmentTakeOffRequest {
    fun parse(slotIds: List<Int>): List<Int>? {
        if (slotIds.isEmpty() || slotIds.size > 32) return null
        if (slotIds.any { it <= 0 } || slotIds.distinct().size != slotIds.size) return null
        return slotIds.toList()
    }
}
