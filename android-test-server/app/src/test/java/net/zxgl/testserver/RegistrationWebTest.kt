package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class RegistrationWebTest {
    private fun enc(value: String) = URLEncoder.encode(value, StandardCharsets.UTF_8.name())

    @Test
    fun parsesBrowserUrlEncodedFormIncludingReservedPasswordCharacters() {
        val form = RegistrationWeb.parseFormBody(
            "username=test_user&password=${enc("p@ss+word&123")}&confirm=${enc("p@ss+word&123")}"
        )
        assertEquals("test_user", form["username"])
        assertEquals("p@ss+word&123", form["password"])
        assertEquals(form["password"], form["confirm"])
    }

    @Test
    fun rejectsMissingDuplicateAndUnknownFields() {
        assertThrows(IllegalArgumentException::class.java) {
            RegistrationWeb.parseFormBody("username=test_user&password=12345678")
        }
        assertThrows(IllegalArgumentException::class.java) {
            RegistrationWeb.parseFormBody("username=test_user&username=other&password=12345678&confirm=12345678")
        }
        assertThrows(IllegalArgumentException::class.java) {
            RegistrationWeb.parseFormBody("username=test_user&password=12345678&confirm=12345678&admin=true")
        }
    }

    @Test
    fun parsesNanoHttpdDecodedParametersAndRejectsDuplicates() {
        val form = RegistrationWeb.parseFormParameters(
            mapOf("username" to listOf("test_user"), "password" to listOf("p@ss+word&123"), "confirm" to listOf("p@ss+word&123"))
        )
        assertEquals("p@ss+word&123", form["password"])
        assertThrows(IllegalArgumentException::class.java) {
            RegistrationWeb.parseFormParameters(
                mapOf("username" to listOf("test_user"), "password" to listOf("one", "two"), "confirm" to listOf("one"))
            )
        }
    }

    @Test
    fun acceptsShorterAccountAndPasswordLengths() {
        val form = RegistrationWeb.parseFormParameters(
            mapOf("username" to listOf("abc"), "password" to listOf("123456"), "confirm" to listOf("123456"))
        )
        assertEquals("abc", form["username"])
        assertEquals("123456", form["password"])
    }

    @Test
    fun rejectsEmptyAndOversizedBodies() {
        assertThrows(IllegalArgumentException::class.java) {
            RegistrationWeb.parseFormBody("")
        }
        assertThrows(IllegalArgumentException::class.java) {
            RegistrationWeb.parseFormBody("x".repeat(4097))
        }
    }
}
