package net.zxgl.testserver

/**
 * Parses CSLogin identity field 3 (six-digit test-server UID). Field 4 is
 * retained for wire compatibility but is ignored while ticket auth is disabled.
 */
internal data class CSLoginIdentity(
    val uid: String,
    val token: String
) {
    companion object {
        fun parse(payload: ByteArray): CSLoginIdentity {
            var uid = "guest"
            var token = ""
            for (field in ProtoWireRuntime.decode(payload)) {
                if (field.value !is ProtoWireRuntime.Value.Bytes) continue
                val text = (field.value as ProtoWireRuntime.Value.Bytes).value.toString(Charsets.UTF_8)
                // Match Login.cs TryUtf8: reject control characters except tab.
                if (text.any { it.isISOControl() && it != '\t' }) continue
                when (field.number) {
                    3 -> if (text.isNotEmpty()) uid = text
                    4 -> token = text
                }
            }
            return CSLoginIdentity(uid, token)
        }
    }
}
