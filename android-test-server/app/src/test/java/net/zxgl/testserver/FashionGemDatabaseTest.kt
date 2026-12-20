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
class FashionGemDatabaseTest {
    private lateinit var context: Context
    private lateinit var database: GameDatabase
    @Before fun setUp() {
        context=RuntimeEnvironment.getApplication()
        context.deleteDatabase("zx_test_server.db")
        database=GameDatabase(context)
        val db=database.writableDatabase
        db.execSQL("INSERT INTO accounts(account_id,client_uid,created_at,last_login_at) VALUES(1,'fashion-gem-test',1,1)")
        db.execSQL("INSERT INTO roles(role_id,account_id,server_id,role_name,character_sn,profession,created_at,updated_at) VALUES(7,1,1,'fashion-gem-test',1,1001,1,1)")
        db.execSQL("INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at) VALUES(501,7,1,0,203567,2,0,1)")
        db.execSQL("INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at) VALUES(502,7,1,0,310404,2,0,1)")
        db.execSQL("INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at) VALUES(503,7,1,0,310405,1,0,1)")
    }
    @After fun tearDown(){ database.close(); context.deleteDatabase("zx_test_server.db") }
    private fun state()=JSONObject(database.loadRoleData(7,"fashion_gem") ?: "{}")
    private fun count(sn:Int)=database.listInventory(7).filter{it.itemSn==sn}.sumOf{it.count}

    @Test fun inlayConsumesGemAndEnhanceMaterialAndPersistsFashionState(){
        val r=database.inlayFashionGem(7,100001,203567,310404,1)
        assertNotNull(r); assertEquals(listOf(203567,0,0),r!!.gems); assertEquals(1,r.enhanceLevel)
        assertEquals(1,count(203567)); assertEquals(1,count(310404))
        assertEquals(203567,state().getJSONObject("Gems").getJSONArray("100001").getInt(0))
        assertEquals(1,state().getJSONObject("Enhance").getInt("100001"))
    }
    @Test fun fullSlotsRejectWithoutConsumingItems(){
        database.saveRoleData(7,"fashion_gem",JSONObject().put("Gems",JSONObject().put("100001",org.json.JSONArray(listOf(203567,203568,203569)))).toString())
        assertNull(database.inlayFashionGem(7,100001,203567,310404,1))
        assertEquals(2,count(203567)); assertEquals(2,count(310404))
    }
    @Test fun insufficientMaterialRollsBackGemConsumption(){
        database.replaceInventory(7,listOf(GameDatabase.InventoryItem(501,203567,2,1,0,0)))
        assertNull(database.inlayFashionGem(7,100001,203567,310404,1))
        assertEquals(2,count(203567)); assertEquals(0,count(310404)); assertNull(database.loadRoleData(7,"fashion_gem"))
    }
    @Test fun dumpConsumesOptionalToolReturnsGemAndClearsSlot(){
        database.saveRoleData(7,"fashion_gem",JSONObject().put("Gems",JSONObject().put("100001",org.json.JSONArray(listOf(203567,0,0)))).put("Enhance",JSONObject().put("100001",2)).toString())
        val r=database.dumpFashionGem(7,100001,0,310405)
        assertNotNull(r); assertEquals(listOf(0,0,0),r!!.gems); assertEquals(0,count(310405)); assertEquals(3,count(203567)); assertEquals(2,r.enhanceLevel)
    }
    @Test fun dumpFreeAndInvalidSlotDoesNotMutate(){
        database.saveRoleData(7,"fashion_gem",JSONObject().put("Gems",JSONObject().put("100001",org.json.JSONArray(listOf(203567,0,0)))).toString())
        assertNull(database.dumpFashionGem(7,100001,3,0)); assertEquals(2,count(203567))
        assertNotNull(database.dumpFashionGem(7,100001,0,0)); assertEquals(3,count(203567))
    }
}
