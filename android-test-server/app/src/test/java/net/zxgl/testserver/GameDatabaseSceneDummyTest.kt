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
