package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemRecoveryCatalogTest {
    @Test fun parsesOnlyPositiveSourceRecoveryPrices() {
        val rows = ItemRecoveryCatalog.parse(
            "itemSn\trecoverValue\n203479\t1\n203480\t2\n203481\t0\ninvalid\t5\n"
        )
        assertEquals(mapOf(203479 to 1L, 203480 to 2L), rows)
        assertTrue(rows.containsKey(203479))
    }
}
