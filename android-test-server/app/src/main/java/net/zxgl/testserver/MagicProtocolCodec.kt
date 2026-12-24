package net.zxgl.testserver

/**
 * Client ScriptLib wire contract:
 * CSMagicWrapperLearn(32942): field 1 skillID, field 2 nextLevel.
 * SCMagicWrapperLearn(32943): field 1 DMagicSlot, field 2 repeated slotIndexList,
 * field 3 repeated length-delimited addition-level entry messages.
 *
 * The field-3 entry schema is intentionally opaque until its generated client
 * message type is fully identified. Callers must supply complete encoded entry
 * bodies; scalar integers are not a valid substitute.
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
    additionLevelEntries: List<ByteArray>
): ByteArray = ProtoWireRuntime.Writer().apply {
    bytes(1, magicSlotPayload)
    slotIndexes.forEach { int32(2, it) }
    bytesArray(3, additionLevelEntries)
}.toByteArray()

/**
 * SCGetMagicInfo(32902).field 1 is repeated DMagicInfo; each DMagicInfo.field 1
 * contains repeated DMagicSlot. SCMagicEquip(32908) uses DMagicSlot directly
 * in its field 2 response list, so its slot-list payload can be nested here.
 */
internal fun encodeScGetMagicInfo(slotListPayload: ByteArray): ByteArray =
    ProtoWireRuntime.Writer().apply { bytes(1, slotListPayload) }.toByteArray()
