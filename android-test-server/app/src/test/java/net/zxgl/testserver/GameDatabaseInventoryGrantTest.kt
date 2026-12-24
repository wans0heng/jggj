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
        val accountId = db.rawQuery(
            "SELECT account_id FROM accounts WHERE client_uid = ? LIMIT 1",
            arrayOf("test-$name")
        ).use {
            check(it.moveToFirst()) { "test account was not inserted" }
            it.getLong(0)
        }
        db.execSQL(
            """INSERT INTO roles(account_id, server_id, role_name, character_sn, profession, created_at, updated_at)
               VALUES(?, 1, ?, 1001, 1001, 1, 1)""",
            arrayOf(accountId, name)
        )
        return db.rawQuery(
            "SELECT role_id FROM roles WHERE account_id = ? AND role_name = ? LIMIT 1",
            arrayOf(accountId.toString(), name)
        ).use {
            check(it.moveToFirst()) { "test role was not inserted" }
            it.getLong(0)
        }
    }

    private fun inventoryCount(roleId: Long): Int =
        database.readableDatabase.rawQuery(
            "SELECT COALESCE(SUM(item_count), 0) FROM role_inventory WHERE role_id = ?",
            arrayOf(roleId.toString())
        ).use { it.moveToFirst(); it.getInt(0) }


    private fun itemCount(roleId: Long, itemSn: Int): Int =
        database.readableDatabase.rawQuery(
            "SELECT COALESCE(SUM(item_count), 0) FROM role_inventory WHERE role_id = ? AND item_sn = ?",
            arrayOf(roleId.toString(), itemSn.toString())
        ).use { it.moveToFirst(); it.getInt(0) }

    @Test fun roleOneStarterInitializationDoesNotGrantWorldMapTeleportTalismans() {
        val role = createRole("role-one-no-teleport-grant")
        assertEquals(1L, role)

        database.ensureStarterInventory(role)

        assertEquals(0, itemCount(role, 203310))
        assertEquals(500_000_000L, database.getCurrency(role, 1103))
        assertEquals(500_000_000L, database.getCurrency(role, 1101))
    }

    @Test fun roleOneReceivesOneMagicTreasureAndAllBloodRefineAndEnchantMaterialsOnce() {
        val role = createRole("role-one-magic-treasure-test-kit")
        assertEquals(1L, role)

        database.ensureStarterInventory(role)
        assertEquals(1, itemCount(role, 70013111))
        assertEquals("first attachment in equipment position 32", 1, itemCount(role, 20013211))
        assertEquals("second attachment in equipment position 33", 1, itemCount(role, 20013311))
        for (itemSn in 203680..203685) assertEquals("enchant material $itemSn", 10, itemCount(role, itemSn))
        for (itemSn in listOf(203659, 203660)) assertEquals("magic treasure EXP material $itemSn", 10, itemCount(role, itemSn))
        for (itemSn in 203826..203834) assertEquals("blood-refine material $itemSn", 10, itemCount(role, itemSn))
        assertTrue("the test treasure remains in the bag, not auto-equipped", database.listEquipment(role).isEmpty())

        database.ensureStarterInventory(role)
        assertEquals(1, itemCount(role, 70013111))
        assertEquals(1, itemCount(role, 20013211))
        assertEquals(1, itemCount(role, 20013311))
        for (itemSn in 203680..203685) assertEquals(10, itemCount(role, itemSn))
        for (itemSn in listOf(203659, 203660)) assertEquals(10, itemCount(role, itemSn))
        for (itemSn in 203826..203834) assertEquals(10, itemCount(role, itemSn))
    }

    @Test fun roleOneBloodRefineMaterialsAreToppedUpForPreviouslyInitializedAccounts() {
        val role = createRole("role-one-blood-refine-topup")
        assertEquals(1L, role)

        // Simulate an older server that already recorded the v1 grant but left
        // only two pieces of this material in the role's inventory.
        database.addInventoryItems(
            role, 203826, 2, 0, 999,
            grantKey = "role-1-magic-treasure-blood-refine-material-203826-v1"
        )
        assertEquals(2, itemCount(role, 203826))

        database.ensureStarterInventory(role)

        assertEquals("existing role is topped up to ten, not granted another ten", 10, itemCount(role, 203826))
        for (itemSn in 203827..203834) assertEquals(10, itemCount(role, itemSn))
        database.ensureStarterInventory(role)
        for (itemSn in 203826..203834) assertEquals(10, itemCount(role, itemSn))
    }

    @Test fun magicTreasureTestKitIsRestrictedToRoleOne() {
        val roleOne = createRole("role-one-magic-kit-owner")
        val roleTwo = createRole("role-two-no-magic-kit")
        assertEquals(1L, roleOne)
        assertEquals(2L, roleTwo)

        database.ensureStarterInventory(roleOne)
        database.ensureStarterInventory(roleTwo)
        assertEquals(1, itemCount(roleOne, 70013111))
        assertEquals(0, itemCount(roleTwo, 70013111))
        for (itemSn in listOf(20013211, 20013311, 203659, 203660) + (203680..203685).toList() + (203826..203834).toList()) {
            assertEquals("role two must not receive $itemSn", 0, itemCount(roleTwo, itemSn))
        }
    }

    @Test fun roleOneLegacyEquipmentAndForcedLevelAreRemovedOnlyOnce() {
        val role = createRole("role-one-fixture-cleanup")
        assertEquals(1L, role)
        val item = database.addInventoryItem(role, 10000001, 1, 0, 1)!!.item
        database.writableDatabase.execSQL(
            "INSERT INTO inventory_grants(grant_key, role_id, created_at) VALUES(?, ?, 1)",
            arrayOf("equipment-restriction-test-kit-v1", role)
        )
        database.writableDatabase.execSQL(
            "UPDATE roles SET level = 145, xp = 9876 WHERE role_id = ?",
            arrayOf(role)
        )
        database.writableDatabase.execSQL(
            """INSERT INTO role_equipment(item_id, role_id, slot_id, item_sn, quality, refine_level, bag_type, page_id, updated_at)
               VALUES(?, ?, 1, ?, 0, 0, 1, 0, 1)""",
            arrayOf(item.itemId, role, item.itemSn)
        )

        val result = database.removeRoleOneTestFixtures(role)
        assertTrue(result.second)
        assertEquals(0, database.listInventory(role).size)
        assertTrue(database.listEquipment(role).isEmpty())
        assertEquals(145, database.getRoleProgress(role)!!.level)
        assertEquals(0f, database.getRoleProgress(role)!!.xp)

        // A later legitimate item with the same SN and later level progress are preserved.
        database.addInventoryItem(role, 10000001, 1, 0, 1)
        database.saveRoleExperience(role, 146, 100f)
        val second = database.removeRoleOneTestFixtures(role)
        assertFalse(second.second)
        assertEquals(1, database.listInventory(role).size)
        assertEquals(146, database.getRoleProgress(role)!!.level)
    }

    @Test fun roleOneCleanupPreservesUntrackedBagItemsButRemovesEquippedItems() {
        val role = createRole("role-one-preserve-legitimate-bag")
        assertEquals(1L, role)
        val equipped = database.addInventoryItem(role, 10000001, 1, 0, 1, bagType = 1)!!.item
        val warehouse = database.addInventoryItem(role, 10000001, 1, 0, 1, bagType = 2)!!.item
        assertNotNull(database.equipInventoryItem(role, equipped.itemId, equipped.itemSn, 1))

        val result = database.removeRoleOneTestFixtures(role)
        assertTrue(result.second)
        assertTrue(database.listEquipment(role).isEmpty())
        assertEquals(listOf(warehouse.itemId), database.listInventory(role).map { it.itemId })
    }

    @Test fun equipmentSnapshotRejectsDuplicateItemIdentityEvenAcrossDifferentSlots() {
        val role = createRole("duplicate-equipment-identity")
        val item = GameDatabase.EquippedItem(9001L, role, 1, 302001, 4, 0)
        assertFalse(GameDatabase.hasValidEquipmentSnapshot(role, listOf(item, item.copy(slotId = 2))))
    }

    @Test fun equipmentSnapshotRejectsDuplicateSlotsAndInvalidMetadata() {
        val role = createRole("invalid-equipment-snapshot")
        val item = GameDatabase.EquippedItem(9001L, role, 1, 302001, 4, 0)
        assertFalse(GameDatabase.hasValidEquipmentSnapshot(role, listOf(item, item.copy(itemId = 9002L))))
        assertFalse(GameDatabase.hasValidEquipmentSnapshot(role, listOf(item.copy(refineLevel = -1))))
        assertFalse(GameDatabase.hasValidEquipmentSnapshot(role, listOf(item.copy(quality = -1))))
    }

    @Test fun equipmentRefinementSurvivesSlotReplacement() {
        val role = createRole("equipment-refine-replacement")
        val first = database.addInventoryItem(role, 302001, 1, 4, 1)!!.item
        val second = database.addInventoryItem(role, 302002, 1, 4, 1)!!.item
        assertNotNull(database.equipInventoryItem(role, first.itemId, first.itemSn, slotId = 1))
        database.writableDatabase.execSQL(
            "UPDATE role_equipment SET refine_level = 9 WHERE role_id = ? AND item_id = ?",
            arrayOf(role, first.itemId)
        )
        assertNotNull(database.equipInventoryItem(role, second.itemId, second.itemSn, slotId = 1))
        assertEquals(1, database.listInventory(role).single { it.itemId == first.itemId }.count)
        val restored = database.equipInventoryItem(role, first.itemId, first.itemSn, slotId = 1)
        assertNotNull(restored)
        assertEquals(9, restored!!.single { it.itemId == first.itemId }.refineLevel)
    }

    @Test fun equipmentRefinementSurvivesUnequipAndReequip() {
        val role = createRole("equipment-refine-roundtrip")
        val granted = database.addInventoryItem(role, 302001, 1, 4, 1)!!
        val item = granted.item
        assertNotNull(database.equipInventoryItem(role, item.itemId, item.itemSn, slotId = 1))
        database.writableDatabase.execSQL(
            "UPDATE role_equipment SET refine_level = 7 WHERE role_id = ? AND item_id = ?",
            arrayOf(role, item.itemId)
        )
        assertNotNull(database.unequipSlots(role, listOf(1)))
        assertEquals(1, database.listInventory(role).single { it.itemId == item.itemId }.count)
        val equipped = database.equipInventoryItem(role, item.itemId, item.itemSn, slotId = 1)
        assertNotNull(equipped)
        assertEquals(7, equipped!!.single { it.itemId == item.itemId }.refineLevel)
    }

    @Test fun equipmentCannotBeEquippedDirectlyFromWarehouse() {
        val role = createRole("equipment-from-warehouse")
        val granted = database.addInventoryItems(role, 302001, 1, 4, 1, bagType = 2)!!
        val item = granted.single().item
        assertNull(database.equipInventoryItem(role, item.itemId, item.itemSn, slotId = 1))
        assertEquals(1, database.listInventory(role).single().count)
        assertTrue(database.listEquipment(role).isEmpty())
    }

    @Test fun equipmentCannotBeEquippedFromNonMainInventoryPage() {
        val role = createRole("equipment-from-page")
        val granted = database.addInventoryItems(role, 302001, 1, 4, 1, bagType = 1, pageId = 2)!!
        val item = granted.single().item
        assertNull(database.equipInventoryItem(role, item.itemId, item.itemSn, slotId = 1))
        assertEquals(1, database.listInventory(role).single().count)
        assertTrue(database.listEquipment(role).isEmpty())
    }

    @Test fun newInventoryItemIdsAreGlobalAcrossRolesAndExistingSnapshots() {
        val firstRole = createRole("global-id-first")
        val secondRole = createRole("global-id-second")
        database.writableDatabase.execSQL(
            """INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at)
               VALUES(90000,?,?,0,203479,1,0,1)""",
            arrayOf(secondRole, 1)
        )
        val created = database.addInventoryItem(firstRole, 203480, 1, 0, 999)
        assertNotNull(created)
        assertTrue("new item ID must exceed every role's imported item IDs", created!!.item.itemId > 90000L)
        val next = database.addInventoryItem(secondRole, 203481, 1, 0, 999)
        assertNotNull(next)
        assertTrue("item IDs must be globally increasing", next!!.item.itemId > created.item.itemId)
    }

    @Test fun auraActivationConsumesAndPersistsStateAtomically() {
        val role = createRole("aura-activate")
        val item = database.addInventoryItems(role, 203534, 1, 0, 99)!!
        val rule = AuraConsumableCatalog.get(context, 203534)!!
        val now = 1_800_000_000_000L
        val result = database.consumeInventoryItemAndActivateAura(role, item.first().item.itemId, rule, now)
        assertNotNull(result)
        assertEquals(0, itemCount(role, 203534))
        assertEquals(listOf(423), result!!.active.map { it.auraSn })
        assertEquals(emptyList<Int>(), result.replacedAuraSns)

        database.close()
        database = GameDatabase(context)
        val restored = database.getActiveAuras(role, now + 1_000L)
        assertEquals(listOf(423), restored.map { it.auraSn })
        assertEquals(1, restored.size)
    }

    @Test fun auraConflictGroupRejectsSecondEffectWithoutConsumingEitherPriorityItem() {
        val role = createRole("aura-priority")
        val low = AuraConsumableCatalog.get(context, 203657)!!
        val high = AuraConsumableCatalog.get(context, 203794)!!
        val lowItem = database.addInventoryItems(role, low.itemSn, 1, 0, 99)!!
        val highItem = database.addInventoryItems(role, high.itemSn, 1, 0, 99)

        val first = database.consumeInventoryItemAndActivateAura(role, lowItem.first().item.itemId, low, 2_000_000L)
        assertNotNull(first)
        assertEquals(1, itemCount(role, 203794))
        assertNull(database.consumeInventoryItemAndActivateAura(role, highItem!!.first().item.itemId, high, 2_001_000L))
        assertEquals(1, itemCount(role, 203794))
        assertEquals(0, itemCount(role, 203657))
        assertEquals(listOf(344), database.getActiveAuras(role, 2_003_000L).map { it.auraSn })
    }

    @Test fun attackAndDefenseAuraGroupsCanBeActiveTogether() {
        val role = createRole("aura-independent-groups")
        val attack = AuraConsumableCatalog.get(context, 203534)!!
        val defense = AuraConsumableCatalog.get(context, 203535)!!
        val attackItem = database.addInventoryItems(role, attack.itemSn, 1, 0, 99)!!
        val defenseItem = database.addInventoryItems(role, defense.itemSn, 1, 0, 99)!!

        assertNotNull(database.consumeInventoryItemAndActivateAura(role, attackItem.first().item.itemId, attack, 4_000_000L))
        assertNotNull(database.consumeInventoryItemAndActivateAura(role, defenseItem.first().item.itemId, defense, 4_001_000L))
        assertEquals(setOf(423, 424), database.getActiveAuras(role, 4_002_000L).map { it.auraSn }.toSet())
        assertEquals(0, itemCount(role, 203534))
        assertEquals(0, itemCount(role, 203535))
    }

    @Test fun activeAuraSnapshotsExposePersistedAbsoluteExpiry() {
        val role = createRole("aura-snapshot-expiry")
        val rule = AuraConsumableCatalog.get(context, 203534)!!
        val item = database.addInventoryItems(role, rule.itemSn, 1, 0, 99)!!
        val now = 5_000_000L
        assertNotNull(database.consumeInventoryItemAndActivateAura(role, item.first().item.itemId, rule, now))

        val snapshots = database.getActiveAuraSnapshots(role, now + 1_000L)
        assertEquals(1, snapshots.size)
        assertEquals(423, snapshots.single().rule.auraSn)
        assertEquals(now + rule.durationMs, snapshots.single().expiresAtMs)
        assertTrue(database.getActiveAuraSnapshots(role, now + rule.durationMs).isEmpty())
    }

    @Test fun auraExpiryIsRemovedOnReadAndMissingItemNeverCreatesAura() {
        val role = createRole("aura-expiry")
        val rule = AuraConsumableCatalog.get(context, 203535)!!
        assertNull(database.consumeInventoryItemAndActivateAura(role, 203535L, rule, 3_000_000L))
        assertTrue(database.getActiveAuras(role, 3_000_000L).isEmpty())

        val item = database.addInventoryItems(role, 203535, 1, 0, 99)!!
        val activated = database.consumeInventoryItemAndActivateAura(role, item.first().item.itemId, rule, 3_000_000L)
        assertNotNull(activated)
        assertEquals(listOf(424), database.getActiveAuras(role, 3_000_001L).map { it.auraSn })
        assertTrue(database.getActiveAuras(role, 3_000_000L + rule.durationMs).isEmpty())
        assertTrue(database.loadRoleData(role, "aura")!!.contains("[]"))
    }

    @Test fun globalItemIdSequenceSurvivesDatabaseReopen() {
        val firstRole = createRole("global-id-before-restart")
        val first = database.addInventoryItem(firstRole, 203482, 1, 0, 999)
        assertNotNull(first)
        val previousId = first!!.item.itemId

        database.close()
        database = GameDatabase(context)

        val secondRole = createRole("global-id-after-restart")
        val second = database.addInventoryItem(secondRole, 203483, 1, 0, 999)
        assertNotNull(second)
        assertTrue("global item ID high-water mark must survive process/database reopen",
            second!!.item.itemId > previousId)
    }

    @Test fun equipmentRefineSuccessConsumesCostsAndPersistsLevelAndHistoryAtomically() {
        val role = createRole("refine-success")
        val itemId = 88001L
        assertTrue(database.replaceEquipment(role, listOf(
            GameDatabase.EquippedItem(itemId, role, 1, 90001, 3, 0)
        )))
        assertNotNull(database.addInventoryItems(role, 203562, 2, 0, 99))
        database.setCurrency(role, 1103, 100L)
        val config = EquipmentRefineDef(1010010101, 1, 1, 1, 1, 6000, 0,
            203562, 2, 1103, 25L)
        val result = database.refineEquipment(role, itemId, 1, config, successRoll = true)
        assertNotNull(result)
        assertTrue(result!!.success)
        assertEquals(1, result.refineLevel)
        assertEquals(0, itemCount(role, 203562))
        assertEquals(75L, database.getCurrency(role, 1103))
        assertEquals(1, database.listEquipment(role).single().refineLevel)
        val state = org.json.JSONObject(database.loadRoleData(role, "equip_grow")!!)
            .getJSONObject("Slots").getJSONObject("1")
        assertEquals(1, state.getInt("Refine"))
        assertEquals(1, state.getJSONArray("History").getInt(0))
    }

    @Test fun equipmentRefineFailureConsumesCostsAndAppliesConfiguredDowngrade() {
        val role = createRole("refine-failure")
        val itemId = 88002L
        assertTrue(database.replaceEquipment(role, listOf(
            GameDatabase.EquippedItem(itemId, role, 1, 90001, 3, 0)
        )))
        assertNotNull(database.addInventoryItems(role, 203562, 1, 0, 99))
        database.setCurrency(role, 1103, 100L)
        val seed = """{"Slots":{"1":{"Refine":3,"Gems":[203343],"History":[1,2,3]}}}"""
        assertTrue(database.saveRoleData(role, "equip_grow", seed))
        val config = EquipmentRefineDef(1010010102, 1, 1, 1, 4, 1200, 2,
            203562, 1, 1103, 25L)
        val result = database.refineEquipment(role, itemId, 1, config, successRoll = false)
        assertNotNull(result)
        assertFalse(result!!.success)
        assertEquals(1, result.refineLevel)
        assertEquals(75L, database.getCurrency(role, 1103))
        assertEquals(0, itemCount(role, 203562))
        val state = org.json.JSONObject(database.loadRoleData(role, "equip_grow")!!)
            .getJSONObject("Slots").getJSONObject("1")
        assertEquals(1, state.getInt("Refine"))
        assertEquals(203343, state.getJSONArray("Gems").getInt(0))
        assertEquals(listOf(1, 2, 3, 1), (0 until state.getJSONArray("History").length()).map {
            state.getJSONArray("History").getInt(it)
        })
    }

    @Test fun equipmentRefineInsufficientMaterialOrCurrencyDoesNotDeductAnything() {
        val role = createRole("refine-insufficient")
        val itemId = 88003L
        assertTrue(database.replaceEquipment(role, listOf(
            GameDatabase.EquippedItem(itemId, role, 1, 90001, 3, 0)
        )))
        assertNotNull(database.addInventoryItems(role, 203562, 1, 0, 99))
        database.setCurrency(role, 1103, 10L)
        val config = EquipmentRefineDef(1010010101, 1, 1, 1, 1, 6000, 0,
            203562, 2, 1103, 25L)
        val result = database.refineEquipment(role, itemId, 1, config, successRoll = true)
        assertNotNull(result)
        assertFalse(result!!.success)
        assertEquals(1, itemCount(role, 203562))
        assertEquals(10L, database.getCurrency(role, 1103))
        assertEquals(0, database.listEquipment(role).single().refineLevel)
        assertNull(database.loadRoleData(role, "equip_grow"))
    }

    @Test fun equipmentRefineLedgerFailureRollsBackMaterialCurrencyAndEquipment() {
        val role = createRole("refine-rollback")
        val itemId = 88004L
        assertTrue(database.replaceEquipment(role, listOf(
            GameDatabase.EquippedItem(itemId, role, 1, 90001, 3, 0)
        )))
        assertNotNull(database.addInventoryItems(role, 203562, 1, 0, 99))
        database.setCurrency(role, 1103, 100L)
        database.writableDatabase.execSQL(
            """CREATE TRIGGER reject_refine_ledger BEFORE INSERT ON role_data
               WHEN NEW.data_key = 'equip_grow'
               BEGIN SELECT RAISE(ABORT, 'forced refine ledger failure'); END"""
        )
        val config = EquipmentRefineDef(1010010101, 1, 1, 1, 1, 6000, 0,
            203562, 1, 1103, 25L)
        assertNull(database.refineEquipment(role, itemId, 1, config, successRoll = true))
        assertEquals(1, itemCount(role, 203562))
        assertEquals(100L, database.getCurrency(role, 1103))
        assertEquals(0, database.listEquipment(role).single().refineLevel)
    }

    @Test fun equipmentGemInlaySuccessConsumesCostsAndPersistsGem() {
        val role=createRole("gem-inlay-success"); val id=88101L
        assertTrue(database.replaceEquipment(role,listOf(GameDatabase.EquippedItem(id,role,1,90001,3,0))))
        assertNotNull(database.addInventoryItems(role,203343,2,0,99)); database.setCurrency(role,1103,100L)
        val cfg=EquipmentSlotDef(10000101,1,1,1,8000,1103,25L,emptyList(),emptyList(),emptyList(),listOf(203160),listOf(1))
        val r=database.inlayEquipmentGem(role,id,1,203343,cfg,true)
        assertNotNull(r); assertTrue(r!!.attempted); assertTrue(r.success)
        assertEquals(1,itemCount(role,203343)); assertEquals(75L,database.getCurrency(role,1103))
        assertEquals(203343,org.json.JSONObject(database.loadRoleData(role,"equip_grow")!!).getJSONObject("Slots").getJSONObject("1").getJSONArray("Gems").getInt(0))
    }

    @Test fun equipmentGemInlayFailedRollStillConsumesGemAndCurrency() {
        val role=createRole("gem-inlay-fail"); val id=88102L
        assertTrue(database.replaceEquipment(role,listOf(GameDatabase.EquippedItem(id,role,1,90001,3,0))))
        assertNotNull(database.addInventoryItems(role,203343,1,0,99)); database.setCurrency(role,1103,100L)
        val cfg=EquipmentSlotDef(10000101,1,1,1,500,1103,25L,emptyList(),emptyList(),emptyList(),listOf(203160),listOf(1))
        val r=database.inlayEquipmentGem(role,id,1,203343,cfg,false)
        assertNotNull(r); assertTrue(r!!.attempted); assertFalse(r.success)
        assertEquals(0,itemCount(role,203343)); assertEquals(75L,database.getCurrency(role,1103))
        assertNull(database.loadRoleData(role,"equip_grow"))
    }

    @Test fun equipmentGemRemovalConsumesToolAndReturnsSelectedGem() {
        val role=createRole("gem-remove"); val id=88103L
        assertTrue(database.replaceEquipment(role,listOf(GameDatabase.EquippedItem(id,role,1,90001,3,0))))
        assertNotNull(database.addInventoryItems(role,203160,2,0,99))
        assertTrue(database.saveRoleData(role,"equip_grow", """{"Slots":{"1":{"Refine":2,"Gems":[203343,203155],"History":[1,2]}}}"""))
        val r=database.removeEquipmentGem(role,id,1,0,203160,1,99,0)
        assertNotNull(r); assertEquals(203343,r!!.gemSn)
        assertEquals(1,itemCount(role,203160)); assertEquals(1,itemCount(role,203343))
        val gems=org.json.JSONObject(database.loadRoleData(role,"equip_grow")!!).getJSONObject("Slots").getJSONObject("1").getJSONArray("Gems")
        assertEquals(1,gems.length()); assertEquals(203155,gems.getInt(0))
    }

    @Test fun equipmentGemRemovalWithoutToolDoesNotChangeGemState() {
        val role=createRole("gem-remove-no-tool"); val id=88104L
        assertTrue(database.replaceEquipment(role,listOf(GameDatabase.EquippedItem(id,role,1,90001,3,0))))
        assertTrue(database.saveRoleData(role,"equip_grow", """{"Slots":{"1":{"Gems":[203343]}}}"""))
        assertNull(database.removeEquipmentGem(role,id,1,0,203160,1,99,0))
        assertEquals(203343,org.json.JSONObject(database.loadRoleData(role,"equip_grow")!!).getJSONObject("Slots").getJSONObject("1").getJSONArray("Gems").getInt(0))
    }

    @Test fun productionConsumesMaterialsAndGrantsOutputAtomically() {
        val role = createRole("production-success")
        assertNotNull(database.addInventoryItems(role, 501, 3, 0, 999))
        assertNotNull(database.addInventoryItems(role, 502, 2, 0, 999))

        val changes = database.produceInventoryItems(
            roleId = role, recipeSn = 10001,
            requirements = mapOf(501 to 2, 502 to 1),
            productSn = 700, productCount = 1, overlap = 1
        )

        assertNotNull(changes)
        assertEquals(1, itemCount(role, 501))
        assertEquals(1, itemCount(role, 502))
        assertEquals(1, itemCount(role, 700))
        database.readableDatabase.rawQuery(
            "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'produce_log'",
            arrayOf(role.toString())
        ).use {
            assertTrue(it.moveToFirst())
            val log = org.json.JSONObject(it.getString(0))
            assertEquals(1, log.getInt("ProduceCount"))
            assertEquals(10001, log.getInt("LastSn"))
            assertEquals(1, log.getInt("LastCount"))
            assertTrue("LastAt must match C# Unix seconds, not SQLite millisecond timestamps",
                log.getLong("LastAt") in 1_700_000_000L..4_000_000_000L)
        }
    }

    @Test fun productionLedgerFailureRollsBackMaterialAndProductChanges() {
        val role = createRole("production-rollback")
        assertNotNull(database.addInventoryItems(role, 501, 3, 0, 999))
        database.writableDatabase.execSQL(
            """CREATE TRIGGER reject_produce_log BEFORE INSERT ON role_data
               WHEN NEW.data_key = 'produce_log'
               BEGIN SELECT RAISE(ABORT, 'forced production ledger failure'); END"""
        )

        assertNull(database.produceInventoryItems(
            roleId = role, recipeSn = 10004,
            requirements = mapOf(501 to 2),
            productSn = 700, productCount = 1, overlap = 1
        ))
        assertEquals("material consumption must roll back", 3, itemCount(role, 501))
        assertEquals("product delivery must roll back", 0, itemCount(role, 700))
    }

    @Test fun productionWithInsufficientMaterialsDoesNotChangeInventory() {
        val role = createRole("production-insufficient")
        assertNotNull(database.addInventoryItems(role, 501, 2, 0, 999))

        assertNull(database.produceInventoryItems(
            roleId = role, recipeSn = 10002, requirements = mapOf(501 to 3),
            productSn = 700, productCount = 1, overlap = 1
        ))
        assertEquals(2, itemCount(role, 501))
        assertEquals(0, itemCount(role, 700))
        val logCount = database.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM role_data WHERE role_id = ? AND data_key = 'produce_log'",
            arrayOf(role.toString())
        ).use { it.moveToFirst(); it.getInt(0) }
        assertEquals(0, logCount)
    }

    @Test fun productionOutputStackLimitFailureDoesNotConsumeMaterials() {
        val role = createRole("production-capacity")
        assertNotNull(database.addInventoryItems(role, 501, 3, 0, 999))
        assertNotNull(database.addInventoryItems(role, 700, 1, 0, 1))

        assertNull(database.produceInventoryItems(
            roleId = role, recipeSn = 10003, requirements = mapOf(501 to 2),
            productSn = 700, productCount = 1, overlap = 1
        ))
        assertEquals(3, itemCount(role, 501))
        assertEquals(1, itemCount(role, 700))
    }

    @Test fun multiStackGrantFillsExistingStackAndPreservesEntireRewardCount() {
        val role = createRole("quest-reward-overlap")
        assertNotNull(database.addInventoryItems(role, 203479, 4, 0, 5))

        val changes = database.addInventoryItems(role, 203479, 12, 0, 5)

        assertNotNull(changes)
        assertEquals("all reward units must be persisted", 16, itemCount(role, 203479))
        assertEquals("existing stack plus three new stacks", 4, database.listInventory(role).size)
        assertEquals(listOf(5, 5, 5, 1).sorted(), database.listInventory(role).map { it.count }.sorted())
        assertEquals(4, changes!!.size)
        assertFalse(changes.first().isNew)
        assertTrue(changes.drop(1).all { it.isNew })
    }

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
        legacy.execSQL("CREATE TABLE roles(role_id INTEGER PRIMARY KEY)")
        legacy.execSQL("""CREATE TABLE role_equipment(item_id INTEGER NOT NULL, role_id INTEGER NOT NULL, slot_id INTEGER NOT NULL, item_sn INTEGER NOT NULL, quality INTEGER NOT NULL DEFAULT 0, refine_level INTEGER NOT NULL DEFAULT 0, bag_type INTEGER NOT NULL DEFAULT 1, page_id INTEGER NOT NULL DEFAULT 0, updated_at INTEGER NOT NULL, PRIMARY KEY(role_id, slot_id))""")
        legacy.execSQL("INSERT INTO role_equipment(item_id, role_id, slot_id, item_sn, quality, refine_level, bag_type, page_id, updated_at) VALUES(9001, 7, 11, 10000001, 4, 3, 1, 0, 2000)")
        legacy.execSQL("INSERT INTO roles(role_id) VALUES(7)")
        legacy.execSQL("""CREATE TABLE role_quest(role_id INTEGER PRIMARY KEY, quest_sn INTEGER NOT NULL, quest_state INTEGER NOT NULL, progress INTEGER NOT NULL DEFAULT 0, accept_time INTEGER NOT NULL DEFAULT 0, updated_at INTEGER NOT NULL, FOREIGN KEY(role_id) REFERENCES roles(role_id) ON DELETE CASCADE)""")
        legacy.execSQL("INSERT INTO role_quest VALUES(7,10001,2,9,1000,2000)")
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
        upgraded.rawQuery("SELECT item_id, refine_level FROM role_equipment_item_state WHERE role_id=7", null).use {
            assertTrue(it.moveToFirst())
            assertEquals(9001L, it.getLong(0))
            assertEquals(3, it.getInt(1))
        }
        upgraded.rawQuery("SELECT quest_sn, progress FROM role_quest WHERE role_id=7", null).use {
            assertTrue(it.moveToFirst())
            assertEquals(10001, it.getInt(0))
            assertEquals(9, it.getInt(1))
        }

        assertEquals(24, upgraded.version)
    }


    @Test fun maximumSharedDropLedgerPersistsBeyondLegacy256KbLimit() {
        val ledger = SharedDropLedger.decode(null)
        repeat(5_000) { index ->
            val id = index + 1L
            assertNotNull(ledger.create(
                requestedId = id, sceneSn = 301, spawnSn = 30102018L,
                itemSn = 203479, itemCount = 1, killerRoleId = 10L,
                teamId = 77L, pickFlag = PartyLedger.PICK_FLAG_ROUND_ROBIN,
                eligibleRoleIds = listOf(10L, 11L, 12L, 13L, 14L),
                createdAtMs = 1_700_000_000_000L + id,
                assignedRoleId = 10L, itemQuality = 3, overlap = 999
            ))
        }
        val encoded = ledger.encode()
        assertTrue("fixture must exceed the old 256 KB server_data limit", encoded.length > 256_000)
        assertTrue("fixture must remain below the bounded 4 MB storage limit", encoded.length < 4_000_000)
        assertTrue(database.saveServerData("shared_drops", encoded))
        assertEquals(encoded, database.loadServerData("shared_drops"))
        assertEquals(5_000, SharedDropLedger.decode(database.loadServerData("shared_drops")).all().size)
    }

    @Test fun saveServerDataBatchRollsBackAllRowsWhenSecondWriteFails() {
        database.saveServerData("shared_drops", "old-drop-state")
        database.saveServerData("parties", "old-party-state")
        database.writableDatabase.execSQL(
            """CREATE TRIGGER reject_party_ledger BEFORE INSERT ON server_data
               WHEN NEW.data_key = 'parties'
               BEGIN SELECT RAISE(ABORT, 'forced party persistence failure'); END"""
        )

        assertFalse(database.saveServerDataBatch(linkedMapOf(
            "shared_drops" to "new-drop-state",
            "parties" to "new-party-state"
        )))
        assertEquals("old-drop-state", database.loadServerData("shared_drops"))
        assertEquals("old-party-state", database.loadServerData("parties"))
    }

    @Test fun questRewardGrantKeySurvivesRestartAndPreventsDuplicateDelivery() {
        val role = createRole("quest-reward-idempotent")
        val key = "quest:$role:10002:0:203562"

        assertNotNull(database.addInventoryItems(role, 203562, 2, 0, 99, grantKey = key))
        assertEquals(2, itemCount(role, 203562))
        database.close()
        database = GameDatabase(context)

        val retry = database.addInventoryItems(role, 203562, 2, 0, 99, grantKey = key)
        assertNotNull(retry)
        assertTrue("a retried quest reward must be treated as already granted", retry!!.isEmpty())
        assertEquals("reconnect must not duplicate a previously committed quest reward", 2, itemCount(role, 203562))
    }

    @Test fun processRestartAfterInventoryCommitRecoversWithoutDuplicateGrant() {
        val owner = createRole("restart-owner")
        val ledger = SharedDropLedger.decode(null)
        ledger.create(
            requestedId = 77L, sceneSn = 301, spawnSn = 1001L,
            itemSn = 203479, itemCount = 3, killerRoleId = owner,
            teamId = 0L, pickFlag = PartyLedger.PICK_FLAG_FREE,
            eligibleRoleIds = listOf(owner), createdAtMs = 100L,
            assignedRoleId = owner, overlap = 5
        )
        assertTrue(database.saveServerData("shared_drops", ledger.encode()))

        // Simulate process death after the bag transaction commits but before
        // SharedDropLedger.markGranted() is persisted.
        assertNotNull(database.addInventoryItems(
            owner, 203479, 3, 0, 5,
            grantKey = SharedDropLedger.inventoryGrantKey(77L)
        ))
        assertEquals(3, inventoryCount(owner))
        database.close()

        // New database/ledger instances model a fresh server process.
        database = GameDatabase(context)
        val recovered = SharedDropLedger.decode(database.loadServerData("shared_drops"))
        assertFalse(recovered.get(77L)!!.granted)
        assertEquals(emptyList<GameDatabase.InventoryChange>(), database.addInventoryItems(
            owner, 203479, 3, 0, 5,
            grantKey = SharedDropLedger.inventoryGrantKey(77L)
        ))
        assertEquals(3, inventoryCount(owner))

        recovered.markGranted(77L)
        assertTrue(database.saveServerData("shared_drops", recovered.encode()))
        assertTrue(SharedDropLedger.decode(database.loadServerData("shared_drops")).get(77L)!!.granted)
    }

    @Test fun shopPurchaseAtomicallyDebitsCurrencyGrantsItemsAndPersistsLimit() {
        val role = createRole("shop-purchase-success")
        database.setCurrency(role, 1103, 500L)

        val result = database.purchaseShopGoods(
            roleId = role, goodsSn = 88001, count = 2,
            currencyKey = 1103, unitPrice = 30,
            itemSn = 203479, itemCount = 4, overlap = 99,
            itemQuality = 0, biggestNumber = 5
        )

        assertEquals(0, result.resultCode)
        assertEquals(440L, database.getCurrency(role, 1103))
        assertEquals(4, itemCount(role, 203479))
        assertEquals(2, result.boughtCount)
        assertNotNull(result.inventoryChange)
        assertEquals(2, database.loadShopLimit(role)[88001])
    }

    @Test fun shopPurchaseRejectsInsufficientFundsWithoutChangingInventoryOrLimit() {
        val role = createRole("shop-purchase-insufficient")
        database.setCurrency(role, 1103, 20L)

        val result = database.purchaseShopGoods(
            roleId = role, goodsSn = 88002, count = 1,
            currencyKey = 1103, unitPrice = 30,
            itemSn = 203479, itemCount = 1, overlap = 99,
            itemQuality = 0, biggestNumber = 5
        )

        assertEquals(2, result.resultCode)
        assertEquals(20L, database.getCurrency(role, 1103))
        assertEquals(0, itemCount(role, 203479))
        assertNull(database.loadShopLimit(role)[88002])
    }

    @Test fun shopPurchaseRejectsStackAndDailyLimitOverflowWithoutCharging() {
        val role = createRole("shop-purchase-overflow")
        database.setCurrency(role, 1103, 500L)
        assertNotNull(database.addInventoryItems(role, 203479, 8, 0, 10))

        val stackOverflow = database.purchaseShopGoods(
            roleId = role, goodsSn = 88003, count = 1,
            currencyKey = 1103, unitPrice = 10,
            itemSn = 203479, itemCount = 3, overlap = 10,
            itemQuality = 0, biggestNumber = 5
        )
        assertEquals(3, stackOverflow.resultCode)
        assertEquals(500L, database.getCurrency(role, 1103))
        assertEquals(8, itemCount(role, 203479))

        val dailyLimit = database.purchaseShopGoods(
            roleId = role, goodsSn = 88004, count = 3,
            currencyKey = 1103, unitPrice = 10,
            itemSn = 203480, itemCount = 3, overlap = 99,
            itemQuality = 0, biggestNumber = 2
        )
        assertEquals(3, dailyLimit.resultCode)
        assertEquals(500L, database.getCurrency(role, 1103))
        assertEquals(0, itemCount(role, 203480))
    }

    @Test fun shopPurchaseRollsBackCurrencyAndInventoryIfLimitLedgerWriteFails() {
        val role = createRole("shop-purchase-rollback")
        database.setCurrency(role, 1103, 500L)
        database.writableDatabase.execSQL(
            """CREATE TRIGGER reject_shop_limit BEFORE INSERT ON role_shop_limit
               BEGIN SELECT RAISE(ABORT, 'forced shop limit failure'); END"""
        )

        val result = database.purchaseShopGoods(
            roleId = role, goodsSn = 88005, count = 1,
            currencyKey = 1103, unitPrice = 30,
            itemSn = 203479, itemCount = 2, overlap = 99,
            itemQuality = 0, biggestNumber = 5
        )

        assertEquals(1, result.resultCode)
        assertEquals(500L, database.getCurrency(role, 1103))
        assertEquals(0, itemCount(role, 203479))
        assertNull(database.loadShopLimit(role)[88005])
    }

    @Test fun concurrentShopPurchasesCannotExceedTheConfiguredLimit() {
        val role = createRole("shop-purchase-concurrent")
        database.setCurrency(role, 1103, 100L)
        val ready = java.util.concurrent.CountDownLatch(2)
        val start = java.util.concurrent.CountDownLatch(1)
        val pool = java.util.concurrent.Executors.newFixedThreadPool(2)
        try {
            val attempts = (1..2).map {
                pool.submit<GameDatabase.ShopPurchaseResult> {
                    ready.countDown()
                    check(start.await(5, java.util.concurrent.TimeUnit.SECONDS))
                    database.purchaseShopGoods(
                        roleId = role, goodsSn = 88006, count = 1,
                        currencyKey = 1103, unitPrice = 10,
                        itemSn = 203481, itemCount = 1, overlap = 99,
                        itemQuality = 0, biggestNumber = 1
                    )
                }
            }
            assertTrue("both purchase attempts must reach the start gate",
                ready.await(5, java.util.concurrent.TimeUnit.SECONDS))
            start.countDown()
            val results = attempts.map { it.get(10, java.util.concurrent.TimeUnit.SECONDS) }
            assertEquals(1, results.count { it.resultCode == 0 })
            assertEquals(1, results.count { it.resultCode == 3 })
            assertEquals(90L, database.getCurrency(role, 1103))
            assertEquals(1, itemCount(role, 203481))
            assertEquals(1, database.loadShopLimit(role)[88006])
        } finally {
            start.countDown()
            pool.shutdownNow()
        }
    }

    @Test fun shopPurchaseCurrencyInventoryAndLimitSurviveDatabaseReopen() {
        val role = createRole("shop-purchase-reopen")
        database.setCurrency(role, 1103, 100L)
        val first = database.purchaseShopGoods(
            roleId = role, goodsSn = 88007, count = 1,
            currencyKey = 1103, unitPrice = 25,
            itemSn = 203482, itemCount = 2, overlap = 99,
            itemQuality = 0, biggestNumber = 1
        )
        assertEquals(0, first.resultCode)
        database.close()
        database = GameDatabase(context)

        assertEquals(75L, database.getCurrency(role, 1103))
        assertEquals(2, itemCount(role, 203482))
        assertEquals(1, database.loadShopLimit(role)[88007])
        val repeated = database.purchaseShopGoods(
            roleId = role, goodsSn = 88007, count = 1,
            currencyKey = 1103, unitPrice = 25,
            itemSn = 203482, itemCount = 2, overlap = 99,
            itemQuality = 0, biggestNumber = 1
        )
        assertEquals(3, repeated.resultCode)
        assertEquals(75L, database.getCurrency(role, 1103))
        assertEquals(2, itemCount(role, 203482))
        assertEquals(1, database.loadShopLimit(role)[88007])
    }

    @Test fun recoveryItemConsumptionAndHpPersistenceCommitAtomically() {
        val role = createRole("recovery-atomic")
        val granted = database.addInventoryItem(role, 203479, 2, 0, 999)
        assertNotNull(granted)
        val used = database.consumeInventoryItemAndRecoverHp(role, granted!!.item.itemId, 1, 250, 1000f)
        assertNotNull(used)
        assertEquals(400f, used!!.hpAfter, 0.001f)
        assertEquals(1, itemCount(role, 203479))
        assertEquals(400f, database.getRoleProgress(role)!!.hp)

        database.close()
        database = GameDatabase(context)
        assertEquals("HP must survive database reopen", 400f, database.getRoleProgress(role)!!.hp)
        assertEquals("inventory deduction must survive database reopen", 1, itemCount(role, 203479))
    }

    @Test fun recoveryItemCapsHpAndDeletesTheLastStackEntry() {
        val role = createRole("recovery-cap")
        val granted = database.addInventoryItem(role, 203479, 1, 0, 999)
        assertNotNull(granted)
        val db = database.writableDatabase
        db.execSQL("UPDATE roles SET hp = 990 WHERE role_id = ?", arrayOf(role))
        val used = database.consumeInventoryItemAndRecoverHp(role, granted!!.item.itemId, 1, 250, 1000f)
        assertNotNull(used)
        assertEquals(1000f, used!!.hpAfter, 0.001f)
        assertTrue(used.change.isDeleted)
        assertEquals(0, itemCount(role, 203479))
        assertEquals(1000f, database.getRoleProgress(role)!!.hp)
    }

    @Test fun insufficientRecoveryItemsDoNotChangeHpOrInventory() {
        val role = createRole("recovery-insufficient")
        val granted = database.addInventoryItem(role, 203479, 1, 0, 999)
        assertNotNull(granted)
        val used = database.consumeInventoryItemAndRecoverHp(role, granted!!.item.itemId, 2, 250, 1000f)
        assertNull(used)
        assertEquals(1, itemCount(role, 203479))
        assertEquals(150f, database.getRoleProgress(role)!!.hp)
    }

    @Test fun fullHpAndMpRecoveryPersistWithSingleInventoryConsumption() {
        val role = createRole("full-vitals-recovery")
        val hpItem = database.addInventoryItem(role, 203463, 1, 0, 999)
        val mpItem = database.addInventoryItem(role, 203467, 1, 0, 999)
        assertNotNull(hpItem)
        assertNotNull(mpItem)

        val hpResult = database.consumeInventoryItemAndRecoverHp(
            role, hpItem!!.item.itemId, 1, 0, 1000f, restoreHpFully = true
        )
        assertNotNull(hpResult)
        assertEquals(1000f, hpResult!!.hpAfter, 0.001f)
        assertEquals(1000f, database.getRoleProgress(role)!!.hp, 0.001f)

        val mpResult = database.consumeInventoryItemAndRecoverHp(
            role, mpItem!!.item.itemId, 1, 0, 1000f, restoreMpTo = 500f
        )
        assertNotNull(mpResult)
        assertEquals(500f, mpResult!!.mpAfter!!, 0.001f)
        assertEquals(500f, database.getRoleProgress(role)!!.mp, 0.001f)
        assertEquals(0, itemCount(role, 203463))
        assertEquals(0, itemCount(role, 203467))
    }

    @Test fun mpOnlyRecoveryDoesNotChangeHp() {
        val role = createRole("mp-only-recovery")
        val item = database.addInventoryItem(role, 203467, 1, 0, 999)
        assertNotNull(item)
        val before = database.getRoleProgress(role)!!
        val result = database.consumeInventoryItemAndRecoverHp(
            role, item!!.item.itemId, 1, 0, 1000f, restoreMpTo = 480f
        )
        assertNotNull(result)
        val after = database.getRoleProgress(role)!!
        assertEquals(before.hp, after.hp, 0.001f)
        assertEquals(480f, after.mp, 0.001f)
    }

    @Test fun fixedAwardItemConsumptionAndRewardsCommitAtomically() {
        val role = createRole("fixed-award-atomic")
        val pack = database.addInventoryItem(role, 203393, 1, 0, 999)
        assertNotNull(pack)

        val result = database.consumeInventoryItemAndGrantFixedAward(
            role, pack!!.item.itemId, 1, listOf(
                ItemEffectCatalog.FixedAwardReward(3010000, 1, 0, 1),
                ItemEffectCatalog.FixedAwardReward(3010001, 1, 0, 1),
                ItemEffectCatalog.FixedAwardReward(3010002, 1, 0, 1)
            )
        )
        assertNotNull(result)
        assertTrue(result!!.consumed.isDeleted)
        assertEquals(0, itemCount(role, 203393))
        assertEquals(1, itemCount(role, 3010000))
        assertEquals(1, itemCount(role, 3010001))
        assertEquals(1, itemCount(role, 3010002))
    }

    @Test fun fixedAwardFailureRollsBackConsumedPackAndPartialRewards() {
        val role = createRole("fixed-award-rollback")
        val pack = database.addInventoryItem(role, 203393, 1, 0, 999)
        assertNotNull(pack)

        database.writableDatabase.execSQL(
            """CREATE TRIGGER reject_second_fixed_award BEFORE INSERT ON role_inventory
               WHEN NEW.item_sn = 3010001
               BEGIN SELECT RAISE(ABORT, 'forced reward insertion failure'); END"""
        )
        val result = database.consumeInventoryItemAndGrantFixedAward(
            role, pack!!.item.itemId, 1, listOf(
                ItemEffectCatalog.FixedAwardReward(3010000, 1, 0, 1),
                ItemEffectCatalog.FixedAwardReward(3010001, 1, 0, 1)
            )
        )
        assertNull(result)
        assertEquals(1, itemCount(role, 203393))
        assertEquals(0, itemCount(role, 3010000))
        assertEquals(0, itemCount(role, 3010001))
    }

    @Test fun fixedAwardRewardsSplitAcrossConfiguredStackLimits() {
        val role = createRole("fixed-award-stack-split")
        val pack = database.addInventoryItem(role, 203393, 1, 0, 999)
        assertNotNull(pack)

        val result = database.consumeInventoryItemAndGrantFixedAward(
            role, pack!!.item.itemId, 1, listOf(
                ItemEffectCatalog.FixedAwardReward(3010000, 5, 0, 2)
            )
        )
        assertNotNull(result)
        val stacks = database.readableDatabase.rawQuery(
            "SELECT item_count FROM role_inventory WHERE role_id = ? AND item_sn = 3010000 ORDER BY item_count DESC",
            arrayOf(role.toString())
        ).use { cursor ->
            buildList { while (cursor.moveToNext()) add(cursor.getInt(0)) }
        }
        assertEquals(listOf(2, 2, 1), stacks)
        assertEquals(5, itemCount(role, 3010000))
    }

    @Test fun titleItemConsumptionAndUnlockStateCommitAtomically() {
        val role = createRole("title-item-unlock")
        val item = database.addInventoryItem(role, 310601, 2, 0, 99)
        assertNotNull(item)

        val unlocked = database.consumeInventoryItemAndUnlockTitle(role, item!!.item.itemId, 1001)
        assertNotNull(unlocked)
        assertEquals(1, itemCount(role, 310601))
        val raw = database.readableDatabase.rawQuery(
            "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'title' LIMIT 1",
            arrayOf(role.toString())
        ).use { assertTrue(it.moveToFirst()); it.getString(0) }
        val state = org.json.JSONObject(raw)
        assertEquals(1001, state.getJSONArray("Unlocked").getInt(0))
        assertEquals(0, state.getJSONArray("RedPoint").length())
        assertEquals(1001, state.getInt("Wearing"))
        assertTrue(state.getBoolean("Magic"))

        // Duplicate unlock must not consume the remaining title item.
        assertNull(database.consumeInventoryItemAndUnlockTitle(role, item!!.item.itemId, 1001))
        assertEquals(1, itemCount(role, 310601))
    }

    @Test fun titleUnlockFailureRollsBackItemConsumption() {
        val role = createRole("title-item-rollback")
        val item = database.addInventoryItem(role, 310601, 1, 0, 1)
        assertNotNull(item)
        database.writableDatabase.execSQL(
            """CREATE TRIGGER reject_title_state BEFORE INSERT ON role_data
               WHEN NEW.data_key = 'title'
               BEGIN SELECT RAISE(ABORT, 'forced title state failure'); END"""
        )
        assertNull(database.consumeInventoryItemAndUnlockTitle(role, item!!.item.itemId, 1001))
        assertEquals(1, itemCount(role, 310601))
        assertEquals(0, database.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM role_data WHERE role_id = ? AND data_key = 'title'",
            arrayOf(role.toString())
        ).use { it.moveToFirst(); it.getInt(0) })
    }

    @Test fun unlockedTitleCanBeWornAndRemovedPersistently() {
        val role = createRole("title-wear-roundtrip")
        val item = database.addInventoryItem(role, 310601, 1, 0, 1)
        assertNotNull(item)
        assertNotNull(database.consumeInventoryItemAndUnlockTitle(role, item!!.item.itemId, 1001))

        val worn = database.setTitleWearing(role, 1001, true, 1_800_000_000L)
        assertTrue(worn.accepted)
        assertTrue(worn.wearing)
        var state = database.readableDatabase.rawQuery(
            "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'title'",
            arrayOf(role.toString())
        ).use { assertTrue(it.moveToFirst()); org.json.JSONObject(it.getString(0)) }
        assertEquals(1001, state.getInt("Wearing"))

        val removed = database.setTitleWearing(role, 1001, false, 1_800_000_001L)
        assertTrue(removed.accepted)
        assertFalse(removed.wearing)
        state = database.readableDatabase.rawQuery(
            "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'title'",
            arrayOf(role.toString())
        ).use { assertTrue(it.moveToFirst()); org.json.JSONObject(it.getString(0)) }
        assertEquals(0, state.getInt("Wearing"))
    }

    @Test fun lockedOrExpiredTitleCannotBeWorn() {
        val role = createRole("title-wear-denied")
        assertFalse(database.setTitleWearing(role, 1001, true, 1_800_000_000L).accepted)

        val item = database.addInventoryItem(role, 310601, 1, 0, 1)
        assertNotNull(item)
        assertNotNull(database.consumeInventoryItemAndUnlockTitle(role, item!!.item.itemId, 1001))
        database.writableDatabase.execSQL(
            """UPDATE role_data SET value = ? WHERE role_id = ? AND data_key = 'title'""",
            arrayOf(
                org.json.JSONObject().put("Unlocked", org.json.JSONArray().put(1001))
                    .put("RedPoint", org.json.JSONArray())
                    .put("Wearing", 0)
                    .put("ExpireAt", org.json.JSONObject().put("1001", 1_700_000_000L))
                    .toString(),
                role.toString()
            )
        )
        assertFalse(database.setTitleWearing(role, 1001, true, 1_800_000_000L).accepted)
    }

    @Test fun wornTitleIsRestoredAndExpiredTitleIsClearedAtLogin() {
        val role = createRole("title-login-restore")
        val item = database.addInventoryItem(role, 310601, 1, 0, 1)
        assertNotNull(item)
        assertNotNull(database.consumeInventoryItemAndUnlockTitle(role, item!!.item.itemId, 1001))
        assertTrue(database.setTitleWearing(role, 1001, true, 1_800_000_000L).accepted)
        assertEquals(1001, database.getWornTitle(role, 1_800_000_001L))

        database.writableDatabase.execSQL(
            """UPDATE role_data SET value = ? WHERE role_id = ? AND data_key = 'title'""",
            arrayOf(
                org.json.JSONObject()
                    .put("Unlocked", org.json.JSONArray().put(1001))
                    .put("RedPoint", org.json.JSONArray())
                    .put("Wearing", 1001)
                    .put("ExpireAt", org.json.JSONObject().put("1001", 1_700_000_000L))
                    .toString(),
                role.toString()
            )
        )
        assertEquals(0, database.getWornTitle(role, 1_800_000_002L))
        val state = database.readableDatabase.rawQuery(
            "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'title'",
            arrayOf(role.toString())
        ).use { assertTrue(it.moveToFirst()); org.json.JSONObject(it.getString(0)) }
        assertEquals(0, state.getInt("Wearing"))
        assertEquals(0, state.getJSONArray("Unlocked").length())
    }

    @Test fun titleMagicToggleRequiresUnlockedTitleAndPersists() {
        val role = createRole("title-magic-toggle")
        assertFalse(database.setTitleMagic(role, 1001, true))
        val item = database.addInventoryItem(role, 310601, 1, 0, 1)
        assertNotNull(item)
        assertNotNull(database.consumeInventoryItemAndUnlockTitle(role, item!!.item.itemId, 1001))
        assertTrue(database.setTitleMagic(role, 1001, true))
        var state = database.readableDatabase.rawQuery(
            "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'title'",
            arrayOf(role.toString())
        ).use { assertTrue(it.moveToFirst()); org.json.JSONObject(it.getString(0)) }
        assertTrue(state.getBoolean("Magic"))
        assertTrue(database.setTitleMagic(role, 1001, false))
        state = database.readableDatabase.rawQuery(
            "SELECT value FROM role_data WHERE role_id = ? AND data_key = 'title'",
            arrayOf(role.toString())
        ).use { assertTrue(it.moveToFirst()); org.json.JSONObject(it.getString(0)) }
        assertFalse(state.getBoolean("Magic"))
    }

    @Test fun mpRecoveryAndTimedTickPersistWithoutReconsumingPotion() {
        val role = createRole("mp-timed-recovery")
        database.writableDatabase.execSQL(
            "UPDATE roles SET hp = 50, mp = 10 WHERE role_id = ?", arrayOf(role)
        )
        val item = database.addInventoryItem(role, 203491, 1, 0, 999)
        assertNotNull(item)
        val used = database.consumeInventoryItemAndRecoverHp(
            role, item!!.item.itemId, 1, 0, 100f,
            mpHealPerItem = 45, maxMp = 100f
        )
        assertNotNull(used)
        assertEquals(55f, used!!.mpAfter!!, 0.01f)
        assertEquals(0, itemCount(role, 203491))

        val tick = database.applyRecoveryTick(role, 0, 15, 100f, 100f)
        assertNotNull(tick)
        assertEquals(70f, tick!!.second, 0.01f)
        assertEquals(50f, tick.first, 0.01f)
        assertEquals(0, itemCount(role, 203491))
    }

    @Test fun timedRecoveryTicksAreCappedAtMaximumManaAndHealth() {
        val role = createRole("recovery-tick-cap")
        database.writableDatabase.execSQL(
            "UPDATE roles SET hp = 95, mp = 98 WHERE role_id = ?", arrayOf(role)
        )
        val tick = database.applyRecoveryTick(role, 20, 20, 100f, 100f)
        assertNotNull(tick)
        assertEquals(100f, tick!!.first, 0.01f)
        assertEquals(100f, tick.second, 0.01f)
    }

    @Test fun magicTreasureCopiesAreAlwaysSeparateSingleInstanceRows() {
        val role = createRole("magic-unique-instances")
        val granted = database.addInventoryItems(role, 70013111, 3, 0, 99)!!
        assertEquals(3, granted.size)
        assertEquals(3, granted.map { it.item.itemId }.toSet().size)
        assertTrue(granted.all { it.item.count == 1 && it.isNew })
        val rows = database.readableDatabase.rawQuery(
            "SELECT item_id, item_count FROM role_inventory WHERE role_id = ? AND item_sn = 70013111 ORDER BY item_id",
            arrayOf(role.toString())
        ).use { cursor ->
            buildList { while (cursor.moveToNext()) add(cursor.getLong(0) to cursor.getInt(1)) }
        }
        assertEquals(3, rows.size)
        assertEquals(3, rows.map { it.first }.toSet().size)
        assertTrue(rows.all { it.second == 1 })
    }

    @Test fun inventorySnapshotRejectsStackedMagicTreasureWithoutDeletingExistingItems() {
        val role = createRole("magic-snapshot-guard")
        val existing = database.addInventoryItem(role, 501, 1, 0, 99)!!
        val accepted = database.replaceInventory(
            role,
            listOf(GameDatabase.InventoryItem(900001L, 70013111, 2, 1, 0, 0))
        )
        assertFalse(accepted)
        assertEquals(1, itemCount(role, 501))
        assertEquals(existing.item.itemId, database.listInventory(role).single().itemId)
    }

    @Test fun ordinaryStackableItemsStillMergeAfterMagicInstanceFix() {
        val role = createRole("ordinary-stack-after-magic-fix")
        database.addInventoryItems(role, 501, 2, 0, 99)
        database.addInventoryItems(role, 501, 3, 0, 99)
        assertEquals(5, itemCount(role, 501))
        val rows = database.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM role_inventory WHERE role_id = ? AND item_sn = 501",
            arrayOf(role.toString())
        ).use { it.moveToFirst(); it.getInt(0) }
        assertEquals(1, rows)
    }
}
