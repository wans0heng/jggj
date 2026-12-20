package net.zxgl.testserver

import android.content.Context
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class EquipmentElementDatabaseTest {
    private lateinit var context: Context
    private lateinit var database: GameDatabase

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("zx_test_server.db")
        database = GameDatabase(context)
        val db = database.writableDatabase
        db.execSQL("INSERT INTO accounts(account_id,client_uid,created_at,last_login_at) VALUES(1,'element-test',1,1)")
        db.execSQL("INSERT INTO roles(role_id,account_id,server_id,role_name,character_sn,profession,created_at,updated_at) VALUES(7,1,1,'element-test',1,1001,1,1)")
        db.execSQL("INSERT INTO role_equipment(item_id,role_id,slot_id,item_sn,refine_level,updated_at) VALUES(100,7,1,3001,0,1)")
        db.execSQL("INSERT INTO role_currency(role_id,currency_key,amount,updated_at) VALUES(7,1103,1000,1)")
        db.execSQL("INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at) VALUES(501,7,1,0,203567,2,0,1)")
    }

    @After fun tearDown() { database.close(); context.deleteDatabase("zx_test_server.db") }
    private fun ledger() = JSONObject(database.loadRoleData(7, "fashion_gem") ?: "{}")
    private fun materialCount() = database.listInventory(7).filter { it.itemSn == 203567 }.sumOf { it.count }

    @Test fun appendConsumesConfiguredMaterialAndCopperAndPersistsElementOnSuccess() {
        val result = database.appendEquipmentElement(7,100,203567,203567,1,1103,40,6000,true)
        assertNotNull(result); assertTrue(result!!.attempted); assertTrue(result.success)
        assertEquals(1, materialCount()); assertEquals(960L, database.getCurrency(7,1103))
        assertEquals(203567, ledger().getJSONObject("Elements").getInt("100"))
        assertEquals(1, ledger().getJSONObject("ElementLevel").getInt("100"))
    }

    @Test fun failedRandomAttemptStillChargesButDoesNotPersistElement() {
        val result = database.appendEquipmentElement(7,100,203567,203567,1,1103,40,6000,false)
        assertNotNull(result); assertFalse(result!!.success)
        assertEquals(1, materialCount()); assertEquals(960L, database.getCurrency(7,1103))
        assertFalse(ledger().optJSONObject("Elements")?.has("100") == true)
    }

    @Test fun insufficientMaterialLeavesCurrencyAndLedgerUntouched() {
        val result = database.appendEquipmentElement(7,100,203567,203567,3,1103,40,6000,true)
        assertNull(result); assertEquals(2, materialCount()); assertEquals(1000L, database.getCurrency(7,1103))
        assertNull(database.loadRoleData(7,"fashion_gem"))
    }

    @Test fun insufficientCopperLeavesMaterialAndLedgerUntouched() {
        database.setCurrency(7,1103,1)
        val result = database.appendEquipmentElement(7,100,203567,203567,1,1103,40,6000,true)
        assertNull(result); assertEquals(2, materialCount()); assertEquals(1L, database.getCurrency(7,1103))
    }

    @Test fun removeChargesCopperAndClearsElementLedger() {
        assertNotNull(database.appendEquipmentElement(7,100,203567,203567,1,1103,40,6000,true))
        val result = database.removeEquipmentElement(7,100,1103,40)
        assertNotNull(result); assertEquals(920L, database.getCurrency(7,1103))
        assertFalse(ledger().getJSONObject("Elements").has("100"))
        assertFalse(ledger().getJSONObject("ElementLevel").has("100"))
    }

    @Test fun removeRejectsMissingElementAndForeignEquipment() {
        assertNull(database.removeEquipmentElement(7,100,1103,40))
        assertNull(database.appendEquipmentElement(7,999,203567,203567,1,1103,40,6000,true))
        assertEquals(2, materialCount()); assertEquals(1000L, database.getCurrency(7,1103))
    }
}
