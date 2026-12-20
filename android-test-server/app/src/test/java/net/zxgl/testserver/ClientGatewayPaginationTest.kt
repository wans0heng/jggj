package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ClientGatewayPaginationTest {
    @Test
    fun parsesOffsetAndPageSize() {
        assertEquals(
            0 to 20,
            ClientGatewayProtocol.parseServerPageParameters(
                mapOf("offset" to listOf("0"), "pageSize" to listOf("20"))
            )
        )
    }

    @Test
    fun rejectsMissingDuplicateAndMalformedPaginationValues() {
        val missingPageSize = mapOf("offset" to listOf("0"))
        val duplicateOffset = mapOf("offset" to listOf("0", "1"), "pageSize" to listOf("20"))
        val malformed = mapOf("offset" to listOf("x"), "pageSize" to listOf("20"))
        val negative = mapOf("offset" to listOf("-1"), "pageSize" to listOf("20"))
        val oversized = mapOf("offset" to listOf("0"), "pageSize" to listOf("101"))

        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseServerPageParameters(missingPageSize)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseServerPageParameters(duplicateOffset)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseServerPageParameters(malformed)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseServerPageParameters(negative)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ClientGatewayProtocol.parseServerPageParameters(oversized)
        }
    }
}
