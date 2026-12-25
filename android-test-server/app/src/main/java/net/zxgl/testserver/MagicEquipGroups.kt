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

/** Birth skill 101 is shown only before any slot state has ever been persisted. */
internal fun selectMagicEquipSnapshot(
    hasPersistedState: Boolean,
    groups: Map<Int, List<Int>>,
    initialSkillLevel: Int,
    defaultGroup: Int = 1
): List<Int> {
    if (!hasPersistedState) return if (initialSkillLevel >= 1) listOf(101) else emptyList()
    return selectMagicEquipGroup(groups, defaultGroup, fallbackToOtherGroups = false)
}

/**
 * The client sends one int32 per visible slot and uses -1 for an empty slot.
 * Empty sentinels must not be validated or persisted as learned skill SNs.
 */
internal fun normalizeMagicEquipRequestSlots(requested: List<Int>): List<Int> =
    requested.filter { it != -1 }

/** Select the highest learned wrapper level for each client-facing skill ID. */
internal fun learnedWrapperIndex(entries: List<Triple<Int, Int, Int>>): Map<Int, Int> =
    entries.sortedWith(compareByDescending<Triple<Int, Int, Int>> { it.second }.thenBy { it.third })
        .distinctBy { it.first }
        .associate { (skillId, _, wrapperSn) -> skillId to wrapperSn }

/**
 * Client combat-bar entries are skill IDs, while role_magic and persisted slot
 * snapshots are keyed by conf_MagicWrapper SN. Resolve only against skills the
 * role has actually learned; keep direct wrapper-SN input for legacy clients.
 */
internal fun resolveMagicEquipRequestSns(
    requested: List<Int>,
    learnedWrapperSns: Set<Int>,
    learnedWrapperBySkillId: Map<Int, Int>
): List<Int>? = requested.map { value ->
    when {
        value in learnedWrapperSns -> value
        learnedWrapperBySkillId.containsKey(value) -> learnedWrapperBySkillId.getValue(value)
        else -> return null
    }
}

/** Skill types included by the client-facing ordinary martial-skill slot protocol. */
internal fun isMagicEquipSkillTypeAllowed(skillType: Int): Boolean = skillType in setOf(1, 2, 3)


/** Remaining ordinary skill slots are derived from occupied, non-empty entries. */
internal fun remainingMagicSlotCount(totalSlots: Int, usedSlots: Int): Int =
    (totalSlots.coerceAtLeast(0) - usedSlots.coerceAtLeast(0)).coerceAtLeast(0)
