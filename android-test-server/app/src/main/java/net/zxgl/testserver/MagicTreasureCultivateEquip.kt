package net.zxgl.testserver

/** Resolves the nine-cell magic-treasure cultivate request independently of ordinary martial skills. */
internal object MagicTreasureCultivateEquip {
    data class ResolvedSkill(val loc: Int, val skillId: Int, val masteryLevel: Int, val wrapperSn: Int)

    // The treasure cultivate page uses three independent nine-cell groups (5/6/7).
    // Ordinary skill programmes are groups 1/2 and always normalize to ten cells.
    fun isRequest(group: Int, requestedSlotCount: Int, ordinarySlotLimit: Int): Boolean =
        group in 5..7

    /** SlotGroup 5/6/7 maps to persistent database Loc ranges 200/209/218. */
    fun locForGroupSlot(group: Int, slotIndex: Int): Int? {
        if (group !in 5..7 || slotIndex !in 0..8) return null
        return 200 + (group - 5) * 9 + slotIndex
    }

    /**
     * DMagicSlot.Loc is the client-visible cell index (0..8), not the persistent
     * database key (200..226). Convert the group-specific DB key before 32908 encoding.
     */
    fun wireLocForDatabaseLoc(group: Int, databaseLoc: Int): Int? {
        val firstDatabaseLoc = locForGroupSlot(group, 0) ?: return null
        val slotIndex = databaseLoc - firstDatabaseLoc
        return slotIndex.takeIf { it in 0..8 }
    }

    fun resolve(
        wornTreasureSn: Int,
        group: Int,
        skillIds: List<Int>,
        wrapperLookup: (skillId: Int, masteryLevel: Int) -> MagicDefinition?
    ): List<ResolvedSkill>? {
        if (wornTreasureSn !in MagicWeaponSkillPoolCatalog.weaponSns()) return null
        if (group !in 5..7 || skillIds.size != 9 || skillIds.any { it < -1 }) return null
        val occupied = skillIds.filter { it != -1 }
        if (occupied.distinct().size != occupied.size) return null
        // Intrinsic ExSkillList entries are automatic treasure skills. They must
        // never be accepted as manually equipped cultivate-slot skills.
        val sourceSkills = MagicWeaponSkillPoolCatalog.poolIdsForWeapon(wornTreasureSn)
            .flatMap { MagicWeaponSkillPoolCatalog.skills(it) }
            .associateBy { it.skillId }
        val resolved = mutableListOf<ResolvedSkill>()
        skillIds.forEachIndexed { slotIndex, skillId ->
            if (skillId == -1) return@forEachIndexed
            val poolSkill = sourceSkills[skillId] ?: return null
            val wrapper = wrapperLookup(skillId, poolSkill.masteryLevel) ?: return null
            if (wrapper.skillId != skillId || wrapper.level != poolSkill.masteryLevel ||
                wrapper.sn <= 0) return null
            resolved += ResolvedSkill(locForGroupSlot(group, slotIndex) ?: return null, skillId, poolSkill.masteryLevel, wrapper.sn)
        }
        return resolved
    }
}
