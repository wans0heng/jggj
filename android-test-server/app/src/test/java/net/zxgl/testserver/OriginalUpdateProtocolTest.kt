package net.zxgl.testserver

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OriginalUpdateProtocolTest {
    @Test
    fun handlesVersionedAndroidUpdateManifest() {
        assertTrue(OriginalUpdateProtocol.handles("/android/0.1.252/update.txt"))
        assertTrue(OriginalUpdateProtocol.handles("/android/1.2/update.txt"))
        assertFalse(OriginalUpdateProtocol.handles("/android/0.1.252/not-update.txt"))
        assertFalse(OriginalUpdateProtocol.handles("/android/0.1.252/update.txt/extra"))
    }

    @Test
    fun handlesLegacyAndGameAliases() {
        assertTrue(OriginalUpdateProtocol.handles("/update.txt"))
        assertTrue(OriginalUpdateProtocol.handles("/game/getVersion"))
    }
}
