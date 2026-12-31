package net.zxgl.testserver

/** Resolves the nine-cell magic-treasure cultivate request independently of ordinary martial skills. */
internal object MagicTreasureCultivateEquip {
    data class ResolvedSkill(val skillId: Int, val masteryLevel: Int, val wrapperSn: Int)

    // Original conf_Param.Skill_slots_number=10; the cultivate page has three groups of nine cells.
    fun isRequest(requestedSlotCount: Int, ordinarySlotLimit: Int): Boolean =
        requestedSlotCount == 9 && ordinarySlotLimit == 10

    fun resolve(
        wornTreasureSn: Int,
        group: Int,
        skillIds: List<Int>,
        wrapperLookup: (skillId: Int, masteryLevel: Int) -> MagicDefinition?
    ): List<ResolvedSkill>? {
        if (wornTreasureSn !in MagicWeaponSkillPoolCatalog.weaponSns()) return null
        if (group !in 1..3 || skillIds.size != 9 || skillIds.any { it < -1 }) return null
        val occupied = skillIds.filter { it != -1 }
        if (occupied.distinct().size != occupied.size) return null
        val sourceSkills = MagicWeaponSkillPoolCatalog.poolIdsForWeapon(wornTreasureSn)
            .flatMap { MagicWeaponSkillPoolCatalog.skills(it) }
            .associateBy { it.skillId }
        val resolved = mutableListOf<ResolvedSkill>()
        for (skillId in occupied) {
            val poolSkill = sourceSkills[skillId] ?: return null
            val wrapper = wrapperLookup(skillId, poolSkill.masteryLevel) ?: return null
            if (wrapper.skillId != skillId || wrapper.level != poolSkill.masteryLevel ||
                wrapper.skillType != 4 || wrapper.sn <= 0) return null
            resolved += ResolvedSkill(skillId, poolSkill.masteryLevel, wrapper.sn)
        }
        return resolved
    }
}
