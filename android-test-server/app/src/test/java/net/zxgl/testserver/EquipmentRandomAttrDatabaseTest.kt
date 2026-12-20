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
class EquipmentRandomAttrDatabaseTest {
    private lateinit var context: Context
    private lateinit var database: GameDatabase

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("zx_test_server.db")
        database = GameDatabase(context)
        val db = database.writableDatabase
        db.execSQL("INSERT INTO accounts(account_id,client_uid,created_at,last_login_at) VALUES(1,'random-test',1,1)")
        db.execSQL("INSERT INTO roles(role_id,account_id,server_id,role_name,character_sn,profession,created_at,updated_at) VALUES(7,1,1,'random-test',1,1001,1,1)")
        db.execSQL("INSERT INTO role_equipment(item_id,role_id,slot_id,item_sn,refine_level,updated_at) VALUES(100,7,1,3001,0,1)")
        db.execSQL("INSERT INTO role_currency(role_id,currency_key,amount,updated_at) VALUES(7,1103,1000000000,1)")
        db.execSQL("INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at) VALUES(501,7,1,0,200086,3,0,1)")
        db.execSQL("INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at) VALUES(502,7,1,0,200086,3,0,1)")
    }

    @After fun tearDown() { database.close(); context.deleteDatabase("zx_test_server.db") }

    private fun ledger(): JSONObject = JSONObject(database.loadEquipmentRandomAttr(7) ?: "{}")
    private fun materialCount(): Int = database.readableDatabase.rawQuery(
        "SELECT COALESCE(SUM(item_count),0) FROM role_inventory WHERE role_id=7 AND item_sn=200086", null
    ).use { it.moveToFirst(); it.getInt(0) }
    private fun copper(): Long = database.getCurrency(7, 1103)

    @Test fun initializeCreatesConfirmedBaselineWithoutOverwritingExistingEntry() {
        assertTrue(database.initializeEquipmentRandomAttr(7, 100, listOf(90), listOf(57)))
        assertTrue(database.initializeEquipmentRandomAttr(7, 100, listOf(90), listOf(99)))
        val entry = ledger().getJSONObject("Items").getJSONObject("100")
        assertEquals("[57]", entry.getJSONArray("Confirmed").toString())
        assertEquals(0, entry.getJSONArray("Pending").length())
        assertEquals(0, entry.getInt("Rolls"))
        assertEquals(100L, ledger().getLong("CurrentItemId"))
    }

    @Test fun rerollAtomicallyChargesMaterialAndCopperAndWritesPendingValues() {
        assertTrue(database.initializeEquipmentRandomAttr(7, 100, listOf(90), listOf(57)))
        assertTrue(database.rerollEquipmentRandomAttr(7, 100, listOf(90), listOf(61), 200086, 4, 100L))
        assertEquals(2, materialCount())
        assertEquals(999_999_900L, copper())
        val entry = ledger().getJSONObject("Items").getJSONObject("100")
        assertEquals("[57]", entry.getJSONArray("Confirmed").toString())
        assertEquals("[61]", entry.getJSONArray("Pending").toString())
        assertEquals(1, entry.getInt("Rolls"))
    }

    @Test fun insufficientMaterialRollsBackCurrencyAndLedger() {
        assertTrue(database.initializeEquipmentRandomAttr(7, 100, listOf(90), listOf(57)))
        assertFalse(database.rerollEquipmentRandomAttr(7, 100, listOf(90), listOf(61), 200086, 7, 100L))
        assertEquals(6, materialCount())
        assertEquals(1_000_000_000L, copper())
        val entry = ledger().getJSONObject("Items").getJSONObject("100")
        assertEquals(0, entry.getJSONArray("Pending").length())
        assertEquals(0, entry.getInt("Rolls"))
    }

    @Test fun insufficientCopperRollsBackMaterialAndLedger() {
        assertTrue(database.initializeEquipmentRandomAttr(7, 100, listOf(90), listOf(57)))
        database.setCurrency(7, 1103, 1L)
        assertFalse(database.rerollEquipmentRandomAttr(7, 100, listOf(90), listOf(61), 200086, 4, 100L))
        assertEquals(6, materialCount())
        assertEquals(1L, copper())
        val entry = ledger().getJSONObject("Items").getJSONObject("100")
        assertEquals(0, entry.getJSONArray("Pending").length())
        assertEquals(0, entry.getInt("Rolls"))
    }

    @Test fun confirmSaveAndDiscardHaveDifferentLedgerResults() {
        assertTrue(database.initializeEquipmentRandomAttr(7, 100, listOf(90), listOf(57)))
        assertTrue(database.rerollEquipmentRandomAttr(7, 100, listOf(90), listOf(61), 200086, 1, 0L))
        assertTrue(database.confirmEquipmentRandomAttr(7, 100, false))
        var entry = ledger().getJSONObject("Items").getJSONObject("100")
        assertEquals("[57]", entry.getJSONArray("Confirmed").toString())
        assertEquals(0, entry.getJSONArray("Pending").length())

        assertTrue(database.rerollEquipmentRandomAttr(7, 100, listOf(90), listOf(62), 200086, 1, 0L))
        assertTrue(database.confirmEquipmentRandomAttr(7, 100, true))
        entry = ledger().getJSONObject("Items").getJSONObject("100")
        assertEquals("[62]", entry.getJSONArray("Confirmed").toString())
        assertEquals(0, entry.getJSONArray("Pending").length())
    }

    @Test fun rerollRejectsEquipmentNotOwnedByRole() {
        assertFalse(database.rerollEquipmentRandomAttr(7, 999, listOf(90), listOf(61), 200086, 1, 0L))
        assertEquals(6, materialCount())
        assertEquals(1_000_000_000L, copper())
    }
}
