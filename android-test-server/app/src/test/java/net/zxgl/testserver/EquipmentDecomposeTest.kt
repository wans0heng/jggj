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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class EquipmentDecomposeTest {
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

    private fun createRole(): Long {
        val db = database.writableDatabase
        db.execSQL(
            "INSERT INTO accounts(client_uid, created_at, last_login_at) VALUES('decompose-test', 1, 1)"
        )
        val accountId = db.rawQuery(
            "SELECT account_id FROM accounts WHERE client_uid = 'decompose-test' LIMIT 1", null
        ).use { it.moveToFirst(); it.getLong(0) }
        db.execSQL(
            """INSERT INTO roles(account_id, server_id, role_name, character_sn, profession, created_at, updated_at)
               VALUES(?, 1, 'decompose-role', 1001, 1001, 1, 1)""",
            arrayOf(accountId)
        )
        return db.rawQuery(
            "SELECT role_id FROM roles WHERE account_id = ? LIMIT 1", arrayOf(accountId.toString())
        ).use { it.moveToFirst(); it.getLong(0) }
    }

    @Test fun decompositionConsumesItemAndCreditsConfiguredRecoveryInOneOperation() {
        val roleId = createRole()
        val added = database.addInventoryItems(roleId, 300001, 1, 0, 1)!!
        val itemId = added.single().item.itemId
        database.setCurrency(roleId, 1101, 25L)

        val result = database.decomposeEquipment(
            roleId, listOf(itemId), mapOf(300001 to (1101 to 75L))
        )!!

        assertEquals(1, result.changes.size)
        assertTrue(result.changes.single().isDeleted)
        assertEquals(1101, result.currencyKey)
        assertEquals(75L, result.totalCurrency)
        assertEquals(100L, result.currencyBalance)
        assertEquals(100L, database.getCurrency(roleId, 1101))
        assertTrue(database.listInventory(roleId).none { it.itemId == itemId })
    }

    @Test fun missingRecoveryRuleRefusesDecompositionWithoutLosingTheItem() {
        val roleId = createRole()
        val itemId = database.addInventoryItems(roleId, 399999, 1, 0, 1)!!.single().item.itemId

        val result = database.decomposeEquipment(roleId, listOf(itemId), emptyMap())!!

        assertTrue(result.changes.isEmpty())
        assertEquals(0L, result.totalCurrency)
        assertEquals(0L, database.getCurrency(roleId, 1103))
        assertTrue(database.listInventory(roleId).any { it.itemId == itemId && it.count == 1 })
    }

    @Test fun currencyOverflowRollsBackInventoryConsumption() {
        val roleId = createRole()
        val itemId = database.addInventoryItems(roleId, 300001, 1, 0, 1)!!.single().item.itemId
        database.setCurrency(roleId, 1103, Long.MAX_VALUE)

        try {
            database.decomposeEquipment(roleId, listOf(itemId), mapOf(300001 to (1103 to 1L)))
            fail("currency overflow must abort the complete transaction")
        } catch (_: ArithmeticException) {
        }

        assertTrue(database.listInventory(roleId).any { it.itemId == itemId && it.count == 1 })
        assertEquals(Long.MAX_VALUE, database.getCurrency(roleId, 1103))
    }
}
