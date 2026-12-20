package net.zxgl.testserver

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class GameDatabaseSharedDropLedgerTest {
    private lateinit var context: Context
    private lateinit var database: GameDatabase

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("zx_test_server.db")
        database = GameDatabase(context)
    }

    @After fun tearDown() {
        database.close()
        context.deleteDatabase("zx_test_server.db")
    }

    private fun ledger(id: Long): String = JSONObject()
        .put("nextId", id + 1)
        .put("records", JSONArray().put(JSONObject().put("dropId", id).put("sceneSn", 301).put("spawnSn", 1).put("itemSn", 203479).put("itemCount", 1).put("killerRoleId", 5).put("teamId", 0).put("pickFlag", 0).put("eligibleRoleIds", JSONArray().put(5)).put("createdAtMs", 1).put("assignedRoleId", 5).put("granted", false)))
        .toString()

    @Test fun legacyJsonSnapshotMigratesToRowsAndRemainsAvailableForRollback() {
        val legacy = ledger(41)
        assertTrue(database.saveServerData("shared_drops", legacy))
        val restored = JSONObject(database.loadSharedDropLedger()!!)
        assertEquals(41L, restored.getJSONArray("records").getJSONObject(0).getLong("dropId"))
        assertEquals(1, database.readableDatabase.rawQuery("SELECT COUNT(*) FROM shared_drop_records", null).use { it.moveToFirst(); it.getInt(0) })
        assertEquals(legacy, database.loadServerData("shared_drops"))
    }

    @Test fun emptyNormalizedLedgerDoesNotResurrectConsumedLegacyDrops() {
        assertTrue(database.saveServerData("shared_drops", ledger(41)))
        assertNotNull(database.loadSharedDropLedger())
        val empty = JSONObject().put("nextId", 42).put("records", JSONArray()).toString()
        assertTrue(database.saveSharedDropLedger(empty))
        assertEquals(0, JSONObject(database.loadSharedDropLedger()!!).getJSONArray("records").length())
    }
    @Test fun normalizedLedgerStoresSnapshotsLargerThanFourMegabytes() {
        val rows = JSONArray()
        val owners = JSONArray()
        repeat(200) { owners.put(it + 1) }
        repeat(5000) { i ->
            rows.put(JSONObject().put("dropId", i + 1L).put("sceneSn", 301).put("spawnSn", i + 1L)
                .put("itemSn", 203479).put("itemCount", 1).put("killerRoleId", 1).put("teamId", 1)
                .put("pickFlag", 1).put("eligibleRoleIds", owners).put("createdAtMs", i).put("assignedRoleId", 1).put("granted", false))
        }
        val encoded = JSONObject().put("nextId", 5001).put("records", rows).toString()
        assertTrue("fixture must exceed former 4 MB server_data limit", encoded.length > 4_000_000)
        assertTrue(database.saveSharedDropLedger(encoded))
        assertEquals(5000, database.readableDatabase.rawQuery("SELECT COUNT(*) FROM shared_drop_records", null).use { it.moveToFirst(); it.getInt(0) })
        val restored = JSONObject(database.loadSharedDropLedger()!!)
        assertEquals(5000, restored.getJSONArray("records").length())
        assertEquals(5001L, restored.getLong("nextId"))
    }

    @Test fun normalizedSnapshotWritesOnlyAddedOrRemovedDropRows() {
        assertTrue(database.saveSharedDropLedger(ledger(41)))
        val db = database.writableDatabase
        db.execSQL("CREATE TABLE shared_drop_audit(op TEXT NOT NULL)")
        db.execSQL("CREATE TRIGGER audit_drop_insert AFTER INSERT ON shared_drop_records BEGIN INSERT INTO shared_drop_audit VALUES('insert'); END")
        db.execSQL("CREATE TRIGGER audit_drop_delete AFTER DELETE ON shared_drop_records BEGIN INSERT INTO shared_drop_audit VALUES('delete'); END")

        // Re-saving an identical 5,000-row-compatible snapshot must not rewrite existing rows.
        assertTrue(database.saveSharedDropLedger(ledger(41)))
        assertEquals(0, db.rawQuery("SELECT COUNT(*) FROM shared_drop_audit", null).use { it.moveToFirst(); it.getInt(0) })

        val withSecond = JSONObject(ledger(41))
        val second = JSONObject(withSecond.getJSONArray("records").getJSONObject(0).toString())
            .put("dropId", 42L).put("spawnSn", 2L)
        withSecond.getJSONArray("records").put(second)
        withSecond.put("nextId", 43L)
        assertTrue(database.saveSharedDropLedger(withSecond.toString()))
        assertEquals(1, db.rawQuery("SELECT COUNT(*) FROM shared_drop_audit WHERE op='insert'", null).use { it.moveToFirst(); it.getInt(0) })
        assertEquals(0, db.rawQuery("SELECT COUNT(*) FROM shared_drop_audit WHERE op='delete'", null).use { it.moveToFirst(); it.getInt(0) })

        db.execSQL("DELETE FROM shared_drop_audit")
        assertTrue(database.saveSharedDropLedger(JSONObject(ledger(41)).put("nextId", 43L).toString()))
        assertEquals(1, db.rawQuery("SELECT COUNT(*) FROM shared_drop_audit WHERE op='delete'", null).use { it.moveToFirst(); it.getInt(0) })
        assertEquals(1, db.rawQuery("SELECT COUNT(*) FROM shared_drop_records", null).use { it.moveToFirst(); it.getInt(0) })
    }

    @Test fun partyStateFailureRollsBackDropRowsAndMetaTogether() {
        assertTrue(database.saveSharedDropLedger(ledger(1)))
        val db = database.writableDatabase
        db.execSQL("CREATE TRIGGER reject_party BEFORE INSERT ON server_data WHEN NEW.data_key='parties' BEGIN SELECT RAISE(ABORT, 'forced failure'); END")
        assertFalse(database.saveSharedDropLedgerBatch(ledger(2), mapOf("parties" to "{}")))
        val restored = JSONObject(database.loadSharedDropLedger()!!)
        assertEquals(1L, restored.getJSONArray("records").getJSONObject(0).getLong("dropId"))
        assertEquals(2L, restored.getLong("nextId"))
    }
}
