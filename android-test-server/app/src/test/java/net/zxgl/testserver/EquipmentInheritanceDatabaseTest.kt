package net.zxgl.testserver

import android.content.Context
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.json.JSONObject

@RunWith(RobolectricTestRunner::class)
class EquipmentInheritanceDatabaseTest {
    private lateinit var context: Context
    private lateinit var database: GameDatabase

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("zx_test_server.db")
        database = GameDatabase(context)
        val db = database.writableDatabase
        db.execSQL("INSERT INTO accounts(account_id,client_uid,created_at,last_login_at) VALUES(1,'inherit-test',1,1)")
        db.execSQL("INSERT INTO roles(role_id,account_id,server_id,role_name,character_sn,profession,created_at,updated_at) VALUES(7,1,1,'inherit-test',1,1001,1,1)")
        db.execSQL("INSERT INTO role_equipment(item_id,role_id,slot_id,item_sn,refine_level,updated_at) VALUES(100,7,1,3001,0,1)")
        db.execSQL("INSERT INTO role_equipment(item_id,role_id,slot_id,item_sn,refine_level,updated_at) VALUES(200,7,2,3002,9,1)")
        db.execSQL("INSERT INTO role_currency(role_id,currency_key,amount,updated_at) VALUES(7,1103,1000000000,1)")
        db.execSQL("INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at) VALUES(501,7,1,0,200086,3,0,1)")
        db.execSQL("INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at) VALUES(502,7,1,0,200086,3,0,1)")
        val grow = JSONObject().put("Slots", JSONObject().put("2", JSONObject().put("Refine", 9).put("Exp", 123)))
        db.execSQL("INSERT INTO role_data(role_id,data_key,value,updated_at) VALUES(7,'equip_grow',?,1)", arrayOf(grow.toString()))
        val random = JSONObject().put("Items", JSONObject().put("200", JSONObject()
            .put("Keys", org.json.JSONArray(listOf(90))).put("Confirmed", org.json.JSONArray(listOf(57)))
            .put("Pending", org.json.JSONArray(listOf(99))).put("Rolls", 5)))
        db.execSQL("INSERT INTO role_data(role_id,data_key,value,updated_at) VALUES(7,'equip_random',?,1)", arrayOf(random.toString()))
    }

    @After fun tearDown() { database.close(); context.deleteDatabase("zx_test_server.db") }

    @Test fun successfulInheritanceDebitsAcrossStacksAndCopiesOnlyConfirmedGrowth() {
        val result = database.inheritEquipmentGrowth(7, 100, 200, 200086, 4, 100_000_000L)
        assertNotNull(result)
        assertEquals(900_000_000L, result!!.copperBalance)
        assertEquals(1, result.destinationPosition)
        assertEquals(9, result.refineLevel)
        val db = database.readableDatabase
        db.rawQuery("SELECT item_count FROM role_inventory WHERE role_id=7 AND item_id=501", null).use { assertTrue(it.moveToFirst()); assertEquals(0, it.getInt(0)) }
        db.rawQuery("SELECT item_count FROM role_inventory WHERE role_id=7 AND item_id=502", null).use { assertTrue(it.moveToFirst()); assertEquals(2, it.getInt(0)) }
        db.rawQuery("SELECT value FROM role_data WHERE role_id=7 AND data_key='equip_grow'", null).use {
            assertTrue(it.moveToFirst())
            assertEquals(123, JSONObject(it.getString(0)).getJSONObject("Slots").getJSONObject("1").getInt("Exp"))
        }
        db.rawQuery("SELECT value FROM role_data WHERE role_id=7 AND data_key='equip_random'", null).use {
            assertTrue(it.moveToFirst())
            val entry = JSONObject(it.getString(0)).getJSONObject("Items").getJSONObject("100")
            assertEquals("[57]", entry.getJSONArray("Confirmed").toString())
            assertEquals(0, entry.getJSONArray("Pending").length())
            assertEquals(0, entry.getInt("Rolls"))
        }
    }

    @Test fun insufficientMaterialLeavesCurrencyAndEquipmentUnchanged() {
        val result = database.inheritEquipmentGrowth(7, 100, 200, 200086, 7, 100_000_000L)
        assertNull(result)
        database.readableDatabase.rawQuery("SELECT amount FROM role_currency WHERE role_id=7 AND currency_key=1103", null).use {
            assertTrue(it.moveToFirst()); assertEquals(1_000_000_000L, it.getLong(0))
        }
        database.readableDatabase.rawQuery("SELECT refine_level FROM role_equipment WHERE role_id=7 AND item_id=100", null).use {
            assertTrue(it.moveToFirst()); assertEquals(0, it.getInt(0))
        }
    }

    @Test fun insufficientCopperLeavesInventoryUnchanged() {
        database.writableDatabase.execSQL("UPDATE role_currency SET amount=1 WHERE role_id=7 AND currency_key=1103")
        val result = database.inheritEquipmentGrowth(7, 100, 200, 200086, 4, 100_000_000L)
        assertNull(result)
        database.readableDatabase.rawQuery("SELECT SUM(item_count) FROM role_inventory WHERE role_id=7 AND item_sn=200086", null).use {
            assertTrue(it.moveToFirst()); assertEquals(6, it.getInt(0))
        }
    }

    @Test fun rejectsEquipmentNotOwnedByRole() {
        assertNull(database.inheritEquipmentGrowth(7, 100, 999, 200086, 4, 100_000_000L))
    }
}
