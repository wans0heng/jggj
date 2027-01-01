package net.zxgl.testserver

/** Resolves the nine-cell magic-treasure cultivate request independently of ordinary martial skills. */
internal object MagicTreasureCultivateEquip {
    data class ResolvedSkill(val loc: Int, val skillId: Int, val masteryLevel: Int, val wrapperSn: Int)

    // The original AFK/cultivate page has three independent nine-cell groups (5/6/7).
    // The first two cells in each group are system-owned treasure-skill cells; only
    // cells 3..9 accept manually selected cultivate skills.
    fun isRequest(group: Int, requestedSlotCount: Int, ordinarySlotLimit: Int): Boolean =
        group in 5..7

    /** Original client SlotGroup 5/6/7 maps to Loc ranges 200/209/218. */
    fun locForGroupSlot(group: Int, slotIndex: Int): Int? {
        if (group !in 5..7 || slotIndex !in 0..8) return null
        return 200 + (group - 5) * 9 + slotIndex
    }

    fun resolve(
        wornTreasureSn: Int,
        group: Int,
        skillIds: List<Int>,
        intrinsicSkills: List<Pair<Int, Int>> = emptyList(),
        wrapperLookup: (skillId: Int, masteryLevel: Int) -> MagicDefinition?
    ): List<ResolvedSkill>? {
        if (wornTreasureSn !in MagicWeaponSkillPoolCatalog.weaponSns()) return null
        if (group !in 5..7 || skillIds.size != 9 || skillIds.any { it < -1 }) return null
        // Client IL OnClickMagicTreasureCell blocks the first two cells. They are
        // populated from the currently worn treasure's ExSkillList, never from requests.
        if (skillIds[0] != -1 || skillIds[1] != -1) return null
        if (intrinsicSkills.size > 2) return null
        val intrinsicIds = intrinsicSkills.map { it.first }
        if (intrinsicIds.any { it <= 0 } || intrinsicIds.distinct().size != intrinsicIds.size) return null

        val sourceSkills = MagicWeaponSkillPoolCatalog.poolIdsForWeapon(wornTreasureSn)
            .flatMap { MagicWeaponSkillPoolCatalog.skills(it) }
            .associateBy { it.skillId }
        val resolved = mutableListOf<ResolvedSkill>()
        intrinsicSkills.forEachIndexed { slotIndex, (skillId, masteryLevel) ->
            val wrapper = wrapperLookup(skillId, masteryLevel)
                ?.takeIf { it.skillType == 5 && it.skillId == skillId &&
                    it.level == masteryLevel && it.sn > 0 } ?: return null
            resolved += ResolvedSkill(
                locForGroupSlot(group, slotIndex) ?: return null,
                skillId, masteryLevel, wrapper.sn
            )
        }

        val manualIds = skillIds.drop(2).filter { it != -1 }
        if ((intrinsicIds + manualIds).distinct().size != intrinsicIds.size + manualIds.size) return null
        if (manualIds.distinct().size != manualIds.size) return null
        skillIds.forEachIndexed { slotIndex, skillId ->
            if (slotIndex < 2 || skillId == -1) return@forEachIndexed
            val poolSkill = sourceSkills[skillId] ?: return null
            val wrapper = wrapperLookup(skillId, poolSkill.masteryLevel) ?: return null
            if (wrapper.skillId != skillId || wrapper.level != poolSkill.masteryLevel ||
                wrapper.sn <= 0 || wrapper.skillType == 5) return null
            resolved += ResolvedSkill(
                locForGroupSlot(group, slotIndex) ?: return null,
                skillId, poolSkill.masteryLevel, wrapper.sn
            )
        }
        return resolved
    }
}
