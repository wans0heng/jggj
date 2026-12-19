package net.zxgl.testserver

/** 60101 SC synchronize-position response, shared by the mover and its scene peers. */
internal object PositionSyncProtocol {
    fun response(roleId: Long, x: Float, y: Float, z: Float, arg: Int): ByteArray =
        ProtoWireRuntime.Writer().apply {
            int64(1, roleId)
            bytes(2, ProtoWireRuntime.Writer().apply {
                float(1, x)
                float(2, y)
                float(3, z)
            }.toByteArray())
            int32(3, arg)
        }.toByteArray()
}
