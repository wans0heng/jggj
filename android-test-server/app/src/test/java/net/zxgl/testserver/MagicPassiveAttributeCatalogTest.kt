package net.zxgl.testserver

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class MagicPassiveAttributeCatalogTest {
    @Test
    fun decodesSourcePassiveAttributeArrays() {
        val ids = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(1).putInt(3161).array()
        val values = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(1).putFloat(2f).array()

        assertArrayEquals(intArrayOf(3161), MagicPassiveAttributeCatalog.decodeIntArray(ids))
        assertArrayEquals(floatArrayOf(2f), MagicPassiveAttributeCatalog.decodeFloatArray(values), 0f)
        assertEquals(3160, EquipmentAttributeCatalog.attributeKey(3161))
    }

    @Test
    fun rejectsMalformedPassiveArrays() {
        assertNull(MagicPassiveAttributeCatalog.decodeIntArray(byteArrayOf(1, 2, 3)))
        assertNull(MagicPassiveAttributeCatalog.decodeFloatArray(byteArrayOf(1, 2, 3)))
        val wrongCount = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(2).putInt(3161).array()
        assertNull(MagicPassiveAttributeCatalog.decodeIntArray(wrongCount))
    }
}
