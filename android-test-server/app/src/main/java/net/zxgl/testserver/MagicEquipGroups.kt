package net.zxgl.testserver

/** Select one persisted skill group without reviving a cleared group. */
internal fun selectMagicEquipGroup(
    groups: Map<Int, List<Int>>,
    group: Int,
    fallbackToOtherGroups: Boolean = true
): List<Int> {
    val requested = groups[group]
    if (requested != null) {
        if (requested.isNotEmpty()) return requested
        if (!fallbackToOtherGroups) return emptyList()
    } else if (!fallbackToOtherGroups) {
        return emptyList()
    }
    return groups.toSortedMap().values.firstOrNull { it.isNotEmpty() } ?: emptyList()
}
