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
class MagicLearningStateDatabaseTest {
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
            "INSERT INTO accounts(client_uid, created_at, last_login_at) VALUES('magic-learning-state-test', 1, 1)"
        )
        val accountId = db.rawQuery(
            "SELECT account_id FROM accounts WHERE client_uid = 'magic-learning-state-test' LIMIT 1",
            null
        ).use { assertTrue(it.moveToFirst()); it.getLong(0) }
        db.execSQL(
            """INSERT INTO roles(account_id, server_id, role_name, character_sn, profession, created_at, updated_at)
               VALUES(?, 1, '技能学习状态测试', 1001, 1001, 1, 1)""",
            arrayOf(accountId)
        )
        return db.rawQuery(
            "SELECT role_id FROM roles WHERE account_id = ? LIMIT 1",
            arrayOf(accountId.toString())
        ).use { assertTrue(it.moveToFirst()); it.getLong(0) }
    }

    @Test fun absentSkillIsNotLearnedAndCannotBeCreatedByUpgrade() {
        val roleId = createRole()

        assertFalse(database.hasMagicLevel(roleId, 101))
        assertEquals(1, database.getMagicLevel(roleId, 101)) // compatibility display default only
        assertFalse(database.tryUpgradeMagic(roleId, 101, 1, emptyMap()))
        assertFalse(database.hasMagicLevel(roleId, 101))
        assertTrue(database.listMagicLevels(roleId).isEmpty())
    }

    @Test fun invalidLearnedSkillRowsAreRemovedWithoutChangingPositiveLevels() {
        val roleId = createRole()
        database.writableDatabase.execSQL(
            "INSERT INTO role_magic(role_id, magic_sn, level, updated_at) VALUES(?, 101, 2, 1)",
            arrayOf(roleId)
        )
        database.writableDatabase.execSQL(
            "INSERT INTO role_magic(role_id, magic_sn, level, updated_at) VALUES(?, 1201, 0, 1)",
            arrayOf(roleId)
        )
        database.writableDatabase.execSQL(
            "INSERT INTO role_magic(role_id, magic_sn, level, updated_at) VALUES(?, 1301, -1, 1)",
            arrayOf(roleId)
        )
        database.writableDatabase.execSQL(
            "INSERT INTO role_magic(role_id, magic_sn, level, updated_at) VALUES(?, 0, 1, 1)",
            arrayOf(roleId)
        )

        assertEquals(3, database.removeInvalidMagicLevels(roleId))
        assertEquals(mapOf(101 to 2), database.listMagicLevels(roleId))
        assertEquals(0, database.removeInvalidMagicLevels(roleId))
    }

    @Test fun explicitZeroLevelIsNeverCoercedIntoLearnedLevelOne() {
        val roleId = createRole()
        database.writableDatabase.execSQL(
            "INSERT INTO role_magic(role_id, magic_sn, level, updated_at) VALUES(?, 101, 0, 1)",
            arrayOf(roleId)
        )

        assertTrue(database.hasMagicLevel(roleId, 101))
        assertEquals(0, database.getMagicLevel(roleId, 101))
        assertEquals(0, database.listMagicLevels(roleId)[101])
    }

    @Test fun explicitLearnedSkillCanBeUpgradedAndRemainsLearned() {
        val roleId = createRole()
        assertTrue(database.setMagicLevel(roleId, 101, 1))
        assertTrue(database.hasMagicLevel(roleId, 101))
        assertTrue(database.tryUpgradeMagic(roleId, 101, 1, emptyMap()))
        assertEquals(2, database.getMagicLevel(roleId, 101))
        assertTrue(database.hasMagicLevel(roleId, 101))
    }

    @Test fun initialSkillSeedingIsIdempotentAndPreservesExistingLevel() {
        val roleId = createRole()
        val definitions = listOf(
            MagicDefinition(
                sn = 101, skillId = 1, level = 1, maxLevel = 1,
                requireLevel = 0, requireSkill = 0, needLastJobLevelTotalPoint = 0,
                job = 0, jobLevel = 0, initUnlock = true, skillType = 3
            ),
            MagicDefinition(
                sn = 1201, skillId = 12, level = 1, maxLevel = 6,
                requireLevel = 1, requireSkill = 0, needLastJobLevelTotalPoint = 0,
                job = 0, jobLevel = 1, initUnlock = false, skillType = 1
            )
        )

        val first = seedInitialMagicSkills(database, roleId, definitions)
        assertEquals(1, first.insertedCount)
        assertTrue(first.failedSns.isEmpty())
        assertEquals(1, database.getMagicLevel(roleId, 101))
        assertFalse(database.hasMagicLevel(roleId, 1201))

        assertTrue(database.setMagicLevel(roleId, 101, 3))
        val second = seedInitialMagicSkills(database, roleId, definitions)
        assertEquals(0, second.insertedCount)
        assertTrue(second.failedSns.isEmpty())
        assertEquals(3, database.getMagicLevel(roleId, 101))
        assertFalse(database.hasMagicLevel(roleId, 1201))
    }

    @Test fun staleExplicitZeroInitialSkillIsRestoredFromClientConfig() {
        val roleId = createRole()
        database.writableDatabase.execSQL(
            "INSERT INTO role_magic(role_id, magic_sn, level, updated_at) VALUES(?, 101, 0, 1)",
            arrayOf(roleId)
        )
        val definition = MagicDefinition(
            sn = 101, skillId = 1, level = 1, maxLevel = 1,
            requireLevel = 0, requireSkill = 0, needLastJobLevelTotalPoint = 0,
            job = 0, jobLevel = 0, initUnlock = true, skillType = 3
        )

        val result = seedInitialMagicSkills(database, roleId, listOf(definition))

        assertEquals(1, result.insertedCount)
        assertTrue(result.failedSns.isEmpty())
        assertEquals(1, database.getMagicLevel(roleId, 101))
        assertTrue(database.hasMagicLevel(roleId, 101))
    }

    @Test fun positiveInitialSkillLevelIsNeverResetByLoginSeeding() {
        val roleId = createRole()
        assertTrue(database.setMagicLevel(roleId, 101, 2))
        val definition = MagicDefinition(
            sn = 101, skillId = 1, level = 1, maxLevel = 1,
            requireLevel = 0, requireSkill = 0, needLastJobLevelTotalPoint = 0,
            job = 0, jobLevel = 0, initUnlock = true, skillType = 3
        )

        val result = seedInitialMagicSkills(database, roleId, listOf(definition))

        assertEquals(0, result.insertedCount)
        assertEquals(2, database.getMagicLevel(roleId, 101))
    }

    @Test fun zeroLevelInitialWrapperDoesNotUnlockOrCreateSkillRow() {
        val roleId = createRole()
        val definitions = listOf(
            MagicDefinition(
                sn = 101, skillId = 1, level = 0, maxLevel = 1,
                requireLevel = 0, requireSkill = 0, needLastJobLevelTotalPoint = 0,
                job = 0, jobLevel = 0, initUnlock = true, skillType = 3
            ),
            MagicDefinition(
                sn = 10000101, skillId = 100001, level = 1, maxLevel = 1,
                requireLevel = 0, requireSkill = 0, needLastJobLevelTotalPoint = 0,
                job = 0, jobLevel = 0, initUnlock = true, skillType = 5
            )
        )

        val result = seedInitialMagicSkills(database, roleId, definitions)

        assertEquals(0, result.insertedCount)
        assertTrue(result.failedSns.isEmpty())
        assertFalse(database.hasMagicLevel(roleId, 101))
        assertFalse(database.hasMagicLevel(roleId, 10000101))
        assertTrue(database.listMagicLevels(roleId).isEmpty())
    }

    @Test fun additionLevelsArePersistedSeparatelyFromLearnedSkillLevels() {
        val roleId = createRole()
        assertTrue(database.setMagicLevel(roleId, 1201, 3))
        assertTrue(database.replaceMagicAdditionLevels(roleId, mapOf(12 to 1, 13 to 0)))

        assertEquals(3, database.getMagicLevel(roleId, 1201))
        assertEquals(1, database.getMagicAdditionLevel(roleId, 12))
        assertEquals(0, database.getMagicAdditionLevel(roleId, 13))
        assertNull(database.getMagicAdditionLevel(roleId, 999))
        assertEquals(mapOf(12 to 1, 13 to 0), database.listMagicAdditionLevels(roleId))
    }

    @Test fun replacingAdditionLevelSnapshotDoesNotChangeLearnedSkills() {
        val roleId = createRole()
        assertTrue(database.setMagicLevel(roleId, 1201, 2))
        assertTrue(database.replaceMagicAdditionLevels(roleId, mapOf(12 to 1)))
        assertTrue(database.replaceMagicAdditionLevels(roleId, mapOf(13 to 2)))

        assertEquals(mapOf(1201 to 2), database.listMagicLevels(roleId))
        assertEquals(mapOf(13 to 2), database.listMagicAdditionLevels(roleId))
    }

    @Test fun invalidAdditionLevelSnapshotIsRejectedWithoutChangingExistingState() {
        val roleId = createRole()
        assertTrue(database.replaceMagicAdditionLevels(roleId, mapOf(12 to 1)))

        assertFalse(database.replaceMagicAdditionLevels(roleId, mapOf(12 to -1)))
        assertEquals(mapOf(12 to 1), database.listMagicAdditionLevels(roleId))
    }

    @Test fun learnedSkillAndAdditionSnapshotsCommitAtomically() {
        val roleId = createRole()
        assertTrue(database.setMagicLevel(roleId, 1201, 1))
        val beforeMagic = database.listMagicLevels(roleId)
        val beforeAddition = database.listMagicAdditionLevels(roleId)

        assertTrue(database.tryReplaceMagicLearningState(
            roleId,
            expectedMagicLevels = beforeMagic,
            nextMagicLevels = mapOf(1201 to 2, 1301 to 1),
            expectedAdditionLevels = beforeAddition,
            nextAdditionLevels = mapOf(12 to 1)
        ))
        assertEquals(mapOf(1201 to 2, 1301 to 1), database.listMagicLevels(roleId))
        assertEquals(mapOf(12 to 1), database.listMagicAdditionLevels(roleId))
    }

    @Test fun learningUpdateLeavesUnrelatedTreasureSkillRowUntouched() {
        val roleId = createRole()
        // skillType=5 wrapper SN from the original client config (treasure skill).
        assertTrue(database.setMagicLevel(roleId, 10000101, 1))
        assertTrue(database.setMagicLevel(roleId, 1201, 1))
        val db = database.writableDatabase
        db.execSQL(
            "UPDATE role_magic SET updated_at = 12345 WHERE role_id = ? AND magic_sn = 10000101",
            arrayOf(roleId.toString())
        )
        val beforeTimestamp = db.rawQuery(
            "SELECT updated_at FROM role_magic WHERE role_id = ? AND magic_sn = 10000101",
            arrayOf(roleId.toString())
        ).use { assertTrue(it.moveToFirst()); it.getLong(0) }
        val before = database.listMagicLevels(roleId)
        assertTrue(database.tryReplaceMagicLearningState(
            roleId,
            expectedMagicLevels = before,
            nextMagicLevels = mapOf(10000101 to 1, 1301 to 1),
            expectedAdditionLevels = emptyMap(),
            nextAdditionLevels = emptyMap()
        ))
        val afterTimestamp = db.rawQuery(
            "SELECT updated_at FROM role_magic WHERE role_id = ? AND magic_sn = 10000101",
            arrayOf(roleId.toString())
        ).use { assertTrue(it.moveToFirst()); it.getLong(0) }
        assertEquals(beforeTimestamp, afterTimestamp)
        assertEquals(1, database.getMagicLevel(roleId, 10000101))
        assertFalse(database.hasMagicLevel(roleId, 1201))
        assertTrue(database.hasMagicLevel(roleId, 1301))
    }

    @Test fun upgradingWrapperAtomicallyRewritesEverySavedEquipGroup() {
        val roleId = createRole()
        assertTrue(database.setMagicLevel(roleId, 1201, 1))
        assertTrue(database.setMagicLevel(roleId, 1301, 1))
        assertTrue(database.saveRoleData(
            roleId,
            "magic_equip",
            """{"Slots":{"1":[1201,1301],"2":[1301,1201],"3":[]}}"""
        ))

        val beforeMagic = database.listMagicLevels(roleId)
        val beforeAddition = database.listMagicAdditionLevels(roleId)
        assertTrue(database.tryReplaceMagicLearningState(
            roleId,
            expectedMagicLevels = beforeMagic,
            nextMagicLevels = mapOf(1202 to 2, 1301 to 1),
            expectedAdditionLevels = beforeAddition,
            nextAdditionLevels = beforeAddition,
            replacedWrapperSn = 1201,
            replacementWrapperSn = 1202
        ))

        assertEquals(mapOf(1202 to 2, 1301 to 1), database.listMagicLevels(roleId))
        val root = org.json.JSONObject(requireNotNull(database.loadRoleData(roleId, "magic_equip")))
        val slots = root.getJSONObject("Slots")
        assertEquals(1202, slots.getJSONArray("1").getInt(0))
        assertEquals(1301, slots.getJSONArray("1").getInt(1))
        assertEquals(1301, slots.getJSONArray("2").getInt(0))
        assertEquals(1202, slots.getJSONArray("2").getInt(1))
        assertEquals(0, slots.getJSONArray("3").length())
    }

    @Test fun failedLearningCompareAndSwapDoesNotRewriteEquipReferences() {
        val roleId = createRole()
        assertTrue(database.setMagicLevel(roleId, 1201, 1))
        val original = """{"Slots":{"1":[1201]}}"""
        assertTrue(database.saveRoleData(roleId, "magic_equip", original))

        assertFalse(database.tryReplaceMagicLearningState(
            roleId,
            expectedMagicLevels = mapOf(1201 to 99),
            nextMagicLevels = mapOf(1202 to 2),
            expectedAdditionLevels = emptyMap(),
            nextAdditionLevels = emptyMap(),
            replacedWrapperSn = 1201,
            replacementWrapperSn = 1202
        ))
        assertEquals(original, database.loadRoleData(roleId, "magic_equip"))
        assertEquals(mapOf(1201 to 1), database.listMagicLevels(roleId))
    }

    @Test fun staleLearningSnapshotCannotPartiallyChangeEitherMap() {
        val roleId = createRole()
        assertTrue(database.setMagicLevel(roleId, 1201, 1))
        assertTrue(database.replaceMagicAdditionLevels(roleId, mapOf(12 to 1)))

        assertFalse(database.tryReplaceMagicLearningState(
            roleId,
            expectedMagicLevels = mapOf(1201 to 99),
            nextMagicLevels = mapOf(1301 to 1),
            expectedAdditionLevels = mapOf(12 to 1),
            nextAdditionLevels = mapOf(12 to 2)
        ))
        assertEquals(mapOf(1201 to 1), database.listMagicLevels(roleId))
        assertEquals(mapOf(12 to 1), database.listMagicAdditionLevels(roleId))
    }

    @Test fun invalidLearnedSkillSnapshotIsRejectedWithoutDeletingExistingRows() {
        val roleId = createRole()
        assertTrue(database.replaceMagic(roleId, mapOf(101 to 2, 1201 to 1)))

        assertFalse(database.replaceMagic(roleId, mapOf(101 to 0, 1301 to 1)))
        assertFalse(database.replaceMagic(roleId, mapOf(101 to -1)))
        assertFalse(database.replaceMagic(roleId, mapOf(0 to 1)))

        assertEquals(mapOf(101 to 2, 1201 to 1), database.listMagicLevels(roleId))
    }

    @Test fun learnedSkillSnapshotPreservesAbsentKeys() {
        val roleId = createRole()
        assertTrue(database.replaceMagic(roleId, mapOf(101 to 1, 1201 to 2)))

        assertEquals(mapOf(101 to 1, 1201 to 2), database.listMagicLevels(roleId))
        assertFalse(database.hasMagicLevel(roleId, 999999))
    }
}
