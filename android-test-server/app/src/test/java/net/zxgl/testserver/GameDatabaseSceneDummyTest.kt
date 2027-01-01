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
class GameDatabaseSceneDummyTest {
    private lateinit var context: Context
    private lateinit var database: GameDatabase

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("zx_test_server.db")
        database = GameDatabase(context)
    }

    @After fun tearDown() {
        if (::database.isInitialized) database.close()
        if (::context.isInitialized) context.deleteDatabase("zx_test_server.db")
    }


    @Test fun appliesAuraHpAndMpDrainAtomicallyAndClampsAtZero() {
        val account = database.findOrCreateGuestAccount("aura-drain-transaction-test")
        val role = database.createRole(account.id, "Aura扣除事务测试", 1001, 1001, 0, 0, "")
            ?: error("无法创建Aura扣除测试角色")
        database.writableDatabase.execSQL(
            "UPDATE roles SET hp=25, mp=12 WHERE role_id=?",
            arrayOf(role.id)
        )

        val first = database.applyAuraResourceDrainTick(role.id, hpDrain = 10, mpDrain = 5)
            ?: error("Aura扣除事务没有返回结果")
        assertEquals(25f, first.hpBefore, 0.001f)
        assertEquals(15f, first.hpAfter, 0.001f)
        assertEquals(12f, first.mpBefore, 0.001f)
        assertEquals(7f, first.mpAfter, 0.001f)
        assertFalse(first.killedNow)

        val lethal = database.applyAuraResourceDrainTick(role.id, hpDrain = 99, mpDrain = 99)
            ?: error("致死Aura扣除事务没有返回结果")
        assertEquals(0f, lethal.hpAfter, 0.001f)
        assertEquals(0f, lethal.mpAfter, 0.001f)
        assertTrue(lethal.killedNow)

        val persisted = database.writableDatabase.rawQuery(
            "SELECT hp,mp FROM roles WHERE role_id=?",
            arrayOf(role.id.toString())
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            cursor.getFloat(0) to cursor.getFloat(1)
        }
        assertEquals(0f, persisted.first, 0.001f)
        assertEquals(0f, persisted.second, 0.001f)
    }

    @Test fun rejectsInvalidAuraDrainWithoutChangingResources() {
        val account = database.findOrCreateGuestAccount("aura-drain-invalid-test")
        val role = database.createRole(account.id, "Aura扣除参数测试", 1001, 1001, 0, 0, "")
            ?: error("无法创建Aura扣除测试角色")
        database.writableDatabase.execSQL(
            "UPDATE roles SET hp=20, mp=8 WHERE role_id=?",
            arrayOf(role.id)
        )
        assertNull(database.applyAuraResourceDrainTick(role.id, hpDrain = -1, mpDrain = 1))
        assertNull(database.applyAuraResourceDrainTick(role.id, hpDrain = 0, mpDrain = 0))
        assertNull(database.applyAuraResourceDrainTick(-1, hpDrain = 1, mpDrain = 1))
        val unchanged = database.writableDatabase.rawQuery(
            "SELECT hp,mp FROM roles WHERE role_id=?",
            arrayOf(role.id.toString())
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            cursor.getFloat(0) to cursor.getFloat(1)
        }
        assertEquals(20f, unchanged.first, 0.001f)
        assertEquals(8f, unchanged.second, 0.001f)
    }

    @Test fun migratesLegacyFixtureRoleIdAndAllRoleReferencesToStableId() {
        val seeded = database.ensureSceneDummyFixtures(context)
        val legacyId = 7654321L
        val stableId = 900000002L
        val db = database.writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("PRAGMA defer_foreign_keys=ON")
            db.execSQL("UPDATE roles SET role_id=? WHERE role_id=?", arrayOf(legacyId, stableId))
            val tables = mutableListOf<String>()
            db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'", null).use { c ->
                while (c.moveToNext()) {
                    val table = c.getString(0)
                    val hasRoleId = db.rawQuery("PRAGMA table_info(`$table`)", null).use { cols ->
                        var found = false
                        while (cols.moveToNext()) if (cols.getString(1) == "role_id") found = true
                        found
                    }
                    if (hasRoleId && table != "roles") tables += table
                }
            }
            tables.forEach { table ->
                db.execSQL("UPDATE OR ABORT `$table` SET role_id=? WHERE role_id=?", arrayOf(legacyId, stableId))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }

        val migrated = database.ensureSceneDummyFixtures(context)
        assertEquals(listOf(900000001L, 900000002L, 900000003L), migrated.map { it.id }.sorted())
        assertNull(database.findRoleById(legacyId))
        val growth = migrated.single { it.id == stableId }
        val weapon = database.listEquipment(stableId).single()
        assertEquals(311, weapon.slotId)
        assertEquals(70013111, weapon.itemSn)
        assertEquals(List(9) { 0f }, database.magicWeaponBloodRefine(stableId, weapon.itemId))
        assertNotNull(database.getPosition(stableId))
        assertEquals(301, database.getSceneSn(stableId))
        assertEquals(1, seeded.count { it.id == stableId })
    }

    @Test fun seedsThreeIsolatedScenePreviewRolesIdempotently() {
        val playerAccount = database.findOrCreateGuestAccount("scene-dummy-isolation-test")
        val protectedPlayer = database.createRole(playerAccount.id, "场景假人隔离测试玩家", 1001, 1001, 0, 0, "")
            ?: error("无法创建隔离测试玩家")
        val first = database.ensureSceneDummyFixtures(context)
        assertEquals(3, first.size)
        assertEquals(listOf(900000001L, 900000002L, 900000003L), first.map { it.id }.sorted())
        assertEquals(3, first.map { it.id }.distinct().size)
        assertTrue(first.all { it.level == 145 && it.deleteOverTime == 0L })

        val again = database.ensureSceneDummyFixtures(context)
        assertEquals(first.map { it.id }, again.map { it.id })
        assertEquals(3, database.listSceneDummyRoles(301).size)
        assertTrue(database.listSceneDummyRoles(999).isEmpty())

        val ordinary = first.single { it.name.endsWith("普通装备") }
        val growth = first.single { it.name.endsWith("成长法宝") }
        val blood = first.single { it.name.endsWith("血炼法宝") }

        assertEquals(11, database.listEquipment(ordinary.id).single().slotId)
        assertEquals(10000001, database.listEquipment(ordinary.id).single().itemSn)

        val growthWeapon = database.listEquipment(growth.id).single()
        assertEquals(311, growthWeapon.slotId)
        assertEquals(70013111, growthWeapon.itemSn)
        assertEquals(List(9) { 0f }, database.magicWeaponBloodRefine(growth.id, growthWeapon.itemId))

        val bloodWeapon = database.listEquipment(blood.id).single()
        assertEquals(311, bloodWeapon.slotId)
        assertEquals(70093111, bloodWeapon.itemSn)
        assertEquals(listOf(0.25f,0.5f,0.75f,1.0f,1.25f,1.5f,1.75f,2.0f,2.25f),
            database.magicWeaponBloodRefine(blood.id, bloodWeapon.itemId))

        first.forEach { role ->
            val position = database.getPosition(role.id)
            assertNotNull(position)
            assertEquals(1188.5f, position!!.x, 4.0f)
            assertEquals(51.3000488f, position.y, 0.001f)
            assertEquals(1155.0f, position.z, 0.001f)
            assertEquals(301, database.getSceneSn(role.id))
        }

        val fixtureAccount = database.readableDatabase.rawQuery(
            "SELECT a.status,a.guest_device_hash,a.web_username,a.password_hash " +
                "FROM accounts a JOIN roles r ON r.account_id=a.account_id WHERE r.role_id=?",
            arrayOf(first.first().id.toString())
        ).use { c -> assertTrue(c.moveToFirst()); listOf(c.getInt(0), if(c.isNull(1)) 1 else 0, if(c.isNull(2)) 1 else 0, if(c.isNull(3)) 1 else 0) }
        assertEquals(listOf(0,1,1,1), fixtureAccount)
        assertEquals(protectedPlayer, database.findRoleById(protectedPlayer.id))
    }
}
