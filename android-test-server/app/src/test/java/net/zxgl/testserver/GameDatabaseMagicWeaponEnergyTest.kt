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

    private fun createRole(clientUid: String = "magic-weapon-energy-test", roleName: String = "法宝精力测试"): Long {
        val db = database.writableDatabase
        db.execSQL(
            "INSERT INTO accounts(client_uid, created_at, last_login_at) VALUES(?, 1, 1)",
            arrayOf(clientUid)
        )
        val accountId = db.rawQuery(
            "SELECT account_id FROM accounts WHERE client_uid = ? LIMIT 1",
            arrayOf(clientUid)
        ).use { check(it.moveToFirst()); it.getLong(0) }
        db.execSQL(
            """INSERT INTO roles(account_id, server_id, role_name, character_sn, profession, created_at, updated_at)
               VALUES(?, 1, ?, 1001, 1001, 1, 1)""",
            arrayOf(accountId, roleName)
        )
        return db.rawQuery(
            "SELECT role_id FROM roles WHERE account_id = ? AND role_name = ? LIMIT 1",
            arrayOf(accountId.toString(), roleName)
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
        database.updateRoleLevel(roleId, 145)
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

    @Test fun remoteMagicWeaponSnapshotContainsOnlyTargetOwnersEquippedSlot311Item() {
        val ownerRoleId = createRole("remote-detail-owner", "法宝详情持有人")
        val viewerRoleId = createRole("remote-detail-viewer", "法宝详情查看者")
        val weapon = database.addInventoryItem(ownerRoleId, 70013111, 1, 0, 1)!!.item
        val bagWeapon = database.addInventoryItem(ownerRoleId, 20013211, 1, 0, 1)!!.item
        val refine = List(9) { (it + 1) * 0.25f }
        assertTrue(database.saveMagicWeaponBloodRefine(ownerRoleId, weapon.itemId, weapon.itemSn, refine))
        assertNotNull(database.equipInventoryItem(ownerRoleId, weapon.itemId, weapon.itemSn, 311))

        val ownerSnapshot = database.listEquippedMagicWeaponSnapshots(ownerRoleId, context)
        assertEquals(1, ownerSnapshot.size)
        assertEquals(weapon.itemId, ownerSnapshot.single().item.itemId)
        assertEquals(311, ownerSnapshot.single().item.slotId)
        assertEquals(refine, ownerSnapshot.single().bloodRefine)
        assertTrue(ownerSnapshot.single().createSn > 0)

        // Viewer role cannot obtain owner's equipment snapshot by supplying owner's item ID.
        assertTrue(database.listEquippedMagicWeaponSnapshots(viewerRoleId, context).isEmpty())
        // A bag-only treasure never enters the remote equipped snapshot.
        assertFalse(ownerSnapshot.any { it.item.itemId == bagWeapon.itemId })
    }

    @Test fun magicWeaponBloodRefinePersistsByItemAndSurvivesReconnect() {
        val roleId = createRole()
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        val values = listOf(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f)
        assertTrue(database.saveMagicWeaponBloodRefine(roleId, weapon.itemId, weapon.itemSn, values))
        assertEquals(values, database.magicWeaponBloodRefine(roleId, weapon.itemId))
        assertEquals(List(9) { 0f }, database.magicWeaponBloodRefine(roleId, weapon.itemId + 999))
        database.close()
        database = GameDatabase(context)
        assertEquals(values, database.magicWeaponBloodRefine(roleId, weapon.itemId))
        assertFalse(database.saveMagicWeaponBloodRefine(roleId, weapon.itemId, weapon.itemSn, List(8) { 1f }))
        assertFalse(database.saveMagicWeaponBloodRefine(roleId, weapon.itemId, 99999999, values))
        assertFalse(database.saveMagicWeaponBloodRefine(roleId, weapon.itemId + 99, weapon.itemSn, values))
    }

    @Test fun bloodRefineReadIsScopedToOwningRoleNotTheRemoteViewer() {
        val ownerRoleId = createRole("blood-refine-owner", "法宝持有人")
        val viewerRoleId = createRole("blood-refine-viewer", "查看者")
        val weapon = database.addInventoryItem(ownerRoleId, 70013111, 1, 0, 1)!!.item
        val values = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f)

        assertTrue(database.saveMagicWeaponBloodRefine(ownerRoleId, weapon.itemId, weapon.itemSn, values))

        // The owner can read the persisted nine-value snapshot.
        assertEquals(values, database.magicWeaponBloodRefine(ownerRoleId, weapon.itemId))
        // A different role cannot read another role's private ledger merely by knowing itemId.
        assertEquals(List(9) { 0f }, database.magicWeaponBloodRefine(viewerRoleId, weapon.itemId))
        // Looking up the same item under the owner after the viewer read remains intact.
        assertEquals(values, database.magicWeaponBloodRefine(ownerRoleId, weapon.itemId))
    }

    @Test fun magicWeaponBloodRefineFollowsItemFromBagToSlot311AndBack() {
        val roleId = createRole()
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        val values = listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f, 2.25f)

        assertTrue(database.saveMagicWeaponBloodRefine(roleId, weapon.itemId, weapon.itemSn, values))
        assertNotNull(database.equipInventoryItem(roleId, weapon.itemId, weapon.itemSn, 311))
        assertEquals(values, database.magicWeaponBloodRefine(roleId, weapon.itemId))

        database.close()
        database = GameDatabase(context)
        assertEquals(values, database.magicWeaponBloodRefine(roleId, weapon.itemId))

        assertNotNull(database.unequipSlots(roleId, listOf(311)))
        assertEquals(values, database.magicWeaponBloodRefine(roleId, weapon.itemId))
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


    @Test fun magicWeaponGatherExpConsumesAllSourceMaterialsAndPersistsAcrossReconnect() {
        val roleId = createRole()
        database.updateRoleLevel(roleId, 145)
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        assertNotNull(database.equipInventoryItem(roleId, weapon.itemId, weapon.itemSn, 311))
        val small = database.addInventoryItem(roleId, 203659, 2, 0, 99)!!.item
        val large = database.addInventoryItem(roleId, 203660, 3, 0, 99)!!.item

        val result = database.consumeMagicWeaponExpItems(
            roleId, weapon.itemId, 3, mapOf(203659 to 500L, 203660 to 5_500L),
            MagicWeaponLevelCatalog.rules()
        )
        assertNotNull(result)
        assertEquals(11, result!!.levelAfter)
        assertEquals(1_320L, result.expAfter)
        assertTrue(result.consumed.size == 2)
        assertTrue(database.listInventory(roleId).none { it.itemId == small.itemId || it.itemId == large.itemId })
        assertEquals(11, database.magicWeaponEnergyState(roleId, weapon.itemId).level)
        assertEquals(1_320L, database.magicWeaponEnergyState(roleId, weapon.itemId).exp)

        database.close()
        database = GameDatabase(context)
        assertEquals(1_320L, database.magicWeaponEnergyState(roleId, weapon.itemId).exp)
        assertNull(database.consumeMagicWeaponExpItems(
            roleId, weapon.itemId, 3, mapOf(203659 to 500L, 203660 to 5_500L),
            MagicWeaponLevelCatalog.rules()
        ))
    }

    @Test fun intrinsicSkillCastAddsOneExpToEquippedWeaponAndPersists() {
        val roleId = createRole()
        database.updateRoleLevel(roleId, 145)
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        assertNotNull(database.equipInventoryItem(roleId, weapon.itemId, weapon.itemSn, 311))

        val first = database.grantMagicWeaponCastExp(
            roleId, weapon.itemId, weapon.itemSn, 1L, 145, MagicWeaponLevelCatalog.rules()
        )
        assertNotNull(first)
        assertEquals(0L, first!!.expBefore)
        assertEquals(1L, first.expAfter)
        assertEquals(1, first.levelAfter)

        val second = database.grantMagicWeaponCastExp(
            roleId, weapon.itemId, weapon.itemSn, 1L, 145, MagicWeaponLevelCatalog.rules()
        )
        assertNotNull(second)
        assertEquals(2L, second!!.expAfter)
        assertEquals(2L, database.magicWeaponEnergyState(roleId, weapon.itemId).exp)

        database.close()
        database = GameDatabase(context)
        assertEquals(2L, database.magicWeaponEnergyState(roleId, weapon.itemId).exp)
    }

    @Test fun intrinsicSkillCastExpRejectsWeaponThatIsNotEquipped() {
        val roleId = createRole()
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        assertNull(database.grantMagicWeaponCastExp(
            roleId, weapon.itemId, weapon.itemSn, 1L, 145, MagicWeaponLevelCatalog.rules()
        ))
        assertEquals(0L, database.magicWeaponEnergyState(roleId, weapon.itemId).exp)
    }

    @Test fun intrinsicSkillCastExpRollsBackWhenLedgerWriteFails() {
        val roleId = createRole()
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        assertNotNull(database.equipInventoryItem(roleId, weapon.itemId, weapon.itemSn, 311))
        database.writableDatabase.execSQL(
            """CREATE TRIGGER fail_magic_weapon_cast_exp
               BEFORE INSERT ON role_data
               WHEN NEW.data_key = 'magic_weapon_energy'
               BEGIN SELECT RAISE(ABORT, 'injected cast exp write failure'); END"""
        )
        assertNull(database.grantMagicWeaponCastExp(
            roleId, weapon.itemId, weapon.itemSn, 1L, 145, MagicWeaponLevelCatalog.rules()
        ))
        assertEquals(0L, database.magicWeaponEnergyState(roleId, weapon.itemId).exp)
    }

    @Test fun magicWeaponGatherExpRollsBackMaterialDeletionWhenLedgerWriteFails() {
        val roleId = createRole()
        database.updateRoleLevel(roleId, 145)
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        assertNotNull(database.equipInventoryItem(roleId, weapon.itemId, weapon.itemSn, 311))
        val small = database.addInventoryItem(roleId, 203659, 2, 0, 99)!!.item
        val large = database.addInventoryItem(roleId, 203660, 3, 0, 99)!!.item

        database.writableDatabase.execSQL(
            """CREATE TRIGGER fail_magic_weapon_exp_ledger
               BEFORE INSERT ON role_data
               WHEN NEW.data_key = 'magic_weapon_energy'
               BEGIN SELECT RAISE(ABORT, 'injected ledger write failure'); END"""
        )

        assertNull(database.consumeMagicWeaponExpItems(
            roleId, weapon.itemId, 3, mapOf(203659 to 500L, 203660 to 5_500L),
            MagicWeaponLevelCatalog.rules()
        ))
        assertEquals(2, database.listInventory(roleId).single { it.itemId == small.itemId }.count)
        assertEquals(3, database.listInventory(roleId).single { it.itemId == large.itemId }.count)
        assertEquals(GameDatabase.MagicWeaponEnergyState(1, 0L, 0L),
            database.magicWeaponEnergyState(roleId, weapon.itemId))
    }

    @Test fun magicWeaponGatherExpRejectsUnownedTargetAndKeepsMaterials() {
        val roleId = createRole()
        val small = database.addInventoryItem(roleId, 203659, 2, 0, 99)!!.item
        assertNull(database.consumeMagicWeaponExpItems(
            roleId, 999999L, 1, mapOf(203659 to 500L, 203660 to 5_500L),
            MagicWeaponLevelCatalog.rules()
        ))
        assertEquals(2, database.listInventory(roleId).single { it.itemId == small.itemId }.count)
    }

    @Test fun magicWeaponEnchantConsumesCostsAndPersistsMarkerAcrossReconnect() {
        val roleId = createRole()
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        assertNotNull(database.equipInventoryItem(roleId, weapon.itemId, weapon.itemSn, 311))
        val material = database.addInventoryItem(roleId, 203681, 2, 0, 99)!!.item
        database.writableDatabase.execSQL(
            "INSERT INTO role_currency(role_id,currency_key,amount,updated_at) VALUES(?,1103,250000,1)",
            arrayOf(roleId)
        )

        val result = database.consumeMagicWeaponEnchantCost(
            roleId, weapon.itemId, 3, MagicWeaponEnchantCatalog.get(203681)!!
        )
        assertNotNull(result)
        assertEquals(203681, result!!.qiGuangSn)
        assertEquals(1, database.listInventory(roleId).single { it.itemId == material.itemId }.count)
        assertEquals(150000L, database.getCurrency(roleId, 1103))
        val stored = JSONObject(database.loadRoleData(roleId, "magic_weapon_enchant")!!)
        assertEquals(203681, stored.getJSONObject("Items").getJSONObject(weapon.itemId.toString()).getInt("QiGuangSn"))

        database.close()
        database = GameDatabase(context)
        val afterReconnect = JSONObject(database.loadRoleData(roleId, "magic_weapon_enchant")!!)
        assertEquals(203681, afterReconnect.getJSONObject("Items").getJSONObject(weapon.itemId.toString()).getInt("QiGuangSn"))
        assertEquals(150000L, database.getCurrency(roleId, 1103))
    }

    @Test fun magicWeaponEnchantRejectsMissingCostsWithoutConsumingAnything() {
        val roleId = createRole()
        val weapon = database.addInventoryItem(roleId, 70013111, 1, 0, 1)!!.item
        assertNotNull(database.equipInventoryItem(roleId, weapon.itemId, weapon.itemSn, 311))
        val material = database.addInventoryItem(roleId, 203680, 1, 0, 99)!!.item

        assertNull(database.consumeMagicWeaponEnchantCost(
            roleId, weapon.itemId, 3, MagicWeaponEnchantCatalog.get(203680)!!
        ))
        assertEquals(1, database.listInventory(roleId).single { it.itemId == material.itemId }.count)
        assertNull(database.loadRoleData(roleId, "magic_weapon_enchant"))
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
