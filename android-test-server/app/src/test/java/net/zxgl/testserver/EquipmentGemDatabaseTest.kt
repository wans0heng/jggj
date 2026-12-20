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
class EquipmentGemDatabaseTest {
    private lateinit var context: Context
    private lateinit var database: GameDatabase

    private fun config(slot: Int = 1, level: Int = 1, cost: Long = 5000L) = EquipmentSlotDef(
        sn = 10000101, slotSn = slot, useLevel = 1, level = level, successRate = 10000,
        currencyKey = 1103, currencyAmount = cost, luckItems = emptyList(),
        luckCounts = emptyList(), luckResults = emptyList(),
        removeCosts = listOf(203160, 203356), removeCostCounts = listOf(1, 1)
    )

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("zx_test_server.db")
        database = GameDatabase(context)
        val db = database.writableDatabase
        db.execSQL("INSERT INTO accounts(account_id,client_uid,created_at,last_login_at) VALUES(1,'gem-test',1,1)")
        db.execSQL("INSERT INTO roles(role_id,account_id,server_id,role_name,character_sn,profession,created_at,updated_at) VALUES(7,1,1,'gem-test',1,1001,1,1)")
        db.execSQL("INSERT INTO role_equipment(item_id,role_id,slot_id,item_sn,refine_level,updated_at) VALUES(100,7,1,3001,0,1)")
        db.execSQL("INSERT INTO role_currency(role_id,currency_key,amount,updated_at) VALUES(7,1103,20000,1)")
        db.execSQL("INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at) VALUES(501,7,1,0,203343,2,0,1)")
        db.execSQL("INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at) VALUES(502,7,1,0,203160,2,0,1)")
    }

    @After fun tearDown() { database.close(); context.deleteDatabase("zx_test_server.db") }
    private fun grow() = JSONObject(database.loadRoleData(7, "equip_grow") ?: "{}")
    private fun gems() = grow().getJSONObject("Slots").getJSONObject("1").getJSONArray("Gems")

    @Test fun inlayChargesGemAndCurrencyAndPersistsOnlyOnSuccess() {
        val result = database.inlayEquipmentGem(7,100,1,203343,config(),true)
        assertNotNull(result); assertTrue(result!!.attempted); assertTrue(result.success)
        assertEquals(1, database.listInventory(7).first { it.itemSn == 203343 }.count)
        assertEquals(15000L, database.getCurrency(7,1103))
        assertEquals(203343, gems().getInt(0))
    }

    @Test fun failedRollStillConsumesGemAndCurrencyButDoesNotWriteGemLedger() {
        val result = database.inlayEquipmentGem(7,100,1,203343,config(),false)
        assertNotNull(result); assertTrue(result!!.attempted); assertFalse(result.success)
        assertEquals(1, database.listInventory(7).first { it.itemSn == 203343 }.count)
        assertEquals(15000L, database.getCurrency(7,1103))
        assertNull(database.loadRoleData(7,"equip_grow"))
    }

    @Test fun insufficientCurrencyDoesNotConsumeGem() {
        database.setCurrency(7,1103,1)
        val result = database.inlayEquipmentGem(7,100,1,203343,config(),true)
        assertNotNull(result); assertFalse(result!!.attempted)
        assertEquals(2, database.listInventory(7).first { it.itemSn == 203343 }.count)
        assertEquals(1L, database.getCurrency(7,1103))
        assertNull(database.loadRoleData(7,"equip_grow"))
    }

    @Test fun removalChargesConfiguredToolAndReturnsGem() {
        assertNotNull(database.inlayEquipmentGem(7,100,1,203343,config(),true))
        val result = database.removeEquipmentGem(7,100,1,0,203160,1,99,0)
        assertNotNull(result); assertEquals(203343,result!!.gemSn)
        assertEquals(1,database.listInventory(7).first { it.itemSn == 203160 }.count)
        assertEquals(2,database.listInventory(7).filter { it.itemSn == 203343 }.sumOf { it.count })
        assertEquals(15000L,database.getCurrency(7,1103))
        assertEquals(0,gems().length())
    }

    @Test fun removalRejectsUnknownToolAndInvalidGemIndexWithoutMutation() {
        assertNotNull(database.inlayEquipmentGem(7,100,1,203343,config(),true))
        assertNull(database.removeEquipmentGem(7,100,1,0,999999,1,99,0))
        assertNull(database.removeEquipmentGem(7,100,1,8,203160,1,99,0))
        assertEquals(2,database.listInventory(7).first { it.itemSn == 203160 }.count)
        assertEquals(15000L,database.getCurrency(7,1103))
        assertEquals(1,gems().length())
    }
}
