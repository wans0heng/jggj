package net.zxgl.testserver

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MagicMartialCatalogTest {
    private fun encoded(vararg values: Int): ByteArray =
        ByteBuffer.allocate(4 + values.size * 4).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(values.size).apply { values.forEach { putInt(it) } }.array()

    @Test
    fun decodesClientLittleEndianIntArray() {
        assertEquals(listOf(10001, 15001),
            MagicMartialCatalog.decodeIntArray(encoded(10001, 15001), "fixture"))
    }

    @Test
    fun acceptsAnEmptyOptionalArray() {
        assertEquals(emptyList<Int>(),
            MagicMartialCatalog.decodeIntArray(encoded(), "fixture"))
    }

    @Test
    fun rejectsTruncatedArray() {
        assertThrows(IllegalArgumentException::class.java) {
            MagicMartialCatalog.decodeIntArray(byteArrayOf(2, 0, 0, 0, 1, 0, 0, 0), "fixture")
        }
    }

    @Test
    fun rejectsNonPositiveIdentifiers() {
        assertThrows(IllegalArgumentException::class.java) {
            MagicMartialCatalog.decodeIntArray(encoded(10001, 0), "fixture")
        }
    }
}
