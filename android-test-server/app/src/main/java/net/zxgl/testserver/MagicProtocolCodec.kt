package net.zxgl.testserver

/**
 * SCGetMagicInfo(32902).field 1 is repeated DMagicInfo; each DMagicInfo.field 1
 * contains repeated DMagicSlot. SCMagicEquip(32908) uses DMagicSlot directly
 * in its field 2 response list, so its slot-list payload can be nested here.
 */
internal fun encodeScGetMagicInfo(slotListPayload: ByteArray): ByteArray =
    ProtoWireRuntime.Writer().apply { bytes(1, slotListPayload) }.toByteArray()
