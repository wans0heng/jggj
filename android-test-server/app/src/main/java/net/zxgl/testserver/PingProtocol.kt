package net.zxgl.testserver

/**
 * CSPing (30311) -> SCPong (30312), matching ZxGame/Login.cs HandlePing:
 * echo optional field 1 (seq) and add field 2 (UTC Unix time in milliseconds).
 */
internal object PingProtocol {
    fun pong(payload: ByteArray, utcTimeMillis: Long): ByteArray {
        val request = ProtoWireRuntime.decode(payload)
        val sequence = ProtoWireRuntime.varint(request, 1)
        return ProtoWireRuntime.Writer().apply {
            if (sequence != null) int32(1, sequence.toInt())
            int64(2, utcTimeMillis)
        }.toByteArray()
    }
}
