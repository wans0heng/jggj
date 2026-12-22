package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class EquipmentCatalogTest {
    @Test fun loadsTheOriginalClientEquipmentTableFromVerifiedSqlite() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(7147L, OriginalClientConfigCatalog.count(context, "conf_Equipment"))
        val equipment = EquipmentCatalog.get(context, 300001)
        assertNotNull(equipment)
        assertTrue(equipment!!.sn > 0)
        assertTrue(equipment.pos > 0)
        assertEquals(equipment.baseAttr.size, equipment.baseAttrSectionMin.size)
        assertEquals(equipment.baseAttr.size, equipment.baseAttrSectionMax.size)
    }

    @Test fun missingEquipmentDoesNotInventADefinition() {
        val context = RuntimeEnvironment.getApplication()
        assertNull(EquipmentCatalog.get(context, -1))
    }
}
