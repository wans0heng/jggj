package net.zxgl.testserver

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ProfessionCatalogTest {
    @Test
    fun decodesOriginalCharacterTransferJobArray() {
        val blob = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(3).putInt(1001).putInt(1102).putInt(1103).array()

        assertEquals(listOf(1001, 1102, 1103), ProfessionCatalog.decodeIntArray(blob))
    }

    @Test
    fun rejectsMalformedOriginalArrayHeader() {
        val blob = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(2).putInt(1001).array()

        assertThrows(IllegalArgumentException::class.java) {
            ProfessionCatalog.decodeIntArray(blob)
        }
    }

    @Test
    fun decodesEmptyArray() {
        val blob = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(0).array()

        assertEquals(emptyList<Int>(), ProfessionCatalog.decodeIntArray(blob))
    }
}
