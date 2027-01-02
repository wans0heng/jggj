package net.zxgl.testserver

import java.io.ByteArrayOutputStream

/** Wire-compatible packet bodies for the source DAura/SCAuraBegan message definitions. */
internal object AuraProtocolCodec {
    /** Self-owned Aura convenience overload retained for consumable/recovery callers. */
    fun began(roleId: Long, auraSn: Int, remainingMs: Long): ByteArray =
        began(casterId = roleId, ownerId = roleId, auraSn = auraSn, remainingMs = remainingMs)

    /** Targeted Aura packet: caster and owner are distinct DAura fields in the source protocol. */
    fun began(casterId: Long, ownerId: Long, auraSn: Int, remainingMs: Long, level: Int = 1): ByteArray {
        require(casterId > 0L && ownerId > 0L && auraSn > 0 && remainingMs > 0L && level > 0)
        // The six tower tiers are one client Aura identity with a separate level.
        // Sending the tier wrapper SN makes the client resolve a different Aura row
        // instead of displaying the canonical tower Aura at its configured level.
        val protocolAuraSn = if (auraSn in 10000621..10000626) 10000621 else auraSn
        val aura = ByteArrayOutputStream().apply {
            int64(1, protocolAuraSn.toLong())
            int32(2, protocolAuraSn)
            int64(3, casterId)
            int64(4, ownerId)
            int32(5, 1)
            int64(6, remainingMs)
            int32(8, level)
        }.toByteArray()
        return ByteArrayOutputStream().apply { bytes(1, aura) }.toByteArray()
    }

    /** SCAuraEnded fields: ownerId=1, Aura id=2; endReason defaults to protocol zero. */
    fun ended(roleId: Long, auraId: Long): ByteArray {
        require(roleId > 0L && auraId > 0L)
        return ByteArrayOutputStream().apply {
            int64(1, roleId)
            int64(2, auraId)
        }.toByteArray()
    }

    private fun ByteArrayOutputStream.int32(field: Int, value: Int) = varintField(field, value.toLong())
    private fun ByteArrayOutputStream.int64(field: Int, value: Long) = varintField(field, value)
    private fun ByteArrayOutputStream.bytes(field: Int, value: ByteArray) {
        tag(field, 2)
        writeVarint(value.size.toLong())
        write(value)
    }
    private fun ByteArrayOutputStream.varintField(field: Int, value: Long) {
        tag(field, 0)
        writeVarint(value)
    }
    private fun ByteArrayOutputStream.tag(field: Int, wire: Int) = writeVarint(((field shl 3) or wire).toLong())
    private fun ByteArrayOutputStream.writeVarint(input: Long) {
        var value = input
        while (value and -128L != 0L) {
            write(((value and 0x7fL) or 0x80L).toInt())
            value = value ushr 7
        }
        write(value.toInt())
    }
}
