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
class LegacySqliteImporterTest {
    private lateinit var context: Context
    private lateinit var target: GameDatabase
    private lateinit var source: SQLiteDatabase

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("zx_test_server.db")
        target = GameDatabase(context)
        source = SQLiteDatabase.create(null)
        source.execSQL("""CREATE TABLE roles(
            id INTEGER PRIMARY KEY, uid TEXT NOT NULL, name TEXT NOT NULL,
            profession_sn INTEGER NOT NULL, level INTEGER NOT NULL, xp REAL NOT NULL,
            hp REAL NOT NULL, mp REAL NOT NULL, create_time INTEGER NOT NULL,
            last_login INTEGER NOT NULL, pos_x REAL DEFAULT 0, pos_y REAL DEFAULT 0,
            pos_z REAL DEFAULT 0, scene_sn INTEGER DEFAULT 301)""")
        source.execSQL("""CREATE TABLE role_bag(
            role_id INTEGER NOT NULL, item_id INTEGER NOT NULL, sn INTEGER NOT NULL,
            num INTEGER NOT NULL, bag_type INTEGER NOT NULL DEFAULT 1,
            PRIMARY KEY(role_id,item_id))""")
        source.execSQL("""CREATE TABLE role_currency(
            role_id INTEGER NOT NULL, key INTEGER NOT NULL, value INTEGER NOT NULL,
            PRIMARY KEY(role_id,key))""")
        source.execSQL("""CREATE TABLE role_data(
            role_id INTEGER NOT NULL, key TEXT NOT NULL, value TEXT NOT NULL,
            PRIMARY KEY(role_id,key))""")
        source.execSQL("CREATE TABLE server_data(key TEXT PRIMARY KEY, value TEXT NOT NULL)")
        source.execSQL("""CREATE TABLE role_quest(role_id INTEGER PRIMARY KEY, quest_sn INTEGER NOT NULL, state INTEGER NOT NULL, progress INTEGER NOT NULL, accept_time INTEGER NOT NULL)""")
        source.execSQL("INSERT INTO role_quest VALUES(7,10001,2,10,1000)")
        source.execSQL("CREATE TABLE role_equip(role_id INTEGER NOT NULL, pos INTEGER NOT NULL, item_id INTEGER NOT NULL, sn INTEGER NOT NULL, PRIMARY KEY(role_id,pos))")
        source.execSQL("INSERT INTO role_equip VALUES(7,2,9010,203310)")
        source.execSQL("CREATE TABLE role_magic(role_id INTEGER NOT NULL, magic_sn INTEGER NOT NULL, level INTEGER NOT NULL, PRIMARY KEY(role_id,magic_sn))")
        source.execSQL("INSERT INTO role_magic VALUES(7,1201,3)")
        source.execSQL("INSERT INTO role_magic VALUES(7,1301,0)")
        source.execSQL("INSERT INTO role_magic VALUES(7,1302,-1)")
        source.execSQL("INSERT INTO role_magic VALUES(7,0,1)")
        source.execSQL("CREATE TABLE role_shop_limit(role_id INTEGER NOT NULL, goods_sn INTEGER NOT NULL, bought INTEGER NOT NULL, PRIMARY KEY(role_id,goods_sn))")
        source.execSQL("INSERT INTO role_shop_limit VALUES(7,301,4)")
        source.execSQL("CREATE TABLE role_delete(role_id INTEGER PRIMARY KEY, over_time INTEGER NOT NULL)")
        source.execSQL("INSERT INTO role_delete VALUES(7,123456)")

        source.execSQL("CREATE TABLE giftcodes(card TEXT PRIMARY KEY, created_at INTEGER NOT NULL, expire_at INTEGER NOT NULL, disabled INTEGER NOT NULL DEFAULT 0, used_by INTEGER NOT NULL DEFAULT 0, used_at INTEGER NOT NULL DEFAULT 0, note TEXT NOT NULL DEFAULT '')")
        source.execSQL("INSERT INTO giftcodes(card,created_at,expire_at,note) VALUES('TEST-CODE',1,9999,'fixture')")
        source.execSQL("""INSERT INTO roles VALUES(7,'legacy-account','OldHero',1001,36,123.5,88,44,1000,2000,1.5,2.5,3.5,302)""")
        source.execSQL("INSERT INTO role_bag VALUES(7,9001,203479,12,1)")
        source.execSQL("INSERT INTO role_currency VALUES(7,1103,987654)")
        source.execSQL("""INSERT INTO role_data VALUES(7,'quest_state','{"active":1}')""")
        source.execSQL("""INSERT INTO server_data VALUES('parties','{"teams":[]}')""")
    }

    @After fun tearDown() {
        source.close()
        target.close()
        context.deleteDatabase("zx_test_server.db")
    }

    @Test fun importsEarlyReleaseRolesWithoutSceneColumnIntoDefaultScene() {
        val earlyRelease = SQLiteDatabase.create(null)
        try {
            earlyRelease.execSQL("""CREATE TABLE roles(
                id INTEGER PRIMARY KEY, uid TEXT NOT NULL, name TEXT NOT NULL,
                profession_sn INTEGER NOT NULL, level INTEGER NOT NULL, xp REAL NOT NULL,
                hp REAL NOT NULL, mp REAL NOT NULL, create_time INTEGER NOT NULL,
                last_login INTEGER NOT NULL, pos_x REAL DEFAULT 0, pos_y REAL DEFAULT 0,
                pos_z REAL DEFAULT 0)""")
            earlyRelease.execSQL("""CREATE TABLE role_bag(
                role_id INTEGER NOT NULL, item_id INTEGER NOT NULL, sn INTEGER NOT NULL,
                num INTEGER NOT NULL, bag_type INTEGER NOT NULL DEFAULT 1,
                PRIMARY KEY(role_id,item_id))""")
            earlyRelease.execSQL("""CREATE TABLE role_currency(
                role_id INTEGER NOT NULL, key INTEGER NOT NULL, value INTEGER NOT NULL,
                PRIMARY KEY(role_id,key))""")
            earlyRelease.execSQL("""INSERT INTO roles VALUES(
                17,'release-account','ReleaseHero',1001,12,34.5,120,80,1000,2000,11.0,22.0,33.0)""")

            val result = LegacySqliteImporter.import(earlyRelease, target.writableDatabase, 3000L)
            assertEquals(1, result.importedRoles)
            target.readableDatabase.rawQuery(
                "SELECT scene_sn,x,y,z FROM role_position WHERE role_id=17", null
            ).use {
                assertTrue(it.moveToFirst())
                assertEquals(301, it.getInt(0))
                assertEquals(11.0, it.getDouble(1), 0.001)
                assertEquals(22.0, it.getDouble(2), 0.001)
                assertEquals(33.0, it.getDouble(3), 0.001)
            }
        } finally {
            earlyRelease.close()
        }
    }

    @Test fun importsLegacyRoleInventoryCurrencyAndServerStateOnce() {
        val first = LegacySqliteImporter.import(source, target.writableDatabase, 3000L)
        assertEquals(1, first.importedRoles)
        assertEquals(1, first.importedInventoryRows)
        assertEquals(1, first.importedCurrencyRows)
        assertFalse(first.alreadyImported)

        val db = target.readableDatabase
        val roleId = db.rawQuery(
            "SELECT r.role_id FROM roles r JOIN accounts a ON a.account_id=r.account_id WHERE a.client_uid=? AND r.role_name=?",
            arrayOf("legacy-account", "OldHero")
        ).use { assertTrue(it.moveToFirst()); it.getLong(0) }
        assertEquals(7L, roleId)
        val giftCodeCount = db.rawQuery("SELECT COUNT(*) FROM giftcodes WHERE card = ?", arrayOf("TEST-CODE")).use { it.moveToFirst(); it.getInt(0) }
        assertEquals(1, giftCodeCount)
        db.rawQuery("SELECT quest_sn, quest_state, progress FROM role_quest WHERE role_id=?", arrayOf(roleId.toString())).use {
            assertTrue(it.moveToFirst())
            assertEquals(10001, it.getInt(0))
            assertEquals(2, it.getInt(1))
            assertEquals(10, it.getInt(2))
        }
        db.rawQuery(
            "SELECT item_sn,item_count FROM role_inventory WHERE role_id=?",
            arrayOf(roleId.toString())
        ).use {
            assertTrue(it.moveToFirst())
            assertEquals(203479, it.getInt(0))
            assertEquals(12, it.getInt(1))
        }
        db.rawQuery(
            "SELECT amount FROM role_currency WHERE role_id=? AND currency_key=1103",
            arrayOf(roleId.toString())
        ).use { assertTrue(it.moveToFirst()); assertEquals(987654L, it.getLong(0)) }
        db.rawQuery(
            "SELECT scene_sn,x,y,z FROM role_position WHERE role_id=?",
            arrayOf(roleId.toString())
        ).use {
            assertTrue(it.moveToFirst())
            assertEquals(302, it.getInt(0))
            assertEquals(1.5, it.getDouble(1), 0.001)
            assertEquals(2.5, it.getDouble(2), 0.001)
            assertEquals(3.5, it.getDouble(3), 0.001)
        }
        db.rawQuery("SELECT value FROM server_data WHERE data_key='parties'", null).use {
            assertTrue(it.moveToFirst())
            assertEquals("""{"teams":[]}""", it.getString(0))
        }

        val second = LegacySqliteImporter.import(source, db, 4000L)
        assertTrue(second.alreadyImported)
        assertEquals(0, second.importedRoles)
        assertEquals(1, db.rawQuery("SELECT COUNT(*) FROM role_inventory", null).use {
            it.moveToFirst(); it.getInt(0)
        })
    }


    @Test fun importedLegacyItemIdsSeedTheGlobalAllocatorBeforeNewGrants() {
        LegacySqliteImporter.import(source, target.writableDatabase, 3000L)

        // The legacy fixture imports item_id=9001. The first new grant must
        // advance beyond that imported high-water mark, not restart at 1001.
        val granted = target.addInventoryItem(7L, 203480, 1, 0, 999)
        assertNotNull(granted)
        assertTrue("new item ID must exceed the imported legacy item_id",
            granted!!.item.itemId > 9001L)

        target.readableDatabase.rawQuery(
            "SELECT value FROM server_data WHERE data_key='global_item_id_seq'", null
        ).use {
            assertTrue(it.moveToFirst())
            assertEquals(granted.item.itemId.toString(), it.getString(0))
        }
    }

    @Test fun importsEquipmentMagicShopLimitsAndDeletionTimer() {
        LegacySqliteImporter.import(source, target.writableDatabase, 3000L)
        val db = target.readableDatabase
        db.rawQuery(
            "SELECT slot_id,item_id,item_sn,quality,refine_level FROM role_equipment WHERE role_id=7",
            null
        ).use {
            assertTrue(it.moveToFirst())
            assertEquals(2, it.getInt(0))
            assertEquals(9010L, it.getLong(1))
            assertEquals(203310, it.getInt(2))
            assertEquals(0, it.getInt(3))
            assertEquals(0, it.getInt(4))
        }
        db.rawQuery("SELECT magic_sn,level FROM role_magic WHERE role_id=7", null).use {
            assertTrue(it.moveToFirst())
            assertEquals(1201, it.getInt(0))
            assertEquals(3, it.getInt(1))
            assertFalse(it.moveToNext())
        }
        assertEquals(1, db.rawQuery(
            "SELECT COUNT(*) FROM role_magic WHERE role_id=7", null
        ).use { it.moveToFirst(); it.getInt(0) })
        db.rawQuery("SELECT goods_sn,bought FROM role_shop_limit WHERE role_id=7", null).use {
            assertTrue(it.moveToFirst())
            assertEquals(301, it.getInt(0))
            assertEquals(4, it.getInt(1))
        }
        db.rawQuery("SELECT delete_over_time FROM roles WHERE role_id=7", null).use {
            assertTrue(it.moveToFirst())
            assertEquals(123456L, it.getLong(0))
        }
    }

    @Test fun differentLegacySnapshotIsNotMistakenForAnAlreadyImportedDatabase() {
        LegacySqliteImporter.import(source, target.writableDatabase, 3000L)
        source.execSQL("INSERT INTO role_bag VALUES(7,9002,203480,1,1)")
        try {
            LegacySqliteImporter.import(source, target.writableDatabase, 4000L)
            fail("A changed source snapshot must not be silently skipped")
        } catch (_: IllegalStateException) {
            // A count signature mismatch requires an explicit migration decision.
        }
        assertEquals(1, target.readableDatabase.rawQuery("SELECT COUNT(*) FROM role_inventory", null).use {
            it.moveToFirst(); it.getInt(0)
        })
    }

    @Test fun equalRowCountsWithChangedPlayerDataAreNotMistakenForTheSameSnapshot() {
        LegacySqliteImporter.import(source, target.writableDatabase, 3000L)
        // Keep every table count unchanged while changing a value that is imported into roles.
        source.execSQL("UPDATE roles SET name='DifferentHero' WHERE id=7")
        try {
            LegacySqliteImporter.import(source, target.writableDatabase, 4000L)
            fail("A same-count but different source snapshot must not be silently skipped")
        } catch (_: IllegalStateException) {
            // Content fingerprint mismatch rejects the second snapshot.
        }
        assertEquals(1, target.readableDatabase.rawQuery("SELECT COUNT(*) FROM roles", null).use {
            it.moveToFirst(); it.getInt(0)
        })
    }

    @Test fun conflictingLegacyInventoryRollsBackImportInsteadOfSilentlyDroppingRows() {
        val db = target.writableDatabase
        db.execSQL("INSERT INTO accounts(account_id,client_uid,created_at,last_login_at) VALUES(1,'legacy-account',1000,2000)")
        db.execSQL("""INSERT INTO roles(role_id,account_id,server_id,role_name,character_sn,profession,level,xp,hp,mp,created_at,updated_at,last_login_at)
            VALUES(7,1,1,'OldHero',1001,1001,36,123.5,88,44,1000,2000,2000)""")
        db.execSQL("""INSERT INTO role_inventory(item_id,role_id,bag_type,page_id,item_sn,item_count,quality,updated_at)
            VALUES(9001,7,1,0,203479,1,0,2000)""")
        try {
            LegacySqliteImporter.import(source, db, 3000L)
            fail("Expected inventory key collision to abort the import")
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            // Import is one transaction: no position, currency, role data, or marker may leak.
        }
        assertEquals(0, db.rawQuery("SELECT COUNT(*) FROM role_position WHERE role_id=7", null).use {
            it.moveToFirst(); it.getInt(0)
        })
        assertEquals(0, db.rawQuery("SELECT COUNT(*) FROM server_data WHERE data_key='legacy_csharp_sqlite_v2_sha256'", null).use {
            it.moveToFirst(); it.getInt(0)
        })
        assertEquals(1, db.rawQuery("SELECT item_count FROM role_inventory WHERE role_id=7 AND item_id=9001", null).use {
            it.moveToFirst(); it.getInt(0)
        })
    }

    @Test fun missingRequiredLegacyTableFailsWithoutPartialImport() {
        val broken = SQLiteDatabase.create(null)
        broken.execSQL("CREATE TABLE roles(id INTEGER PRIMARY KEY)")
        try {
            try {
                LegacySqliteImporter.import(broken, target.writableDatabase, 3000L)
                fail("Expected missing legacy table rejection")
            } catch (_: IllegalArgumentException) {
                // Validation failure rolls the target transaction back.
            }
            assertEquals(0, target.readableDatabase.rawQuery("SELECT COUNT(*) FROM roles", null).use {
                it.moveToFirst(); it.getInt(0)
            })
        } finally {
            broken.close()
        }
    }
}
