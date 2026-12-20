package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ClientGatewayLoginParametersTest {
    @Test
    fun acceptsLegacyUidOnlyLoginAndRoleListParameters() {
        assertEquals("123456", ClientGatewayProtocol.parseUidOnlyLoginParameters(
            mapOf("serviceId" to listOf("1"), "uid" to listOf("123456"), "version" to listOf("0.1.270"))
        ))
        assertEquals("123456", ClientGatewayProtocol.parseUidOnlyRoleListParameters(
            mapOf("serviceId" to listOf("1"), "uid" to listOf("123456"), "version" to listOf("0.1.270"))
        ))
        // Historical client may append an SDK token. It is accepted as a legacy
        // query shape only; the local ticketless test gateway does not validate it.
        assertEquals("123456", ClientGatewayProtocol.parseUidOnlyLoginParameters(
            mapOf(
                "serviceId" to listOf("4001"),
                "uid" to listOf("123456"),
                "version" to listOf("0.1.251"),
                "token" to listOf("opaque-sdk-token")
            )
        ))
    }

    @Test
    fun rejectsMalformedUidOnlyLoginParameters() {
        listOf("12345", "abc123", "1234567").forEach { uid ->
            assertThrows(IllegalArgumentException::class.java) {
                ClientGatewayProtocol.parseUidOnlyLoginParameters(mapOf("uid" to listOf(uid)))
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseUidOnlyLoginParameters(mapOf("uid" to listOf("123456"), "unexpected" to listOf("x")))
        }
    }

    @Test
    fun acceptsLegacyAutoLoginWithOrWithoutPlatformIdentity() {
        ClientGatewayProtocol.validateLegacyAutoLoginParameters(
            mapOf("serviceId" to listOf("4001"), "version" to listOf("0.1.251"))
        )
        ClientGatewayProtocol.validateLegacyAutoLoginParameters(
            mapOf(
                "serviceId" to listOf("4001"),
                "uid" to listOf("platform-user-123"),
                "version" to listOf("0.1.251"),
                "token" to listOf("opaque-platform-token")
            )
        )
    }

    @Test
    fun rejectsDuplicateOrUnexpectedLegacyAutoLoginParameters() {
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.validateLegacyAutoLoginParameters(
                mapOf("uid" to listOf("one", "two"))
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.validateLegacyAutoLoginParameters(
                mapOf("password" to listOf("not-allowed"))
            )
        }
    }

    @Test
    fun acceptsLegacyGuestRoleListWithPlatformUid() {
        ClientGatewayProtocol.validateLegacyGuestRoleListParameters(
            mapOf("serviceId" to listOf("4001"), "uid" to listOf("platform-id-from-sdk"), "version" to listOf("0.1.251"))
        )
    }

    @Test
    fun rejectsMalformedLegacyGuestRoleListParameters() {
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.validateLegacyGuestRoleListParameters(
                mapOf("uid" to listOf("one", "two"))
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.validateLegacyGuestRoleListParameters(
                mapOf("uid" to listOf("123"), "unexpected" to listOf("x"))
            )
        }
    }

    @Test
    fun acceptsUsernamePasswordWithoutUidAndOptionalLegacyUid() {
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

        val stockClient = ClientGatewayProtocol.parseLoginParameters(
            mapOf("username" to listOf("player_01"), "password" to listOf("correct#123"))
        )
        assertEquals("player_01", stockClient["username"])
        assertEquals("correct#123", stockClient["password"])
        assertEquals(null, stockClient["uid"])
    }

    @Test
    fun rejectsMissingCredentialsUnknownFieldsAndDuplicateUid() {
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseLoginParameters(mapOf("username" to listOf("player_01")))
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseLoginParameters(mapOf("password" to listOf("correct#123")))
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
