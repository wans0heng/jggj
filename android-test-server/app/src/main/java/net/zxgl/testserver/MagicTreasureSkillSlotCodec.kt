package net.zxgl.testserver

/** Runtime SkillMgr indices reserved by the original magic-treasure page. */
internal data class MagicTreasureIntrinsicSkill(
    val skillId: Int,
    val level: Int,
    val wrapperSn: Int
)

internal data class MagicTreasureSkillSlot(
    val index: Int,
    val skill: MagicTreasureIntrinsicSkill
)

internal object MagicTreasureSkillSlotCodec {
    const val FIRST_SLOT_INDEX = 200
    const val SLOT_COUNT = 2

    fun slots(skills: List<MagicTreasureIntrinsicSkill>): List<MagicTreasureSkillSlot> {
        require(skills.size <= SLOT_COUNT) {
            "Original magic-treasure page has only $SLOT_COUNT intrinsic skill slots"
        }
        skills.forEach {
            require(it.skillId > 0 && it.level > 0 && it.wrapperSn > 0) {
                "Invalid intrinsic magic-treasure skill: $it"
            }
        }
        return skills.mapIndexed { index, skill ->
            MagicTreasureSkillSlot(FIRST_SLOT_INDEX + index, skill)
        }
    }

    /** SCMagicQuery.field1 repeated DMagicSlot entries, appended to ordinary slots. */
    fun encode(skills: List<MagicTreasureIntrinsicSkill>): ByteArray {
        val writer = ProtoWireRuntime.Writer()
        slots(skills).forEach { slot ->
            writer.bytes(1, ProtoWireRuntime.Writer().apply {
                int32(1, slot.index)
                bytes(2, ProtoWireRuntime.Writer().apply {
                    int32(1, slot.skill.skillId)
                    int32(2, slot.skill.level)
                    bool(3, true)
                    int32(4, slot.skill.wrapperSn)
                    bool(5, false)
                }.toByteArray())
            }.toByteArray())
        }
        return writer.toByteArray()
    }
}
