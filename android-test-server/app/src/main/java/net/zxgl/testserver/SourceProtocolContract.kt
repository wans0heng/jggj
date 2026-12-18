package net.zxgl.testserver

/**
 * Source-derived protocol schema metadata from the uploaded ZxProtocol C# project.
 *
 * This catalog intentionally describes wire contracts only. It does not replace
 * the existing packet handlers or change runtime behavior. Each entry records
 * the original C# message and the field layout read from its WriteTo method.
 */
internal object SourceProtocolContract {
    enum class WireType { VARINT, LENGTH_DELIMITED }

    data class Field(
        val number: Int,
        val name: String,
        val wireType: WireType,
        val nestedType: String? = null
    )

    data class Message(
        val id: Int,
        val sourceType: String,
        val sourcePath: String,
        val fields: List<Field>
    )

    private fun v(number: Int, name: String) =
        Field(number, name, WireType.VARINT)

    private fun m(number: Int, name: String, nestedType: String) =
        Field(number, name, WireType.LENGTH_DELIMITED, nestedType)

    val messages: Map<Int, Message> = listOf(
        Message(
            id = 61001,
            sourceType = "CSMagicCast",
            sourcePath = "ZxProtocol/Messages/CSMagicCast.cs",
            fields = listOf(
                v(1, "magicSn"),
                m(2, "magicTarget", "DMagciTarget"),
                m(3, "casterDirection", "DVector3"),
                v(4, "actualMagicSn"),
                v(5, "isPrepare"),
                m(6, "casterPosition", "DVector3")
            )
        ),
        Message(
            id = 61011,
            sourceType = "CSCastFire",
            sourcePath = "ZxProtocol/Messages/CSCastFire.cs",
            fields = listOf(
                v(1, "magicSn"),
                m(2, "castTarget", "DMagciTarget"),
                m(3, "casterPosition", "DVector3"),
                m(4, "casterDirection", "DVector3")
            )
        ),
        Message(
            id = 61012,
            sourceType = "SCCastFire",
            sourcePath = "ZxProtocol/Messages/SCCastFire.cs",
            fields = listOf(
                v(1, "id"),
                v(2, "magicSn"),
                m(3, "castTarget", "DMagciTarget"),
                m(4, "casterPosition", "DVector3")
            )
        ),
        Message(
            id = 61367,
            sourceType = "CSChangeDirection",
            sourcePath = "ZxProtocol/Messages/CSChangeDirection.cs",
            fields = listOf(
                m(1, "direction", "DVector3")
            )
        )
    ).associateBy { it.id }

    fun message(id: Int): Message? = messages[id]
}
