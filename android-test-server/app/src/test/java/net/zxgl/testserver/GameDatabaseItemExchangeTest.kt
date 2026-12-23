package net.zxgl.testserver

import android.content.Context
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class GameDatabaseItemExchangeTest {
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
            arrayOf("exchange-$name")
        )
        val accountId = db.rawQuery(
            "SELECT account_id FROM accounts WHERE client_uid = ? LIMIT 1",
            arrayOf("exchange-$name")
        ).use { it.moveToFirst(); it.getLong(0) }
        db.execSQL(
            """INSERT INTO roles(account_id, server_id, role_name, character_sn, profession, created_at, updated_at)
               VALUES(?, 1, ?, 1001, 1001, 1, 1)""",
            arrayOf(accountId, name)
        )
        return db.rawQuery(
            "SELECT role_id FROM roles WHERE account_id = ? LIMIT 1",
            arrayOf(accountId.toString())
        ).use { it.moveToFirst(); it.getLong(0) }
    }

    private fun count(roleId: Long, itemSn: Int): Int =
        database.readableDatabase.rawQuery(
            "SELECT COALESCE(SUM(item_count), 0) FROM role_inventory WHERE role_id = ? AND item_sn = ?",
            arrayOf(roleId.toString(), itemSn.toString())
        ).use { it.moveToFirst(); it.getInt(0) }

    @Test fun exchangeConsumesMaterialsAndGrantsItemsAndCurrencyWithCounter() {
        val role = createRole("success")
        assertNotNull(database.addInventoryItems(role, 501, 5, 0, 99))
        database.setCurrency(role, 1103, 100)

        val result = database.transactItemExchange(
            roleId = role, counterField = "times", counterKey = "42",
            requestedCount = 2, maxCount = 4,
            materialCounts = mapOf(501 to 2, 1103 to 10),
            grants = listOf(
                GameDatabase.ItemExchangeGrant(700, 2, 0, 5),
                GameDatabase.ItemExchangeGrant(1101, 3, 0, 1)
            )
        )

        assertNotNull(result)
        assertEquals(2, result!!.newCount)
        assertEquals(1, count(role, 501))
        assertEquals(4, count(role, 700))
        assertEquals(80L, database.getCurrency(role, 1103))
        assertEquals(6L, database.getCurrency(role, 1101))
        val state = org.json.JSONObject(database.loadRoleData(role, "item_exchange"))
        assertEquals(2, state.getJSONObject("Times").getInt("42"))
    }

    @Test fun directBuyCounterEnforcesLimitAndGiftIsNotTreatedAsPayment() {
        val role = createRole("direct")
        val grant = listOf(GameDatabase.ItemExchangeGrant(701, 1, 0, 99))
        val first = database.transactItemExchange(
            role, "buys", "10000:0", 1, 1, emptyMap(), grant
        )
        assertNotNull(first)
        assertNull(database.transactItemExchange(
            role, "buys", "10000:0", 1, 1, emptyMap(), grant
        ))
        assertEquals(1, count(role, 701))
    }

    @Test fun insufficientMaterialDoesNotAdvanceCounterOrGrantAnything() {
        val role = createRole("insufficient")
        assertNotNull(database.addInventoryItems(role, 501, 1, 0, 99))
        assertNull(database.transactItemExchange(
            role, "times", "43", 1, 5, mapOf(501 to 2),
            listOf(GameDatabase.ItemExchangeGrant(702, 1, 0, 99))
        ))
        assertEquals(1, count(role, 501))
        assertEquals(0, count(role, 702))
        assertNull(database.loadRoleData(role, "item_exchange"))
    }

    @Test fun ledgerWriteFailureRollsBackMaterialAndRewardChanges() {
        val role = createRole("rollback")
        assertNotNull(database.addInventoryItems(role, 501, 3, 0, 99))
        database.writableDatabase.execSQL(
            """CREATE TRIGGER reject_item_exchange BEFORE INSERT ON role_data
               WHEN NEW.data_key = 'item_exchange'
               BEGIN SELECT RAISE(ABORT, 'forced item exchange ledger failure'); END"""
        )

        assertNull(database.transactItemExchange(
            role, "times", "44", 1, 3, mapOf(501 to 2),
            listOf(GameDatabase.ItemExchangeGrant(703, 2, 0, 99))
        ))
        assertEquals(3, count(role, 501))
        assertEquals(0, count(role, 703))
        assertNull(database.loadRoleData(role, "item_exchange"))
    }

    @Test fun concurrentDirectBuyClaimsCannotExceedConfiguredLimit() {
        val role = createRole("race")
        val start = CountDownLatch(1)
        val done = CountDownLatch(2)
        val successes = java.util.concurrent.atomic.AtomicInteger(0)
        val pool = Executors.newFixedThreadPool(2)
        repeat(2) {
            pool.execute {
                try {
                    start.await()
                    val result = database.transactItemExchange(
                        role, "buys", "10000:1", 1, 1, emptyMap(),
                        listOf(GameDatabase.ItemExchangeGrant(704, 1, 0, 99))
                    )
                    if (result != null) successes.incrementAndGet()
                } finally { done.countDown() }
            }
        }
        start.countDown()
        assertTrue(done.await(10, TimeUnit.SECONDS))
        pool.shutdownNow()
        assertEquals(1, successes.get())
        assertEquals(1, count(role, 704))
        val state = org.json.JSONObject(database.loadRoleData(role, "item_exchange"))
        assertEquals(1, state.getJSONObject("Buys").getInt("10000:1"))
    }

    @Test fun exchangeGrantsEachMagicTreasureAsASeparateInstance() {
        val role = createRole("magic-instance-exchange")
        val result = database.transactItemExchange(
            role, "times", "magic-1", 2, 5, emptyMap(),
            listOf(GameDatabase.ItemExchangeGrant(70013111, 1, 0, 99))
        )
        assertNotNull(result)
        val rows = database.readableDatabase.rawQuery(
            "SELECT item_id, item_count FROM role_inventory WHERE role_id = ? AND item_sn = 70013111 ORDER BY item_id",
            arrayOf(role.toString())
        ).use { cursor ->
            buildList { while (cursor.moveToNext()) add(cursor.getLong(0) to cursor.getInt(1)) }
        }
        assertEquals(2, rows.size)
        assertEquals(2, rows.map { it.first }.toSet().size)
        assertTrue(rows.all { it.second == 1 })
    }
}
