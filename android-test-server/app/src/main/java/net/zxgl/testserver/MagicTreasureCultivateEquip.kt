package net.zxgl.testserver

/** Resolves the nine-cell magic-treasure cultivate request independently of ordinary martial skills. */
internal object MagicTreasureCultivateEquip {
    data class ResolvedSkill(val loc: Int, val skillId: Int, val masteryLevel: Int, val wrapperSn: Int)

    // The client sends its SlotGroup value unchanged. Do not confuse it with a zero-based
    // UI tab index: observed magic-treasure requests use group=5.
    fun isRequest(requestedSlotCount: Int, ordinarySlotLimit: Int): Boolean =
        requestedSlotCount == 9 && ordinarySlotLimit == 10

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
        val occupied = skillIds.filter { it != -1 }
        if (occupied.distinct().size != occupied.size) return null
        // Cultivate slots can contain both pool candidates and the weapon's own
        // source-verified ExSkillList (for example 100001:1 on item 70013111).
        // The latter is not a member of the random skill pools but is still a
        // legitimate intrinsic treasure skill.
        val sourceSkills = (
            MagicWeaponSkillPoolCatalog.poolIdsForWeapon(wornTreasureSn)
                .flatMap { MagicWeaponSkillPoolCatalog.skills(it) } +
                intrinsicSkills.map { (skillId, level) -> MagicWeaponSkillPoolCatalog.Skill(skillId, level) }
            ).associateBy { it.skillId }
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
