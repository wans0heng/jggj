package net.zxgl.testserver

import android.content.Context
import android.database.sqlite.SQLiteDatabase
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
class GameDatabaseInventoryGrantTest {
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

    private fun createRole(name: String): Long {
        val db = database.writableDatabase
        db.execSQL(
            "INSERT INTO accounts(client_uid, created_at, last_login_at) VALUES(?, 1, 1)",
            arrayOf("test-$name")
        )
        val accountId = db.rawQuery("SELECT last_insert_rowid()", null).use {
            it.moveToFirst()
            it.getLong(0)
        }
        db.execSQL(
            """INSERT INTO roles(account_id, server_id, role_name, character_sn, profession, created_at, updated_at)
               VALUES(?, 1, ?, 1, 1001, 1, 1)""",
            arrayOf(accountId, name)
        )
        return db.rawQuery("SELECT last_insert_rowid()", null).use {
            it.moveToFirst()
            it.getLong(0)
        }
    }

    private fun inventoryCount(roleId: Long): Int =
        database.readableDatabase.rawQuery(
            "SELECT COALESCE(SUM(item_count), 0) FROM role_inventory WHERE role_id = ?",
            arrayOf(roleId.toString())
        ).use { it.moveToFirst(); it.getInt(0) }

    @Test fun repeatedGrantKeyDoesNotDuplicateInventoryAndRejectsOtherRole() {
        val owner = createRole("owner")
        val other = createRole("other")

        val first = database.addInventoryItems(owner, 203479, 7, 0, 5, grantKey = "monster-drop:77")
        assertNotNull(first)
        assertEquals(7, inventoryCount(owner))
        assertEquals(2, first!!.size)

        assertEquals(emptyList<GameDatabase.InventoryChange>(),
            database.addInventoryItems(owner, 203479, 7, 0, 5, grantKey = "monster-drop:77"))
        assertEquals(7, inventoryCount(owner))
        assertNull(database.addInventoryItems(other, 203479, 7, 0, 5, grantKey = "monster-drop:77"))
        assertEquals(0, inventoryCount(other))
    }

    @Test fun failedInventoryWriteRollsBackGrantReservation() {
        val owner = createRole("owner")
        assertNull(database.addInventoryItems(999999L, 203479, 1, 0, 5, grantKey = "monster-drop:88"))

        val reservationCount = database.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM inventory_grants WHERE grant_key = ?",
            arrayOf("monster-drop:88")
        ).use { it.moveToFirst(); it.getInt(0) }
        assertEquals(0, reservationCount)

        assertNotNull(database.addInventoryItems(owner, 203479, 1, 0, 5, grantKey = "monster-drop:88"))
        assertEquals(1, inventoryCount(owner))
    }

    @Test fun freshDatabaseCreatesGrantTable() {
        database.writableDatabase.rawQuery(
            "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'inventory_grants'",
            null
        ).use { assertTrue(it.moveToFirst()) }
    }

    @Test fun version20DatabaseMigratesGrantTableWithoutDroppingExistingData() {
        database.close()
        context.deleteDatabase("zx_test_server.db")
        val legacy = SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath("zx_test_server.db"), null)
        legacy.execSQL("CREATE TABLE migration_sentinel(value TEXT NOT NULL)")
        legacy.execSQL("INSERT INTO migration_sentinel(value) VALUES('preserve-me')")
        legacy.version = 20
        legacy.close()

        database = GameDatabase(context)
        val upgraded = database.writableDatabase
        upgraded.rawQuery(
            "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'inventory_grants'",
            null
        ).use { assertTrue(it.moveToFirst()) }
        upgraded.rawQuery("SELECT value FROM migration_sentinel", null).use {
            assertTrue(it.moveToFirst())
            assertEquals("preserve-me", it.getString(0))
        }
        assertEquals(21, upgraded.version)
    }
}
