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
class GameDatabaseMagicWeaponEnergyTest {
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
            "INSERT INTO accounts(client_uid, created_at, last_login_at) VALUES(?, 1, 1)",
            arrayOf("magic-weapon-energy-test")
        )
        val accountId = db.rawQuery(
            "SELECT account_id FROM accounts WHERE client_uid = ? LIMIT 1",
            arrayOf("magic-weapon-energy-test")
        ).use { check(it.moveToFirst()); it.getLong(0) }
        db.execSQL(
            """INSERT INTO roles(account_id, server_id, role_name, character_sn, profession, created_at, updated_at)
               VALUES(?, 1, '法宝精力测试', 1001, 1001, 1, 1)""",
            arrayOf(accountId)
        )
        return db.rawQuery(
            "SELECT role_id FROM roles WHERE account_id = ? LIMIT 1",
            arrayOf(accountId.toString())
        ).use { check(it.moveToFirst()); it.getLong(0) }
    }

    private fun prepare(roleId: Long): Pair<Long, Long> {
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        assertNotNull(database.equipInventoryItem(roleId, weapon.itemId, weapon.itemSn, 311))
        val consumable = database.addInventoryItem(roleId, 203663, 2, 0, 99)!!.item
        return weapon.itemId to consumable.itemId
    }

    @Test fun magicWeaponEquipInSlot311PersistsAndCanBeTakenOff() {
        val roleId = createRole()
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item

        val equipped = database.equipInventoryItem(roleId, weapon.itemId, weapon.itemSn, 311)
        assertNotNull(equipped)
        assertEquals(weapon.itemId, equipped!!.single { it.slotId == 311 }.itemId)
        assertTrue(database.listInventory(roleId).none { it.itemId == weapon.itemId })

        database.close()
        database = GameDatabase(context)
        assertEquals(weapon.itemId, database.listEquipment(roleId).single { it.slotId == 311 }.itemId)

        val afterTakeOff = database.unequipSlots(roleId, listOf(311))
        assertNotNull(afterTakeOff)
        assertTrue(afterTakeOff!!.none { it.slotId == 311 })
        assertEquals(weapon.itemSn, database.listInventory(roleId).single { it.itemId == weapon.itemId }.itemSn)
    }

    @Test fun consumesItemPersistsEnergyAndCapsAtCurrentLevelMaximum() {
        val roleId = createRole()
        val (weaponId, consumableId) = prepare(roleId)
        val capacities = mapOf(1 to 240L, 2 to 260L)

        val first = database.consumeInventoryItemAndRestoreMagicWeaponEnergy(
            roleId, consumableId, 1, weaponId, 70013111, 100L, capacities
        )!!
        assertEquals(100L, first.energyAfter)
        assertEquals(1, first.consumed.item.count)
        assertFalse(first.consumed.isDeleted)
        assertEquals(GameDatabase.MagicWeaponEnergyState(1, 100L), database.magicWeaponEnergyState(roleId, weaponId))

        database.close()
        database = GameDatabase(context)
        assertEquals(GameDatabase.MagicWeaponEnergyState(1, 100L), database.magicWeaponEnergyState(roleId, weaponId))

        val second = database.consumeInventoryItemAndRestoreMagicWeaponEnergy(
            roleId, consumableId, 1, weaponId, 70013111, 5_000L, capacities
        )!!
        assertEquals(240L, second.energyAfter)
        assertTrue(second.consumed.isDeleted)
        assertTrue(database.listInventory(roleId).none { it.itemId == consumableId })

        assertNull(database.consumeInventoryItemAndRestoreMagicWeaponEnergy(
            roleId, consumableId, 1, weaponId, 70013111, 5_000L, capacities
        ))
    }

    @Test fun fullMagicWeaponDoesNotConsumeAnotherRecoveryItem() {
        val roleId = createRole()
        val (weaponId, consumableId) = prepare(roleId)
        val capacities = mapOf(1 to 240L)
        val fill = database.consumeInventoryItemAndRestoreMagicWeaponEnergy(
            roleId, consumableId, 1, weaponId, 70013111, 5_000L, capacities
        )!!
        assertEquals(240L, fill.energyAfter)
        assertEquals(1, database.listInventory(roleId).single { it.itemId == consumableId }.count)

        assertNull(database.consumeInventoryItemAndRestoreMagicWeaponEnergy(
            roleId, consumableId, 1, weaponId, 70013111, 5_000L, capacities
        ))
        assertEquals(1, database.listInventory(roleId).single { it.itemId == consumableId }.count)
    }

    @Test fun refusesToConsumeWhenMagicWeaponIsNotInActiveSlot311() {
        val roleId = createRole()
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        assertNotNull(database.equipInventoryItem(roleId, weapon.itemId, weapon.itemSn, 321))
        val consumable = database.addInventoryItem(roleId, 203663, 2, 0, 99)!!.item

        assertNull(database.consumeInventoryItemAndRestoreMagicWeaponEnergy(
            roleId, consumable.itemId, 1, weapon.itemId, weapon.itemSn, 5_000L, mapOf(1 to 240L)
        ))
        assertEquals(2, database.listInventory(roleId).single { it.itemId == consumable.itemId }.count)
    }

    @Test fun refusesToConsumeWhenNoMagicWeaponIsEquipped() {
        val roleId = createRole()
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        val consumable = database.addInventoryItem(roleId, 203663, 2, 0, 99)!!.item

        assertNull(database.consumeInventoryItemAndRestoreMagicWeaponEnergy(
            roleId, consumable.itemId, 1, weapon.itemId, weapon.itemSn, 5_000L, mapOf(1 to 240L)
        ))
        assertEquals(2, database.listInventory(roleId).single { it.itemId == consumable.itemId }.count)
    }
}
