package net.zxgl.testserver

/** Wire encoder for the original SCMagicEquip(32908) replacement snapshot. */
internal object MagicTreasureSnapshotCodec {
    data class Slot(val loc: Int, val magicPayload: ByteArray? = null)

    fun encode(result: Int, group: Int, slots: List<Slot>): ByteArray =
        ProtoWireRuntime.Writer().apply {
            int32(1, result)
            slots.forEach { slot ->
                val encodedSlot = ProtoWireRuntime.Writer().apply {
                    int32(1, slot.loc)
                    slot.magicPayload?.let { bytes(2, it) }
                }.toByteArray()
                bytes(2, encodedSlot)
            }
            int32(3, group)
        }.toByteArray()
}
