package net.zxgl.testserver

/** 60103 SCCharacterControllerMoveSync, ported from ZxGame/Build60001.BuildMoveSync. */
internal object MoveSyncProtocol {
    fun fromClient(roleId: Long, moveInput: ByteArray, serverTimeMs: Double = System.currentTimeMillis().toDouble()): ByteArray {
        val writer = ProtoWireRuntime.Writer()
        writer.int64(1, roleId)
        try {
            ProtoWireRuntime.decode(moveInput).forEach { field ->
                if (field.number !in 1..4) return@forEach
                // 60102: fields 1..4 are pos/velocity/faceDir/moveType.
                // 60103: field 1 is role ID, so movement fields shift to 2..5.
                val outputField = field.number + 1
                when (val value = field.value) {
                    is ProtoWireRuntime.Value.Varint -> writer.int64(outputField, value.value)
                    is ProtoWireRuntime.Value.Fixed64 -> writer.double(outputField, Double.fromBits(value.value))
                    is ProtoWireRuntime.Value.Bytes -> writer.bytes(outputField, value.value)
                    is ProtoWireRuntime.Value.Fixed32 -> writer.float(outputField, Float.fromBits(value.value))
                }
            }
        } catch (_: Exception) {
            // Match the source server's safe fallback: role ID plus server timestamp only.
            return minimal(roleId, serverTimeMs)
        }
        writer.double(6, serverTimeMs)
        return writer.toByteArray()
    }

    fun stop(roleId: Long, x: Float, y: Float, z: Float): ByteArray = ProtoWireRuntime.Writer().apply {
        int64(1, roleId)
        bytes(2, ProtoWireRuntime.Writer().apply {
            float(1, x); float(2, y); float(3, z)
        }.toByteArray())
        bytes(3, ProtoWireRuntime.Writer().apply {
            float(1, 0f); float(2, 0f); float(3, 0f)
        }.toByteArray())
    }.toByteArray()

    private fun minimal(roleId: Long, serverTimeMs: Double): ByteArray =
        ProtoWireRuntime.Writer().apply {
            int64(1, roleId)
            double(6, serverTimeMs)
        }.toByteArray()
}
