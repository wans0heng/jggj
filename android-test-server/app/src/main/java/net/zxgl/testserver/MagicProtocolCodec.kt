package net.zxgl.testserver

/**
 * Client ScriptLib wire contract:
 * CSMagicWrapperLearn(32942): field 1 skillID, field 2 nextLevel.
 * SCMagicWrapperLearn(32943): field 1 DMagicSlot, field 2 repeated slotIndexList,
 * field 3 repeated map-entry messages for addition levels.
 *
 * Client IL confirms SetAdditionLevel reads each field-3 entry's Key and Value
 * and assigns them into the role's addition-level dictionary. The generated
 * protobuf map-entry shape is key=int32 field 1, value=int32 field 2.
 */
internal data class MagicWrapperLearnRequest(val skillId: Int, val nextLevel: Int)

internal fun decodeMagicWrapperLearnRequest(body: ByteArray): MagicWrapperLearnRequest? {
    val fields = try { ProtoWireRuntime.decode(body) } catch (_: IllegalArgumentException) { return null }
    val skillId = ProtoWireRuntime.varint(fields, 1)?.toInt() ?: return null
    val nextLevel = ProtoWireRuntime.varint(fields, 2)?.toInt() ?: return null
    if (skillId <= 0 || nextLevel <= 0) return null
    return MagicWrapperLearnRequest(skillId, nextLevel)
}

internal fun encodeScMagicWrapperLearn(
    magicSlotPayload: ByteArray,
    slotIndexes: List<Int>,
    additionLevelsBySkillId: Map<Int, Int>
): ByteArray = ProtoWireRuntime.Writer().apply {
    bytes(1, magicSlotPayload)
    slotIndexes.forEach { int32(2, it) }
    additionLevelsBySkillId.forEach { (skillId, level) ->
        val entry = ProtoWireRuntime.Writer().apply {
            int32(1, skillId) // map entry key
            int32(2, level)   // map entry value
        }.toByteArray()
        bytes(3, entry)
    }
}.toByteArray()

/**
 * SCGetMagicInfo(32902), verified against the original client's SCGetMagicInfo.cs:
 * field 1 is repeated DMagicSlot; field 2 is repeated DIntKeyIntValue
 * (key=skillId, value=addition level).
 */
/** Encode DMagicSlot; a null location preserves the protobuf default Loc=-1. */
internal fun encodeDMagicSlot(magicPayload: ByteArray, loc: Int?): ByteArray =
    ProtoWireRuntime.Writer().apply {
        // DMagicSlot.Loc is required by the generated client protobuf schema.
        // -1 is the source client's sentinel for a learned but unequipped wrapper.
        int32(1, loc ?: -1)
        bytes(2, magicPayload)
    }.toByteArray()

internal fun encodeScGetMagicInfo(
    slotListPayload: ByteArray,
    additionLevelsBySkillId: Map<Int, Int>
): ByteArray = slotListPayload + ProtoWireRuntime.Writer().apply {
    additionLevelsBySkillId.toSortedMap().forEach { (skillId, level) ->
        val entry = ProtoWireRuntime.Writer().apply {
            int32(1, skillId)
            int32(2, level)
        }.toByteArray()
        bytes(2, entry)
    }
}.toByteArray()


/**
 * SCMagicQuery(61018), verified from the original SkillMgr.OnSCMagicQuery IL:
 * field 1 is repeated DMagicSlot, field 2 repeated cooldown entries,
 * and field 3 repeated overlay entries.
 */
internal fun encodeScMagicQuery(
    magicSlotListPayload: ByteArray,
    cooldownEntries: List<ByteArray> = emptyList(),
    overlayEntries: List<ByteArray> = emptyList()
): ByteArray = magicSlotListPayload + ProtoWireRuntime.Writer().apply {
    cooldownEntries.forEach { bytes(2, it) }
    overlayEntries.forEach { bytes(3, it) }
}.toByteArray()

/**
 * Validate the exact SCMagicEquip(32908) payload before it reaches the socket.
 * The original client declares DMagicSlot.Loc (field 1) and Magic (field 2)
 * required. Checking the assembled outer payload catches a missing/wrong-wire
 * nested field at the boundary where the client reports MergeFrom failures.
 */
internal fun validateScMagicEquipAckPayload(payload: ByteArray): Int {
    val fields = ProtoWireRuntime.decode(payload)
    require(ProtoWireRuntime.varint(fields, 1) != null) { "SCMagicEquip.result field 1 missing" }
    require(ProtoWireRuntime.varint(fields, 3) != null) { "SCMagicEquip.slotGroup field 3 missing" }
    val slots = fields.filter { it.number == 2 }
    slots.forEachIndexed { index, field ->
        val slotPayload = (field.value as? ProtoWireRuntime.Value.Bytes)?.value
            ?: error("SCMagicEquip.magicSlot[$index] field 2 is not length-delimited")
        val slotFields = ProtoWireRuntime.decode(slotPayload)
        require(ProtoWireRuntime.varint(slotFields, 1) != null) {
            "SCMagicEquip.magicSlot[$index].Loc field 1 missing or wrong wire type"
        }
        require(ProtoWireRuntime.bytes(slotFields, 2) != null) {
            "SCMagicEquip.magicSlot[$index].Magic field 2 missing or wrong wire type"
        }
    }
    return slots.size
}
