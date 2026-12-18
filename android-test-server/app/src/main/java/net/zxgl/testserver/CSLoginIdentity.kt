package net.zxgl.testserver

/**
 * The original C# Login.cs reads CSLogin fields 3 (uid) and 4 (token),
 * while safely consuming all other protobuf wire fields. It does not
 * authenticate or validate the token; this type only ports that parsing.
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
                if (text.any { it.isISOControl() && it != '\\t' }) continue
                when (field.number) {
                    3 -> if (text.isNotEmpty()) uid = text
                    4 -> token = text
                }
            }
            return CSLoginIdentity(uid, token)
        }
    }
}
