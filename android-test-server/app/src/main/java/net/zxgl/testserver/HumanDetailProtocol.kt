package net.zxgl.testserver

/**
 * Original-client 30370/30371 wire contract.
 *
 * This codec deliberately builds only the equipment-detail branch. The full
 * SCQueryHumanDetail also has role summary/attributes/fashion/etc.; callers must
 * not treat this partial payload as a complete production handler.
 */
internal object HumanDetailProtocol {
    const val CS_QUERY_HUMAN_DETAIL = 30370
    const val SC_QUERY_HUMAN_DETAIL = 30371

    data class MagicTreasureView(
        val itemId: Long,
        val itemSn: Int,
        val level: Int,
        val exp: Long,
        val energy: Long,
        val ownerName: String,
        val createSn: Int,
        val ownerRoleId: Long,
        val firstExSkill: Int,
        val baseAttributes: List<Float>,
        val levelAttributes: List<Float>,
        val bloodRefine: List<Float>
    )

    fun decodeRequest(payload: ByteArray): Long? {
        val fields = ProtoWireRuntime.decode(payload)
        return ProtoWireRuntime.varint(fields, 1)?.takeIf { it > 0L }
    }

    /** Encode DItem field 19 -> DMagicWeaponInfo fields 1..8, inside response field 4. */
    fun encodeEquipmentDetail(items: List<MagicTreasureView>): ByteArray {
        require(items.all {
            it.itemId > 0L && it.ownerRoleId > 0L && it.firstExSkill > 0 && MagicWeaponEnergyCatalog.isMagicWeapon(it.itemSn) &&
                it.level in 1..31 && it.exp >= 0L && it.energy >= 0L &&
                it.baseAttributes.size == 9 && it.levelAttributes.size == 9 &&
                it.bloodRefine.size == 9 &&
                (it.baseAttributes + it.levelAttributes + it.bloodRefine).all(Float::isFinite)
        }) { "Invalid remote magic treasure detail" }

        val roleEquipInfo = ProtoWireRuntime.Writer()
        for (item in items) {
            val magic = ProtoWireRuntime.Writer().apply {
                int32(1, item.level)
                int64(2, item.exp)
                int64(3, item.energy)
                string(4, item.ownerName)
                int32(5, item.createSn)
                floatArray(6, item.baseAttributes)
                floatArray(7, item.levelAttributes)
                floatArray(8, item.bloodRefine)
                // The original client iterates ExSkillList without a null check.
                bytes(9, ProtoWireRuntime.Writer().apply {
                    int32(1, item.firstExSkill)
                    int32(2, 0)
                }.toByteArray())
                int32(11, 0) // QiGuangSn; no fabricated enchant marker
                int64(12, item.ownerRoleId)
            }.toByteArray()
            val dItem = ProtoWireRuntime.Writer().apply {
                int64(1, item.itemId)
                int32(2, item.itemSn)
                int32(3, 1)
                enum(7, 3) // EBagType.Equipment, source value 3
                bytes(19, magic)
            }.toByteArray()
            roleEquipInfo.bytes(1, dItem)
        }
        return ProtoWireRuntime.Writer().apply {
            bytes(4, roleEquipInfo.toByteArray())
        }.toByteArray()
    }
}
