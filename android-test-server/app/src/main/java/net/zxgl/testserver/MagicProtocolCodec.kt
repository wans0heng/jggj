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
 * SCGetMagicInfo(32902).field 1 is repeated DMagicInfo; each DMagicInfo.field 1
 * contains repeated DMagicSlot. SCMagicEquip(32908) uses DMagicSlot directly
 * in its field 2 response list, so its slot-list payload can be nested here.
 */
internal fun encodeScGetMagicInfo(slotListPayload: ByteArray): ByteArray =
    ProtoWireRuntime.Writer().apply { bytes(1, slotListPayload) }.toByteArray()
