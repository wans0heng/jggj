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
 * Empty sentinels must retain their indexes but are excluded from skill validation.
 */
internal fun normalizeMagicEquipRequestSlots(requested: List<Int>, slotLimit: Int = 10): List<Int> {
    require(slotLimit == 10) { "The ordinary skill assembly protocol has exactly ten slots" }
    require(requested.size <= slotLimit) { "Too many ordinary skill slots: ${requested.size}" }
    require(requested.all { it >= -1 }) { "Invalid ordinary skill slot sentinel" }
    // Protobuf repeated fields may omit trailing empty cells. Restore the fixed
    // ten-cell client layout so a short payload never changes the meaning of Loc.
    return requested + List(slotLimit - requested.size) { -1 }
}

/** Preserve the client's visible slot indexes while omitting empty sentinels from wire entries. */
/**
 * UIInfo_SkillAssemble reads the first programme at Loc 1..10 and the
 * second programme at Loc 21..30. Request array indexes are zero-based;
 * DMagicSlot.Loc is not. Keep the two coordinate systems separate.
 */
internal fun magicEquipSlotLocations(slots: List<Int>, group: Int = 1): Map<Int, Int> {
    val firstLoc = when (group) {
        1 -> 1
        2 -> 21
        else -> throw IllegalArgumentException("Unsupported ordinary skill equip group: $group")
    }
    return slots.withIndex()
        .filter { it.value != -1 }
        .associate { it.value to (firstLoc + it.index) }
}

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
        value == -1 -> -1
        value in learnedWrapperSns -> value
        learnedWrapperBySkillId.containsKey(value) -> learnedWrapperBySkillId.getValue(value)
        else -> return null
    }
}

/**
 * Resolve a client skillId to the strongest learned wrapper. A role can retain
 * several wrapper SNs for one skillId; never let Map.toMap() choose one by
 * iteration order. Higher configured wrapper level wins, with SN as a stable
 * tie-breaker.
 */
internal fun resolveLearnedWrapperBySkillId(
    learnedWrappers: List<Triple<Int, Int, Int>>
): Map<Int, Int> = learnedWrappers
    .groupBy { it.first }
    .mapValues { (_, wrappers) ->
        wrappers.maxWith(compareBy<Triple<Int, Int, Int>> { it.third }.thenBy { it.second }).second
    }

/** Skill types included by the client-facing ordinary martial-skill slot protocol. */
internal fun isMagicEquipSkillTypeAllowed(skillType: Int): Boolean = skillType in setOf(1, 2, 3)


/**
 * The client learned-skill collection is keyed by SkillId, not wrapper SN.
 * Emit only one wrapper per SkillId. If that skill is equipped, retain that
 * exact wrapper so its Loc survives client-side dictionary replacement;
 * otherwise select the highest learned wrapper level deterministically.
 */
internal fun selectMagicInfoWrapperSns(
    learnedWrappers: List<Triple<Int, Int, Int>>,
    equippedWrapperSns: Set<Int>
): List<Int> = learnedWrappers
    .groupBy { it.first }
    .toSortedMap()
    .values
    .map { wrappers ->
        wrappers.maxWith(
            compareBy<Triple<Int, Int, Int>> { it.second in equippedWrapperSns }
                .thenBy { it.third }
                .thenBy { it.second }
        ).second
    }
