package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ClientGatewayLoginParametersTest {
    @Test
    fun requiresUsernamePasswordAndUid() {
        val parsed = ClientGatewayProtocol.parseLoginParameters(
            mapOf(
                "username" to listOf("player_01"),
                "password" to listOf("correct#123"),
                "uid" to listOf("123456")
            )
        )
        assertEquals("player_01", parsed["username"])
        assertEquals("correct#123", parsed["password"])
        assertEquals("123456", parsed["uid"])
    }

    @Test
    fun rejectsMissingUidUnknownFieldsAndDuplicateUid() {
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseLoginParameters(
                mapOf("username" to listOf("player_01"), "password" to listOf("correct#123"))
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseLoginParameters(
                mapOf(
                    "username" to listOf("player_01"),
                    "password" to listOf("correct#123"),
                    "uid" to listOf("123456"),
                    "extra" to listOf("x")
                )
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseLoginParameters(
                mapOf(
                    "username" to listOf("player_01"),
                    "password" to listOf("correct#123"),
                    "uid" to listOf("123456", "654321")
                )
            )
        }
    }

    @Test
    fun rejectsNonNumericOrNonSixDigitUid() {
        listOf("abc123", "12345", "1234567", "12-456").forEach { uid ->
            assertThrows(IllegalArgumentException::class.java) {
                ClientGatewayProtocol.parseLoginParameters(
                    mapOf("username" to listOf("player_01"), "password" to listOf("correct#123"), "uid" to listOf(uid))
                )
            }
        }
    }

    @Test
    fun rejectsMalformedUidAndInvalidCredentialsShape() {
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseLoginParameters(
                mapOf("username" to listOf("player_01"), "password" to listOf("correct#123"), "uid" to listOf(""))
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseLoginParameters(
                mapOf("username" to listOf("x"), "password" to listOf("correct#123"), "uid" to listOf("123456"))
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseLoginParameters(
                mapOf("username" to listOf("player_01"), "password" to listOf("short"), "uid" to listOf("123456"))
            )
        }
    }
}
