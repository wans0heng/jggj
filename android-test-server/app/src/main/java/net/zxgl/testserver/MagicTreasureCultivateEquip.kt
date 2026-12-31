package net.zxgl.testserver

/** Resolves the nine-cell magic-treasure cultivate request independently of ordinary martial skills. */
internal object MagicTreasureCultivateEquip {
    data class ResolvedSkill(val slotIndex: Int, val skillId: Int, val masteryLevel: Int, val wrapperSn: Int)

    // The client sends its SlotGroup value unchanged. Do not confuse it with a zero-based
    // UI tab index: observed magic-treasure requests use group=5.
    fun isRequest(requestedSlotCount: Int, ordinarySlotLimit: Int): Boolean =
        requestedSlotCount == 9 && ordinarySlotLimit == 10

    fun resolve(
        wornTreasureSn: Int,
        group: Int,
        skillIds: List<Int>,
        wrapperLookup: (skillId: Int, masteryLevel: Int) -> MagicDefinition?
    ): List<ResolvedSkill>? {
        if (wornTreasureSn !in MagicWeaponSkillPoolCatalog.weaponSns()) return null
        if (group < 0 || skillIds.size != 9 || skillIds.any { it < -1 }) return null
        val occupied = skillIds.filter { it != -1 }
        if (occupied.distinct().size != occupied.size) return null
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
            resolved += ResolvedSkill(slotIndex, skillId, poolSkill.masteryLevel, wrapper.sn)
        }
        return resolved
    }
}
