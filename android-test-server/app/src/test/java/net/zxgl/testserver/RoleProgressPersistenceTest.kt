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
class RoleProgressPersistenceTest {
    private lateinit var context: Context
    private var database: GameDatabase? = null

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("zx_test_server.db")
        database = GameDatabase(context)
    }

    @After fun tearDown() {
        database?.close()
        context.deleteDatabase("zx_test_server.db")
    }

    @Test fun savesLevelExperienceAndResourcesAcrossDatabaseReopen() {
        val first = requireNotNull(database)
        val account = first.findOrCreateGuestAccount("role-progress-reopen-test")
        val role = first.createRole(account.id, "等级存档重登测试", 1001, 1001, 0, 0, "")
            ?: error("无法创建等级存档测试角色")

        assertTrue(first.saveRoleProgress(role.id, level = 37, xp = 12345.5f, hp = 876.25f, mp = 432.75f))
        assertEquals(GameDatabase.RoleProgress(37, 12345.5f, 876.25f, 432.75f), first.getRoleProgress(role.id))

        first.close()
        database = GameDatabase(context)
        val reopened = requireNotNull(database)

        assertEquals(37, reopened.findRoleById(role.id)?.level)
        assertEquals(GameDatabase.RoleProgress(37, 12345.5f, 876.25f, 432.75f), reopened.getRoleProgress(role.id))
    }

    @Test fun persistsLevelUpWithRefilledHpAndCurrentMpTogetherAcrossReopen() {
        val first = requireNotNull(database)
        val account = first.findOrCreateGuestAccount("role-level-up-resource-test")
        val role = first.createRole(account.id, "升级资源存档测试", 1001, 1001, 0, 0, "")
            ?: error("无法创建升级资源存档测试角色")

        val progression = calculateCharacterLevelProgression(
            startingLevel = 1,
            startingXp = 90f,
            expDelta = 20,
            maxLevel = 3,
            thresholdForLevel = { level -> if (level == 1) 100L else 200L }
        )
        assertEquals(2, progression.level)
        assertEquals(10f, progression.remainingXp, 0f)

        // The level-up handler refills HP to the new cap while retaining current MP.
        assertTrue(first.saveRoleProgress(role.id, progression.level, progression.remainingXp, hp = 250f, mp = 77f))
        first.close()
        database = GameDatabase(context)

        assertEquals(
            GameDatabase.RoleProgress(2, 10f, 250f, 77f),
            requireNotNull(database).getRoleProgress(role.id)
        )
    }

    @Test fun rejectsInvalidProgressWithoutOverwritingSavedValues() {
        val db = requireNotNull(database)
        val account = db.findOrCreateGuestAccount("role-progress-invalid-test")
        val role = db.createRole(account.id, "等级存档校验测试", 1001, 1001, 0, 0, "")
            ?: error("无法创建等级存档校验角色")

        assertTrue(db.saveRoleProgress(role.id, 12, 321.5f, 150f, 120f))
        assertFalse(db.saveRoleProgress(role.id, 0, 1f, 1f, 1f))
        assertFalse(db.saveRoleProgress(role.id, 12, Float.NaN, 1f, 1f))
        assertFalse(db.saveRoleProgress(role.id, 12, -1f, 1f, 1f))
        assertEquals(GameDatabase.RoleProgress(12, 321.5f, 150f, 120f), db.getRoleProgress(role.id))
    }
}
