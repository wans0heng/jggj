package net.zxgl.testserver

import android.content.Context
import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.net.SocketException
import java.net.SocketTimeoutException
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream

// Scene 301 is loaded from the complete original C# scene_301.tsv table (465 server-spawned monsters).
// Scenes 302-306 still contain only 200m entry-area samples; complete maps remain to be imported.
// C# SendMonsters excludes NPC rows and client-local spawnCause=5 rows; the source TSVs
// confirm all type=1 rows in these six scenes are client-local NPCs.
// Exact positive EXP thresholds from the supplied original conf_Levelup.tsv (SN 1..149).
// Rows 150..200 are zero in the source table and are not treated as valid thresholds.
private val SUPPORTED_MONSTER_SCENE_SNS = setOf(301, 302, 303, 304, 305, 306)
private data class SceneEntryPoint(val x: Float, val y: Float, val z: Float)
private val SCENE_ENTRY_POINTS = mapOf(
    301 to SceneEntryPoint(1188.5f, 51.3000488f, 1155.0f),
    302 to SceneEntryPoint(1153.2f, 67.71f, 1207.33f),
    303 to SceneEntryPoint(904.7f, 67.481f, 899.47f),
    304 to SceneEntryPoint(784.66f, 78.17f, 1218.2f),
    305 to SceneEntryPoint(1127.01f, 51.476f, 825.92f),
    306 to SceneEntryPoint(1155.7f, 59.03f, 1134.1f)
)
private val LEVEL_EXP_THRESHOLDS = longArrayOf(
    0L, 100L, 200L, 400L, 600L, 950L, 1250L, 1600L, 1950L, 2450L, 3000L,
        3500L, 4100L, 6100L, 8467L, 10833L, 13200L, 16200L, 19900L, 24400L, 29550L,
        35650L, 42750L, 50550L, 60450L, 71800L, 84600L, 98950L, 129050L, 163950L, 198850L,
        233750L, 267100L, 302700L, 340600L, 391000L, 445100L, 503000L, 564750L, 632750L, 704950L,
        781400L, 862150L, 993800L, 1124700L, 1255600L, 1386500L, 1493350L, 1604700L, 1720500L,
        1856450L, 1998050L, 2145400L, 2298600L, 2514650L, 2740350L, 2975650L, 3220800L, 3609300L,
        4015600L, 4750600L, 5585000L, 6353800L, 7478100L, 8721300L, 10203900L, 11840400L, 13638750L,
        14739750L, 16180000L, 17680500L, 19241600L, 20864250L, 24972150L, 29268200L, 33754150L,
        36111550L, 38566500L, 41098350L, 43707150L, 46440250L, 49252550L, 52144100L, 55114650L,
        59485700L, 63992900L, 68636300L, 73415850L, 78645400L, 84023650L, 100086100L, 122594300L,
        141852000L, 162749600L, 198598200L, 210738600L, 223269600L, 236196600L, 249525000L, 264499800L,
        279940200L, 295852200L, 312243000L, 334668000L, 357813000L, 381684000L, 404736000L, 429033000L,
        454113000L, 479990950L, 509078950L, 539090950L, 570038950L, 601941000L, 637806000L, 674772000L,
        712857000L, 752076000L, 805797000L, 861221950L, 857144400L, 916017150L, 978877200L, 1045284800L,
        1115382800L, 1194981200L, 1278939200L, 1367433150L, 1460628350L, 1566056750L, 1677026350L,
        1793730350L, 1916364800L, 2136215200L, 2368475250L, 2613620850L, 2825984000L, 3127236000L,
        3448872050L, 1489554000L, 1600790000L, 1869330000L, 2000000000L, 2000000000L, 2000000000L,
        2000000000L, 2000000000L, 2000000000L, 2000000000L, 2000000000L
)
private fun expForLevel(level: Int): Long = if (level in LEVEL_EXP_THRESHOLDS.indices && LEVEL_EXP_THRESHOLDS[level] > 0L) LEVEL_EXP_THRESHOLDS[level] else 1_000_000L

private typealias MagicCombatConfig = MagicCombatDefinition
private data class DropOwnership(val teamId: Long, val pickFlag: Int, val assignedRoleId: Long, val eligibleRoleIds: List<Long>)

private data class OnlinePeerState(
    val roleId: Long, val name: String, val profession: Int, val level: Int,
    val sceneSn: Int, val x: Float, val y: Float, val z: Float,
    val dirX: Float, val dirY: Float, val dirZ: Float,
    val hp: Float, val maxHp: Float, val mp: Float, val maxMp: Float, val xp: Float,
    val socket: Socket, val output: OutputStream,
    val lineId: Int = 1
)

private data class SceneMonsterSpawn(
    val spawnSn: Int, val creatureSn: Int, val level: Int,
    val x: Float, val y: Float, val z: Float, val name: String, val exp: Int = 0,
    val maxHp: Float = 60f + maxOf(0, level - 1) * 30f,
    val attack: Int = 0,
    val defense: Int = 0,
    val sceneSn: Int = 301
)

private val INITIAL_SCENE_301_MONSTERS = listOf(
    SceneMonsterSpawn(30102018, 21001, 1, 1180.810f, 49.619f, 1241.090f, "山猪"),
    SceneMonsterSpawn(30102019, 21001, 1, 1198.790f, 49.607f, 1238.760f, "山猪"),
    SceneMonsterSpawn(30102020, 21001, 1, 1196.970f, 49.510f, 1232.490f, "山猪"),
    SceneMonsterSpawn(30102021, 21001, 1, 1185.602f, 49.425f, 1238.611f, "山猪"),
    SceneMonsterSpawn(30102022, 21001, 1, 1192.969f, 49.668f, 1239.966f, "山猪"),
    SceneMonsterSpawn(30102023, 21001, 1, 1191.170f, 49.299f, 1233.540f, "山猪"),
    SceneMonsterSpawn(30102101, 21009, 1, 1257.090f, 49.976f, 1175.980f, "蝴蝶"),
    SceneMonsterSpawn(30102102, 21009, 1, 1259.860f, 49.967f, 1168.330f, "蝴蝶"),
    SceneMonsterSpawn(30102103, 21009, 1, 1260.480f, 50.161f, 1136.720f, "蝴蝶"),
    SceneMonsterSpawn(30102104, 21009, 1, 1263.500f, 49.962f, 1164.780f, "蝴蝶"),
    SceneMonsterSpawn(30102105, 21001, 1, 1269.650f, 49.990f, 1142.490f, "山猪"),
    SceneMonsterSpawn(30102106, 21001, 1, 1267.070f, 49.990f, 1148.950f, "山猪"),
    SceneMonsterSpawn(30102107, 21001, 1, 1273.213f, 50.029f, 1140.108f, "山猪"),
    SceneMonsterSpawn(30102108, 21001, 1, 1263.560f, 49.990f, 1140.370f, "山猪"),
    SceneMonsterSpawn(30102109, 21009, 1, 1260.300f, 50.133f, 1090.750f, "蝴蝶"),
    SceneMonsterSpawn(30102138, 21009, 1, 1257.300f, 49.984f, 1178.980f, "蝴蝶"),
    SceneMonsterSpawn(30102139, 21009, 1, 1262.000f, 49.941f, 1170.340f, "蝴蝶"),
    SceneMonsterSpawn(30102140, 21009, 1, 1262.750f, 49.869f, 1174.440f, "蝴蝶"),
    SceneMonsterSpawn(30102141, 21009, 1, 1257.940f, 49.991f, 1171.060f, "蝴蝶"),
    SceneMonsterSpawn(30102142, 21001, 1, 1258.140f, 49.990f, 1151.130f, "山猪"),
    SceneMonsterSpawn(30102143, 21001, 1, 1266.240f, 49.990f, 1143.360f, "山猪"),
    SceneMonsterSpawn(30102144, 21009, 1, 1261.990f, 49.990f, 1092.580f, "蝴蝶"),
    SceneMonsterSpawn(30102148, 21009, 1, 1259.910f, 49.954f, 1174.970f, "蝴蝶"),
    SceneMonsterSpawn(30102149, 21009, 1, 1261.620f, 50.047f, 1089.020f, "蝴蝶")
)

/**
 * Explicitly test-only game protocol server. Implements login/role lifecycle, heartbeat,
 * tutorial guide, opening quest progression, and a verified single-scene bootstrap.
 * Combat and most gameplay domains still need handlers.
 */
class GameTcpProtocolServer(
    private val context: Context,
    private val port: Int = DEFAULT_PORT
) {
    companion object {
        const val DEFAULT_PORT = 19012
        private const val EQUIP_STATE_EFFICACY_VALID = 1 shl 1
        private const val HEADER_SIZE = 8
        private const val MAX_FRAME_SIZE = 0x40000
        private const val MAX_CLIENTS = 8

        private const val CS_LOGIN = 30101
        private const val CS_ACCOUNT_RECONNECT = 30103
        private const val CS_ACCOUNT_LOGOUT = 30221
        private const val CS_PING = 30311
        private const val CS_ITEM_EXCHANGE_QUERY = 40301
        private const val CS_ITEM_EXCHANGE_DO = 40303
        private const val CS_PERSONAL_DIRECT_BUY = 40371
        private const val CS_PERSONAL_DIRECT_QUERY = 40373
        private const val CS_SHOP_BUY = 30361
        private const val CS_UNION_BUILD = 31601
        private const val CS_UNION_APPLY = 31603
        private const val CS_UNION_DECIDE_APPLY = 31613
        private const val CS_UNION_LEAVE = 31607
        private const val CS_UNION_KICK = 31609
        private const val CS_UNION_MY_INFO = 31617
        private const val CS_UNION_LIST = 31619
        private const val CS_UNION_MEMBERS = 31633
        private const val CS_UNION_AUCTION_LIST = 31668
        private const val CS_QUERY_MAILS = 30408
        private const val CS_READ_MAIL = 30402
        private const val CS_PICKUP_MAIL_ITEMS = 30404
        private const val CS_REMOVE_MAIL = 30406
        private const val CS_RED_POINT_MAIL = 30409
        private const val CS_SEND_UNION_MAIL = 31625
        private const val CS_UNION_MAIL_LIST = 31654
        private const val CS_UNION_AUCTION_BID = 31670
        private const val CS_SECURITIES_DEPOSIT = 39101
        private const val CS_SECURITIES_WITHDRAW = 39103
        private const val CS_SECURITIES_SET_PASSWORD = 39105
        private const val CS_SECURITIES_UNLOCK = 39107
        private const val CS_SECURITIES_INFO = 39109
        private const val CS_SECURITIES_PLACE_ORDER = 39111
        private const val CS_SECURITIES_CANCEL_ORDER = 39113
        private const val CS_SECURITIES_REFRESH_ORDER = 39115
        private const val CS_SECURITIES_ORDER_RECORDS = 39117
        private const val CS_EXCHANGE_MONEY = 30020
        private const val CS_NPC_SHOP_RESTORE = 30336
        private const val CS_NPC_SHOP_SALE = 30343
        private const val CS_NPC_SHOP_SALE_RECORDS = 30353
        private const val CS_QUERY_SHOP_LIMIT = 30381
        private const val CS_TRANSFER = 30366
        private const val CS_MAGIC_CAST = 61001
        private const val CS_CAST_INTERRUPT = 61009
        private const val CS_CAST_FIRE = 61011
        private const val CS_PICKUP_DROP_ITEM = 60096
        private const val CS_GATHER_MAGIC_WEAPON_EXP = 39201
        private const val CS_MAGIC_WEAPON_ENCHANT = 39211
        private const val CS_MAGIC_WEAPON_BLOOD_REFINE = 39205
        private const val CS_AUTO_BATTLE_SET = 39213
        private const val SC_AUTO_BATTLE_SET = 39214
        private const val CS_QUERY_AUTO_BATTLE_SET = 39215
        private const val SC_QUERY_AUTO_BATTLE_SET = 39216
        private const val CS_AUTO_BATTLE_USE_INDEX = 39217
        private const val SC_AUTO_BATTLE_USE_INDEX = 39218
        private const val CS_ITEM_USE = 30002
        private const val CS_PRODUCE_ITEM = 30040
        private const val CS_ITEM_BAG_CLEAR_UP = 30007
        private const val CS_REVIVE = 61321
        private const val CS_GAME_OBJECT_TRIGGER = 60017
        private const val CS_START_QING_GONG = 60019
        private const val CS_SYNC_POSITION = 60009
        private const val CS_SYNC_DIRECTION = 61367
        private const val CS_MOVE_INPUT = 60102
        private const val CS_MOVE_STOP = 60104
        private const val CS_TOUCH_GUIDE = 30327
        private const val CS_FINISH_GUIDE = 30329
        private const val CS_COMPLETE_GUIDE = 33901
        private const val CS_CHARACTER_QUERY = 30201
        private const val CS_CHARACTER_CREATE = 30203
        private const val CS_CHARACTER_DELETE = 30205
        private const val CS_CHARACTER_DELETE_CANCEL = 30225
        private const val CS_CHARACTER_LOGIN = 30207
        private const val CS_SCENE_OBJECTS_IN_VIEW = 60002
        private const val CS_QUERY_SCENE_SUB_LINE = 60043
        private const val CS_QUERY_SUB_LINE_LOAD = 60099
        private const val CS_START_DUNGEON = 31101
        private const val CS_CONFIRM_DUNGEON = 31104
        private const val CS_QUERY_DUNGEON_INFO = 31113
        private const val CS_QUERY_DUNGEON_INSTANCE = 61501
        private const val CS_QUERY_CHALLENGE_TOWER = 31107
        private const val CS_GET_BOSS_SOLO_INFO = 32301
        private const val CS_SOLO_BOSS_SWEEP_UP = 32303
        private const val CS_CLIENT_PATCH_TEST = 65001
        private const val CS_GET_MAGIC_INFO = 32901
        private const val CS_MAGIC_WRAPPER_LEARN = 32942
        private const val CS_MAGIC_LEVELUP = 32903
        private const val CS_MAGIC_EQUIP = 32907
        private const val CS_QUERY_QUEST_LIST = 32801
        private const val CS_QUERY_ATTRIBUTES = 61350
        private const val CS_NPC_DIALOG = 61201
        private const val CS_FINISH_QUEST_GOAL = 61202
        private const val CS_ACCEPT_QUEST = 61204
        private const val CS_SUBMIT_QUEST = 61205

        private const val SC_LOGIN = 30102
        private const val SC_ITEM_CHANGE = 30001
        private const val SC_MAGIC_WEAPON_ENERGY = 39209
        private const val SC_GATHER_MAGIC_WEAPON_EXP = 39202
        private const val SC_REFRESH_CURRENCY = 30344
        private const val SC_ITEM_EXCHANGE_QUERY = 40302
        private const val SC_ITEM_EXCHANGE_DO = 40304
        private const val SC_PERSONAL_DIRECT_BUY = 40372
        private const val SC_PERSONAL_DIRECT_QUERY = 40374
        private const val SC_SHOP_BUY = 30362
        private const val SC_EXCHANGE_MONEY = 30021
        private const val SC_NPC_SHOP_RESTORE = 30337
        private const val SC_NPC_SHOP_SALE = 30348
        private const val SC_NPC_SHOP_SALE_RECORDS = 30354
        private const val SC_SYNC_SHOP_LIMIT = 30363
        private const val SC_ACCOUNT_RECONNECT_RESULT = 30104
        private const val SC_ACCOUNT_LOGOUT = 30222
        private const val SC_PONG = 30312
        private const val SC_CAST_INTERRUPTED = 61010
        private const val SC_CAST_FIRE = 61012
        private const val SC_MAGIC_EFFECT = 61013
        private const val SC_LEVELUP = 30301
        private const val SC_UPDATE_SCENE_OBJECT_ATTR = 60013
        private const val SC_SCENE_ROLE_UPDATE = 60025
        private const val SC_MONSTER_DROP_AWARD = 60041
        private const val SC_PICKUP_DROP_ITEM = 60097
        private const val SC_UPDATE_XP = 61307
        private const val SC_ROLE_DEATH = 61320
        private const val SC_SCENE_OBJECT_LEAVE_VIEW = 60004
        private const val SC_START_MOVE = 60006
        private const val CS_PUT_ON_EQUIPMENT = 37402
        private const val CS_TAKE_OFF_EQUIPMENT = 37403
        private const val CS_EQUIPMENT_DECOMPOSE = 37404
        private const val CS_EQUIPMENT_REFINE = 37408
        private const val CS_EQUIPMENT_INLAY = 37411
        private const val CS_EQUIPMENT_GEM_REMOVE = 37413
        private const val CS_EQUIPMENT_COMPOSE_GEM = 37415
        private const val CS_EQUIPMENT_COMPOSE_GEM_AUTO = 37422
        private const val CS_EQUIPMENT_RANDOM_SCHEME = 37424
        private const val CS_EQUIPMENT_RANDOM_QUERY = 37426
        private const val CS_EQUIPMENT_RANDOM_INIT = 37428
        private const val CS_EQUIPMENT_RANDOM_REROLL = 37429
        private const val CS_EQUIPMENT_RANDOM_CONFIRM = 37431
        private const val CS_EQUIPMENT_INHERIT = 37433
        private const val CS_GET_ALL_REFINE_HISTORY = 37406
        private const val SC_GET_ALL_REFINE_HISTORY = 37407
        private const val SC_PUT_ON_OR_TAKE_OFF_EQUIPMENT = 37401
        private const val SC_EQUIP_COMM = 37421
        private const val SC_EQUIPMENT_DECOMPOSE = 37405
        private const val SC_EQUIPMENT_INLAY = 37412
        private const val SC_EQUIPMENT_GEM_REMOVE = 37414
        private const val SC_MAGIC_WEAPON_ENCHANT = 39212
        private const val SC_MAGIC_WEAPON_BLOOD_REFINE = 39206
        private const val SC_ITEM_USE = 30003
        private const val SC_PRODUCE_ITEM = 30041
        private const val SC_ITEM_BAG_CLEAR_UP = 30008
        private const val SC_UPDATE_HP = 61306
        private const val SC_UPDATE_MANA = 61308
        // Packet-level traces are noisy; enable only when diagnosing raw protocol traffic.
    private val PROTOCOL_PACKET_TRACE: Boolean = System.getenv("ZX_PACKET_TRACE") == "1"
    private const val SC_UNLOCK_TITLE = 31421
        private const val SC_WEAR_TITLE = 31425
        private const val SC_MAGIC_TITLE = 31436
        private const val SC_REVIVE = 61322
        private const val SC_CHANGE_POSITION = 60010
        private const val SC_ADJUST_POS = 60106
        private const val SC_GAME_OBJECT_TRIGGER = 60018
        private const val SC_START_QING_GONG = 60020
        private const val SC_SYNC_POSITION = 60101
        private const val SC_MOVE_SYNC = 60103
        private const val SC_TOUCH_GUIDE = 30328
        private const val SC_FINISH_GUIDE = 30330
        private const val SC_TRIGGER_GUIDE = 33902
        private const val SC_CHARACTER_QUERY = 30202
        private const val SC_CHARACTER_CREATE = 30204
        private const val SC_CHARACTER_DELETE = 30206
        private const val SC_CHARACTER_DELETE_CANCEL = 30226
        private const val SC_CHARACTER_LOGIN = 30208
        private const val SC_INIT_ROLE_BASE = 30209
        private const val SC_INIT_ROLE_DETAIL = 30210
        private const val SC_ROLE_ENTER_SCENE = 60001
        private const val SC_SCENE_OBJECT_ENTER_VIEW = 60003
        private const val SC_AFTER_ROLE_ENTER = 60026
        private const val SC_QUERY_SCENE_SUB_LINE = 60044
        private const val SC_REFRESH_SUB_LINE_LOAD = 60100
        private const val SC_SYNC_DUNGEON_TIMES = 31106
        private const val SC_ENTER_DUNGEON_CHECK = 31103
        private const val SC_START_DUNGEON = 31102
        private const val SC_CONFIRM_DUNGEON = 31105
        private const val SC_QUERY_DUNGEON_INFO = 31114
        private const val SC_QUERY_DUNGEON_INSTANCE = 61502
        private const val SC_QUERY_CHALLENGE_TOWER = 31108
        private const val SC_GET_BOSS_SOLO_INFO = 32302
        private const val SC_SOLO_BOSS_SWEEP_UP = 32304
        private const val SC_CLIENT_PATCH_TEST = 65002
        private const val SC_GET_MAGIC_INFO = 32902
        private const val SC_MAGIC_QUERY = 61018
        private const val SC_QUERY_QUEST_LIST = 32802
        private const val SC_AURA_BEGAN = 61101
        private const val SC_AURA_ENDED = 61102
        private const val SC_AURA_UPDATE = 61103
        private const val SC_AURA_REFRESH = 61104
        private const val SC_QUERY_ATTRIBUTES = 61351
        private const val SC_UPDATE_QUEST_GOAL = 32806
        private const val SC_UPDATE_QUEST = 32807
        private const val SC_REMOVE_ACCEPTABLE_QUEST = 32832
        private const val SC_UPDATE_QUEST_CHAIN = 32814

        private const val TEST_SCENE_SN = 301
        private const val TEST_ROLE_ID = 1L
        private const val TEST_ROLE_NAME = "测试角色" // local single-role protocol validation
        private const val TEST_ROLE_SN = 1 // conf_Character.sn=1, canCreate=1, male
        private const val TEST_PROFESSION = 1001 // conf_Character.sn=1 transJob[0], conf_TransJob.sn=1001
    }

    private val running = AtomicBoolean(false)
    private val sockets = ConcurrentHashMap.newKeySet<Socket>()
    private val connectionSequence = AtomicLong(0L)
    private val outputConnectionIds = ConcurrentHashMap<OutputStream, Long>()
    // One live TCP connection per role. Conditional removal prevents a replaced socket
    // from overwriting the newer session's state when its worker exits.
    private val onlineRoleSockets = ConcurrentHashMap<Long, Socket>()
    // Published only after scene entry; used for 60003/60004 peer synchronization.
    private val onlinePeers = ConcurrentHashMap<Long, OnlinePeerState>()
    // Per-role scene visibility membership for authoritative monsters and shared ground drops.
    private val onlineMonsterViews = ConcurrentHashMap<Long, MutableSet<Long>>()
    private val onlineDropViews = ConcurrentHashMap<Long, MutableSet<Long>>()
    private val workers = Executors.newFixedThreadPool(MAX_CLIENTS)
    private val delayedCombatEffects = Executors.newSingleThreadScheduledExecutor { task ->
        Thread(task, "zx-delayed-combat-effects").apply { isDaemon = true }
    }
    // One active generic same-SN AuraBuff per target collection; duplicate applications do not stack.
    private val activeTreasureAuraDots = ConcurrentHashMap.newKeySet<String>()
    private var listener: ServerSocket? = null
    private val database = GameDatabase(context)
    private val dungeonCatalog by lazy { DungeonCatalog.load(context) }
    private val dungeonLedger = DungeonLedger(database)
    private val dungeonQueryCatalog by lazy { DungeonQueryCatalog.load(context) }
    private val bossSoloDungeonLedger = BossSoloDungeonLedger(database)
    private val bossSoloDefinitions by lazy { BossSoloCatalog.load(context) }
    private val bossSoloDailyMax by lazy { BossSoloCatalog.dailyMax(context) }
    private val bossSoloAwards by lazy { BossSoloAwardCatalog.load(context) }
    private val challengeTowerLedger by lazy {
        val total = context.assets.open("data/tower_trial_total.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.filter { it.isNotBlank() && !it.startsWith("#") }
                .drop(1).mapNotNull { it.trim().toIntOrNull() }.lastOrNull() ?: 0
        }
        ChallengeTowerLedger(database, total)
    }
    private val securitiesTradeLock = Any()
    private val unionMembershipLock = Any()
    private val partyLedgerLock = Any()
    private val partyLedger by lazy { PartyLedger.decode(database.loadServerData("parties")) }
    private val sharedDropLedgerLock = Any()
    private val sharedDropLedger by lazy { SharedDropLedger.decode(database.loadSharedDropLedger() ?: database.loadServerData("shared_drops")) }
    private val creatureDropCatalog by lazy { CreatureDropCatalog.load(context) }
    private val creatureCombatCatalog by lazy { CreatureCombatCatalog.load(context) }
    private val unionMailLock = Any()
    private val unionAuctionLock = Any()
    private val sceneMonsterSpawns: List<SceneMonsterSpawn> by lazy { loadSceneMonsterSpawns() }
    private val sceneMonsterSpawnIndex: SceneMonsterSpawnIndex<SceneMonsterSpawn> by lazy {
        SceneMonsterSpawnIndex(sceneMonsterSpawns) { it.sceneSn }
    }
    private val teamTaskIds: Set<Int> by lazy { loadTeamTaskIds() }
    // Authoritative monster HP/death/respawn/AI state is shared by all sessions in a scene.
    private val sceneMonsterRuntime = SceneMonsterRuntime()
    private val magicCombatConfigs: Map<Int, MagicCombatConfig> by lazy { loadMagicCombatConfigs() }
    // Original conf_Item confirms item SNs 310746..310790 unlock title SNs 2000..2044.
    // This test-only grant targets role 1 and deliberately leaves the current worn title unchanged.
    private val roleOneTestTitleSns = (2000..2044).toList()

    @Synchronized
    fun start() {
        if (running.get()) return
        // Validate authoritative client skill data before accepting any game connection.
        check(MagicCatalog.size(context) == 2554)
        check(MagicUpgradeGroupCatalog.rows(context).size == 440)
        check(MagicParameterCatalog.intValue(context, "Skill_slots_number") == 10)
        check(MagicMartialCatalog.groups(context).size == 5)
        check(MagicMartialCatalog.unlocks(context).size == 264)
        check(MagicMartialCatalog.directlyMappedWrappers(context).size == 48)
        check(MagicMartialCatalog.directlyMappedCombatSkills(context).size == 48)
        QuestCatalog.load(context)
        ShopGoodsCatalog.load(context)
        ExchangeMoneyCatalog.load(context)
        ItemRecoveryCatalog.load(context)
        ProtocolReplyMap.load(context)
        val server = ServerSocket()
        server.reuseAddress = true
        server.bind(java.net.InetSocketAddress("0.0.0.0", port), MAX_CLIENTS)
        listener = server
        running.set(true)
        Thread({ acceptLoop(server) }, "zx-game-tcp-accept").apply {
            isDaemon = true
            start()
        }
        ServerLog.add(context, "TCP 游戏协议测试服已启动：0.0.0.0:$port")
    }

    @Synchronized
    fun stop() {
        if (!running.getAndSet(false)) return
        try { listener?.close() } catch (_: Exception) { }
        listener = null
        // Close client sockets first so each handler can run its disconnect-save finally block.
        sockets.toList().forEach { try { it.close() } catch (_: Exception) { } }
        ProtocolReplyMap.dumpStats(context)
        workers.shutdown()
        delayedCombatEffects.shutdownNow()
        // Cancelled Aura DOT keys must not survive a stop/start cycle or pin stale targets.
        activeTreasureAuraDots.clear()
        try {
            if (!workers.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
                workers.shutdownNow()
                workers.awaitTermination(2, java.util.concurrent.TimeUnit.SECONDS)
            }
        } catch (_: InterruptedException) {
            workers.shutdownNow()
            Thread.currentThread().interrupt()
        }
        sockets.clear()
        onlineRoleSockets.clear()
        onlinePeers.clear()
        onlineMonsterViews.clear()
        onlineDropViews.clear()
        // Do not close SQLite until handler finally blocks have had a chance to persist state.
        database.close()
        ServerLog.add(context, "TCP 游戏协议测试服已停止")
    }

    private fun acceptLoop(server: ServerSocket) {
        while (running.get()) {
            try {
                val socket = server.accept()
                socket.tcpNoDelay = true
                socket.keepAlive = true
                socket.soTimeout = 120_000
                sockets.add(socket)
                // The worker pool is fixed at MAX_CLIENTS, but Executors.newFixedThreadPool
                // uses an unbounded queue. Enforce the connection cap here so excess clients
                // are rejected instead of accumulating queued sockets and file descriptors.
                if (sockets.size > MAX_CLIENTS) {
                    sockets.remove(socket)
                    try { socket.close() } catch (_: Exception) { }
                    ServerLog.add(context, "游戏 TCP 接入被拒绝：已达到最大连接数 $MAX_CLIENTS")
                    continue
                }
                val connectionId = connectionSequence.incrementAndGet()
                ServerLog.add(context, "线路接入：conn=$connectionId remote=${socket.inetAddress.hostAddress}:${socket.port} localPort=${socket.localPort} tcpNoDelay=${socket.tcpNoDelay} keepAlive=${socket.keepAlive} timeoutMs=${socket.soTimeout} activeSockets=${sockets.size}")
                try {
                    workers.execute { handle(socket, connectionId) }
                } catch (e: java.util.concurrent.RejectedExecutionException) {
                    sockets.remove(socket)
                    try { socket.close() } catch (_: Exception) { }
                    if (running.get()) ServerLog.add(context, "TCP 工作线程拒绝连接：${e.message}")
                }
            } catch (e: Exception) {
                if (running.get()) ServerLog.add(context, "TCP accept 异常：${e.message}")
                break
            }
        }
    }

    private fun handle(socket: Socket, sessionId: Long) {
        socket.use { client ->
            val input = client.getInputStream()
            val output = client.getOutputStream()
            outputConnectionIds[output] = sessionId
            var inboundFrameCount = 0L
            var lastInboundMessageId = 0
            var lastInboundAtMs = 0L
            ServerLog.add(context, "线路会话开始：conn=$sessionId remote=${client.inetAddress.hostAddress}:${client.port} localPort=${client.localPort}")
            var activeAccountId: Long? = null
            var activeRoleId: Long? = null
            // Kept after CSAccountLogout clears activeRoleId so disconnect persistence can finish.
            var boundRoleId: Long? = null
            var closeAfterLogout = false
            var questBootstrapSent = false
            var currentSceneSn = TEST_SCENE_SN
            // Only ordinary line 1 is enabled until line switching and all state scopes are verified.
            var currentLineId = 1
            var currentX = 1188.5f
            var currentY = 51.3000488f
            var currentZ = 1155.0f
            var currentDirX = 0f
            var currentDirY = 0f
            var currentDirZ = 1f
            var pendingLoginRestorePosition: Triple<Float, Float, Float>? = null
            var maxHp = 150f
            var currentHp = 150f
            var lastHurtAtMs = 0L
            var lastHpRecoveryAtMs = 0L
            var maxMp = 120f
            var currentMp = 120f
            var currentLevel = 1
            var currentXp = 0f
            val pendingDrops = mutableMapOf<Long, Pair<Int, Boolean>>()
            // Rate-limited inbound sampling is always enabled in test builds so clicks that use
            // an unexpected client message ID are visible even when ZX_PACKET_TRACE is disabled.
            val lastInboundSampleAt = mutableMapOf<Int, Long>()
            val sentMonsterIds = java.util.concurrent.ConcurrentHashMap.newKeySet<Long>()
            val sentDropIds = java.util.concurrent.ConcurrentHashMap.newKeySet<Long>()
            // Legacy per-session mirrors support packet/session bookkeeping only; SceneMonsterRuntime owns authoritative state.
            val monsterHp = ConcurrentHashMap<Long, Float>()
            val deadMonsterIds = ConcurrentHashMap.newKeySet<Long>()
            val monsterRespawnAt = ConcurrentHashMap<Long, Long>()
            val monsterStateLock = Any()
            val monsterById = sceneMonsterSpawns.associateBy { it.spawnSn.toLong() }
            var lastCastTick = 0L
            var lastCastMagic = 0
            var lastCastTarget = 0L
            var lastCastIsFire = false
            val castCooldowns = mutableMapOf<Int, Long>()
            val stateLock = Any()
            val isDead = java.util.concurrent.atomic.AtomicBoolean(false)
            val deadCount = AtomicInteger(0)
            fun publishPeerState(roleId: Long): OnlinePeerState? {
                val role = database.findRoleById(roleId) ?: return null
                val peer = OnlinePeerState(
                    roleId, role.name, role.profession, currentLevel, currentSceneSn,
                    currentX, currentY, currentZ, currentDirX, currentDirY, currentDirZ,
                    currentHp, maxHp, currentMp, maxMp, currentXp, client, output, currentLineId
                )
                onlinePeers[roleId] = peer
                return peer
            }
            fun scheduleQuestCompletion(quest: QuestDefinition) {
                val roleId = activeRoleId ?: return
                Thread {
                    try {
                        // Match Quest.cs: resend FINISHED after 600ms to cover a missed client update.
                        Thread.sleep(600L)
                        val latest = database.getQuestState(roleId) ?: return@Thread
                        if (client.isClosed || latest.questSn != quest.sn || latest.state != 2) {
                            ServerLog.add(context, "任务完成重发取消：quest=${quest.sn} latest=${latest.questSn}/${latest.state} closed=${client.isClosed}")
                            return@Thread
                        }
                        ServerLog.add(context, "任务完成重发：quest=${quest.sn} goalType=${quest.goalType} state=2")
                        send(output, SC_UPDATE_QUEST, scUpdateQuest(latest))
                        // Source Quest.cs auto-submits NPC-dialog goals 400ms after the FINISHED retry.
                        if (quest.goalType != 1) {
                            ServerLog.add(context, "任务等待客户端提交：quest=${quest.sn} goalType=${quest.goalType}")
                            return@Thread
                        }
                        Thread.sleep(400L)
                        val ready = database.getQuestState(roleId) ?: return@Thread
                        if (client.isClosed || ready.questSn != quest.sn || ready.state != 2) {
                            ServerLog.add(context, "任务自动提交取消：quest=${quest.sn} latest=${ready.questSn}/${ready.state} closed=${client.isClosed}")
                            return@Thread
                        }
                        ServerLog.add(context, "任务自动提交开始：quest=${quest.sn}")
                        val updated = submitQuest(output, roleId, quest.sn, currentLevel, currentXp) { _, newMaxHp ->
                            synchronized(stateLock) {
                                maxHp = newMaxHp
                                currentHp = newMaxHp
                            }
                        }
                        currentLevel = updated.first
                        currentXp = updated.second
                    } catch (e: Exception) {
                        if (!client.isClosed) ServerLog.add(context, "任务完成延迟处理异常：${e.message}")
                    }
                }.apply {
                    name = "zx-quest-finish-${quest.sn}"
                    isDaemon = true
                    start()
                }
            }

            fun refreshSceneDrops(): Pair<Int, Int> {
                val roleId = activeRoleId ?: return 0 to 0
                val candidates = synchronized(sharedDropLedgerLock) {
                    sharedDropLedger.visibleForRole(currentSceneSn, roleId, currentLineId)
                }.mapNotNull { record ->
                    val spawn = monsterById[record.spawnSn] ?: return@mapNotNull null
                    val dx = (record.dropX ?: spawn.x) - currentX
                    val dz = (record.dropZ ?: spawn.z) - currentZ
                    if (dx * dx + dz * dz > 130f * 130f) null else record to spawn
                }
                val visibleKeep = candidates.map { it.first.dropId }.toSet()
                val removeIds = sentDropIds.filter { it !in visibleKeep }
                if (removeIds.isNotEmpty()) {
                    send(output, SC_SCENE_OBJECT_LEAVE_VIEW, scSceneObjectLeaveView(removeIds))
                    sentDropIds.removeAll(removeIds.toSet())
                }
                val addDrops = candidates.filter { it.first.dropId !in sentDropIds }
                if (addDrops.isNotEmpty()) {
                    send(output, SC_SCENE_OBJECT_ENTER_VIEW, scSceneDropEnterView(addDrops))
                    addDrops.forEach { sentDropIds.add(it.first.dropId) }
                }
                return addDrops.size to removeIds.size
            }

            fun refreshSceneMonsters(): Pair<Int, Int> {
                val visibleKeep = nearbySceneMonsters(currentSceneSn, currentX, currentZ, 130f, currentLineId)
                    .map { it.spawnSn.toLong() }.toSet()
                val removeIds = sentMonsterIds.filter { it !in visibleKeep }
                if (removeIds.isNotEmpty()) {
                    send(output, SC_SCENE_OBJECT_LEAVE_VIEW, scSceneObjectLeaveView(removeIds))
                    sentMonsterIds.removeAll(removeIds.toSet())
                    synchronized(monsterStateLock) {
                        removeIds.forEach { id ->
                            monsterHp.remove(id)
                            deadMonsterIds.remove(id)
                            monsterRespawnAt.remove(id)
                        }
                    }
                }
                val candidates = nearbySceneMonsters(currentSceneSn, currentX, currentZ, 100f, currentLineId)
                    .filter { it.spawnSn.toLong() !in sentMonsterIds }
                // View membership is session-local; the monster runtime itself is scene-global.
                val addMonsters = candidates.filter { spawn ->
                    val id = spawn.spawnSn.toLong()
                    val shared = sceneMonsterRuntime.ensure(
                        SceneMonsterRuntime.Spawn(currentSceneSn, id, spawn.level, spawn.x, spawn.z, spawn.maxHp, currentLineId),
                        System.currentTimeMillis()
                    )
                    if (shared.dead) return@filter false
                    monsterHp[id] = shared.hp
                    true
                }
                addMonsters.forEach { sentMonsterIds.add(it.spawnSn.toLong()) }
                if (addMonsters.isNotEmpty()) {
                    val sharedById = addMonsters.mapNotNull { spawn ->
                        sceneMonsterRuntime.snapshot(currentSceneSn, spawn.spawnSn.toLong(), currentLineId)
                            ?.let { spawn.spawnSn.toLong() to it }
                    }.toMap()
                    val hpById = sharedById.mapValues { it.value.hp }
                    val positionById = sharedById.mapValues { it.value.x to it.value.z }
                    send(output, SC_SCENE_OBJECT_ENTER_VIEW, scSceneObjectEnterView(addMonsters, hpById, positionById))
                }
                refreshSceneDrops()
                return addMonsters.size to removeIds.size
            }

            fun grantKillRewards(roleId: Long, spawn: SceneMonsterSpawn) {
                val baseExp = if (spawn.exp > 0) spawn.exp else 5
                // Title experience percentage applies to both kill and quest EXP.
                // Consumable Aura type 652 remains scoped to monster-kill EXP only.
                val activeAuras = database.getActiveAuras(roleId, System.currentTimeMillis())
                val titleExpBonus = wornTitleBonuses(roleId).percent[ExperienceBonusMath.EXPERIENCE_ATTRIBUTE_KEY] ?: 0f
                val auraExp = activeAuras.asSequence()
                    .filter { it.effectAttribute1 == 652 }
                    .fold(0f) { total, aura -> total + aura.effectValue1.toFloat() }
                val exp = ExperienceBonusMath.apply(baseExp, titleExpBonus, auraExp)
                val updated = grantExperience(output, roleId, currentLevel, currentXp, exp) { _, newMaxHp ->
                    synchronized(stateLock) {
                        maxHp = newMaxHp
                        currentHp = newMaxHp
                    }
                }
                currentLevel = updated.first
                currentXp = updated.second
                val dropRate = (System.getenv("ZX_DROP_RATE")?.toIntOrNull() ?: 100).coerceIn(0, 100)
                val rolledDrops = creatureDropCatalog.roll(spawn.creatureSn, dropRate)
                val monsterPositionAtDeath = sceneMonsterRuntime.snapshot(currentSceneSn, spawn.spawnSn.toLong(), currentLineId)
                rolledDrops.forEach { reward ->
                    val itemSn = reward.itemSn
                    val itemCount = reward.itemCount
                    val dropId = synchronized(sharedDropLedgerLock) { sharedDropLedger.allocateDropId() }
                    val (ownership, dropRecord) = synchronized(partyLedgerLock) {
                        val team = partyLedger.teamFor(roleId)
                        val roundRobin = team?.pickFlag == PartyLedger.PICK_FLAG_ROUND_ROBIN
                        val assignedRoleId = if (roundRobin) {
                            partyLedger.peekNextLootRecipient(team!!.id) ?: roleId
                        } else {
                            roleId
                        }
                        val ownership = when {
                            team == null -> DropOwnership(0L, PartyLedger.PICK_FLAG_FREE, roleId, listOf(roleId))
                            roundRobin -> DropOwnership(
                                team.id, team.pickFlag, assignedRoleId, team.members.toList()
                            )
                            else -> DropOwnership(
                                team.id, PartyLedger.PICK_FLAG_FREE, roleId, team.members.toList()
                            )
                        }
                        synchronized(sharedDropLedgerLock) {
                            // Snapshot before create because capacity pruning may evict a completed row.
                            // Drop record and round-robin cursor are committed together in SQLite.
                            val before = sharedDropLedger.encode()
                            try {
                                val record = sharedDropLedger.create(
                                    requestedId = dropId, sceneSn = currentSceneSn, spawnSn = spawn.spawnSn.toLong(),
                                    itemSn = itemSn, itemCount = itemCount, killerRoleId = roleId,
                                    teamId = ownership.teamId, pickFlag = ownership.pickFlag,
                                    eligibleRoleIds = ownership.eligibleRoleIds, createdAtMs = System.currentTimeMillis(),
                                    assignedRoleId = ownership.assignedRoleId,
                                    lineId = currentLineId,
                                    itemQuality = reward.quality, overlap = reward.overlap,
                                    dropX = monsterPositionAtDeath?.x ?: spawn.x,
                                    dropY = spawn.y,
                                    dropZ = monsterPositionAtDeath?.z ?: spawn.z
                                ) ?: error("duplicate or invalid shared drop record: $dropId")
                                if (roundRobin) {
                                    check(partyLedger.advanceLootCursor(team!!.id, assignedRoleId)) {
                                        "round-robin loot cursor changed before commit"
                                    }
                                }
                                val relatedValues = if (roundRobin) mapOf("parties" to partyLedger.encode()) else emptyMap()
                                check(database.saveSharedDropLedgerBatch(sharedDropLedger.encode(), relatedValues)) {
                                    "shared drop and party cursor atomic persistence failed"
                                }
                                record
                            } catch (error: Exception) {
                                if (roundRobin) partyLedger.rollbackLootCursor(team!!.id, assignedRoleId)
                                sharedDropLedger.restore(before)
                                throw error
                            }
                        }.let { ownership to it }
                    }
                    send(output, SC_MONSTER_DROP_AWARD, scMonsterDropAward(spawn, dropRecord))
                    broadcastSceneDrop(dropRecord, spawn)
                    val changes = database.addInventoryItems(
                        ownership.assignedRoleId, itemSn, itemCount, quality = reward.quality,
                        overlap = reward.overlap, bagType = 1, pageId = 0,
                        grantKey = SharedDropLedger.inventoryGrantKey(dropId)
                    )
                    val granted = changes != null
                    if (changes != null) {
                        val recipientOutput = onlinePeers[ownership.assignedRoleId]?.output
                            ?: if (ownership.assignedRoleId == roleId) output else null
                        recipientOutput?.let { target ->
                            changes.forEach { change -> send(target, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = ownership.assignedRoleId)) }
                        }
                        synchronized(sharedDropLedgerLock) {
                            sharedDropLedger.markGranted(dropId)
                            persistSharedDropLedger()
                        }
                    }
                    ServerLog.add(context, "怪物掉落：killer=$roleId recipient=${ownership.assignedRoleId} dropId=$dropId itemSn=$itemSn count=$itemCount granted=$granted teamId=${ownership.teamId} eligible=${ownership.eligibleRoleIds} pickFlag=${ownership.pickFlag} rate=$dropRate")
                }
                ServerLog.add(context, "击杀奖励：roleId=$roleId baseExp=$baseExp exp=$exp titleExpBonus=$titleExpBonus aura=${activeAuras.filter { it.effectAttribute1 == 652 }.map { it.auraSn }} drops=${rolledDrops.size} currentXp=$currentXp level=$currentLevel")
            }

            fun scheduleTreasureAuraDot(
                roleId: Long,
                sceneSn: Int,
                lineId: Int,
                targetId: Long,
                magicSn: Int,
                aura: MagicTreasureEffectCatalog.AuraDefinition
            ) {
                val effectPlan = aura.effects.firstNotNullOfOrNull { effect ->
                    MagicTreasureEffectCatalog.AuraDotExecutionSchedule.create(effect, aura)
                } ?: run {
                    val rejectedEffects = aura.effects.joinToString(prefix = "[", postfix = "]") { effect ->
                        "effectSn=${effect.effectSn},type=${effect.type},trigger=${effect.triggerStage}," +
                            "tickMs=${effect.tickTimeMs},params=${effect.params}," +
                            "commonSn=${effect.param1EffectCommon?.get("sn")}," +
                            "formulaId=${effect.param1DamageFormulaId},formula=${effect.param1Formula ?: "none"}"
                    }
                    ServerLog.add(
                        context,
                        "法宝Aura DOT未执行：roleId=$roleId magic=$magicSn target=$targetId aura=${aura.auraSn} " +
                            "durationMs=${aura.durationMs} effects=$rejectedEffects reason=no_exact_verified_schedule"
                    )
                    return
                }
                // Only the exact source-verified Tower and WanDu DOT chains are executable here.
                // Same-SN generic AddAuraBuff is a no-op when a buff already exists; do not invent stacking or refresh.
                val activeKey = "$sceneSn:$lineId:$targetId:${aura.auraSn}"
                // Capture the exact observer sessions that receive AuraBegan. Monster visibility
                // can be removed before the scheduled AuraEnded (for example, an external kill),
                // so the end packet must not depend on the monster still being in onlineMonsterViews.
                val auraSpawn = monsterById[targetId]
                val auraPosition = auraSpawn?.let {
                    sceneMonsterRuntime.snapshot(sceneSn, it.spawnSn.toLong(), lineId)
                }
                val auraX = auraPosition?.x ?: auraSpawn?.x ?: 0f
                val auraZ = auraPosition?.z ?: auraSpawn?.z ?: 0f
                val auraObservers = if (auraSpawn == null) emptyList() else onlinePeers.values.toList().filter { peer ->
                    if (peer.sceneSn != sceneSn || peer.lineId != lineId || peer.socket.isClosed) {
                        false
                    } else {
                        val dx = peer.x - auraX
                        val dz = peer.z - auraZ
                        dx * dx + dz * dz <= 130f * 130f &&
                            onlineMonsterViews[peer.roleId]?.contains(targetId) == true
                    }
                }
                fun broadcastAuraEnded(): Int {
                    val payload = AuraProtocolCodec.ended(targetId, aura.auraSn.toLong())
                    var sentCount = 0
                    auraObservers.forEach { observer ->
                        val current = onlinePeers[observer.roleId]
                        if (current?.socket !== observer.socket || observer.socket.isClosed) return@forEach
                        try {
                            send(observer.output, SC_AURA_ENDED, payload)
                            sentCount++
                        } catch (error: Exception) {
                            ServerLog.add(
                                context,
                                "法宝Aura结束包发送失败：target=$targetId aura=${aura.auraSn} " +
                                    "observer=${observer.roleId} error=${error.message}"
                            )
                        }
                    }
                    return sentCount
                }
                if (!activeTreasureAuraDots.add(activeKey)) {
                    ServerLog.add(context, "法宝Aura重复应用忽略：roleId=$roleId magic=$magicSn target=$targetId aura=${aura.auraSn} policy=same_sn_existing_buff")
                    return
                }
                val beganPayload = AuraProtocolCodec.began(
                    casterId = roleId, ownerId = targetId, auraSn = aura.auraSn,
                    remainingMs = effectPlan.auraDurationMs,
                    level = effectPlan.auraLevel
                )
                var beganSentCount = 0
                auraObservers.forEach { observer ->
                    try {
                        send(observer.output, SC_AURA_BEGAN, beganPayload)
                        beganSentCount++
                    } catch (error: Exception) {
                        ServerLog.add(
                            context,
                            "法宝Aura开始包发送失败：target=$targetId aura=${aura.auraSn} " +
                                "observer=${observer.roleId} error=${error.message}"
                        )
                    }
                }
                ServerLog.add(
                    context,
                    "法宝Aura DOT已排程：roleId=$roleId magic=$magicSn target=$targetId aura=${aura.auraSn} " +
                        "ticks=${effectPlan.tickCount} intervalMs=${effectPlan.tickIntervalMs} " +
                        "durationMs=${effectPlan.auraDurationMs} type=${effectPlan.effectType} " +
                        "observers=${auraObservers.size} beganSent=$beganSentCount lifecycle=began_send_attempted"
                )
                fun scheduleAuraExpiry() {
                    val remainingAuraMs = (effectPlan.auraDurationMs - effectPlan.finalTickAtMs).coerceAtLeast(0L)
                    delayedCombatEffects.schedule({
                        activeTreasureAuraDots.remove(activeKey)
                        val endedSentCount = broadcastAuraEnded()
                        ServerLog.add(
                            context,
                            "法宝Aura结束同步：target=$targetId aura=${aura.auraSn} " +
                                "reason=duration_expired observers=${auraObservers.size} endedSent=$endedSentCount"
                        )
                    }, remainingAuraMs, java.util.concurrent.TimeUnit.MILLISECONDS)
                }
                fun scheduleTick(tick: Int) {
                    if (tick > effectPlan.tickCount) {
                        activeTreasureAuraDots.remove(activeKey)
                        return
                    }
                    try {
                        delayedCombatEffects.schedule({
                            try {
                                if (!running.get() || !sceneMonsterRuntime.isAlive(sceneSn, targetId, lineId)) {
                                    activeTreasureAuraDots.remove(activeKey)
                                    broadcastAuraEnded()
                                    ServerLog.add(context, "法宝Aura DOT取消：roleId=$roleId target=$targetId aura=${aura.auraSn} tick=$tick reason=target_not_alive")
                                    return@schedule
                                }
                                val targetLevel = auraPosition?.level ?: auraSpawn?.level ?: 0
                                val hpDamage = effectPlan.hpDamageAt(tick, targetLevel)
                                if (hpDamage == null || hpDamage < 0) {
                                    activeTreasureAuraDots.remove(activeKey)
                                    broadcastAuraEnded()
                                    ServerLog.add(context, "法宝Aura DOT拒绝执行：roleId=$roleId target=$targetId aura=${aura.auraSn} tick=$tick reason=unsupported_tick_or_target_level")
                                    return@schedule
                                }
                                if (hpDamage == 0) {
                                    ServerLog.add(context, "法宝Aura DOT无伤害tick：roleId=$roleId magic=$magicSn target=$targetId aura=${aura.auraSn} tick=$tick/${effectPlan.tickCount} targetLevel=$targetLevel clientConversion=truncate")
                                    if (tick < effectPlan.tickCount) scheduleTick(tick + 1) else scheduleAuraExpiry()
                                    return@schedule
                                }
                                val now = System.currentTimeMillis()
                                val transition = sceneMonsterRuntime.damage(
                                    sceneSn, targetId, hpDamage.toFloat(), now, lineNum = lineId
                                )
                                if (transition == null) {
                                    activeTreasureAuraDots.remove(activeKey)
                                    broadcastAuraEnded()
                                    return@schedule
                                }
                                val newHp = transition.hp
                                monsterHp[targetId] = newHp
                                val hpUpdate = Proto.message {
                                    int64(1, targetId)
                                    int32(2, 2)
                                    float32(4, newHp)
                                    int64(5, roleId)
                                }
                                val spawn = monsterById[targetId]
                                if (spawn != null) {
                                    broadcastMonsterMessage(sceneSn, spawn, null, SC_UPDATE_HP, hpUpdate, lineId = lineId)
                                }
                                // Match the existing delayed-damage protocol so clients receive a damage event,
                                // not only a silent HP-bar mutation.
                                val damageEffect = Proto.message {
                                    int32(1, 1)
                                    int32(2, 0)
                                    int64(3, targetId)
                                    int32(4, hpDamage)
                                    if (newHp <= 0f) int32(5, 8)
                                    float32(6, newHp)
                                    int64(9, roleId)
                                }
                                val effectUpdate = Proto.message {
                                    int64(1, roleId)
                                    int32(2, magicSn)
                                    int64(3, roleId)
                                    bytes(4, damageEffect)
                                }
                                if (spawn != null) {
                                    broadcastMonsterMessage(sceneSn, spawn, null, SC_MAGIC_EFFECT, effectUpdate, lineId = lineId)
                                }
                                ServerLog.add(
                                    context,
                                    "法宝Aura DOT命中：roleId=$roleId magic=$magicSn target=$targetId aura=${aura.auraSn} " +
                                        "tick=$tick/${effectPlan.tickCount} damage=${hpDamage} " +
                                        "hpBefore=${transition.beforeHp} hpAfter=$newHp"
                                )
                                if (transition.killedNow) {
                                    activeTreasureAuraDots.remove(activeKey)
                                    broadcastAuraEnded()
                                    deadMonsterIds.add(targetId)
                                    monsterRespawnAt[targetId] = now + SceneMonsterRuntime.RESPAWN_DELAY_MS
                                    if (spawn != null) grantKillRewards(roleId, spawn)
                                    publishPeerState(roleId)
                                    val questState = database.getQuestState(roleId)
                                    val quest = questState?.let { QuestCatalog.bySn(it.questSn) }
                                    if (spawn != null && questState != null && questState.state == 1 && quest?.goalType == 2) {
                                        val monsterKey = sceneSn * 100000 + spawn.creatureSn
                                        if (quest.monsterSn == 0 || quest.monsterSn == monsterKey) {
                                            advanceQuest(output, roleId, questState, 1, ::scheduleQuestCompletion)
                                        }
                                    }
                                    delayedCombatEffects.schedule({
                                        val leavePayload = scSceneObjectLeaveView(listOf(targetId))
                                        if (spawn != null) {
                                            broadcastMonsterMessage(
                                                sceneSn, spawn, null, SC_SCENE_OBJECT_LEAVE_VIEW,
                                                leavePayload, radius = 130f,
                                                visibilityMonsterId = targetId,
                                                visibilityAdded = false,
                                                lineId = lineId
                                            )
                                        }
                                    }, 1500L, java.util.concurrent.TimeUnit.MILLISECONDS)
                                } else if (tick < effectPlan.tickCount) {
                                    scheduleTick(tick + 1)
                                } else {
                                    scheduleAuraExpiry()
                                }
                            } catch (error: Exception) {
                                activeTreasureAuraDots.remove(activeKey)
                                broadcastAuraEnded()
                                ServerLog.add(
                                    context,
                                    "法宝Aura DOT执行失败：roleId=$roleId magic=$magicSn target=$targetId aura=${aura.auraSn} " +
                                        "tick=$tick error=${error.message}"
                                )
                            }
                        }, effectPlan.tickIntervalMs.toLong(), java.util.concurrent.TimeUnit.MILLISECONDS)
                    } catch (error: Exception) {
                        activeTreasureAuraDots.remove(activeKey)
                        broadcastAuraEnded()
                        ServerLog.add(context, "法宝Aura DOT排程失败：target=$targetId aura=${aura.auraSn} error=${error.message}")
                    }
                }
                scheduleTick(1)
            }

            fun scheduleTreasureDelayedDamage(
        output: OutputStream,
        roleId: Long,
        sceneSn: Int,
        lineId: Int,
        targetId: Long,
        magicSn: Int
    ) {
        val spawn = monsterById[targetId]
        val effects = MagicTreasureEffectCatalog.delayedNumericDamage(context, magicSn)
        if (effects.isEmpty()) return
        effects.forEach { effect ->
            ServerLog.add(
                context,
                "法宝延迟特效已排程：roleId=$roleId magic=$magicSn target=$targetId " +
                    "slot=${effect.slot} effectId=${effect.effectId} delayMs=${effect.delayMs} " +
                    "formulaId=${effect.formulaId} damage=${effect.damage}"
            )
            delayedCombatEffects.schedule({
                try {
                    if (!running.get() || !sceneMonsterRuntime.isAlive(sceneSn, targetId, lineId)) {
                        ServerLog.add(
                            context,
                            "法宝延迟特效取消：roleId=$roleId magic=$magicSn target=$targetId " +
                                "effectId=${effect.effectId} reason=target_not_alive"
                        )
                        return@schedule
                    }
                    val now = System.currentTimeMillis()
                    val transition = sceneMonsterRuntime.damage(
                        sceneSn, targetId, effect.damage.toFloat(), now, lineNum = lineId
                    ) ?: return@schedule
                    val newHp = transition.hp
                    monsterHp[targetId] = newHp
                    if (transition.killedNow) {
                        deadMonsterIds.add(targetId)
                        monsterRespawnAt[targetId] = now + SceneMonsterRuntime.RESPAWN_DELAY_MS
                    }
                    val hpUpdate = Proto.message {
                        int64(1, targetId)
                        int32(2, 2)
                        float32(4, newHp)
                        int64(5, roleId)
                    }
                    if (spawn != null) {
                        broadcastMonsterMessage(
                            sceneSn, spawn, null, SC_UPDATE_HP, hpUpdate, lineId = lineId
                        )
                    } else {
                        send(output, SC_UPDATE_HP, hpUpdate)
                    }
                    val damageEffect = Proto.message {
                        int32(1, 1)
                        int32(2, 0)
                        int64(3, targetId)
                        int32(4, effect.damage)
                        if (newHp <= 0f) int32(5, 8)
                        float32(6, newHp)
                        int64(9, roleId)
                    }
                    val effectUpdate = Proto.message {
                        int64(1, roleId)
                        int32(2, magicSn)
                        int64(3, roleId)
                        bytes(4, damageEffect)
                    }
                    if (spawn != null) {
                        broadcastMonsterMessage(
                            sceneSn, spawn, null, SC_MAGIC_EFFECT, effectUpdate, lineId = lineId
                        )
                    } else {
                        send(output, SC_MAGIC_EFFECT, effectUpdate)
                    }
                    ServerLog.add(
                        context,
                        "法宝延迟特效命中：roleId=$roleId magic=$magicSn target=$targetId " +
                            "effectId=${effect.effectId} delayMs=${effect.delayMs} " +
                            "damage=${effect.damage} hpBefore=${transition.beforeHp} hpAfter=$newHp"
                    )
                    if (transition.killedNow) {
                        if (spawn != null) grantKillRewards(roleId, spawn)
                        publishPeerState(roleId)
                        val questState = database.getQuestState(roleId)
                        val quest = questState?.let { QuestCatalog.bySn(it.questSn) }
                        if (spawn != null && questState != null &&
                            questState.state == 1 && quest?.goalType == 2) {
                            val monsterKey = sceneSn * 100000 + spawn.creatureSn
                            if (quest.monsterSn == 0 || quest.monsterSn == monsterKey) {
                                advanceQuest(output, roleId, questState, 1, ::scheduleQuestCompletion)
                            }
                        }
                        delayedCombatEffects.schedule({
                            try {
                                val leavePayload = scSceneObjectLeaveView(listOf(targetId))
                                if (spawn != null) {
                                    broadcastMonsterMessage(
                                        sceneSn, spawn, null, SC_SCENE_OBJECT_LEAVE_VIEW,
                                        leavePayload, radius = 130f,
                                        visibilityMonsterId = targetId,
                                        visibilityAdded = false,
                                        lineId = lineId
                                    )
                                } else {
                                    send(output, SC_SCENE_OBJECT_LEAVE_VIEW, leavePayload)
                                }
                            } catch (_: Exception) { }
                        }, 1500L, java.util.concurrent.TimeUnit.MILLISECONDS)
                    }
                } catch (error: Exception) {
                    ServerLog.add(
                        context,
                        "法宝延迟特效执行失败：roleId=$roleId magic=$magicSn target=$targetId " +
                            "effectId=${effect.effectId} error=${error.message}"
                    )
                }
            }, effect.delayMs, java.util.concurrent.TimeUnit.MILLISECONDS)
        }
    }

            fun handleCast(body: ByteArray, isFire: Boolean) {
                val roleId = activeRoleId ?: return
                val magicSn = (Proto.readVarintField(body, 1) ?: 0L).toInt()
                val targetBlock = Proto.readBytesField(body, 2)
                var targetId = targetBlock?.let { Proto.readVarintField(it, 2) } ?: 0L
                val targetPosition = targetBlock?.let { Proto.readBytesField(it, 3) }
                val tx = targetPosition?.let { Proto.readFloatField(it, 1) } ?: 0f
                val ty = targetPosition?.let { Proto.readFloatField(it, 2) } ?: 0f
                val tz = targetPosition?.let { Proto.readFloatField(it, 3) } ?: 0f
                val casterPosition = Proto.readBytesField(body, if (isFire) 3 else 6)
                val cx = casterPosition?.let { Proto.readFloatField(it, 1) } ?: currentX
                val cy = casterPosition?.let { Proto.readFloatField(it, 2) } ?: currentY
                val cz = casterPosition?.let { Proto.readFloatField(it, 3) } ?: currentZ
                // SourceProtocolContract / original CSMagicCast: 1=magicSn, 2=target,
                // 3=casterDirection, 4=actualMagicSn, 5=isPrepare, 6=casterPosition.
                // CSCastFire(61011): 3=casterPosition, 4=casterDirection.
                val casterDirection = Proto.readBytesField(body, if (isFire) 4 else 3)
                val actualMagicSn = if (isFire) null else Proto.readVarintField(body, 4)?.toInt()
                val dirX = casterDirection?.let { Proto.readFloatField(it, 1) }
                val dirY = casterDirection?.let { Proto.readFloatField(it, 2) }
                val dirZ = casterDirection?.let { Proto.readFloatField(it, 3) }
                val facingSnapshot = "角色朝向=($currentDirX,$currentDirY,$currentDirZ)"
                val castDirectionSnapshot = "施法方向字段=${if (isFire) 4 else 3}(${dirX ?: "未提供"},${dirY ?: "未提供"},${dirZ ?: "未提供"})"
                ServerLog.add(
                    context,
                    "施法方向采样：roleId=$roleId msgId=${if (isFire) CS_CAST_FIRE else CS_MAGIC_CAST} magic=$magicSn " +
                        "actualMagic=${actualMagicSn ?: "未提供"} target=$targetId casterPos=($cx,$cy,$cz) $facingSnapshot $castDirectionSnapshot"
                )
                val now = System.currentTimeMillis()
                val duplicate = lastCastIsFire != isFire && now - lastCastTick < 400L &&
                    lastCastMagic == magicSn && lastCastTarget == targetId
                lastCastTick = now
                lastCastMagic = magicSn
                lastCastTarget = targetId
                lastCastIsFire = isFire
                if (duplicate) return
                // Reject known online player targets before charging MP or awarding cast EXP.
                // This combat path has no validated PvP target/permission resolver yet.
                if (targetId > 0L && onlinePeers.containsKey(targetId)) {
                    val peerTarget = onlinePeers[targetId]
                    ServerLog.add(
                        context,
                        "攻击目标拒绝：magic=$magicSn caster=$roleId targetRole=$targetId " +
                            "targetScene=${peerTarget?.sceneSn} targetLine=${peerTarget?.lineId} " +
                            "reason=player_target_requires_explicit_pvp_validation"
                    )
                    return
                }
                val magicConf = magicCombatConfigs[magicSn]
                if (!isFire) {
                    // Keep both wire identifiers intact until their source-client semantics
                    // are proven. Audit wrapper metadata and conf_Magic combat rows side by side.
                    val requestedWrapper = MagicCatalog.get(context, magicSn)
                    val actualWrapper = actualMagicSn?.let { MagicCatalog.get(context, it) }
                    val actualCombat = actualMagicSn?.let { magicCombatConfigs[it] }
                    ServerLog.add(
                        context,
                        "法宝战斗编号映射诊断：roleId=$roleId wireMagicSn=$magicSn " +
                            "wireWrapper=${requestedWrapper?.let { "sn=${it.sn},skillId=${it.skillId},level=${it.level},type=${it.skillType}" } ?: "missing"} " +
                            "wireCombat=${magicConf?.let { "sn=${it.sn},cd=${it.cdTimeMs},mp=${it.costMp},attack=${it.skillAttack},minDamage=${it.minDamage}" } ?: "missing"} " +
                            "actualMagicSn=${actualMagicSn ?: "missing"} " +
                            "actualWrapper=${actualWrapper?.let { "sn=${it.sn},skillId=${it.skillId},level=${it.level},type=${it.skillType}" } ?: "missing"} " +
                            "actualCombat=${actualCombat?.let { "sn=${it.sn},cd=${it.cdTimeMs},mp=${it.costMp},attack=${it.skillAttack},minDamage=${it.minDamage}" } ?: "missing"}"
                    )
                    MagicRuntimeConfigAudit.logOnce(context, magicSn) { ServerLog.add(context, it) }
                    if (actualMagicSn != null && actualMagicSn != magicSn) {
                        MagicRuntimeConfigAudit.logOnce(context, actualMagicSn) { ServerLog.add(context, it) }
                    }
                }
                if (magicSn != 0 && magicConf == null) {
                    ServerLog.add(context, "技能释放拒绝：原始客户端 conf_Magic 无对应配置 magic=$magicSn")
                    return
                }
                if (magicConf != null) {
                    val cooldownUntil = castCooldowns[magicSn] ?: 0L
                    if (magicConf.cdTimeMs > 0L && now < cooldownUntil) {
                        ServerLog.add(context, "技能冷却中：magic=$magicSn remain=${cooldownUntil - now}ms")
                        return
                    }
                    if (magicConf.costMp > 0f && currentMp < magicConf.costMp) {
                        ServerLog.add(context, "法力不足：magic=$magicSn need=${magicConf.costMp} current=$currentMp")
                        return
                    }
                    currentMp = maxOf(0f, currentMp - magicConf.costMp)
                    // Keep the scene peer snapshot consistent with the caster's current resources.
                    publishPeerState(roleId)
                    if (magicConf.cdTimeMs > 0L) castCooldowns[magicSn] = now + magicConf.cdTimeMs
                }

                if (magicSn != 0) {
                    val castTarget = Proto.message {
                        int64(2, targetId)
                        bytes(3, Proto.message { float32(1, tx); float32(2, ty); float32(3, tz) })
                    }
                    val casterPos = Proto.message { float32(1, cx); float32(2, cy); float32(3, cz) }
                    send(output, SC_CAST_FIRE, Proto.message {
                        int64(1, roleId)
                        int32(2, magicSn)
                        bytes(3, castTarget)
                        bytes(4, casterPos)
                    })

                    // Source MagicTreasure_AddEXP=1: award one point only for an
                    // accepted cast of a skill intrinsic to the currently equipped slot-311 treasure.
                    val intrinsicSkills = intrinsicMagicSkillLevels(roleId, "cast:$magicSn")
                    if (magicSn in intrinsicSkills) {
                        val equippedWeapon = database.listEquipment(roleId).firstOrNull {
                            it.slotId == 311 && isClientMagicTreasure(it.itemSn)
                        }
                        val expResult = equippedWeapon?.let { weapon ->
                            database.grantMagicWeaponCastExp(
                                roleId, weapon.itemId, weapon.itemSn,
                                MagicWeaponLevelCatalog.INTRINSIC_SKILL_CAST_EXP,
                                currentLevel, MagicWeaponLevelCatalog.rules()
                            )
                        }
                        if (expResult != null) {
                            send(output, SC_ITEM_CHANGE, scItemChange(
                                GameDatabase.InventoryChange(expResult.weapon, isNew = false),
                                from = 1, roleId = roleId
                            ))
                            ServerLog.add(
                                context,
                                "法宝技能释放经验：roleId=$roleId magic=$magicSn weaponItemId=${expResult.weapon.itemId} " +
                                    "weaponSn=${expResult.weapon.itemSn} addExp=${MagicWeaponLevelCatalog.INTRINSIC_SKILL_CAST_EXP} " +
                                    "exp=${expResult.expBefore}->${expResult.expAfter} level=${expResult.levelBefore}->${expResult.levelAfter} " +
                                    "synced=SC_ITEM_CHANGE"
                            )
                            if (expResult.levelAfter > expResult.levelBefore) {
                                synchronized(stateLock) {
                                    maxHp = roleMaxHp(currentLevel, roleId)
                                    maxMp = roleMaxMp(currentLevel, roleId)
                                    currentHp = minOf(currentHp, maxHp)
                                    currentMp = minOf(currentMp, maxMp)
                                }
                                send(output, SC_QUERY_ATTRIBUTES, scQueryAttributes(currentLevel, roleId))
                                send(output, SC_UPDATE_SCENE_OBJECT_ATTR, scUpdateSceneObjectAttr(roleId, currentLevel))
                                publishPeerState(roleId)
                            }
                        } else {
                            ServerLog.add(
                                context,
                                "法宝技能经验未发放：roleId=$roleId magic=$magicSn reason=weapon_not_equipped_or_persist_failed"
                            )
                        }
                    }
                }

                val requestedMonster = if (targetId > 0L) sceneMonsterRuntime.snapshot(currentSceneSn, targetId, currentLineId) else null
                if (targetId > 0L && requestedMonster?.dead == true) return
                if (targetId <= 0L || requestedMonster == null || !sentMonsterIds.contains(targetId)) {
                    val px = if (kotlin.math.abs(tx) > 0.01f || kotlin.math.abs(tz) > 0.01f) tx else currentX
                    val pz = if (kotlin.math.abs(tx) > 0.01f || kotlin.math.abs(tz) > 0.01f) tz else currentZ
                    var bestId = 0L
                    var bestScore = Float.MAX_VALUE
                    sentMonsterIds.forEach { candidateId ->
                        val candidateState = sceneMonsterRuntime.snapshot(currentSceneSn, candidateId, currentLineId) ?: return@forEach
                        if (candidateState.dead) return@forEach
                        val spawn = monsterById[candidateId] ?: return@forEach
                        // Target fallback must use the authoritative moved position, not the spawn origin.
                        val dx = candidateState.x - px
                        val dz = candidateState.z - pz
                        val distance2 = dx * dx + dz * dz
                        val sameCreature = targetId > 0L && (spawn.creatureSn.toLong() == targetId || spawn.spawnSn.toLong() == targetId)
                        val limit = if (sameCreature) 80f * 80f else 10f * 10f
                        if (distance2 <= limit) {
                            val score = if (sameCreature) distance2 * 0.01f else distance2 + 100000f
                            if (score < bestScore) { bestScore = score; bestId = candidateId }
                        }
                    }
                    if (bestId == 0L) {
                        ServerLog.add(context, "攻击未命中：magic=$magicSn target=$targetId pos=($px,$pz)")
                        return
                    }
                    targetId = bestId
                }


                val skillAttack = magicConf?.skillAttack ?: 0f
                val minDamage = (magicConf?.minDamage ?: 1f).toInt().coerceAtLeast(1)
                // Reuse the exact role snapshot sent to the client: equipment, worn title
                // fixed/percentage attributes, and active auras are applied exactly once.
                val attackerAttributes = roleAttributes(currentLevel, roleId)
                    .mapNotNull { (key, value) -> value?.let { key to it } }.toMap()
                // conf_Magic 101..115 are the source's basic-attack motions (skillType=2);
                // formula 1003 omits skillAttackBuff, while formula 1002 includes it.
                val isBasicAttack = magicSn in 101..115
                val targetStats = monsterById[targetId]?.let { creatureCombatCatalog.get(it.creatureSn) }
                val targetDefense = targetStats?.defense?.toFloat()
                    ?: monsterById[targetId]?.defense?.toFloat() ?: 0f
                val targetInjuryRelief = targetStats?.attribute(760) ?: 0f
                val damageMultiplier = CombatDamageFormula.damageMultiplier(
                    // Formula 1002/1003 values are already basis-point deltas;
                    // the helper adds the single leading 1.0 multiplier.
                    attackerDamageBonus = attackerAttributes[1180] ?: 0f,
                    skillDamageBonus = attackerAttributes[1200] ?: 0f,
                    targetDamageReduction = targetStats?.attribute(1190) ?: 0f,
                    targetSufferMoreDamage = targetStats?.attribute(3110) ?: 0f,
                    isBasicAttack = isBasicAttack
                )
                val attackValue = attackerAttributes[70] ?: 15f
                val attackMinValue = attackerAttributes[130] ?: 0f
                val attackMaxValue = attackerAttributes[140] ?: 0f
                val baguaFormula = MagicTreasureEffectCatalog.baguaMainFormula(context, magicSn)
                val damage = if (baguaFormula != null) {
                    CombatDamageFormula.calculateEightTrigramPalm(
                        attack = attackValue,
                        attackMin = attackMinValue,
                        attackMax = attackMaxValue,
                        defense = targetDefense,
                        damageAddition = attackerAttributes[770] ?: 0f,
                        injuryRelief = targetInjuryRelief,
                        skillAttack = skillAttack,
                        insightLevel = attackerAttributes[3160] ?: 0f,
                        roleLevel = currentLevel.toFloat(),
                        damageMultiplier = damageMultiplier,
                        minDamage = minDamage,
                        randomUnit = kotlin.random.Random.nextFloat(),
                        baseRate = baguaFormula.baseRate,
                        roleLevelDivisor = baguaFormula.roleLevelDivisor
                    ).also { result ->
                        ServerLog.add(context, "法宝技能原始公式：roleId=$roleId magic=$magicSn " +
                            "baseRate=${baguaFormula.baseRate} roleLevelDivisor=${baguaFormula.roleLevelDivisor} " +
                            "attr3160=${attackerAttributes[3160] ?: 0f} " +
                            "roleLevel=$currentLevel damage=$result")
                    }
                } else CombatDamageFormula.calculate(
                    attack = attackValue,
                    attackMin = attackerAttributes[130] ?: 0f,
                    attackMax = attackerAttributes[140] ?: 0f,
                    defense = targetDefense,
                    damageAddition = attackerAttributes[770] ?: 0f,
                    injuryRelief = targetInjuryRelief,
                    skillAttack = skillAttack,
                    damageMultiplier = damageMultiplier,
                    minDamage = minDamage,
                    randomUnit = kotlin.random.Random.nextFloat()
                )
                if (damage <= 1) {
                    ServerLog.add(context, "伤害诊断：roleId=" + roleId + " magic=" + magicSn + " target=" + targetId +
                        " attack=" + (attackerAttributes[70] ?: 15f) + " attackMin=" + (attackerAttributes[130] ?: 0f) +
                        " attackMax=" + (attackerAttributes[140] ?: 0f) + " defense=" + targetDefense +
                        " damageAddition=" + (attackerAttributes[770] ?: 0f) + " injuryRelief=" + targetInjuryRelief +
                        " skillAttack=" + skillAttack + " multiplier=" + damageMultiplier +
                        " minDamage=" + minDamage + " result=" + damage)
                }
                // All clients damage the same scene-owned monster entity.
                val transition = sceneMonsterRuntime.damage(currentSceneSn, targetId, damage.toFloat(), now, lineNum = currentLineId) ?: return
                val newHp = transition.hp

                // Aura DOT scheduling occurs only after the authoritative monster runtime accepts the main hit.
                // The scheduler itself remains fail-closed to the six source-verified type-8 HP chains.
                if (MagicTreasureEffectCatalog.isTreasureSkill(context, magicSn)) {
                    val configuredEffects = MagicTreasureEffectCatalog.allEffects(context, magicSn)
                    if (!transition.killedNow) {
                        configuredEffects.flatMap { it.hitAuras }.distinctBy { it.auraSn }.forEach { aura ->
                            scheduleTreasureAuraDot(roleId, currentSceneSn, currentLineId, targetId, magicSn, aura)
                        }
                    }
                    if (configuredEffects.isEmpty()) {
                        ServerLog.add(context, "法宝施法特效配置为空：roleId=$roleId magic=$magicSn target=$targetId")
                    } else {
                        configuredEffects.forEach { configured ->
                            fun describeAuras(auras: List<MagicTreasureEffectCatalog.AuraDefinition>): String =
                                auras.joinToString(prefix = "[", postfix = "]") { aura ->
                                    val effectRows = aura.effects.joinToString(prefix = "[", postfix = "]") { effect ->
                                        "sn=${effect.effectSn},type=${effect.type},trigger=${effect.triggerStage}," +
                                            "tickMs=${effect.tickTimeMs},lvMod=${effect.levelModifier}," +
                                            "params=${effect.params},param1Common=${effect.param1EffectCommon?.get("sn")}," +
                                            "param1FormulaId=${effect.param1DamageFormulaId},param1Formula=${effect.param1Formula ?: "unresolved"}," +
                                            "opaqueBytes=${effect.nonNumericParams.map { it.size }}"
                                    }
                                    "sn=${aura.auraSn},name=${aura.name},target=${aura.auraTarget}," +
                                        "durationMs=${aura.durationMs},durationLvMod=${aura.durationLevelModifier}," +
                                        "conflict=${aura.conflictGroup}/${aura.groupPriority}," +
                                        "negative=${aura.isNegative},effects=$effectRows"
                                }
                            ServerLog.add(
                                context,
                                "法宝施法特效配置审计：roleId=$roleId magic=$magicSn target=$targetId " +
                                    "slot=${configured.slot} effectType=${configured.effectType} " +
                                    "effectId=${configured.effectId} delayMs=${configured.delayMs} " +
                                    "formulaId=${configured.damageFormulaId} formula=${configured.formula ?: "none"} " +
                                    "hitAuras=${describeAuras(configured.hitAuras)} " +
                                    "casterAuras=${describeAuras(configured.casterAuras)} " +
                                    "hit_confirmed=true aura_execution=type8_hp_dot_only_type42_disabled"
                            )
                        }
                    }
                }

                monsterHp[targetId] = newHp
                if (transition.killedNow) {
                    deadMonsterIds.add(targetId)
                    monsterRespawnAt[targetId] = now + SceneMonsterRuntime.RESPAWN_DELAY_MS
                }
                val hpUpdate = Proto.message {
                    int64(1, targetId)
                    int32(2, 2)
                    float32(4, newHp)
                    int64(5, roleId)
                }
                val hitSpawn = monsterById[targetId]
                if (hitSpawn != null) broadcastMonsterMessage(currentSceneSn, hitSpawn, null, SC_UPDATE_HP, hpUpdate, lineId = currentLineId)
                else send(output, SC_UPDATE_HP, hpUpdate)
                val effect = Proto.message {
                    int32(1, 1)
                    int32(2, 0)
                    int64(3, targetId)
                    int32(4, damage)
                    if (newHp <= 0f) int32(5, 8)
                    float32(6, newHp)
                    int64(9, roleId)
                }
                val effectUpdate = Proto.message {
                    int64(1, roleId)
                    int32(2, magicSn)
                    int64(3, roleId)
                    bytes(4, effect)
                }
                if (hitSpawn != null) broadcastMonsterMessage(currentSceneSn, hitSpawn, null, SC_MAGIC_EFFECT, effectUpdate, lineId = currentLineId)
                else send(output, SC_MAGIC_EFFECT, effectUpdate)
                ServerLog.add(context, "技能命中：magic=$magicSn target=$targetId damage=$damage hp=$newHp")
                if (newHp > 0f) {
                    scheduleTreasureDelayedDamage(
                        output, roleId, currentSceneSn, currentLineId, targetId, magicSn
                    )
                }
                if (newHp <= 0f) {
                    val spawn = monsterById[targetId]
                    if (spawn != null) grantKillRewards(roleId, spawn)
                    // Kill rewards can level the role and change max HP/XP shown to scene peers.
                    publishPeerState(roleId)
                    val questState = database.getQuestState(roleId)
                    val quest = questState?.let { QuestCatalog.bySn(it.questSn) }
                    // Combat.cs QuestKillProgress only advances an UNDERWAY quest.
                    // Do not keep emitting progress updates for FINISHED/SUBMITTED quests.
                    if (spawn != null && questState != null &&
                        questState.state == 1 && quest?.goalType == 2) {
                        val monsterKey = currentSceneSn * 100000 + spawn.creatureSn
                        if (quest.monsterSn == 0 || quest.monsterSn == monsterKey) {
                            advanceQuest(output, roleId, questState, 1, ::scheduleQuestCompletion)
                        }
                    }
                    Thread {
                        try {
                            Thread.sleep(1500L)
                            val leavePayload = scSceneObjectLeaveView(listOf(targetId))
                            val killedSpawn = monsterById[targetId]
                            if (killedSpawn != null) {
                                broadcastMonsterMessage(currentSceneSn, killedSpawn, null, SC_SCENE_OBJECT_LEAVE_VIEW, leavePayload, radius = 130f, visibilityMonsterId = targetId, visibilityAdded = false, lineId = currentLineId)
                            } else if (sentMonsterIds.remove(targetId)) {
                                send(output, SC_SCENE_OBJECT_LEAVE_VIEW, leavePayload)
                            }
                        } catch (_: Exception) { }
                    }.start()
                }
            }

            val monsterAiThread = Thread {
                while (running.get() && !client.isClosed) {
                    try {
                        Thread.sleep(500L)
                        val roleId = activeRoleId ?: continue
                        if (currentSceneSn !in SUPPORTED_MONSTER_SCENE_SNS) continue
                        val now = System.currentTimeMillis()

                        // Match Scene.cs TickSession: after 6 seconds without damage,
                        // regenerate 2 HP per 500ms tick (4 HP/sec), using absolute HP updates.
                        synchronized(stateLock) {
                            if (!isDead.get() && currentHp > 0f && currentHp < maxHp &&
                                CombatRecoveryPolicy.healAmount(currentHp, maxHp, lastHurtAtMs, now) > 0f &&
                                now - lastHpRecoveryAtMs >= 500L
                            ) {
                                currentHp = minOf(maxHp, currentHp + CombatRecoveryPolicy.healAmount(currentHp, maxHp, lastHurtAtMs, now))
                                lastHpRecoveryAtMs = now
                                val healedHp = currentHp
                                val hpUpdate = Proto.message { int64(1, roleId); int32(2, 2); float32(4, healedHp); int64(5, roleId) }
                                send(output, SC_UPDATE_HP, hpUpdate)
                                publishPeerState(roleId)
                            }
                        }

                        // A single worker per scene scans respawns every 450ms; joins never reset a dead spawn.
                        // Match the original MON_R_IN rule: revive only after the fixed 25s cooldown
                        // and only while at least one live player is within the 100m enter radius.
                        if (sceneMonsterRuntime.claimRespawnSweep(currentSceneSn, now, lineNum = currentLineId)) {
                            val observers = onlinePeers.values.filter {
                                it.sceneSn == currentSceneSn && it.lineId == currentLineId && !it.socket.isClosed
                            }
                            sceneMonsterRuntime.deadSnapshots(currentSceneSn, currentLineId).forEach { dead ->
                                val id = dead.spawnSn
                                val spawn = monsterById[id] ?: return@forEach
                                val observerPresent = observers.any { peer ->
                                    val dx = peer.x - spawn.x
                                    val dz = peer.z - spawn.z
                                    dx * dx + dz * dz <= 100f * 100f
                                }
                                if (!observerPresent) return@forEach
                                val respawned = sceneMonsterRuntime.respawnIfDue(currentSceneSn, id, now, observerPresent = true, lineNum = currentLineId)
                                if (respawned != null) {
                                    monsterHp[id] = respawned.hp
                                    deadMonsterIds.remove(id)
                                    monsterRespawnAt.remove(id)
                                    val enterPayload = scSceneObjectEnterView(listOf(spawn), mapOf(id to respawned.hp))
                                    broadcastMonsterMessage(currentSceneSn, spawn, null, SC_SCENE_OBJECT_ENTER_VIEW, enterPayload, radius = 100f, visibilityMonsterId = id, visibilityAdded = true, lineId = currentLineId)
                                    ServerLog.add(context, "场景怪物重生：sceneSn=$currentSceneSn spawnSn=$id cooldown=${SceneMonsterRuntime.RESPAWN_DELAY_MS}ms")
                                }
                            }
                        }

                        if (isDead.get()) continue
                        // Iterate only this session's visible monster IDs, not every spawn in the map.
                        sentMonsterIds.toList().forEach { id ->
                            val spawn = monsterById[id] ?: return@forEach
                            val sharedState = sceneMonsterRuntime.snapshot(currentSceneSn, id, currentLineId) ?: return@forEach
                            if (sharedState.dead) return@forEach
                            // AI is advanced by exactly one of the sessions currently observing this monster.
                            // Do not let an off-screen nearby role become the scheduler/target owner.
                            val targetPeer = onlinePeers.values.asSequence()
                                .filter { it.sceneSn == currentSceneSn && it.lineId == currentLineId && !it.socket.isClosed &&
                                    onlineMonsterViews[it.roleId]?.contains(id) == true }
                                .minByOrNull { peer ->
                                    val dx = peer.x - sharedState.x; val dz = peer.z - sharedState.z
                                    dx * dx + dz * dz
                                } ?: return@forEach
                            if (targetPeer.roleId != roleId) return@forEach
                            val patrolX = spawn.x + (kotlin.random.Random.Default.nextFloat() - 0.5f) * 5f
                            val patrolZ = spawn.z + (kotlin.random.Random.Default.nextFloat() - 0.5f) * 5f
                            val aiTick = sceneMonsterRuntime.tickAi(currentSceneSn, id, now, currentX, currentZ, patrolX, patrolZ, lineNum = currentLineId) ?: return@forEach
                            val startX = aiTick.startX
                            val startZ = aiTick.startZ
                            val decision = aiTick.decision
                            when (decision.action) {
                                MonsterAiPolicy.Action.CHASE,
                                MonsterAiPolicy.Action.RETURN_HOME,
                                MonsterAiPolicy.Action.PATROL -> {
                                    val movePayload = MonsterAiProtocol.startMove(id, startX, spawn.y, startZ, decision.targetX, spawn.y, decision.targetZ)
                                    broadcastMonsterMessage(currentSceneSn, spawn, null, SC_START_MOVE, movePayload, lineId = currentLineId)
                                }
                                MonsterAiPolicy.Action.ATTACK -> {
                                    val attackX = aiTick.currentX
                                    val attackZ = aiTick.currentZ
                                    val targetPos = Proto.message { float32(1, currentX); float32(2, currentY); float32(3, currentZ) }
                                    val castTarget = Proto.message { int64(2, roleId); bytes(3, targetPos) }
                                    val casterPos = Proto.message { float32(1, attackX); float32(2, spawn.y); float32(3, attackZ) }
                                    val monsterCast = Proto.message {
                                        int64(1, id); int32(2, 301501); bytes(3, castTarget); bytes(4, casterPos)
                                    }
                                    broadcastMonsterMessage(currentSceneSn, spawn, null, SC_CAST_FIRE, monsterCast, lineId = currentLineId)
                                    Thread {
                                        try {
                                            Thread.sleep(550L)
                                            synchronized(stateLock) {
                                                if (activeRoleId != roleId || currentSceneSn !in SUPPORTED_MONSTER_SCENE_SNS || isDead.get()) return@synchronized
                                                // Another player may have killed this shared monster during the cast wind-up.
                                                // A delayed hit from a dead spawn must never damage its former target.
                                                if (!sceneMonsterRuntime.isAlive(currentSceneSn, id, currentLineId)) return@synchronized
                                                val hitDx = currentX - attackX
                                                val hitDz = currentZ - attackZ
                                                if (hitDx * hitDx + hitDz * hitDz > 8f * 8f) return@synchronized
                                                val damage = kotlin.random.Random.Default.nextInt(3, 8)
                                                currentHp = maxOf(0f, currentHp - damage)
                                                lastHurtAtMs = System.currentTimeMillis()
                                                lastHpRecoveryAtMs = lastHurtAtMs
                                                publishPeerState(roleId)
                                                if (currentHp <= 0f && isDead.compareAndSet(false, true)) {
                                                    val count = deadCount.incrementAndGet()
                                                    val hpUpdate = Proto.message { int64(1, roleId); int32(2, 2); float32(4, 0f); int64(5, id) }
                                                    send(output, SC_UPDATE_HP, hpUpdate)
                                                    broadcastPeerMessage(roleId, SC_UPDATE_HP, hpUpdate)
                                                    val deathNotice = scRoleDeath(spawn, count)
                                                    send(output, SC_ROLE_DEATH, deathNotice)
                                                    broadcastPeerMessage(roleId, SC_ROLE_DEATH, deathNotice)
                                                    ServerLog.add(context, "角色死亡：roleId=$roleId killer=${spawn.creatureSn}/${spawn.name} deadCount=$count")
                                                } else {
                                                    val hpUpdate = Proto.message { int64(1, roleId); int32(2, 2); float32(4, currentHp); int64(5, id) }
                                                    send(output, SC_UPDATE_HP, hpUpdate)
                                                    broadcastPeerMessage(roleId, SC_UPDATE_HP, hpUpdate)
                                                    val effect = Proto.message { int32(1, 1); int32(2, 0); int64(3, roleId); int32(4, damage); float32(6, currentHp); int64(9, id) }
                                                    val effectUpdate = Proto.message { int64(1, id); int32(2, 301501); int64(3, id); bytes(4, effect) }
                                                    send(output, SC_MAGIC_EFFECT, effectUpdate)
                                                    broadcastPeerMessage(roleId, SC_MAGIC_EFFECT, effectUpdate)
                                                }
                                            }
                                        } catch (_: Exception) { }
                                    }.start()
                                }
                                else -> Unit
                            }
                        }
                    } catch (_: InterruptedException) { break } catch (ex: Exception) {
                        ServerLog.add(context, "怪物 AI tick 异常：${ex.message}")
                    }
                }
            }.apply { isDaemon = true; name = "zx-monster-ai" }
            monsterAiThread.start()

            try {
                while (running.get() && !client.isClosed && !closeAfterLogout) {
                    val lengthBytes = readExactOrEof(input, 4) ?: break
                    val frameLength = uint32(lengthBytes, 0)
                    if (frameLength < HEADER_SIZE || frameLength > MAX_FRAME_SIZE) {
                        throw IllegalArgumentException("非法帧长度：$frameLength")
                    }
                    val header = readExact(input, 4)
                    val messageId = uint32(header, 0).toInt()
                    val payload = readExact(input, (frameLength - HEADER_SIZE).toInt())
                    inboundFrameCount++
                    lastInboundMessageId = messageId
                    lastInboundAtMs = System.currentTimeMillis()
                    ServerLog.add(context, "线路收包：conn=$sessionId seq=$inboundFrameCount msgId=$messageId frameBytes=$frameLength payloadBytes=${payload.size} roleId=${activeRoleId ?: 0L}")
                    val sampleNow = System.currentTimeMillis()
                    val lastSample = lastInboundSampleAt[messageId] ?: 0L
                    if (sampleNow - lastSample >= 1500L) {
                        lastInboundSampleAt[messageId] = sampleNow
                        val sampleHex = payload.take(48).joinToString("") { "%02X".format(it.toInt() and 0xFF) }
                        val sampleTruncated = if (payload.size > 48) "..." else ""
                        ServerLog.add(
                            context,
                            "TCP 入站采样：roleId=${activeRoleId ?: 0L} msgId=$messageId payloadBytes=${payload.size} " +
                                "hex=$sampleHex$sampleTruncated"
                        )
                    }
                    if (PROTOCOL_PACKET_TRACE) {
                        ServerLog.add(context, "TCP 收到 msgId=$messageId，payload=${payload.size} bytes")
                    }
                    // Keep operation-level diagnostics concise. The broad frame dump obscured
                    // the two interactions under investigation and generated excessive log noise.
                    if (messageId == HumanDetailProtocol.CS_QUERY_HUMAN_DETAIL) {
                        val targetRoleId = HumanDetailProtocol.decodeRequest(payload) ?: 0L
                        ServerLog.add(context, "角色详情请求入站：msgId=$messageId targetRoleId=$targetRoleId payloadBytes=${payload.size}")
                    }
                    // Keep equipment request diagnostics enabled in normal test builds.
                    // This distinguishes a client that never emitted 37402 from a request
                    // rejected later by inventory/slot validation; field 3 is diagnostic only.
                    if (messageId == CS_PUT_ON_EQUIPMENT || messageId == CS_TAKE_OFF_EQUIPMENT) {
                        val requestHex = payload.take(96).joinToString("") { "%02X".format(it.toInt() and 0xFF) }
                        val requestTruncated = if (payload.size > 96) "..." else ""
                        val field3 = if (messageId == CS_PUT_ON_EQUIPMENT) Proto.readVarintField(payload, 3) else null
                        ServerLog.add(
                            context,
                            "装备协议入站：msgId=$messageId payloadBytes=${payload.size} " +
                                "itemIds=${if (messageId == CS_PUT_ON_EQUIPMENT) Proto.readRepeatedInt64Field(payload, 1) else emptyList<Long>()} " +
                                "putOnSlots=${if (messageId == CS_PUT_ON_EQUIPMENT) Proto.readRepeatedInt32Field(payload, 2) else emptyList<Int>()} " +
                                "takeOffSlots=${if (messageId == CS_TAKE_OFF_EQUIPMENT) Proto.readRepeatedInt32Field(payload, 1) else emptyList<Int>()} " +
                                "curEquipSlot=$field3 hex=$requestHex$requestTruncated"
                        )
                    }
                    val partyRoleId = activeRoleId
                    if (partyRoleId != null && isPartyMessage(messageId)) {
                        handlePartyMessage(messageId, payload, partyRoleId, output)
                        continue
                    }
                    when (messageId) {
                        61304 -> {
                            val roleId = activeRoleId
                                ?: throw IllegalStateException("切换PK模式前尚未登录角色")
                            val requestedSelectionSn = Proto.readVarintField(payload, 1)
                                ?.takeIf { it in 1L..8L }?.toInt()
                            val now = System.currentTimeMillis()
                            val policy = PkModeCatalog.scenePolicy(context, currentSceneSn)
                            val lastSwitchAtMs = database.loadRoleData(roleId, "pk_mode_switched_at_ms")
                                ?.toLongOrNull()?.takeIf { it > 0L } ?: 0L
                            val savedSelection = database.loadRoleData(roleId, "pk_mode_selected")
                                ?.toIntOrNull()?.let { PkModeCatalog.selection(context, it) }
                            val currentSelection = savedSelection ?: policy?.let { PkModeCatalog.initialSelection(context, it) }
                            val requestedSelection = requestedSelectionSn?.let { PkModeCatalog.selection(context, it) }
                            val resolved = if (policy != null && requestedSelection != null) PkModeCatalog.resolve(policy, requestedSelection) else null
                            val protectLevel = PkModeCatalog.protectLevel(context)
                            val cooldownMs = PkModeCatalog.switchCooldownMs(context)
                            val result = when {
                                cooldownMs != null && PkModeCatalog.isSwitchCooldownActive(now, lastSwitchAtMs, cooldownMs) -> 38004
                                policy == null || requestedSelection == null || resolved == null || currentSelection == null ||
                                    requestedSelection.selectedSn == currentSelection.selectedSn ||
                                    !policy.canSwitchMode(currentLevel, protectLevel ?: Int.MAX_VALUE) || cooldownMs == null -> 38002
                                else -> 0
                            }
                            if (result == 0) {
                                val saved = database.savePkModeSelection(roleId, requestedSelection!!.selectedSn, now)
                                if (!saved) {
                                    send(output, 61305, Proto.message { int32(1, 38002); int32(2, currentSelection!!.selectedSn) })
                                    ServerLog.add(context, "PK模式切换拒绝：roleId=$roleId reason=persist_failed")
                                    continue
                                }
                                val update = Proto.message {
                                    int64(1, roleId)
                                    bytes(2, Proto.message { int32(13, resolved!!.modeBit); int32(24, requestedSelection!!.selectedSn) })
                                }
                                send(output, 61305, Proto.message { int32(1, 0); int32(2, requestedSelection!!.selectedSn) })
                                broadcastPeerMessage(roleId, SC_SCENE_ROLE_UPDATE, update)
                                ServerLog.add(context, "PK模式切换成功：roleId=$roleId scene=$currentSceneSn selectedSn=${requestedSelection.selectedSn} modeBit=${resolved!!.modeBit} cooldownMs=$cooldownMs")
                            } else {
                                send(output, 61305, Proto.message { int32(1, result); int32(2, currentSelection?.selectedSn ?: 1) })
                                ServerLog.add(context, "PK模式切换拒绝：roleId=$roleId scene=$currentSceneSn requested=${requestedSelectionSn ?: -1} result=$result")
                            }
                        }
                        CS_QUERY_AUTO_BATTLE_SET -> {
                            val roleId = activeRoleId
                                ?: throw IllegalStateException("查询自动战斗设置前尚未登录角色")
                            val stored = database.loadAutoBattleSettings(roleId)
                            val settings = stored?.let {
                                runCatching { Proto.readRepeatedBytesField(it, 1) }.getOrNull()
                            }.orEmpty()
                            val useIndex = database.loadAutoBattleUseIndex(roleId)
                            send(output, SC_QUERY_AUTO_BATTLE_SET, Proto.message {
                                settings.forEach { bytes(1, it) }
                                int32(2, useIndex)
                                int32(3, 0)
                            })
                            ServerLog.add(context,
                                "自动战斗设置查询成功：roleId=$roleId settings=${settings.size} useIndex=$useIndex")
                        }
                        CS_AUTO_BATTLE_SET -> {
                            val roleId = activeRoleId
                                ?: throw IllegalStateException("保存自动战斗设置前尚未登录角色")
                            val settings = runCatching { Proto.readRepeatedBytesField(payload, 1) }
                                .getOrNull()
                            val valid = settings != null && settings.size <= 32 &&
                                settings.all { runCatching { MagicTreasureAfkSettingCodec.decode(it) }.isSuccess }
                            val saved = valid && database.saveAutoBattleSettings(roleId, payload)
                            send(output, SC_AUTO_BATTLE_SET, Proto.message {
                                int32(1, if (saved) 0 else 1)
                            })
                            ServerLog.add(context,
                                "自动战斗设置保存${if (saved) "成功" else "拒绝"}：roleId=$roleId settingCount=${settings?.size ?: -1} reason=${if (saved) "ok" else "invalid_or_storage_failure"}")
                        }
                        CS_AUTO_BATTLE_USE_INDEX -> {
                            val roleId = activeRoleId
                                ?: throw IllegalStateException("切换自动战斗方案前尚未登录角色")
                            val requestedIndex = Proto.readVarintField(payload, 1)
                                ?.takeIf { it in 0L..255L }?.toInt()
                            val saved = requestedIndex != null &&
                                database.saveAutoBattleUseIndex(roleId, requestedIndex)
                            send(output, SC_AUTO_BATTLE_USE_INDEX, Proto.message {
                                int32(1, if (saved) 0 else 1)
                            })
                            ServerLog.add(context,
                                "自动战斗方案切换${if (saved) "成功" else "拒绝"}：roleId=$roleId index=${requestedIndex ?: -1}")
                        }
                        HumanDetailProtocol.CS_QUERY_HUMAN_DETAIL -> {
                            val viewerRoleId = activeRoleId
                            if (viewerRoleId == null) {
                                ServerLog.add(context, "拒绝 CSQueryHumanDetail：当前 TCP 会话尚未登录角色")
                            } else {
                                val targetRoleId = Proto.readVarintField(payload, 1) ?: 0L
                                val targetRole = if (targetRoleId > 0L) database.findRoleById(targetRoleId) else null
                                if (targetRole == null || targetRole.deleteOverTime > 0L) {
                                    ServerLog.add(context, "CSQueryHumanDetail 未找到可查看角色：viewer=" + viewerRoleId + " target=" + targetRoleId)
                                } else {
                                    send(output, HumanDetailProtocol.SC_QUERY_HUMAN_DETAIL, scQueryHumanDetail(targetRole))
                                    val magicCount = database.listEquipment(targetRole.id).count {
                                        it.slotId == 311 && isClientMagicTreasure(it.itemSn)
                                    }
                                    ServerLog.add(context, "CSQueryHumanDetail 成功：viewer=" + viewerRoleId + " target=" + targetRole.id + " magic311=" + magicCount)
                                }
                            }
                        }
                        30700 -> {
                            // Source TeamRecommend.cs: only recommend teams whose goal exists in conf_TeamTask.
                            val recommendRoleId = activeRoleId ?: throw IllegalStateException("查询推荐队伍前尚未登录角色")
                            val level = onlinePeers[recommendRoleId]?.level
                                ?: database.findRoleById(recommendRoleId)?.level ?: 1
                            val mine = synchronized(partyLedgerLock) { partyLedger.teamFor(recommendRoleId)?.id ?: 0L }
                            val candidate = synchronized(partyLedgerLock) {
                                partyLedger.allTeams()
                                    .asSequence()
                                    .filter { it.id != mine && it.members.isNotEmpty() && it.members.size < 5 }
                                    .filter { it.minLevel <= 0 || level >= it.minLevel }
                                    .filter { it.maxLevel <= 0 || level <= it.maxLevel }
                                    .filter { it.goalSn > 0 && teamTaskIds.contains(it.goalSn) }
                                    .sortedWith(compareByDescending<PartyLedger.Team> { it.members.size }.thenBy { it.id })
                                    .firstOrNull()
                            }
                            if (candidate != null) {
                                val leaderName = onlinePeers[candidate.leaderId]?.name
                                    ?: database.findRoleById(candidate.leaderId)?.name
                                    ?: "侠客${candidate.leaderId}"
                                send(output, 30701, Proto.message {
                                    int64(1, candidate.id)
                                    string(2, leaderName)
                                    int32(3, candidate.goalSn)
                                })
                                ServerLog.add(context, "推荐队伍：roleId=$recommendRoleId level=$level teamId=${candidate.id} goal=${candidate.goalSn}")
                            } else {
                                // Match source behavior: no candidate means no reply; client retries on its timer.
                                ServerLog.add(context, "推荐队伍：roleId=$recommendRoleId level=$level 无合规队伍")
                            }
                        }
                        31233 -> {
                            // Source SocialQuery.cs: 31233 f1=humanId; 31234 f1=teamId, f2=unionId, f3=humanId.
                            val humanId = Proto.readVarintField(payload, 1) ?: 0L
                            val teamId = if (humanId > 0L) synchronized(partyLedgerLock) {
                                partyLedger.teamFor(humanId)?.id ?: 0L
                            } else 0L
                            val unionId = if (humanId > 0L) synchronized(unionMembershipLock) {
                                UnionMembershipLedger.decode(database.loadServerData("unions")).unionOf(humanId)?.id ?: 0L
                            } else 0L
                            send(output, 31234, Proto.message {
                                int64(1, teamId)
                                int64(2, unionId)
                                int64(3, humanId)
                            })
                            ServerLog.add(context, "社交基础信息查询：humanId=$humanId teamId=$teamId unionId=$unionId")
                        }
                        CS_PING -> {
                            // Source Login.cs: echo CSPing.seq and return current UTC Unix milliseconds.
                            send(output, SC_PONG, PingProtocol.pong(payload, System.currentTimeMillis()))
                        }
                        CS_LOGIN -> {
                            // CSLogin carries the UID, but no client bearer token is required.
                            // Only a recent successful username/password HTTP login can authorize it.
                            val identity = CSLoginIdentity.parse(payload)
                            val authorized = PasswordLoginGrant.consume(identity.uid)
                            val account = if (authorized) database.findActiveAccountByUid(identity.uid) else null
                            if (account == null) {
                                activeAccountId = null
                                activeRoleId = null
                                send(output, SC_LOGIN, SCLogin().apply {
                                    ResultCode = 35005
                                    ResultReason = "账号密码登录已失效，请重新登录"
                                }.toByteArray())
                                ServerLog.add(context, "拒绝 CSLogin：缺少有效账号密码授权")
                            } else {
                                pendingDrops.clear()
                                activeAccountId = account.id
                                activeRoleId = null
                                send(output, SC_LOGIN, scLogin())
                                ServerLog.add(context, "CSLogin 账号密码授权验证成功 accountId=" + account.id)
                            }
                        }
                        CS_TRANSFER -> {
                            val roleId = activeRoleId
                            if (roleId == null) {
                                send(output, 30367, byteArrayOf())
                                ServerLog.add(context, "拒绝 CSTransfer：当前 TCP 会话尚未登录角色")
                            } else {
                                val transferType = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                                val targetList = Proto.readRepeatedInt32Field(payload, 2)
                                // TransferType=4 is known, but the supplied protocol archive does not
                                // prove the CSTransfer.TargetList layout for selecting a line. Do not
                                // misread it as a line number or acknowledge a fake switch.
                                val targetSceneSn = MapTransferPolicy.targetSceneSn(transferType, targetList)
                                // WORLD_MAP_TRANSFER (1) and TELEPORTER_TRANSFER (2) both carry target scene SN
                                // in TargetList[0], per the original Scene.cs handler. Other transfer
                                // modes (especially SWITCH_LINE_TRANSFER=4) are not scene transfers.
                                // Current Kotlin assets are verified only for 301-306 and are still
                                // entry-area samples (301: 100m; 302-306: 200m), not complete maps.
                                if (!MapTransferPolicy.canTransferFrom(currentSceneSn)) {
                                    send(output, 30367, byteArrayOf())
                                    ServerLog.add(
                                        context,
                                        "CSTransfer 拒绝：当前场景不允许传送 currentScene=$currentSceneSn type=$transferType targets=$targetList，返回30367"
                                    )
                                } else if (!MapTransferPolicy.isSupportedTarget(
                                        targetSceneSn,
                                        SUPPORTED_MONSTER_SCENE_SNS,
                                        sceneMonsterSpawnIndex::hasScene
                                    )
                                ) {
                                    send(output, 30367, byteArrayOf())
                                    val reason = when {
                                        transferType != MapTransferPolicy.WORLD_MAP_TRANSFER &&
                                                transferType != MapTransferPolicy.TELEPORTER_TRANSFER &&
                                                transferType != MapTransferPolicy.PAID_TRANSFER -> "不支持的传送类型"
                                        targetSceneSn == null -> "缺少有效目标场景SN"
                                        else -> "目标场景缺少已验证刷新表或入口配置"
                                    }
                                    ServerLog.add(context, "CSTransfer 拒绝：currentScene=$currentSceneSn type=$transferType targets=$targetList target=$targetSceneSn reason=$reason，返回30367")
                                } else {
                                    // Validate all prerequisites before broadcasting or mutating session/database state.
                                    val acceptedTargetSceneSn = requireNotNull(targetSceneSn)
                                    val role = database.findRoleById(roleId)
                                    val entry = SCENE_ENTRY_POINTS[acceptedTargetSceneSn]
                                    val paidPosition = MapTransferPolicy.paidTargetPosition(transferType, targetList)
                                    val destination = when (transferType) {
                                        MapTransferPolicy.PAID_TRANSFER -> paidPosition
                                        else -> entry?.let { MapTransferPolicy.TargetPosition(it.x, it.y, it.z) }
                                    }
                                    if (role == null || destination == null) {
                                        send(output, 30367, byteArrayOf())
                                        ServerLog.add(
                                            context,
                                            "CSTransfer 失败：前置数据缺失 roleId=$roleId target=$acceptedTargetSceneSn type=$transferType roleExists=${role != null} entryExists=${entry != null} paidPositionValid=${paidPosition != null} targets=$targetList，会话场景未变更"
                                        )
                                    } else {
                                        val previous = onlinePeers[roleId]
                                        if (previous != null) broadcastPeerLeave(previous)
                                        currentSceneSn = acceptedTargetSceneSn
                                        currentX = destination.x
                                        currentY = destination.y
                                        currentZ = destination.z
                                        sentMonsterIds.clear()
                                        sentDropIds.clear()
                                        // A scene transfer does not change role ownership. Keep pending
                                        // drop claims so returning to this scene can still complete 60096.
                                        database.savePosition(roleId, currentX, currentY, currentZ)
                                        database.saveScene(roleId, currentSceneSn)
                                        send(output, SC_ROLE_ENTER_SCENE, scRoleEnterScene(
                                            role, currentSceneSn, currentX, currentY, currentZ,
                                            currentHp, maxHp, currentMp, maxMp, currentXp,
                                            expForLevel(currentLevel).toFloat(), changeType = 9, lineId = currentLineId, teamId = partyLedger.teamFor(roleId)?.id ?: 0L
                                        ))
                                        refreshSceneMonsters()
                                        publishPeerState(roleId)?.let { broadcastPeerEnter(it) }
                                        ServerLog.add(context, "CSTransfer 成功：type=$transferType targets=$targetList scene=$currentSceneSn destination=($currentX,$currentY,$currentZ) positionSource=${if (transferType == MapTransferPolicy.PAID_TRANSFER) "CLIENT_TARGET" else "SCENE_ENTRY"} changeType=WORLD_MAP")
                                    }
                                }
                            }
                        }
                        CS_ACCOUNT_RECONNECT -> {
                            // A reconnect establishes a new role/session binding; discard stale
                            // drop IDs from any previous binding on this TCP connection.
                            pendingDrops.clear()
                            // Ticket-disabled test mode: reconnect by six-digit UID + owned role ID.
                            // Source protocol: field 3 UID, field 12 HumanId (role ID).
                            val uid = Proto.readStringField(payload, 3).orEmpty()
                            val roleId = Proto.readVarintField(payload, 12) ?: 0L
                            val account = database.findActiveAccountByUid(uid)
                            val role = account?.let { database.findOwnedRole(it.id, roleId) }
                            if (account == null || role == null || role.deleteOverTime > 0L) {
                                activeAccountId = null
                                activeRoleId = null
                                closeAfterLogout = true
                                val resultCode = if (account == null) 35005 else 35006
                                send(output, SC_ACCOUNT_RECONNECT_RESULT, scAccountReconnectResult(resultCode))
                                ServerLog.add(context, "拒绝 CSAccountReconnect：UID账号或角色无效 uidValid=${account != null} roleId=$roleId")
                            } else {
                                activeAccountId = account.id
                                activeRoleId = role.id
                                boundRoleId = role.id
                                send(output, SC_ACCOUNT_RECONNECT_RESULT, scAccountReconnectResult(0))
                                ServerLog.add(context, "CSAccountReconnect UID免票据成功 conn=$sessionId accountId=${account.id} roleId=${role.id}")
                            }
                        }
                        CS_ACCOUNT_LOGOUT -> {
                            // CSAccountLogout is an empty request; SCAccountLogout field 1 is resultCode.
                            val roleId = activeRoleId
                            pendingDrops.clear()
                            // boundRoleId intentionally remains until this socket's finally block.
                            activeRoleId = null
                            activeAccountId = null
                            send(output, SC_ACCOUNT_LOGOUT, Proto.message { int32(1, 0) })
                            ServerLog.add(context, "处理 CSAccountLogout：roleId=" + (roleId ?: 0L) + "，返回成功并关闭连接")
                            closeAfterLogout = true
                        }
                        CS_CHARACTER_QUERY -> {
                            val accountId = activeAccountId ?: throw IllegalStateException("角色查询前尚未完成账号登录")
                            database.purgeExpiredDeletes(System.currentTimeMillis())
                            val roles = database.listRoles(accountId)
                            ServerLog.add(context, "处理 CSCharacterQuery：accountId=$accountId roles=${roles.size}")
                            send(output, SC_CHARACTER_QUERY, scCharacterQuery(roles))
                        }
                        CS_CHARACTER_CREATE -> {
                            val accountId = activeAccountId ?: throw IllegalStateException("创建角色前尚未完成账号登录")
                            val name = Proto.readStringField(payload, 1) ?: "侠客"
                            val characterSn = (Proto.readVarintField(payload, 2) ?: TEST_ROLE_SN.toLong()).toInt()
                            val diyData = Proto.readBytesField(payload, 3)?.let { Proto.readStringField(it, 1).orEmpty() }.orEmpty()
                            val faceId = (Proto.readVarintField(payload, 4) ?: 0L).toInt()
                            val hairId = (Proto.readVarintField(payload, 5) ?: 0L).toInt()
                            // Bundled conf_Character marks only SN 1 and 2 as creatable;
                            // both start with profession/transfer-job 1001.
                            // Original C# RoleDb.Create stores the requested CharacterSn as ProfessionSn;
                            // ToDCharacter returns that same value in both CharacterSn and Profession.
                            val profession = characterSn
                            val role = if (profession > 0) {
                                database.createRole(accountId, name, characterSn, profession, faceId, hairId, diyData)
                            } else null
                            if (role == null) {
                                ServerLog.add(context, "CSCharacterCreate 拒绝：accountId=$accountId nameLength=${name.length} characterSn=$characterSn")
                                send(output, SC_CHARACTER_CREATE, scCharacterCreateFailure())
                            } else {
                                ServerLog.add(context, "处理 CSCharacterCreate：accountId=$accountId roleId=${role.id} characterSn=${role.characterSn}")
                                send(output, SC_CHARACTER_CREATE, scCharacterCreate(role))
                            }
                        }
                        CS_CHARACTER_DELETE -> {
                            val accountId = activeAccountId ?: throw IllegalStateException("删除角色前尚未完成账号登录")
                            val roleId = Proto.readVarintField(payload, 1) ?: 0L
                            val role = database.findOwnedRole(accountId, roleId)
                            if (role == null || role.deleteOverTime > 0L || role.level < 1) {
                                ServerLog.add(context, "忽略 CSCharacterDelete：roleId=$roleId owned=${role != null} deleteOverTime=${role?.deleteOverTime ?: 0L}")
                            } else {
                                val surviveTime = System.currentTimeMillis() + 7L * 24L * 60L * 60L * 1000L
                                if (database.markRoleDelete(accountId, roleId, surviveTime)) {
                                    val response = Proto.message {
                                        int32(1, 0)
                                        int64(2, roleId)
                                        int64(3, surviveTime)
                                    }
                                    send(output, SC_CHARACTER_DELETE, response)
                                    ServerLog.add(context, "CSCharacterDelete 成功：roleId=$roleId surviveTime=$surviveTime")
                                }
                            }
                        }
                        CS_CHARACTER_DELETE_CANCEL -> {
                            val accountId = activeAccountId ?: throw IllegalStateException("取消删除角色前尚未完成账号登录")
                            val roleId = Proto.readVarintField(payload, 1) ?: 0L
                            val role = database.findOwnedRole(accountId, roleId)
                            if (role == null || role.deleteOverTime <= 0L) {
                                ServerLog.add(context, "忽略 CSCharacterDeleteCancel：roleId=$roleId owned=${role != null}")
                            } else if (database.cancelRoleDelete(accountId, roleId)) {
                                val response = Proto.message {
                                    int64(1, roleId)
                                    int32(2, 0)
                                }
                                send(output, SC_CHARACTER_DELETE_CANCEL, response)
                                ServerLog.add(context, "CSCharacterDeleteCancel 成功：roleId=$roleId")
                            }
                        }
                        CS_CHARACTER_LOGIN -> {
                            // Drop IDs are per active role session, not reusable across role switches.
                            pendingDrops.clear()
                            val accountId = activeAccountId ?: throw IllegalStateException("角色登录前尚未完成账号登录")
                            val roleId = Proto.readVarintField(payload, 1) ?: 0L
                            val ownedRole = database.findOwnedRole(accountId, roleId)
                            ServerLog.add(context, "处理 CSCharacterLogin：accountId=$accountId roleId=$roleId owned=${ownedRole != null}")
                            if (ownedRole == null) {
                                activeRoleId = null
                                send(output, SC_CHARACTER_LOGIN, scCharacterLogin(1))
                            } else if (ownedRole.deleteOverTime > 0L) {
                                activeRoleId = null
                                // Never leave the stock client waiting for a response when a
                                // role is temporarily unavailable during its deletion window.
                                send(output, SC_CHARACTER_LOGIN, scCharacterLogin(1))
                                ServerLog.add(context, "拒绝 CSCharacterLogin：角色处于删除保护期 roleId=$roleId result=1")
                            } else {
                                // Preserve role inventory and equipment on login. The former role-1
                                // fixture cleanup could delete legitimate equipped items, including
                                // magic treasure 70013111; cleanup must never run implicitly here.
                                // Restore only ID1's intended level once. This migration never touches
                                // inventory, equipment, magic skills, or any other role fields.
                                if (database.ensureRoleOneLevel145(roleId)) {
                                    ServerLog.add(context, "ID1等级迁移完成：roleId=1 level=145 xp=0 inventoryPreserved=true")
                                }
                                val role = database.findOwnedRole(accountId, roleId)
                                    ?: throw IllegalStateException("角色登录后无法重新读取")
                                activeRoleId = role.id
                                bindOnlineRole(role.id, client, sentMonsterIds, sentDropIds, sessionId)
                                boundRoleId = role.id
                                ServerLog.add(context, "线路角色绑定成功：conn=$sessionId accountId=$accountId roleId=${role.id} remote=${client.inetAddress.hostAddress}:${client.port} lineId=$currentLineId")
                                questBootstrapSent = false
                                database.markRoleLogin(role.id)
                                // Invalid zero/negative rows are not learned skills. Remove stale
                                // legacy rows before the 32942 compare-and-swap snapshot is loaded.
                                val removedInvalidMagicRows = database.removeInvalidMagicLevels(role.id)
                                if (removedInvalidMagicRows > 0) {
                                    ServerLog.add(
                                        context,
                                        "无效武学记录清理：roleId=${role.id} removed=$removedInvalidMagicRows"
                                    )
                                }
                                // Grant only client-configured isInitUnlock wrappers, and only when absent.
                                // This repairs legacy role snapshots without overwriting learned levels.
                                val initialMagicSeeds = MagicCatalog.initiallyUnlocked(context)
                                val seedResult = seedInitialMagicSkills(database, role.id, initialMagicSeeds)
                                val seedAudit = initialMagicSeeds.joinToString(";") { definition ->
                                    val exists = database.hasMagicLevel(role.id, definition.sn)
                                    val savedLevel = if (exists) database.getMagicLevel(role.id, definition.sn) else null
                                    "${definition.sn}/skill=${definition.skillId}/level=${definition.level}/type=${definition.skillType}/init=${definition.initUnlock}/dbExists=$exists/dbLevel=$savedLevel"
                                }
                                ServerLog.add(
                                    context,
                                    "初始武学数据库审计：roleId=${role.id} inserted=${seedResult.insertedCount} failed=${seedResult.failedSns} entries=[$seedAudit]"
                                )
                                seedResult.failedSns.forEach { sn ->
                                    ServerLog.add(context, "初始武学写入失败：roleId=${role.id} magicSn=$sn")
                                }
                                database.ensureQuestState(role.id)
                                val savedSceneSn = database.getSceneSn(role.id)
                                val sceneDecision = RoleSceneRestorePolicy.resolve(
                                    savedSceneSn,
                                    TEST_SCENE_SN,
                                    SUPPORTED_MONSTER_SCENE_SNS,
                                    sceneMonsterSpawnIndex::hasScene
                                )
                                currentSceneSn = sceneDecision.sceneSn
                                val savedPosition = if (sceneDecision.restoreSavedPosition) {
                                    database.getPosition(role.id)
                                } else {
                                    null
                                }
                                // Always initialize at the selected scene's verified entry point.
                                // Restore a saved position only when its persisted scene is valid.
                                val loginEntry = SCENE_ENTRY_POINTS[currentSceneSn]
                                    ?: SCENE_ENTRY_POINTS.getValue(TEST_SCENE_SN)
                                currentX = loginEntry.x
                                currentY = loginEntry.y
                                currentZ = loginEntry.z
                                pendingLoginRestorePosition = savedPosition?.let {
                                    Triple(it.x, it.y, it.z)
                                }
                                if (!sceneDecision.restoreSavedPosition) {
                                    database.saveScene(role.id, currentSceneSn)
                                    database.savePosition(role.id, currentX, currentY, currentZ)
                                    ServerLog.add(
                                        context,
                                        "登录场景已纠正：roleId=${role.id} savedScene=$savedSceneSn fallbackScene=$currentSceneSn savedPositionDiscarded=true"
                                    )
                                }
                                val savedProgress = database.getRoleProgress(role.id)
                                currentLevel = savedProgress?.level ?: role.level
                                currentXp = savedProgress?.xp ?: database.getCurrency(role.id, 1104).toFloat()
                                // Restore equipment-derived HP/MP caps before clamping persisted current values.
                                maxHp = roleMaxHp(currentLevel, role.id)
                                maxMp = roleMaxMp(currentLevel, role.id)
                                currentHp = savedProgress?.hp?.coerceIn(0f, maxHp) ?: maxHp
                                currentMp = savedProgress?.mp?.coerceIn(0f, maxMp) ?: maxMp
                                castCooldowns.clear()
                                if (savedPosition == null) database.savePosition(role.id, currentX, currentY, currentZ)
                                send(output, SC_CHARACTER_LOGIN, scCharacterLogin())
                                send(output, SC_INIT_ROLE_BASE, scInitRoleBase(role, currentLevel))
                                database.ensureStarterInventory(role.id)
                                send(output, SC_INIT_ROLE_DETAIL, scInitRoleDetail(role.id))
                                // Restore the persisted fashion collection and worn flags as part of login.
                                // The client only rebuilds its activated-fashion list from the full 35502 snapshot.
                                val loginFashionState = runCatching {
                                    JSONObject(database.loadRoleData(role.id, "fashion_state") ?: "{}")
                                }.getOrDefault(JSONObject())
                                val loginActiveSuitArray = loginFashionState.optJSONArray("ActiveFashionSuit") ?: JSONArray()
                                val loginActiveSuitSns = (0 until loginActiveSuitArray.length())
                                    .map { loginActiveSuitArray.optInt(it) }.filter { it > 0 }.distinct().sorted()
                                val loginActiveDataArray = loginFashionState.optJSONArray("ActiveFashionData") ?: JSONArray()
                                val loginActiveDataSns = (0 until loginActiveDataArray.length())
                                    .map { loginActiveDataArray.optInt(it) }.filter { it > 0 }.distinct().sorted()
                                val loginWornArray = loginFashionState.optJSONArray("WornFashion") ?: JSONArray()
                                val loginWornSns = (0 until loginWornArray.length())
                                    .map { loginWornArray.optInt(it) }.filter { it > 0 }.toSet()
                                val loginFashionInfo = Proto.message {
                                    loginActiveSuitSns.forEach { int32(5, it) }
                                }
                                send(output, 35502, Proto.message {
                                    bytes(1, loginFashionInfo)
                                    loginActiveSuitSns.forEach { suitSn ->
                                        FashionSuitCatalog.suitParts(suitSn).forEach { partSn ->
                                            bytes(2, scActivatedFashion(partSn, partSn in loginWornSns))
                                        }
                                    }
                                    loginActiveDataSns.forEach { itemSn ->
                                        FashionDataCatalog.exteriorSn(itemSn)?.let { exteriorSn ->
                                            bytes(2, scActivatedFashion(exteriorSn, exteriorSn in loginWornSns))
                                        }
                                    }
                                    bool(4, true)
                                })
                                ServerLog.add(
                                    context,
                                    "登录时装恢复：roleId=${role.id} suits=${loginActiveSuitSns.joinToString(",")} " +
                                        "single=${loginActiveDataSns.joinToString(",")} worn=${loginWornSns.sorted().joinToString(",")} msgId=35502 sent=true"
                                )
                                // Log the exact persisted title state used to build field 22 of 30210.
                                val loginTitleState = runCatching {
                                    JSONObject(database.loadRoleData(role.id, "title") ?: "{}")
                                }.getOrDefault(JSONObject())
                                val loginUnlocked = loginTitleState.optJSONArray("Unlocked") ?: JSONArray()
                                val loginWear = loginTitleState.optInt("Wearing", 0)
                                val loginMagic = loginWear.takeIf { it > 0 && loginTitleState.optBoolean("Magic", false) } ?: 0
                                ServerLog.add(
                                    context,
                                    "登录称号同步：roleId=${role.id} unlocked=" +
                                        (0 until loginUnlocked.length()).joinToString(",") { loginUnlocked.optInt(it).toString() } +
                                        " wearTitleSn=$loginWear magicTitleSn=$loginMagic msgId=30210 sent=true"
                                )
                                // Equipment instances live in bag type 3. The client must receive
                                // those item IDs before the full slot map binds them in ItemMod.
                                // Restore the complete ordinary inventory before equipment bindings.
                                // Legacy C# role_bag has no quality column. Restore the authoritative
                                // conf_Item quality at login instead of sending the importer's placeholder 0.
                                val sourceItemQualities = ItemRecoveryCatalog.qualityValues(context)
                                val restoredInventory = database.listInventory(role.id)
                                restoredInventory.forEach { storedItem ->
                                    val item = storedItem.copy(
                                        quality = sourceItemQualities[storedItem.itemSn] ?: storedItem.quality
                                    )
                                    send(output, SC_ITEM_CHANGE,
                                        scItemChange(GameDatabase.InventoryChange(item, isNew = true), from = 0, roleId = role.id))
                                }
                                ServerLog.add(
                                    context,
                                    "登录背包恢复：roleId=${role.id} stacks=${restoredInventory.size} " +
                                        "items=${restoredInventory.sumOf { it.count }} " +
                                        "questRewardItems=${restoredInventory.filter { it.itemSn in setOf(310601, 310762, 310782, 310783) }.joinToString { "${it.itemSn}x${it.count}" }} " +
                                        "equipmentTestKit=${restoredInventory.filter { it.itemSn in setOf(10000001, 21030111, 22030111, 21030231, 21030251, 3000006, 3000000) }.joinToString { "${it.itemSn}#${it.itemId}x${it.count}/bag${it.bagType}" }}"
                                )
                                val equippedItems = database.listEquipment(role.id)
                                val loginBasicJob = ProfessionCatalog.basicJob(context, role.characterSn)
                                equippedItems.forEach { equipped ->
                                    val equipmentDef = EquipmentCatalog.get(context, equipped.itemSn)
                                    val levelAllowed = equipmentDef?.let { it.useLevel <= role.level } ?: false
                                    val professionAllowed = equipmentDef?.let {
                                        ProfessionCatalog.canUseEquipment(context, role.characterSn, it.profession)
                                    } ?: false
                                    val sexAllowed = equipmentDef?.let {
                                        EquipmentCatalog.canUseSex(context, role.characterSn, it.sex)
                                    } ?: false
                                    ServerLog.add(
                                        context,
                                        "登录装备限制核验：roleId=${role.id} itemId=${equipped.itemId} itemSn=${equipped.itemSn} " +
                                            "slot=${equipped.slotId} roleLevel=${role.level} requiredLevel=${equipmentDef?.useLevel ?: -1} " +
                                            "characterSn=${role.characterSn} basicJob=${loginBasicJob ?: -1} equipmentProfession=${equipmentDef?.profession ?: -1} " +
                                            "levelAllowed=$levelAllowed professionAllowed=$professionAllowed sexAllowed=$sexAllowed " +
                                            "result=${levelAllowed && professionAllowed && sexAllowed}"
                                    )
                                }
                                // Match the live put-on path: equipment DItems and the complete
                                // EquipComm must share one SCItemChange. Sending AddList-only DItems
                                // first makes the client's CheckShowEquipBagType receive a null bag.
                                if (equippedItems.isNotEmpty()) {
                                    val touchedSlots = equippedItems.map { it.slotId }.distinct()
                                    send(output, SC_ITEM_CHANGE,
                                        scEquipmentBagRefresh(role.id, touchedSlots, sourceItemQualities))
                                    ServerLog.add(
                                        context,
                                        "登录装备背包初始化：roleId=${role.id} items=${equippedItems.size} " +
                                            "slots=${touchedSlots.sorted()} embeddedEquipComm=true"
                                    )
                                }
                                // Keep the dedicated full snapshot after the combined item-change
                                // packet; this also initializes all empty slots for first-time equips.
                                send(output, SC_EQUIP_COMM, scEquipmentLoginSnapshot(role.id))
                                val magicBagItems = database.listInventory(role.id).filter {
                                    isClientMagicTreasure(it.itemSn)
                                }
                                val advertisedSlots = EquipmentPositionCatalog.allClientSlotIds(context)
                                fun compactOriginalRow(row: Map<String, Any?>?): String =
                                    row?.entries?.sortedBy { it.key }?.joinToString(prefix = "{", postfix = "}") { entry ->
                                        val value = when (val raw = entry.value) {
                                            null -> "null"
                                            is ByteArray -> "blob:${raw.size}"
                                            else -> raw.toString().take(80)
                                        }
                                        "${entry.key}=$value"
                                    } ?: "MISSING"
                                val magicConfigDetails = magicBagItems.map { item ->
                                    val def = EquipmentCatalog.get(context, item.itemSn)
                                    val originalItem = runCatching {
                                        OriginalClientConfigCatalog.item(context, item.itemSn)
                                    }.getOrNull()
                                    val originalEquipment = runCatching {
                                        OriginalClientConfigCatalog.equipment(context, item.itemSn)
                                    }.getOrNull()
                                    "${item.itemId}:${item.itemSn}(catalogPos=${def?.pos ?: -1}," +
                                        "catalogLevel=${def?.useLevel ?: -1},catalogProfession=${def?.profession ?: -1}," +
                                        "catalogSex=${def?.sex ?: -1},conf_Item=${compactOriginalRow(originalItem)}," +
                                        "conf_Equipment=${compactOriginalRow(originalEquipment)})"
                                }
                                ServerLog.add(
                                    context,
                                    "登录装备快照核验：roleId=${role.id} slot311Included=${311 in advertisedSlots} " +
                                        "slot311Type=${EquipmentPositionCatalog.equipmentType(context, 311) ?: -1} " +
                                        "slotCount=${advertisedSlots.size} magicBagItems=$magicConfigDetails"
                                )
                                // Keep each original row on its own log record so Android log truncation
                                // cannot hide the quality or equip-requirement fields being audited.
                                magicConfigDetails.forEach { detail ->
                                    ServerLog.add(context, "法宝原始配置逐件核验：roleId=${role.id} $detail")
                                }
                                // Send the fully restored equipment-aware attributes and HP after
                                // inventory/equipment initialization, so the client UI starts in sync.
                                send(output, SC_QUERY_ATTRIBUTES, scQueryAttributes(currentLevel, role.id))
                                send(output, SC_UPDATE_SCENE_OBJECT_ATTR, scUpdateSceneObjectAttr(role.id, currentLevel))
                                sendActiveAuraSnapshot(output, role.id)
                                database.getActiveAuraSnapshots(role.id, System.currentTimeMillis()).forEach { snapshot ->
                                    scheduleAuraExpiry(output, role.id, snapshot) { !client.isClosed && activeRoleId == role.id }
                                }
                                send(output, SC_UPDATE_HP, Proto.message {
                                    int64(1, role.id)
                                    int32(2, 2)
                                    float32(4, currentHp)
                                    int64(5, role.id)
                                })
                                // Match the reference login burst: EXP gets its own silent 30344,
                                // while ordinary currencies are synchronized separately.
                                send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyExpSnapshot(role.id))
                                send(output, SC_REFRESH_CURRENCY, scRefreshCurrencySnapshot(role.id))
                                // SyncFullState sends the unlocked skill snapshot after bag/currency state.
                                sendMagicSnapshots(output, roleId)
                                // The client HUD level is initialized by SCLevelup (30301); the level embedded in 60001 only initializes the scene actor.
                                send(output, SC_LEVELUP, Proto.message { int32(1, currentLevel) })
                                send(output, SC_TRIGGER_GUIDE, scTriggerGuide())
                                send(output, SC_ROLE_ENTER_SCENE, scRoleEnterScene(role, currentSceneSn, currentX, currentY, currentZ, currentHp, maxHp, currentMp, maxMp, currentXp, expForLevel(currentLevel).toFloat(), lineId = currentLineId, teamId = partyLedger.teamFor(role.id)?.id ?: 0L))
                                // 30210 already carries persisted WearTitleSn/MagicTitleSn.
                                // Do not replay 31425 during login: the client treats it as a
                                // live wear action and shows the "穿戴成功" toast again.
                                // NPCs in this scene are client-local (spawnCause=5); send the
                                // initial server-owned monster view before restoring the saved
                                // position, matching Login.cs -> SendMonsters -> 60010.
                                refreshSceneMonsters()
                                pendingLoginRestorePosition?.let { saved ->
                                    val restoreDirection = Proto.message {
                                        float32(1, 0f); float32(2, 0f); float32(3, 1f)
                                    }
                                    val restorePosition = Proto.message {
                                        float32(1, saved.first)
                                        float32(2, saved.second)
                                        float32(3, saved.third)
                                    }
                                    send(output, SC_CHANGE_POSITION, Proto.message {
                                        int64(1, role.id)
                                        bytes(2, restoreDirection)
                                        bytes(3, restorePosition)
                                    })
                                    currentX = saved.first
                                    currentY = saved.second
                                    currentZ = saved.third
                                    pendingLoginRestorePosition = null
                                    ServerLog.add(context, "登录位置恢复：roleId=${role.id} pos=($currentX,$currentY,$currentZ)")
                                }
                                publishPeerState(role.id)?.let { broadcastPeerEnter(it) }
                                database.ensureWelcomeMail(role.id, System.currentTimeMillis() / 1000L)
                                sendMailList(role.id, output)
                                sendPartyPanel(role.id)
                                // Online state is part of DTeamMember; notify existing teammates too.
                                pushPartyPanel(partyLedger.teamFor(role.id))
                            }
                        }
                        CS_REVIVE -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("复活前尚未登录角色")
                            val reviveType = (Proto.readVarintField(payload, 1) ?: 1L).toInt()
                            synchronized(stateLock) {
                                currentHp = maxHp
                                currentMp = maxMp
                                isDead.set(false)
                            }
                            send(output, SC_REVIVE, Proto.message {
                                int64(1, roleId)
                                float32(2, currentHp)
                                float32(3, currentMp)
                            })
                            // Refresh peer state immediately; town relocation below may update it again.
                            publishPeerState(roleId)
                            if (TownRevivePolicy.isTownRevive(reviveType)) {
                                // Monster AI is scene-global now. A single player's town
                                // revive must not reset aggro or attack cooldown for other observers.
                                currentSceneSn = TEST_SCENE_SN
                                currentX = 1188.5f
                                currentY = 51.3000488f
                                currentZ = 1155.0f
                                database.savePosition(roleId, currentX, currentY, currentZ)
                                // Match ZxGame/Scene.cs HandleRevive: refresh this connection's
                                // monster visibility after moving to the town spawn, then issue
                                // the authoritative 60010 teleport immediately.
                                refreshSceneMonsters()
                                publishPeerState(roleId)
                                val reviveX = currentX
                                val reviveY = currentY
                                val reviveZ = currentZ
                                val direction = Proto.message { float32(1, 0f); float32(2, 0f); float32(3, 1f) }
                                val position = Proto.message { float32(1, reviveX); float32(2, reviveY); float32(3, reviveZ) }
                                send(output, SC_CHANGE_POSITION, Proto.message {
                                    int64(1, roleId)
                                    bytes(2, direction)
                                    bytes(3, position)
                                })
                                // The source server retries after the revive animation to prevent
                                // the character controller from snapping back to its old position.
                                Thread {
                                    try {
                                        Thread.sleep(500L)
                                        send(output, SC_CHANGE_POSITION, Proto.message {
                                            int64(1, roleId)
                                            bytes(2, direction)
                                            bytes(3, position)
                                        })
                                        send(output, SC_ADJUST_POS, Proto.message {
                                            bytes(1, position)
                                            bytes(2, direction)
                                            float64(3, System.currentTimeMillis().toDouble())
                                        })
                                    } catch (_: Exception) { }
                                }.start()
                            }
                            ServerLog.add(context, "CSRevive：roleId=$roleId type=$reviveType hp=$currentHp mp=$currentMp")
                        }
                        CS_ITEM_BAG_CLEAR_UP -> {
                            activeRoleId ?: throw IllegalStateException("整理背包前尚未登录角色")
                            val bagType = (Proto.readVarintField(payload, 1) ?: 1L).toInt()
                            val pageId = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val cdTime = System.currentTimeMillis() + 5000L
                            send(output, SC_ITEM_BAG_CLEAR_UP, Proto.message {
                                int32(1, bagType)
                                int64(2, cdTime)
                                int32(3, 1)
                                int32(4, pageId)
                            })
                            ServerLog.add(context, "CSItemBagClearUp：bagType=$bagType pageId=$pageId cdTime=$cdTime")
                        }
                        CS_MAGIC_CAST -> handleCast(payload, false)
                        CS_CAST_FIRE -> handleCast(payload, true)
                        CS_CAST_INTERRUPT -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("打断技能前尚未登录角色")
                            val caster = Proto.readVarintField(payload, 1) ?: roleId
                            send(output, SC_CAST_INTERRUPTED, Proto.message {
                                int64(1, caster)
                                int32(3, 0)
                                int32(4, 0)
                            })
                        }
                        CS_PUT_ON_EQUIPMENT -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("穿戴装备前尚未登录角色")
                            val role = database.findRoleById(roleId)
                                ?: throw IllegalStateException("穿戴装备失败：角色不存在")
                            // Fields 1 (itemId) and 2 (pos) are parallel repeated fields.
                            // Never filter/deduplicate one side before pairing, or positions shift.
                            val rawItemIds = Proto.readRepeatedInt64Field(payload, 1)
                            val rawSlots = Proto.readRepeatedInt32Field(payload, 2)
                            val requestEntries = EquipmentPutOnRequest.parse(rawItemIds, rawSlots)
                            ServerLog.add(context, "装备穿戴请求：roleId=$roleId rawItemIds=$rawItemIds rawSlots=$rawSlots parsed=${requestEntries?.joinToString { "${it.itemId}:${it.requestedSlot ?: "omitted"}" } ?: "invalid"}")
                            if (requestEntries == null) {
                                ServerLog.add(context, "装备穿戴拒绝：roleId=${roleId} itemIds=${rawItemIds.size} slots=${rawSlots.size} reason=malformed_parallel_fields")
                            }
                            val itemIds = requestEntries?.map { it.itemId } ?: emptyList()
                            var changed = 0
                            val equipmentBagRemovals = mutableListOf<GameDatabase.InventoryItem>()
                            val ordinaryBagAdds = mutableListOf<GameDatabase.InventoryItem>()
                            val ordinaryBagRemovals = mutableListOf<GameDatabase.InventoryItem>()
                            requestEntries?.forEach { entry ->
                                val itemId = entry.itemId
                                val bagItem = database.listInventory(roleId).firstOrNull { it.itemId == itemId }
                                if (bagItem == null) {
                                    // Diagnose item-instance-ID vs item-SN mix-ups without changing equip semantics.
                                    val snCandidates = if (itemId in 1L..Int.MAX_VALUE.toLong()) {
                                        database.listInventory(roleId).filter { it.itemSn == itemId.toInt() }
                                    } else emptyList()
                                    val candidateSummary = snCandidates.joinToString { candidate ->
                                        "${candidate.itemSn}@ ${candidate.itemId}"
                                    }.ifEmpty { "none" }
                                    ServerLog.add(
                                        context,
                                        "装备穿戴拒绝：roleId=$roleId itemId=$itemId reason=inventory_item_not_found " +
                                            "sameValueAsItemSn=${snCandidates.isNotEmpty()} itemSnCandidates=$candidateSummary"
                                    )
                                    return@forEach
                                }
                                if (bagItem.bagType != 1 || bagItem.pageId != 0 || bagItem.count != 1) {
                                    ServerLog.add(context, "装备穿戴拒绝：roleId=$roleId itemId=$itemId itemSn=${bagItem.itemSn} bagType=${bagItem.bagType} count=${bagItem.count} reason=invalid_inventory_state")
                                    return@forEach
                                }
                                // Magic treasures use conf_MagicTreasure, not conf_Equipment.
                                // They occupy the dedicated client slot 311 (equipType 31),
                                // so do not reject them for missing ordinary equipment metadata.
                                // Prefer the verified conf_Equipment.pos == 31 marker,
                                // but also honor the source-verified magic-treasure SN list.
                                // The dedicated conf_MagicTreasure catalog is authoritative
                                // for these items even if a conf_Equipment row is present.
                                val clientEquipmentDef = EquipmentCatalog.get(context, bagItem.itemSn)
                                val isMagicWeapon = clientEquipmentDef?.pos == 31 ||
                                    isClientMagicTreasure(bagItem.itemSn)
                                val def = if (isMagicWeapon) null else clientEquipmentDef
                                if (!isMagicWeapon && def == null) {
                                    ServerLog.add(context, "装备穿戴拒绝：roleId=$roleId itemId=$itemId itemSn=${bagItem.itemSn} reason=equipment_metadata_missing catalog=equipment.tsv")
                                    return@forEach
                                }
                                if (isMagicWeapon && !EquipmentPutOnRequest.isMagicWeaponSlotCompatible(entry.requestedSlot)) {
                                    ServerLog.add(context, "法宝穿戴拒绝：roleId=$roleId itemId=$itemId itemSn=${bagItem.itemSn} requestedSlot=${entry.requestedSlot} acceptedClientEquipTypes=31,311 canonicalSlot=311 reason=magic_weapon_slot_mismatch")
                                    return@forEach
                                }
                                if (!isMagicWeapon) {
                                    val equipmentDef = def ?: return@forEach
                                    if (equipmentDef.useLevel > role.level) {
                                        ServerLog.add(context, "装备穿戴拒绝：roleId=$roleId itemId=$itemId itemSn=${bagItem.itemSn} roleLevel=${role.level} requiredLevel=${equipmentDef.useLevel} reason=level_restriction")
                                        return@forEach
                                    }
                                    if (!ProfessionCatalog.canUseEquipment(context, role.characterSn, equipmentDef.profession)) {
                                        ServerLog.add(context, "装备穿戴拒绝：roleId=$roleId itemId=$itemId itemSn=${bagItem.itemSn} characterSn=${role.characterSn} equipmentProfession=${equipmentDef.profession} reason=profession_restriction")
                                        return@forEach
                                    }
                                    if (!EquipmentCatalog.canUseSex(context, role.characterSn, equipmentDef.sex)) {
                                        ServerLog.add(context, "装备穿戴拒绝：roleId=$roleId itemId=$itemId itemSn=${bagItem.itemSn} characterSn=${role.characterSn} equipmentSex=${equipmentDef.sex} reason=sex_restriction")
                                        return@forEach
                                    }
                                }
                                val requestedSlot = entry.requestedSlot ?: 0
                                val slotId = if (isMagicWeapon) {
                                    311
                                } else {
                                    val equipmentDef = def ?: return@forEach
                                    // Ordinary equipment resolves its configured type through conf_EquipmentPos.
                                    if (requestedSlot > 0) {
                                        val mappedType = EquipmentPositionCatalog.equipmentType(context, requestedSlot)
                                        if (mappedType == null || mappedType != equipmentDef.pos) {
                                            ServerLog.add(context, "装备穿戴拒绝：roleId=$roleId itemId=$itemId itemSn=${bagItem.itemSn} configuredType=${equipmentDef.pos} requestedSlot=$requestedSlot mappedType=$mappedType reason=slot_type_mismatch")
                                            return@forEach
                                        }
                                        requestedSlot
                                    } else {
                                        EquipmentPositionCatalog.clientSlotForType(context, equipmentDef.pos) ?: run {
                                            ServerLog.add(context, "装备穿戴拒绝：roleId=$roleId itemId=$itemId itemSn=${bagItem.itemSn} configuredType=${equipmentDef.pos} reason=slot_required_or_mapping_missing")
                                            return@forEach
                                        }
                                    }
                                }
                                val before = database.listEquipment(roleId).firstOrNull { it.slotId == slotId }
                                val after = database.equipInventoryItem(roleId, itemId, bagItem.itemSn, slotId)
                                if (after == null) {
                                    ServerLog.add(context, "装备穿戴失败：roleId=$roleId itemId=$itemId itemSn=${bagItem.itemSn} slot=$slotId reason=database_equip_failed")
                                    return@forEach
                                }
                                // Queue all bag transitions for one SC_ITEM_CHANGE. The client
                                // resolves BagType=3 through EquipComm while handling this message;
                                // a standalone AddList(BagType=3) reaches CheckShowEquipBagType
                                // before the equipment bag has been initialized and throws NRE.
                                ordinaryBagRemovals += bagItem.copy(count = 0)
                                if (before != null) {
                                    equipmentBagRemovals += GameDatabase.InventoryItem(
                                        before.itemId, before.itemSn, 1, 3, 0, before.quality
                                    )
                                    database.listInventory(roleId).firstOrNull { it.itemId == before.itemId }
                                        ?.let { ordinaryBagAdds += it }
                                }
                                changed++
                                ServerLog.add(
                                    context,
                                    "${if (isMagicWeapon) "法宝" else "通用装备"}穿戴链路核验：roleId=$roleId itemId=$itemId itemSn=${bagItem.itemSn} slot=$slotId " +
                                        "configuredType=${def?.pos ?: 31} useLevel=${def?.useLevel ?: 0} profession=${def?.profession ?: 0} sex=${def?.sex ?: 0} " +
                                        "roleLevel=${role.level} characterSn=${role.characterSn} basicJob=${ProfessionCatalog.basicJob(context, role.characterSn) ?: -1} " +
                                        "itemChangeOut=1 itemChangeEquipBagIn=1 scItemChangeEquipComm=1 sc37401=1 sc37421=1 stateBits=2 slotSettingType=0"
                                )
                                ServerLog.add(context, "穿戴装备：roleId=$roleId itemId=$itemId itemSn=${bagItem.itemSn} slot=$slotId equipped=${after.size}")
                            }
                            if (changed > 0) {
                                val equippedNow = database.listEquipment(roleId)
                                val touched = itemIds.mapNotNull { id ->
                                    equippedNow.firstOrNull { it.itemId == id }?.slotId
                                }
                                // Keep ordinary-bag removals, equipment-bag removals/additions,
                                // and EquipComm in one message so the client never processes an
                                // isolated BagType=3 AddList before its equipment bag exists.
                                send(output, SC_ITEM_CHANGE, scEquipmentBagRefresh(
                                    roleId, touched,
                                    addedItems = ordinaryBagAdds,
                                    removedItems = ordinaryBagRemovals + equipmentBagRemovals
                                ))
                                send(output, SC_PUT_ON_OR_TAKE_OFF_EQUIPMENT, scEquipmentSnapshot(roleId, touched))
                                send(output, SC_EQUIP_COMM, scEquipmentLoginSnapshot(roleId, touched))
                                // Equipment changes alter the intrinsic treasure skill dictionary; refresh it immediately.
                                sendMagicSnapshots(output, roleId)
                                ServerLog.add(context, "穿戴后技能字典刷新：roleId=$roleId")
                                synchronized(stateLock) {
                                    maxHp = roleMaxHp(currentLevel, roleId)
                                    maxMp = roleMaxMp(currentLevel, roleId)
                                    currentHp = minOf(currentHp, maxHp)
                                    currentMp = minOf(currentMp, maxMp)
                                }
                                send(output, SC_QUERY_ATTRIBUTES, scQueryAttributes(currentLevel, roleId))
                                send(output, SC_UPDATE_SCENE_OBJECT_ATTR, scUpdateSceneObjectAttr(roleId, currentLevel))
                                send(output, SC_UPDATE_HP, Proto.message {
                                    int64(1, roleId); int32(2, 2); float32(4, currentHp); int64(5, roleId)
                                })
                                send(output, SC_SCENE_ROLE_UPDATE, scSceneRoleUpdate(roleId))
                                logEquipmentModelState(roleId, currentSceneSn, "穿戴")
                                broadcastEquipmentModel(roleId, currentSceneSn)
                            } else {
                                ServerLog.add(context, "CSPutOnEquipment：没有装备成功 roleId=$roleId itemIds=$itemIds")
                            }
                        }
                        CS_TAKE_OFF_EQUIPMENT -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("脱下装备前尚未登录角色")
                            val rawSlots = Proto.readRepeatedInt32Field(payload, 1)
                            val slots = EquipmentTakeOffRequest.parse(rawSlots)
                            if (slots == null) {
                                ServerLog.add(context, "CSTakeOffEquipment：拒绝非法槽位列表 count=${rawSlots.size} reason=malformed_slot_list")
                            } else {
                                val before = database.listEquipment(roleId).filter { it.slotId in slots }
                                val equipment = database.unequipSlots(roleId, slots)
                                if (equipment != null) {
                                    // Keep the bagType=3 deletion and EquipComm in the SAME
                                    // SC_ITEM_CHANGE. If this is the last equipped item, an empty
                                    // UpdateList omits field 2 entirely; the client then skips its
                                    // equipment-slot rebuild and keeps the old clickable treasure.
                                    val removedEquipmentBagItems = before.map { oldItem ->
                                        GameDatabase.InventoryItem(
                                            oldItem.itemId, oldItem.itemSn, 1, 3, 0, oldItem.quality
                                        )
                                    }
                                    val inventory = database.listInventory(roleId).associateBy { it.itemId }
                                    before.forEach { oldItem ->
                                        val returned = inventory[oldItem.itemId]
                                        if (returned != null) {
                                            val change = GameDatabase.InventoryChange(returned, isNew = true)
                                            send(output, SC_ITEM_CHANGE, scItemChange(change, from = 0, roleId = roleId))
                                        }
                                    }
                                    // Match the live put-on path: the client refreshes its equipment
                                    // slots in OnSCItemChange only when the equipment-bag list and
                                    // EquipComm snapshot arrive together. Separate delete/add packets
                                    // followed by 37401/37421 update server state but can leave the
                                    // currently open equipment UI showing the stale icon.
                                    send(output, SC_ITEM_CHANGE, scEquipmentBagRefresh(
                                        roleId, slots, removedItems = removedEquipmentBagItems
                                    ))
                                    send(output, SC_PUT_ON_OR_TAKE_OFF_EQUIPMENT, scEquipmentSnapshot(roleId, slots))
                                    send(output, SC_EQUIP_COMM, scEquipmentLoginSnapshot(roleId, slots))
                                    // Removing a treasure must also remove its intrinsic skill from the client dictionary.
                                    sendMagicSnapshots(output, roleId)
                                    ServerLog.add(context, "脱下后技能字典刷新：roleId=$roleId")
                                    synchronized(stateLock) {
                                        maxHp = roleMaxHp(currentLevel, roleId)
                                        maxMp = roleMaxMp(currentLevel, roleId)
                                        currentHp = minOf(currentHp, maxHp)
                                        currentMp = minOf(currentMp, maxMp)
                                    }
                                    send(output, SC_QUERY_ATTRIBUTES, scQueryAttributes(currentLevel, roleId))
                                    send(output, SC_UPDATE_SCENE_OBJECT_ATTR, scUpdateSceneObjectAttr(roleId, currentLevel))
                                    send(output, SC_UPDATE_HP, Proto.message {
                                        int64(1, roleId); int32(2, 2); float32(4, currentHp); int64(5, roleId)
                                    })
                                    send(output, SC_SCENE_ROLE_UPDATE, scSceneRoleUpdate(roleId))
                                    logEquipmentModelState(roleId, currentSceneSn, "脱下")
                                    broadcastEquipmentModel(roleId, currentSceneSn)
                                    ServerLog.add(context, "CSTakeOffEquipment：roleId=$roleId slots=$slots returned=${before.size} remaining=${equipment.size}")
                                } else {
                                    ServerLog.add(context, "CSTakeOffEquipment：数据库操作失败 roleId=$roleId slots=$slots")
                                }
                            }
                        }
                        CS_EQUIPMENT_COMPOSE_GEM -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("合成宝石前尚未登录角色")
                            val itemIds = Proto.readRepeatedInt64Field(payload, 1)
                            val validInput = itemIds.size == 4 && itemIds.all { it > 0L }
                            // Source EquipRandom.cs confirms no authoritative upgrade target:
                            // conf_ItemCompose contains no gem recipes and conf_EquipmentRockN self-loops.
                            // Match source fallback: do not consume items and return {rockSn=0, bind=false}.
                            send(output, 37416, Proto.message { int32(1, 0); bool(2, false) })
                            ServerLog.add(context, "宝石合成兜底：roleId=$roleId itemCount=${itemIds.size} validInput=$validInput result=unavailable")
                        }
                        CS_EQUIPMENT_COMPOSE_GEM_AUTO -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("一键合成宝石前尚未登录角色")
                            val qualities = Proto.readRepeatedInt32Field(payload, 1)
                            // No source-defined target gem exists; return an empty DAward list as EquipRandom.cs does.
                            send(output, 37423, ByteArray(0))
                            ServerLog.add(context, "宝石一键合成兜底：roleId=$roleId requestedQualities=${qualities.size} result=empty-award")
                        }
                        CS_EQUIPMENT_RANDOM_SCHEME -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("切换装备方案前尚未登录角色")
                            send(output, 37425, scEquipmentSnapshot(roleId, emptyList()))
                            ServerLog.add(context, "切换装备方案数据：roleId=" + roleId)
                        }
                        CS_EQUIPMENT_RANDOM_QUERY -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询随机属性前尚未登录角色")
                            val ledger = database.loadEquipmentRandomAttr(roleId)
                            val root = if (ledger.isNullOrBlank()) JSONObject() else JSONObject(ledger)
                            val itemId = root.optLong("CurrentItemId", 0L)
                            // Legacy entries use the wrong wire schema; never send them to the client.
                            send(output, 37427, Proto.message { int64(1, itemId) })
                            ServerLog.add(context, "查询装备随机属性：roleId=" + roleId + " itemId=" + itemId + " count=0 legacyWireDisabled=true")
                        }
                        CS_EQUIPMENT_RANDOM_INIT -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("初始化随机属性前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val ok = false // Disabled until source-exact weighted generation and client wire format exist.
                            if (ok) {
                                synchronized(stateLock) {
                                    maxHp = roleMaxHp(currentLevel, roleId)
                                    maxMp = roleMaxMp(currentLevel, roleId)
                                    currentHp = minOf(currentHp, maxHp)
                                    currentMp = minOf(currentMp, maxMp)
                                }
                                send(output, SC_QUERY_ATTRIBUTES, scQueryAttributes(currentLevel, roleId))
                                send(output, SC_UPDATE_SCENE_OBJECT_ATTR, scUpdateSceneObjectAttr(roleId, currentLevel))
                                send(output, SC_UPDATE_HP, Proto.message {
                                    int64(1, roleId); int32(2, 2); float32(4, currentHp); int64(5, roleId)
                                })
                            }
                            ServerLog.add(context, "初始化装备随机属性：roleId=" + roleId + " itemId=" + itemId + " success=" + ok)
                        }
                        CS_EQUIPMENT_RANDOM_REROLL -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("重铸随机属性前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val equipped = database.listEquipment(roleId).firstOrNull { it.itemId == itemId }
                            val ledger = database.loadEquipmentRandomAttr(roleId)
                            val root = if (ledger.isNullOrBlank()) JSONObject() else JSONObject(ledger)
                            val entry = root.optJSONObject("Items")?.optJSONObject(itemId.toString())
                            val rolls = entry?.optInt("Rolls", 0) ?: 0
                            val pool = equipped?.let { EquipmentRandomCatalog.pool(it.slotId, rolls % 5 + 1) }
                            val cost = EquipmentRandomCatalog.resetCost()
                            val beforeInventory = if (cost != null) database.listInventory(roleId).filter { it.itemSn == cost.materialSn } else emptyList()
                            // Fail closed: no material or currency is charged for unsupported wire generation.
                            val success = false
                            val responseLedger = if (success) database.loadEquipmentRandomAttr(roleId) else null
                            val responseRoot = if (responseLedger.isNullOrBlank()) JSONObject() else JSONObject(responseLedger)
                            val responseEntry = responseRoot.optJSONObject("Items")?.optJSONObject(itemId.toString())
                            val responseKeys = responseEntry?.optJSONArray("Keys") ?: org.json.JSONArray()
                            val responseValues = responseEntry?.optJSONArray("Pending") ?: org.json.JSONArray()
                            send(output, 37430, Proto.message {
                                int64(1, itemId)
                                int32(2, if (success) 0 else 1)
                                if (success) {
                                    for (i in 0 until minOf(responseKeys.length(), responseValues.length())) {
                                        bytes(3, Proto.message {
                                            int32(1, responseKeys.optInt(i))
                                            int32(2, responseValues.optInt(i))
                                        })
                                    }
                                }
                            })
                            if (success && cost != null) {
                                val afterById = database.listInventory(roleId).associateBy { it.itemId }
                                beforeInventory.forEach { old ->
                                    val after = afterById[old.itemId]
                                    if (after == null || after.count != old.count) {
                                        val updated = after ?: old.copy(count = 0)
                                        send(output, SC_ITEM_CHANGE, scItemChange(
                                            GameDatabase.InventoryChange(updated, isNew = false, isDeleted = after == null), from = 1
                                        , roleId = roleId))
                                    }
                                }
                                send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(1103, database.getCurrency(roleId, 1103)))
                            }
                            ServerLog.add(context, "装备随机属性重铸：roleId=" + roleId + " itemId=" + itemId + " rolls=" + rolls + " success=" + success)
                        }
                        CS_EQUIPMENT_RANDOM_CONFIRM -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("确认随机属性前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val save = (Proto.readVarintField(payload, 2) ?: 0L) != 0L
                            val success = if (save) false else database.confirmEquipmentRandomAttr(roleId, itemId, false)
                            send(output, 37432, Proto.message {
                                int64(1, itemId)
                                int32(2, if (success) 0 else 1)
                            })
                            if (success && save) {
                                synchronized(stateLock) {
                                    maxHp = roleMaxHp(currentLevel, roleId)
                                    maxMp = roleMaxMp(currentLevel, roleId)
                                    currentHp = minOf(currentHp, maxHp)
                                    currentMp = minOf(currentMp, maxMp)
                                }
                                send(output, SC_QUERY_ATTRIBUTES, scQueryAttributes(currentLevel, roleId))
                                send(output, SC_UPDATE_SCENE_OBJECT_ATTR, scUpdateSceneObjectAttr(roleId, currentLevel))
                                send(output, SC_UPDATE_HP, Proto.message {
                                    int64(1, roleId); int32(2, 2); float32(4, currentHp); int64(5, roleId)
                                })
                            }
                            ServerLog.add(context, "确认装备随机属性：roleId=" + roleId + " itemId=" + itemId + " save=" + save + " success=" + success)
                        }
                        35501 -> {
                            val roleId=activeRoleId ?: throw IllegalStateException("查询时装信息前尚未登录角色")
                            val state=runCatching { JSONObject(database.loadRoleData(roleId,"fashion_state") ?: "{}") }.getOrDefault(JSONObject())
                            val active=state.optJSONArray("ActiveFashionSuit") ?: JSONArray()
                            val activeSns=(0 until active.length()).map { active.optInt(it) }.filter { it>0 }.distinct().sorted()
                            val activeData=state.optJSONArray("ActiveFashionData") ?: JSONArray()
                            val activeDataSns=(0 until activeData.length()).map { activeData.optInt(it) }.filter { it>0 }.distinct().sorted()
                            val wornArray=state.optJSONArray("WornFashion") ?: JSONArray()
                            val wornSns=(0 until wornArray.length()).map { wornArray.optInt(it) }.filter { it>0 }.toSet()
                            val info=Proto.message { activeSns.forEach { int32(5,it) } }
                            send(output,35502,Proto.message {
                                bytes(1,info)
                                activeSns.forEach { suitSn -> FashionSuitCatalog.suitParts(suitSn).forEach { partSn -> bytes(2,scActivatedFashion(partSn,partSn in wornSns)) } }
                                activeDataSns.forEach { itemSn -> FashionDataCatalog.exteriorSn(itemSn)?.let { exteriorSn -> bytes(2,scActivatedFashion(exteriorSn,exteriorSn in wornSns)) } }
                                bool(4,true)
                            })
                            ServerLog.add(context,"查询时装信息：roleId=$roleId suits=${activeSns.joinToString(",")} single=${activeDataSns.joinToString(",")} worn=${wornSns.sorted().joinToString(",")} dataCount=${activeSns.sumOf { FashionSuitCatalog.suitParts(it).size } + activeDataSns.count { FashionDataCatalog.exteriorSn(it)!=null }} msgId=35502 sent=true")
                        }
                        35504 -> {
                            val roleId=activeRoleId ?: throw IllegalStateException("穿戴时装前尚未登录角色")
                            val fields=ProtoWireRuntime.decode(payload)
                            val requested=ProtoWireRuntime.repeatedInt32(fields,1).filter { it>0 }.distinct()
                            val isWear=Proto.readVarintField(payload,2)?.let { it!=0L } ?: false
                            val state=runCatching { JSONObject(database.loadRoleData(roleId,"fashion_state") ?: "{}") }.getOrDefault(JSONObject())
                            val activeSuits=state.optJSONArray("ActiveFashionSuit") ?: JSONArray()
                            val activeSuitSns=(0 until activeSuits.length()).map { activeSuits.optInt(it) }.filter { it>0 }
                            val activeData=state.optJSONArray("ActiveFashionData") ?: JSONArray()
                            val activeDataSns=(0 until activeData.length()).map { activeData.optInt(it) }.filter { it>0 }
                            val unlocked=activeDataSns.mapNotNull { FashionDataCatalog.exteriorSn(it) }.toMutableSet()
                            activeSuitSns.forEach { suitSn -> unlocked.addAll(FashionSuitCatalog.suitParts(suitSn)) }
                            // The original client has two request shapes:
                            // single-fashion rows send ConfFashionData.sn (the exterior SN),
                            // while RoleModule.OnClickEquip sends ConfFashionSuit.sn.
                            // A suit SN is NOT one of its exterior part SNs, so expand it
                            // before checking unlock state and persisting worn parts.
                            val wornArray=state.optJSONArray("WornFashion") ?: JSONArray()
                            val worn=(0 until wornArray.length()).map { wornArray.optInt(it) }.filter { it>0 }.toMutableSet()
                            // The original suit button checks IsHasWare(suitSN), but the
                            // client's curEquipListSn contains the suit's exterior part SNs.
                            // Therefore a worn suit is still reported as not worn and the
                            // client sends isWear=true on every click. Interpret a suit request
                            // as a toggle using its complete persisted part set; single-fashion
                            // requests continue to honor the explicit isWear flag.
                            val suitRequests=requested.mapNotNull { requestSn ->
                                FashionSuitCatalog.suitParts(requestSn).takeIf { it.isNotEmpty() }
                            }
                            val singleRequests=requested.filter { FashionSuitCatalog.suitParts(it).isEmpty() }
                            val suitPartsRequested=suitRequests.flatten().distinct()
                            val suitEffectiveWear=suitPartsRequested.isNotEmpty() &&
                                !suitPartsRequested.all { it in worn }
                            val expandedRequested=(suitPartsRequested + singleRequests).distinct()
                            val valid=expandedRequested.filter { it in unlocked }
                            val validSuitParts=valid.filter { it in suitPartsRequested }
                            val validSingles=valid.filter { it !in suitPartsRequested }
                            if(validSuitParts.isNotEmpty()) {
                                if(suitEffectiveWear) worn.addAll(validSuitParts) else worn.removeAll(validSuitParts.toSet())
                            }
                            if(validSingles.isNotEmpty()) {
                                if(isWear) worn.addAll(validSingles) else worn.removeAll(validSingles.toSet())
                            }
                            val sortedWorn=worn.sorted()
                            state.put("WornFashion",JSONArray(sortedWorn))
                            val saved=valid.isNotEmpty() && database.saveRoleData(roleId,"fashion_state",state.toString())
                            // Never tell the client that a wear change succeeded until the
                            // exact persisted state can be read back from role_data.
                            val persistedState=if(saved) runCatching {
                                JSONObject(database.loadRoleData(roleId,"fashion_state") ?: "{}")
                            }.getOrNull() else null
                            val persistedArray=persistedState?.optJSONArray("WornFashion") ?: JSONArray()
                            val persistedWorn=(0 until persistedArray.length())
                                .map { persistedArray.optInt(it) }.filter { it>0 }.toSet()
                            val verified=saved && persistedState!=null && persistedWorn==sortedWorn.toSet()
                            if(verified) {
                                val info=Proto.message { activeSuitSns.distinct().forEach { int32(5,it) } }
                                send(output,35503,Proto.message {
                                    bytes(1,info)
                                    valid.forEach { fashionSn -> bytes(2,scActivatedFashion(fashionSn,fashionSn in persistedWorn)) }
                                    int32(4,5)
                                })
                                // Update the local avatar immediately and broadcast its DHumanModel.ExteriorsList
                                // to other players in the same scene, matching the original ActorMgr path.
                                send(output, SC_SCENE_ROLE_UPDATE, scSceneRoleUpdate(roleId))
                                broadcastEquipmentModel(roleId, currentSceneSn)
                            }
                            ServerLog.add(
                                context,
                                "时装穿戴：roleId=$roleId requested=$requested expanded=$expandedRequested " +
                                    "valid=$valid rejected=${expandedRequested.filter { it !in unlocked }} wear=$isWear " +
                                    "saved=$saved verified=$verified persisted=$persistedWorn requestedState=$sortedWorn"
                            )
                        }
                        35524 -> {
                            val roleId=activeRoleId ?: throw IllegalStateException("激活时装前尚未登录角色")
                            val fashionSn=(Proto.readVarintField(payload,1) ?: 0L).toInt()
                            val activeItemSn=(Proto.readVarintField(payload,3) ?: 0L).toInt()
                            val singleEntry=FashionDataCatalog.entry(fashionSn)
                            val singleCost=singleEntry?.selectedCost(activeItemSn)
                            val singleResult=if(singleCost!=null) database.activateFashionData(roleId,fashionSn,singleCost) else null
                            val suitCost=if(singleEntry==null) FashionSuitCatalog.selectedCost(fashionSn,activeItemSn) else null
                            val suitResult=if(suitCost!=null) database.activateFashion(roleId,fashionSn,suitCost) else null
                            val success=singleResult!=null || suitResult!=null
                            if(success) {
                                singleResult?.inventoryChanges?.forEach { send(output,SC_ITEM_CHANGE,scItemChange(it,from=1, roleId = roleId)) }
                                suitResult?.inventoryChanges?.forEach { send(output,SC_ITEM_CHANGE,scItemChange(it,from=1, roleId = roleId)) }

                                // Activation changes the fashion collection, not just a wear slot.
                                // The client refreshes its fashion list from 35502; 35503 only
                                // updates incremental fashion data and does not invoke RefreshFationList.
                                val state=runCatching {
                                    JSONObject(database.loadRoleData(roleId,"fashion_state") ?: "{}")
                                }.getOrDefault(JSONObject())
                                val activeSuitArray=state.optJSONArray("ActiveFashionSuit") ?: JSONArray()
                                val activeSuitSns=(0 until activeSuitArray.length())
                                    .map { activeSuitArray.optInt(it) }.filter { it>0 }.distinct().sorted()
                                val activeDataArray=state.optJSONArray("ActiveFashionData") ?: JSONArray()
                                val activeDataSns=(0 until activeDataArray.length())
                                    .map { activeDataArray.optInt(it) }.filter { it>0 }.distinct().sorted()
                                val wornArray=state.optJSONArray("WornFashion") ?: JSONArray()
                                val wornSns=(0 until wornArray.length())
                                    .map { wornArray.optInt(it) }.filter { it>0 }.toSet()
                                val fashionInfo=Proto.message {
                                    activeSuitSns.forEach { int32(5,it) }
                                }
                                val snapshotDataCount=activeSuitSns.sumOf { FashionSuitCatalog.suitParts(it).size } +
                                    activeDataSns.count { FashionDataCatalog.exteriorSn(it)!=null }
                                val snapshotPayload=Proto.message {
                                    bytes(1,fashionInfo)
                                    activeSuitSns.forEach { suitSn ->
                                        FashionSuitCatalog.suitParts(suitSn).forEach { partSn ->
                                            bytes(2,scActivatedFashion(partSn,partSn in wornSns))
                                        }
                                    }
                                    activeDataSns.forEach { itemSn ->
                                        FashionDataCatalog.exteriorSn(itemSn)?.let { exteriorSn ->
                                            bytes(2,scActivatedFashion(exteriorSn,exteriorSn in wornSns))
                                        }
                                    }
                                    bool(4,true)
                                }
                                send(output,35502,snapshotPayload)
                                ServerLog.add(
                                    context,
                                    "激活后时装快照：roleId=$roleId trigger=$fashionSn activeSingle=${activeDataSns.joinToString(",")} " +
                                        "activeSuits=${activeSuitSns.joinToString(",")} worn=${wornSns.sorted().joinToString(",")} " +
                                        "dataCount=$snapshotDataCount payloadBytes=${snapshotPayload.size} msgId=35502 sent=true"
                                )
                            }
                            ServerLog.add(
                                context,
                                "激活时装：roleId=$roleId fashion=$fashionSn material=$activeItemSn " +
                                    "kind=${if(singleEntry!=null) "single" else "suit"} success=$success " +
                                    "sync=${if(success) "35502" else "none"}"
                            )
                        }
                        35520 -> {
                            val roleId=activeRoleId ?: throw IllegalStateException("时装宝石镶嵌前尚未登录角色")
                            val fashionSn=(Proto.readVarintField(payload,1) ?: 0L).toInt()
                            val gemSn=(Proto.readVarintField(payload,2) ?: 0L).toInt()
                            // Source reads luckSn but does not use it.
                            val material=FashionEnhanceCatalog.resolve(context,fashionSn)
                            val validGem=EquipmentElementCatalog.resolve(gemSn)!=null
                            val result=if(material!=null && validGem) database.inlayFashionGem(roleId,fashionSn,gemSn,material.itemSn,material.count) else null
                            result?.inventoryChanges?.forEach { send(output,SC_ITEM_CHANGE,scItemChange(it,from=1, roleId = roleId)) }
                            val state=result ?: fashionGemSnapshot(roleId,fashionSn)
                            send(output,35521,Proto.message { bool(1,result!=null); bytes(2,scSingleFashion(fashionSn,state.gems,state.enhanceLevel)) })
                            ServerLog.add(context,"时装宝石镶嵌：roleId=$roleId fashion=$fashionSn gem=$gemSn success="+(result!=null))
                        }
                        35522 -> {
                            val roleId=activeRoleId ?: throw IllegalStateException("时装宝石拆卸前尚未登录角色")
                            val fashionSn=(Proto.readVarintField(payload,1) ?: 0L).toInt()
                            val slotIndex=(Proto.readVarintField(payload,2) ?: -1L).toInt()
                            val useItemSn=(Proto.readVarintField(payload,3) ?: 0L).toInt()
                            val result=database.dumpFashionGem(roleId,fashionSn,slotIndex,useItemSn)
                            result?.inventoryChanges?.forEach { send(output,SC_ITEM_CHANGE,scItemChange(it,from=1, roleId = roleId)) }
                            val state=result ?: fashionGemSnapshot(roleId,fashionSn)
                            send(output,35523,Proto.message { bytes(1,scSingleFashion(fashionSn,state.gems,state.enhanceLevel)) })
                            ServerLog.add(context,"时装宝石拆卸：roleId=$roleId fashion=$fashionSn slot=$slotIndex success="+(result!=null))
                        }

                        CS_EQUIPMENT_INLAY -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("装备宝石镶嵌前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val gemSn = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val equipment = database.listEquipment(roleId).firstOrNull { it.itemId == itemId }
                            val position = equipment?.slotId ?: 0
                            val grow = runCatching { JSONObject(database.loadRoleData(roleId, "equip_grow") ?: "{}") }.getOrNull()
                            val slots = grow?.optJSONObject("Slots") ?: grow?.optJSONObject("slots")
                            val entry = slots?.optJSONObject(position.toString())
                            val gems = entry?.optJSONArray("Gems") ?: entry?.optJSONArray("gems")
                            val nextLevel = (gems?.length() ?: 0) + 1
                            val config = if (equipment != null) {
                                EquipmentSlotCatalog.find(context, position, nextLevel)
                                    ?: EquipmentSlotCatalog.find(context, 0, nextLevel)
                            } else null
                            val result = if (config != null) database.inlayEquipmentGem(
                                roleId, itemId, position, gemSn, config,
                                kotlin.random.Random.Default.nextInt(10000) < maxOf(1, config.successRate)
                            ) else null
                            result?.inventoryChanges?.forEach { change ->
                                send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
                            }
                            if (result != null) send(output, SC_REFRESH_CURRENCY,
                                scRefreshCurrencyUpdate(result.currencyKey, result.currencyBalance))
                            send(output, 37412, Proto.message { bool(1, result?.success == true) })
                            ServerLog.add(context, "装备宝石镶嵌：roleId=$roleId itemId=$itemId gem=$gemSn position=$position success=" + (result?.success == true))
                        }
                        CS_EQUIPMENT_GEM_REMOVE -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("装备宝石拆卸前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val gemIndex = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val removalItemSn = (Proto.readVarintField(payload, 3) ?: 0L).toInt()
                            val equipment = database.listEquipment(roleId).firstOrNull { it.itemId == itemId }
                            val position = equipment?.slotId ?: 0
                            val removalCount = EquipmentSlotCatalog.removalCount(context, removalItemSn)
                            val grow = runCatching { JSONObject(database.loadRoleData(roleId, "equip_grow") ?: "{}") }.getOrNull()
                            val slots = grow?.optJSONObject("Slots") ?: grow?.optJSONObject("slots")
                            val entry = slots?.optJSONObject(position.toString())
                            val gems = entry?.optJSONArray("Gems") ?: entry?.optJSONArray("gems")
                            val gemSn = gems?.optInt(gemIndex, 0) ?: 0
                            val overlap = if (gemSn > 0) ItemRecoveryCatalog.overlapOrNull(context, gemSn) else null
                            val quality = if (gemSn > 0) ItemRecoveryCatalog.qualityValues(context)[gemSn] ?: 0 else 0
                            val result = if (equipment != null && removalCount != null && overlap != null) {
                                database.removeEquipmentGem(roleId, itemId, position, gemIndex,
                                    removalItemSn, removalCount, overlap, quality)
                            } else null
                            result?.inventoryChanges?.forEach { change ->
                                send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
                            }
                            send(output, 37414, ByteArray(0))
                            ServerLog.add(context, "装备宝石拆卸：roleId=$roleId itemId=$itemId slot=$gemIndex tool=$removalItemSn success=" + (result != null))
                        }
                        37417 -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("元素附加前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val elementSn = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val cost = EquipmentElementCatalog.resolve(elementSn)
                            val result = if (cost != null) database.appendEquipmentElement(
                                roleId, itemId, elementSn, cost.materialSn, cost.materialCount,
                                cost.currencyKey, cost.copper, cost.successRate,
                                cost.successRate <= 0 || kotlin.random.Random.Default.nextInt(10000) < cost.successRate
                            ) else null
                            result?.inventoryChanges?.forEach { change ->
                                send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
                            }
                            if (result != null) send(output, SC_REFRESH_CURRENCY,
                                scRefreshCurrencyUpdate(result.currencyKey, result.currencyBalance))
                            send(output, 37418, Proto.message { bool(1, result?.success == true) })
                            ServerLog.add(context, "装备元素附加：roleId=$roleId itemId=$itemId element=$elementSn attempted=" + (result?.attempted == true) + " success=" + (result?.success == true))
                        }
                        37419 -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("元素摘除前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val elementSn = database.loadRoleData(roleId, "fashion_gem")?.let {
                                JSONObject(it).optJSONObject("Elements")?.optInt(itemId.toString(), 0)
                            } ?: 0
                            val cost = EquipmentElementCatalog.resolve(elementSn)
                            val result = if (cost != null) database.removeEquipmentElement(
                                roleId, itemId, cost.currencyKey, cost.removeCost
                            ) else null
                            if (result != null) send(output, SC_REFRESH_CURRENCY,
                                scRefreshCurrencyUpdate(result.currencyKey, result.currencyBalance))
                            send(output, 37420, ByteArray(0))
                            ServerLog.add(context, "装备元素摘除：roleId=$roleId itemId=$itemId success=" + (result != null))
                        }
                        CS_EQUIPMENT_INHERIT -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("装备继承前尚未登录角色")
                            val destinationItemId = Proto.readVarintField(payload, 1) ?: 0L
                            val sourceItemId = Proto.readVarintField(payload, 2) ?: 0L
                            val element = (Proto.readVarintField(payload, 3) ?: 0L) != 0L
                            val equipment = database.listEquipment(roleId)
                            val destination = equipment.firstOrNull { it.itemId == destinationItemId }
                            val source = equipment.firstOrNull { it.itemId == sourceItemId }
                            val growState = database.loadRoleData(roleId, "equip_grow")
                            val sourceRefine = if (source != null) {
                                EquipmentRefineHistory.refineLevel(growState, source.slotId)
                                    .takeIf { it > 0 } ?: source.refineLevel
                            } else 0
                            val cost = EquipmentInheritanceCatalog.resolve(sourceRefine)
                            val beforeMaterials = if (cost != null) database.listInventory(roleId)
                                .filter { it.itemSn == cost.materialSn && it.bagType == 1 && it.pageId == 0 } else emptyList()
                            val result = if (destination != null && source != null &&
                                destinationItemId != sourceItemId && sourceRefine >= EquipmentInheritanceCatalog.minimumRefineLevel &&
                                cost != null) {
                                database.inheritEquipmentGrowth(
                                    roleId, destinationItemId, sourceItemId,
                                    cost.materialSn, cost.materialCount, cost.copper
                                )
                            } else null
                            if (result != null) {
                                val afterById = database.listInventory(roleId).associateBy { it.itemId }
                                beforeMaterials.forEach { old ->
                                    val after = afterById[old.itemId]
                                    if (after == null || after.count != old.count) {
                                        val updated = after ?: old.copy(count = 0)
                                        send(output, SC_ITEM_CHANGE, scItemChange(
                                            GameDatabase.InventoryChange(updated, isNew = false, isDeleted = after == null), from = 1
                                        , roleId = roleId))
                                    }
                                }
                                send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(1103, result.copperBalance))
                                send(output, SC_PUT_ON_OR_TAKE_OFF_EQUIPMENT, scEquipmentSnapshot(roleId, listOf(result.destinationPosition)))
                            }
                            // The source handler does not yet have an element-level ledger; element=true
                            // is accepted but does not charge or fabricate an element transfer.
                            send(output, 37434, ByteArray(0))
                            ServerLog.add(context,
                                "装备继承：roleId=" + roleId + " destination=" + destinationItemId +
                                    " source=" + sourceItemId + " element=" + element +
                                    " sourceRefine=" + sourceRefine + " success=" + (result != null))
                        }
                        CS_EQUIPMENT_INLAY -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("镶嵌宝石前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val gemSn = Proto.readVarintField(payload, 2)?.toInt() ?: 0
                            // C# reads luckSn (field 3) but current handler does not consume it.
                            val luckSn = Proto.readVarintField(payload, 3)?.toInt() ?: 0
                            val equipped = database.listEquipment(roleId).firstOrNull { it.itemId == itemId }
                            val bagItem = if (equipped == null) database.listInventory(roleId).firstOrNull {
                                it.itemId == itemId && it.count == 1
                            } else null
                            val itemSn = equipped?.itemSn ?: bagItem?.itemSn ?: 0
                            val equipment = EquipmentCatalog.get(context, itemSn)
                            val position = equipped?.slotId ?: equipment?.pos ?: 0
                            val state = database.loadRoleData(roleId, "equip_grow")
                            val level = EquipmentRefineHistory.gemCount(state, position) + 1
                            val config = if (position > 0) {
                                EquipmentSlotCatalog.find(context, position, level)
                                    ?: EquipmentSlotCatalog.find(context, 0, level)
                            } else null
                            val result = if (itemId > 0L && position > 0 && gemSn > 0 && config != null) {
                                val successRoll = kotlin.random.Random.Default.nextInt(10000) <
                                    maxOf(1, config.successRate)
                                database.inlayEquipmentGem(roleId, itemId, position, gemSn, config, successRoll)
                            } else null
                            val attempted = result?.attempted == true
                            if (attempted) {
                                result!!.inventoryChanges.forEach { change ->
                                    send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
                                }
                                send(output, SC_REFRESH_CURRENCY,
                                    scRefreshCurrencyUpdate(result.currencyKey, result.currencyBalance))
                            }
                            send(output, SC_EQUIPMENT_INLAY, Proto.message {
                                bool(1, attempted && result!!.success)
                            })
                            ServerLog.add(context,
                                "宝石镶嵌：roleId=$roleId itemId=$itemId position=$position gem=$gemSn luck=$luckSn attempted=$attempted success=${result?.success}")
                        }
                        CS_EQUIPMENT_GEM_REMOVE -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("拆卸宝石前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val gemIndex = Proto.readVarintField(payload, 2)?.toInt() ?: 0
                            val removalItemSn = Proto.readVarintField(payload, 3)?.toInt() ?: 0
                            val equipped = database.listEquipment(roleId).firstOrNull { it.itemId == itemId }
                            val bagItem = if (equipped == null) database.listInventory(roleId).firstOrNull {
                                it.itemId == itemId && it.count == 1
                            } else null
                            val itemSn = equipped?.itemSn ?: bagItem?.itemSn ?: 0
                            val equipment = EquipmentCatalog.get(context, itemSn)
                            val position = equipped?.slotId ?: equipment?.pos ?: 0
                            val state = database.loadRoleData(roleId, "equip_grow")
                            val gemSn = EquipmentRefineHistory.gemAt(state, position, gemIndex)
                            val costCount = EquipmentSlotCatalog.removalCount(context, removalItemSn)
                            val overlap = gemSn?.let { ItemRecoveryCatalog.overlapOrNull(context, it) }
                            val quality = gemSn?.let { ItemRecoveryCatalog.qualityValues(context)[it] } ?: 0
                            val result = if (itemId > 0L && position > 0 && gemSn != null &&
                                costCount != null && overlap != null) {
                                database.removeEquipmentGem(roleId, itemId, position, gemIndex,
                                    removalItemSn, costCount, overlap, quality)
                            } else null
                            result?.inventoryChanges.orEmpty().forEach { change ->
                                send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
                            }
                            send(output, SC_EQUIPMENT_GEM_REMOVE, ByteArray(0))
                            ServerLog.add(context,
                                "宝石拆卸：roleId=$roleId itemId=$itemId position=$position gemIndex=$gemIndex tool=$removalItemSn success=${result != null}")
                        }
                        CS_EQUIPMENT_REFINE -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("强化装备前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            // C# reads protectSn as field 2 but currently does not consume it.
                            val protectSn = Proto.readVarintField(payload, 2)?.toInt() ?: 0
                            val equipped = database.listEquipment(roleId).firstOrNull { it.itemId == itemId }
                            val bagItem = if (equipped == null) database.listInventory(roleId).firstOrNull {
                                it.itemId == itemId && it.count == 1
                            } else null
                            val itemSn = equipped?.itemSn ?: bagItem?.itemSn ?: 0
                            val equipment = EquipmentCatalog.get(context, itemSn)
                            val position = equipped?.slotId ?: equipment?.pos ?: 0
                            val state = database.loadRoleData(roleId, "equip_grow")
                            val current = if (state.isNullOrBlank()) equipped?.refineLevel ?: 0
                                else EquipmentRefineHistory.refineLevel(state, position)
                            val tier = equipment?.tier ?: 0
                            val config = if (position > 0 && tier > 0) {
                                EquipmentRefineCatalog.resolve(context, position, current + 1, tier)
                            } else null
                            val result = if (itemId > 0L && position > 0 && itemSn > 0 && config != null) {
                                val successRoll = kotlin.random.Random.Default.nextInt(10000) <
                                    maxOf(1, config.successRate)
                                database.refineEquipment(roleId, itemId, position, config, successRoll)
                            } else null
                            val applied = result != null && result.materialChanges.isNotEmpty()
                            if (applied) {
                                result!!.materialChanges.forEach { change ->
                                    send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
                                }
                                send(output, SC_REFRESH_CURRENCY,
                                    scRefreshCurrencyUpdate(result.currencyKey, result.currencyBalance))
                                send(output, SC_PUT_ON_OR_TAKE_OFF_EQUIPMENT,
                                    scEquipmentSnapshot(roleId, emptyList()))
                            }
                            send(output, 37409, Proto.message {
                                bool(1, applied && result!!.success)
                                int64(2, itemId)
                            })
                            ServerLog.add(context,
                                "装备强化：roleId=$roleId itemId=$itemId position=$position protectSn=$protectSn " +
                                    "applied=$applied result=${result?.success} level=${result?.refineLevel}")
                        }
                        CS_GET_ALL_REFINE_HISTORY -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询装备精炼历史前尚未登录角色")
                            val position = Proto.readVarintField(payload, 1)?.toInt()?.takeIf { it >= 0 } ?: 0
                            val history = EquipmentRefineHistory.read(database.loadRoleData(roleId, "equip_grow"), position)
                            send(output, SC_GET_ALL_REFINE_HISTORY, EquipmentRefineHistory.response(position, history))
                            ServerLog.add(context, "装备精炼历史：roleId=$roleId position=$position entries=${history.size}")
                        }
                        CS_EQUIPMENT_DECOMPOSE -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("分解装备前尚未登录角色")
                            val itemIds = Proto.readRepeatedInt64Field(payload, 1)
                                .filter { it > 0L }.take(64)
                            val recoveryValues = database.listInventory(roleId).mapNotNull { item ->
                                ItemRecoveryCatalog.decomposeValue(context, item.itemSn)
                                    ?.let { item.itemSn to it }
                            }.toMap()
                            val result = database.decomposeEquipment(roleId, itemIds, recoveryValues)
                            result?.changes.orEmpty().forEach { change ->
                                send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
                            }
                            if (result != null && result.totalCurrency > 0L) {
                                send(output, SC_REFRESH_CURRENCY,
                                    scRefreshCurrencyUpdate(result.currencyKey, result.currencyBalance))
                            }
                            val currencyKey = result?.currencyKey ?: 1103
                            val totalCurrency = result?.totalCurrency ?: 0L
                            send(output, SC_EQUIPMENT_DECOMPOSE, Proto.message {
                                bool(1, result?.changes?.isNotEmpty() == true)
                                bytes(2, Proto.message {
                                    bytes(2, Proto.message {
                                        int32(1, currencyKey)
                                        int32(2, totalCurrency.coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt())
                                    })
                                })
                            })
                            ServerLog.add(context, "装备分解：roleId=$roleId requested=${itemIds.size} consumed=${result?.changes?.size ?: 0} currency=$currencyKey+$totalCurrency")
                        }
                        CS_PICKUP_DROP_ITEM -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("拾取掉落前尚未登录角色")
                            val dropId = Proto.readVarintField(payload, 1) ?: 0L
                            val ownership = synchronized(sharedDropLedgerLock) { sharedDropLedger.get(dropId) }
                            val canClaim = synchronized(sharedDropLedgerLock) { sharedDropLedger.canClaim(dropId, roleId) }
                            if (!canClaim || ownership == null || ownership.sceneSn != currentSceneSn || ownership.lineId != currentLineId) {
                                send(output, SC_PICKUP_DROP_ITEM, Proto.message { int32(1, 1); int64(2, dropId) })
                                ServerLog.add(context, "CSPickupDropItem拒绝：roleId=$roleId dropId=$dropId known=${ownership != null} killer=${ownership?.killerRoleId} assigned=${ownership?.assignedRoleId} eligible=${ownership?.eligibleRoleIds}")
                            } else {
                                // A kill-time grant is already in the assigned recipient's persisted bag.
                                // If the bag was full at kill time, retry the exact item count on pickup.
                                val granted = synchronized(sharedDropLedgerLock) {
                                    val current = sharedDropLedger.get(dropId) ?: return@synchronized false
                                    if (current.granted) true else {
                                        val changes = database.addInventoryItems(
                                            roleId, current.itemSn, current.itemCount,
                                            quality = current.itemQuality, overlap = current.overlap, bagType = 1, pageId = 0,
                                            grantKey = SharedDropLedger.inventoryGrantKey(dropId)
                                        )
                                        if (changes == null) false else {
                                            changes.forEach { change -> send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId)) }
                                            sharedDropLedger.markGranted(dropId)
                                            persistSharedDropLedger()
                                            true
                                        }
                                    }
                                }
                                if (!granted) {
                                    send(output, SC_PICKUP_DROP_ITEM, Proto.message { int32(1, 1); int64(2, dropId) })
                                    ServerLog.add(context, "CSPickupDropItem发放失败：roleId=$roleId dropId=$dropId itemSn=${ownership.itemSn} count=${ownership.itemCount}")
                                } else {
                                    send(output, SC_PICKUP_DROP_ITEM, Proto.message { int32(1, 0); int64(2, dropId) })
                                    val consumed = synchronized(sharedDropLedgerLock) {
                                        sharedDropLedger.remove(dropId)?.also { persistSharedDropLedger() }
                                    }
                                    if (consumed != null) broadcastSceneDropLeave(consumed)
                                    ServerLog.add(context, "CSPickupDropItem：roleId=$roleId dropId=$dropId granted=true assigned=${ownership.assignedRoleId} eligible=${ownership.eligibleRoleIds}")
                                }
                            }
                        }
                        CS_NPC_SHOP_SALE -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("出售物品前尚未登录角色")
                            synchronized(stateLock) {
                                val ids = Proto.readRepeatedInt64Field(payload, 2)
                                val nums = Proto.readRepeatedInt32Field(payload, 3)
                                val requests = ids.mapIndexed { index, itemId -> itemId to (nums.getOrNull(index) ?: 1) }
                                val result = database.sellNpcItems(
                                    roleId, requests, ItemRecoveryCatalog.load(context), System.currentTimeMillis() / 1000L,
                                    ItemRecoveryCatalog.qualityValues(context)
                                )
                                result?.changes?.forEach { send(output, SC_ITEM_CHANGE, scItemChange(it, from = 1, roleId = roleId)) }
                                if (result != null && result.totalCopper > 0L) {
                                    send(output, SC_REFRESH_CURRENCY,
                                        scRefreshCurrencyUpdate(1103, result.currencyBalance))
                                }
                                val success = result?.changes?.isNotEmpty() == true
                                send(output, SC_NPC_SHOP_SALE, Proto.message {
                                    bool(1, success)
                                    bytes(2, ByteArray(0))
                                })
                                ServerLog.add(context, "NPC出售：roleId=$roleId requested=${ids.size} success=$success copper=+${result?.totalCopper ?: 0L}")
                            }
                        }
                        CS_NPC_SHOP_SALE_RECORDS -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询NPC出售记录前尚未登录角色")
                            val ledger = NpcShopLedger.decode(database.loadRoleData(roleId, "npc_shop"))
                            send(output, SC_NPC_SHOP_SALE_RECORDS, Proto.message {
                                ledger.sold.filter { it.count > 0 }.sortedWith(compareBy<NpcSaleRecord> { it.soldAt }.thenBy { it.itemId })
                                    .forEach { row ->
                                        bytes(1, Proto.message {
                                            int64(1, row.itemId)
                                            int32(2, row.itemSn)
                                            int32(3, row.count)
                                            int32(11, row.quality)
                                        })
                                    }
                            })
                        }
                        CS_NPC_SHOP_RESTORE -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("赎回NPC物品前尚未登录角色")
                            synchronized(stateLock) {
                                val itemId = Proto.readVarintField(payload, 1) ?: 0L
                                val count = (Proto.readVarintField(payload, 2) ?: 1L).toInt()
                                val ledger = NpcShopLedger.decode(database.loadRoleData(roleId, "npc_shop"))
                                val row = ledger.sold.firstOrNull { it.itemId == itemId && it.count >= count }
                                val overlap = row?.let { ItemRecoveryCatalog.overlap(context, it.itemSn) } ?: 999
                                val result = database.restoreNpcSale(
                                    roleId, itemId, count, overlap, System.currentTimeMillis() / 1000L
                                )
                                if (result != null) {
                                    send(output, SC_ITEM_CHANGE, scItemChange(result.change, from = 1, roleId = roleId))
                                    send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(1103, result.currencyBalance))
                                    send(output, SC_NPC_SHOP_RESTORE, ByteArray(0))
                                    ServerLog.add(context, "NPC赎回：roleId=$roleId itemId=$itemId count=$count cost=${result.cost}")
                                } else {
                                    ServerLog.add(context, "NPC赎回拒绝：roleId=$roleId itemId=$itemId count=$count")
                                }
                            }
                        }
                        CS_UNION_BUILD, CS_UNION_APPLY, CS_UNION_DECIDE_APPLY,
                        CS_UNION_LEAVE, CS_UNION_KICK, CS_UNION_MY_INFO,
                        CS_UNION_LIST, CS_UNION_MEMBERS -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("帮派操作前尚未登录角色")
                            handleUnionMessage(messageId, payload, roleId, output)
                        }
                        CS_READ_MAIL -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("标记邮件已读前尚未登录角色")
                            val ids = Proto.readRepeatedInt64Field(payload, 1).toSet()
                            val root = org.json.JSONObject(database.loadRoleData(roleId, "mail") ?: "{}")
                            val mails = root.optJSONArray("Mails") ?: org.json.JSONArray()
                            val ends = mutableListOf<Pair<Long, Long>>()
                            for (i in 0 until mails.length()) {
                                val mail = mails.optJSONObject(i) ?: continue
                                val id = mail.optLong("Id", 0L)
                                if (ids.contains(id)) {
                                    mail.put("Read", true)
                                    ends += id to mail.optLong("EndTime", 0L)
                                }
                            }
                            val saved = database.saveRoleData(roleId, "mail", root.toString())
                            send(output, 30411, Proto.message {
                                if (saved) ends.forEach { (id, end) -> bytes(1, Proto.message { int64(1, id); int64(2, end) }) }
                            })
                            ServerLog.add(context, "邮件已读：roleId=" + roleId + " count=" + if (saved) ends.size else 0)
                        }
                        CS_PICKUP_MAIL_ITEMS -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("领取邮件附件前尚未登录角色")
                            val ids = Proto.readRepeatedInt64Field(payload, 1).toSet()
                            val mailRoot = org.json.JSONObject(database.loadRoleData(roleId, "mail") ?: "{}")
                            val mailRows = mailRoot.optJSONArray("Mails") ?: org.json.JSONArray()
                            val overlapMap = buildMap<Int, Int> {
                                for (i in 0 until mailRows.length()) {
                                    val mail = mailRows.optJSONObject(i) ?: continue
                                    if (!ids.contains(mail.optLong("Id", 0L)) || mail.optBoolean("Claimed", false)) continue
                                    val attachments = mail.optJSONArray("Items") ?: org.json.JSONArray()
                                    for (j in 0 until attachments.length()) {
                                        val item = attachments.optJSONObject(j) ?: continue
                                        val sn = item.optInt("Sn", 0)
                                        if (sn > 0) put(sn, ItemRecoveryCatalog.overlap(context, sn))
                                    }
                                }
                            }
                            val result = database.claimMailAttachments(roleId, ids, overlapMap, System.currentTimeMillis() / 1000L)
                            if (result.success) {
                                result.items.forEach { change ->
                                    val inv = change.item
                                    send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
                                }
                                if (result.copper > 0L) send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(1103, database.getCurrency(roleId, 1103)))
                            }
                            send(output, 30405, Proto.message {
                                result.claimedMailIds.forEach { id ->
                                    val root = org.json.JSONObject(database.loadRoleData(roleId, "mail") ?: "{}")
                                    val rows = root.optJSONArray("Mails") ?: org.json.JSONArray()
                                    var end = 0L
                                    for (i in 0 until rows.length()) {
                                        val mail = rows.optJSONObject(i) ?: continue
                                        if (mail.optLong("Id", 0L) == id) { end = mail.optLong("EndTime", 0L); break }
                                    }
                                    bytes(1, Proto.message { int64(1, id); int64(2, end) })
                                }
                                bool(2, result.success)
                                bytes(3, Proto.message {
                                    result.items.forEach { change ->
                                        val item = change.item
                                        bytes(1, Proto.message {
                                            int64(1, item.itemId); int32(2, item.itemSn); int32(3, item.count)
                                            int32(7, item.bagType); int32(11, item.quality)
                                        })
                                    }
                                    if (result.copper > 0L) bytes(2, Proto.message { int32(1, 1103); int32(2, result.copper.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()) })
                                })
                            })
                            ServerLog.add(context, "邮件附件领取：roleId=" + roleId + " success=" + result.success + " items=" + result.items.size)
                        }
                        CS_REMOVE_MAIL -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("删除邮件前尚未登录角色")
                            val ids = Proto.readRepeatedInt64Field(payload, 1).toSet()
                            val type = (Proto.readVarintField(payload, 2) ?: 1L).toInt()
                            val root = org.json.JSONObject(database.loadRoleData(roleId, "mail") ?: "{}")
                            val mails = root.optJSONArray("Mails") ?: org.json.JSONArray()
                            val kept = org.json.JSONArray()
                            for (i in 0 until mails.length()) {
                                val mail = mails.optJSONObject(i) ?: continue
                                if (!ids.contains(mail.optLong("Id", 0L))) kept.put(mail)
                            }
                            root.put("Mails", kept)
                            val saved = database.saveRoleData(roleId, "mail", root.toString())
                            send(output, 30407, Proto.message {
                                bytes(1, Proto.message { ids.forEach { int64(1, it) }; int32(2, type) })
                            })
                            ServerLog.add(context, "邮件删除：roleId=" + roleId + " count=" + if (saved) ids.size else 0)
                        }
                        CS_RED_POINT_MAIL -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询邮件红点前尚未登录角色")
                            val root = org.json.JSONObject(database.loadRoleData(roleId, "mail") ?: "{}")
                            val mails = root.optJSONArray("Mails") ?: org.json.JSONArray()
                            val unreadByType = (0 until mails.length()).mapNotNull { mails.optJSONObject(it) }
                                .groupBy { it.optInt("Type", 1) }.toSortedMap()
                            send(output, 30410, Proto.message {
                                unreadByType.values.forEach { rows ->
                                    bool(1, rows.any { !it.optBoolean("Read", false) })
                                }
                            })
                            ServerLog.add(context, "邮件红点查询：roleId=$roleId unreadTypes=" + unreadByType.count { (_, rows) -> rows.any { !it.optBoolean("Read", false) } })
                        }
                        CS_UNION_MAIL_LIST -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询帮派邮件历史前尚未登录角色")
                            val raw = database.loadServerData("unions")
                            val root = if (raw.isNullOrBlank()) org.json.JSONObject() else org.json.JSONObject(raw)
                            val unions = root.optJSONArray("Unions") ?: org.json.JSONArray()
                            val union = (0 until unions.length()).mapNotNull { unions.optJSONObject(it) }
                                .firstOrNull { row ->
                                    val members = row.optJSONArray("Members") ?: org.json.JSONArray()
                                    (0 until members.length()).any { members.optLong(it) == roleId }
                                }
                            val historyRoot = org.json.JSONObject(database.loadServerData("union_mail") ?: "{}")
                            val historyMap = historyRoot.optJSONObject("Mails")
                            val history = union?.let { row ->
                                historyMap?.optJSONArray(row.optLong("Id").toString())
                            } ?: org.json.JSONArray()
                            send(output, 31655, Proto.message {
                                for (i in 0 until history.length()) {
                                    val mail = history.optJSONObject(i) ?: continue
                                    bytes(1, Proto.message {
                                        int64(1, mail.optLong("SenderId", 0L))
                                        string(2, mail.optString("SenderName", ""))
                                        int64(3, mail.optLong("Time", 0L))
                                        string(4, mail.optString("Title", ""))
                                        string(5, mail.optString("Content", ""))
                                    })
                                }
                                int32(2, union?.optInt("MailTimes", 0) ?: 0)
                            })
                        }
                        CS_SEND_UNION_MAIL -> {
                            synchronized(unionMailLock) {
                                val roleId = activeRoleId ?: throw IllegalStateException("发送帮派邮件前尚未登录角色")
                                val title = Proto.readStringField(payload, 1).orEmpty()
                                val content = Proto.readStringField(payload, 2).orEmpty()
                                var error = 1
                                var mailTimes = 0
                                var committedRecipients: List<Long> = emptyList()
                                if (title.isNotBlank() && title.length <= 64 && content.length <= 2000) {
                                    val raw = database.loadServerData("unions")
                                    val root = if (raw.isNullOrBlank()) org.json.JSONObject() else org.json.JSONObject(raw)
                                    val unions = root.optJSONArray("Unions") ?: org.json.JSONArray()
                                    val union = (0 until unions.length()).mapNotNull { unions.optJSONObject(it) }
                                        .firstOrNull { it.optLong("LeaderId", 0L) == roleId }
                                    if (union != null) {
                                        val members = union.optJSONArray("Members") ?: org.json.JSONArray()
                                        val now = System.currentTimeMillis() / 1000L
                                        val mailboxes = linkedMapOf<Long, String>()
                                        val historyRoot = org.json.JSONObject(database.loadServerData("union_mail") ?: "{}")
                                        val historyMap = historyRoot.optJSONObject("Mails")
                                            ?: org.json.JSONObject().also { historyRoot.put("Mails", it) }
                                        val unionKey = union.optLong("Id").toString()
                                        val historyRows = historyMap.optJSONArray(unionKey)
                                            ?: org.json.JSONArray().also { historyMap.put(unionKey, it) }
                                        historyRows.put(org.json.JSONObject()
                                            .put("SenderId", roleId)
                                            .put("SenderName", database.findRoleById(roleId)?.name ?: "")
                                            .put("Time", now)
                                            .put("Title", title)
                                            .put("Content", content))
                                        while (historyRows.length() > 30) historyRows.remove(0)
                                        val recipients = linkedSetOf<Long>()
                                        for (i in 0 until members.length()) {
                                            val target = members.optLong(i)
                                            if (target <= 0L || target == roleId || !recipients.add(target)) continue
                                            val mailbox = org.json.JSONObject(database.loadRoleData(target, "mail") ?: "{}")
                                            val rows = mailbox.optJSONArray("Mails") ?: org.json.JSONArray()
                                            var nextId = now * 1000L + i + 1L
                                            for (j in 0 until rows.length()) {
                                                val existingId = rows.optJSONObject(j)?.optLong("Id", 0L) ?: 0L
                                                if (existingId >= nextId) nextId = existingId + 1L
                                            }
                                            rows.put(org.json.JSONObject()
                                                .put("Id", nextId).put("Date", now)
                                                .put("EndTime", now + 14L * 86400L).put("Copper", 0)
                                                .put("Type", 1).put("MailType", 1).put("From", union.optString("Name", "帮派"))
                                                .put("Title", title).put("Content", content)
                                                .put("Read", false).put("Claimed", false).put("Items", org.json.JSONArray()))
                                            mailbox.put("Mails", rows)
                                            mailboxes[target] = mailbox.toString()
                                        }
                                        mailTimes = union.optInt("MailTimes", 0) + 1
                                        union.put("MailTimes", mailTimes)
                                        if (database.commitUnionMailDelivery(root.toString(), historyRoot.toString(), mailboxes)) {
                                            committedRecipients = mailboxes.keys.toList()
                                            error = 0
                                        } else {
                                            mailTimes = union.optInt("MailTimes", 1) - 1
                                        }
                                    }
                                }
                                if (error == 0) {
                                    committedRecipients.forEach { target ->
                                        onlinePeers[target]?.let { peer ->
                                            try { sendMailList(target, peer.output) }
                                            catch (e: Exception) {
                                                ServerLog.add(context, "帮派邮件在线推送失败：roleId=$target ${e.message}")
                                            }
                                        }
                                    }
                                }
                                send(output, 31626, Proto.message { int32(1, error); int32(2, mailTimes) })
                                ServerLog.add(context, "帮派邮件发送：roleId=$roleId error=$error mailTimes=$mailTimes recipients=${committedRecipients.size}")
                            }
                            }

                        CS_QUERY_MAILS -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询邮件前尚未登录角色")
                            sendMailList(roleId, output)
                        }
                        CS_UNION_AUCTION_LIST, CS_UNION_AUCTION_BID -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("帮派拍卖前尚未登录角色")
                            handleUnionAuctionMessage(messageId, payload, roleId, output)
                        }
                        CS_SECURITIES_DEPOSIT, CS_SECURITIES_WITHDRAW -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("证券资金操作前尚未登录角色")
                            synchronized(securitiesTradeLock) {
                                val requests = Proto.readRepeatedBytesField(payload, 1).map { block ->
                                    SecuritiesFundsRequest(
                                        (Proto.readVarintField(block, 1) ?: 0L).toInt(),
                                        Proto.readVarintField(block, 2) ?: 0L
                                    )
                                }
                                val ledger = SecuritiesTradeLedger.decode(database.loadServerData("securities_trade"))
                                val params = SecuritiesTradeParams()
                                val currencies = database.listCurrencies(roleId)
                                val result = if (messageId == CS_SECURITIES_DEPOSIT) {
                                    ledger.deposit(roleId, currentLevel, requests, currencies, params)
                                } else {
                                    ledger.withdraw(roleId, currentLevel, requests, params)
                                }
                                val deltas = if (messageId == CS_SECURITIES_DEPOSIT)
                                    result.spend.mapValues { -it.value } else result.grant
                                val committed = if (result.errorCode == 0)
                                    database.commitSecuritiesTrade(roleId, ledger.encode(), deltas) else null
                                val error = if (result.errorCode != 0 || committed == null) 1 else 0
                                val balances = if (error == 0) committed!! else emptyMap()
                                val replyId = if (messageId == CS_SECURITIES_DEPOSIT) 39102 else 39104
                                send(output, replyId, Proto.message {
                                    if (error == 0) {
                                        val a = ledger.account(roleId)
                                        bytes(1, Proto.message { int32(1, 1101); int64(2, a.silverIngots) })
                                        bytes(1, Proto.message { int32(1, 1103); int64(2, a.copperAmount) })
                                    }
                                    int32(2, error)
                                })
                                if (error == 0) balances.forEach { (type, amount) ->
                                    send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(type, amount))
                                }
                            }
                        }
                        CS_SECURITIES_SET_PASSWORD -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("设置证券密码前尚未登录角色")
                            synchronized(securitiesTradeLock) {
                                val ledger = SecuritiesTradeLedger.decode(database.loadServerData("securities_trade"))
                                val error = ledger.setPassword(roleId, Proto.readStringField(payload, 1).orEmpty(), SecuritiesTradeParams())
                                if (error == 0 && !database.commitSecuritiesTrade(roleId, ledger.encode(), emptyMap()).let { it != null }) {
                                    send(output, 39106, Proto.message { int32(1, 1) })
                                } else send(output, 39106, Proto.message { int32(1, error) })
                            }
                        }
                        CS_SECURITIES_UNLOCK -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("解锁证券账户前尚未登录角色")
                            synchronized(securitiesTradeLock) {
                                val ledger = SecuritiesTradeLedger.decode(database.loadServerData("securities_trade"))
                                val noPassword = (Proto.readVarintField(payload, 2) ?: 0L) != 0L
                                val (flag, error) = ledger.unlock(roleId, Proto.readStringField(payload, 1).orEmpty(), noPassword)
                                val committed = error == 0 && database.commitSecuritiesTrade(roleId, ledger.encode(), emptyMap()) != null
                                send(output, 39108, Proto.message {
                                    bool(1, if (committed) flag else false)
                                    int32(2, if (committed) 0 else 1)
                                })
                            }
                        }
                        CS_SECURITIES_INFO, CS_SECURITIES_REFRESH_ORDER -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询证券盘口前尚未登录角色")
                            synchronized(securitiesTradeLock) {
                                val ledger = SecuritiesTradeLedger.decode(database.loadServerData("securities_trade"))
                                val account = ledger.account(roleId)
                                val replyId = if (messageId == CS_SECURITIES_INFO) 39110 else 39116
                                send(output, replyId, Proto.message {
                                    ledger.depth(1, 8).forEach { row ->
                                        bytes(1, Proto.message { int32(1, row.price); int32(2, row.amount) })
                                    }
                                    ledger.depth(2, 8).forEach { row ->
                                        bytes(2, Proto.message { int32(1, row.price); int32(2, row.amount) })
                                    }
                                    int64(3, account.copperAmount)
                                    int64(4, account.silverIngots)
                                    if (messageId == CS_SECURITIES_INFO) {
                                        bool(5, account.password.isNotEmpty())
                                        bool(6, account.pwdUnlocked)
                                        int32(7, 0)
                                    } else {
                                        int32(5, 0)
                                    }
                                })
                            }
                        }
                        CS_SECURITIES_PLACE_ORDER, CS_SECURITIES_CANCEL_ORDER -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("证券挂单操作前尚未登录角色")
                            synchronized(securitiesTradeLock) {
                                val ledger = SecuritiesTradeLedger.decode(database.loadServerData("securities_trade"))
                                val result = if (messageId == CS_SECURITIES_PLACE_ORDER) {
                                    ledger.placeOrder(roleId,
                                        (Proto.readVarintField(payload, 1) ?: 0L).toInt(),
                                        (Proto.readVarintField(payload, 2) ?: 0L).toInt(),
                                        (Proto.readVarintField(payload, 3) ?: 0L).toInt(),
                                        System.currentTimeMillis() / 1000L, SecuritiesTradeParams())
                                } else {
                                    ledger.cancelOrder(roleId, Proto.readVarintField(payload, 1) ?: 0L)
                                }
                                val committed = result.errorCode == 0 &&
                                    database.commitSecuritiesTrade(roleId, ledger.encode(), emptyMap()) != null
                                val a = if (committed) ledger.account(roleId)
                                    else SecuritiesTradeLedger.decode(database.loadServerData("securities_trade")).account(roleId)
                                val replyId = if (messageId == CS_SECURITIES_PLACE_ORDER) 39112 else 39114
                                send(output, replyId, Proto.message {
                                    int64(1, a.copperAmount); int64(2, a.silverIngots)
                                    int32(3, if (committed) 0 else 1)
                                })
                            }
                        }
                        CS_SECURITIES_ORDER_RECORDS -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询证券订单记录前尚未登录角色")
                            synchronized(securitiesTradeLock) {
                                val ledger = SecuritiesTradeLedger.decode(database.loadServerData("securities_trade"))
                                send(output, 39118, Proto.message {
                                    ledger.operationRecords(roleId, System.currentTimeMillis() / 1000L,
                                        SecuritiesTradeParams().recordTimeSeconds).forEach { row ->
                                        bytes(1, Proto.message {
                                            int64(1, row.orderId); int32(2, row.orderType)
                                            int32(3, row.amount); int32(4, row.price)
                                            int32(5, row.status); int64(6, row.happenTime)
                                        })
                                    }
                                    int32(3, 0)
                                })
                            }
                        }
                        CS_EXCHANGE_MONEY -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("货币兑换前尚未登录角色")
                            val sn = (Proto.readVarintField(payload, 1) ?: 1L).toInt()
                            var times = (Proto.readVarintField(payload, 2) ?: 1L).toInt()
                            val sequence = (Proto.readVarintField(payload, 3) ?: 0L).toInt()
                            val rule = ExchangeMoneyCatalog.load(context)[sn]
                            var resultCode = 0
                            if (rule == null) {
                                resultCode = 1
                            } else {
                                times = times.coerceIn(1, 999)
                                val amountToPay = times.toLong() * rule.multiple.toLong()
                                val amountToGrant = times.toLong()
                                val result = database.exchangeCurrency(
                                    roleId, rule.needCurrency, rule.exchangeCurrency,
                                    amountToPay, amountToGrant
                                )
                                if (result == null) {
                                    resultCode = 2
                                } else {
                                    send(output, SC_REFRESH_CURRENCY,
                                        scRefreshCurrencyUpdate(rule.needCurrency, result.sourceBalance))
                                    send(output, SC_REFRESH_CURRENCY,
                                        scRefreshCurrencyUpdate(rule.exchangeCurrency, result.targetBalance))
                                }
                            }
                            send(output, SC_EXCHANGE_MONEY, Proto.message {
                                int32(1, resultCode)
                                int32(2, sequence)
                                int32(3, sn)
                                int32(4, times)
                            })
                            ServerLog.add(context, "货币兑换：roleId=$roleId sn=$sn times=$times result=$resultCode")
                        }
                        CS_ITEM_EXCHANGE_QUERY -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询兑换列表前尚未登录角色")
                            val activitySn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val state = try { JSONObject(database.loadRoleData(roleId, "item_exchange") ?: "{}") } catch (_: Exception) { JSONObject() }
                            val times = state.optJSONObject("Times") ?: state.optJSONObject("times") ?: JSONObject()
                            val rules = try {
                                val awards = ItemExchangeCatalog.loadAwards(context)
                                ItemExchangeCatalog.loadExchanges(context).values
                                    .filter { it.exchangeGroup == activitySn && awards[it.awardSn]?.isNotEmpty() == true }
                                    .sortedBy { it.sn }
                            } catch (error: Exception) {
                                ServerLog.add(context, "兑换配置不可用：activitySn=$activitySn")
                                emptyList()
                            }
                            send(output, SC_ITEM_EXCHANGE_QUERY, Proto.message {
                                int32(1, activitySn)
                                rules.forEach { rule -> bytes(2, Proto.message {
                                    int32(1, rule.sn); int32(2, times.optInt(rule.sn.toString(), 0))
                                }) }
                            })
                        }
                        CS_PERSONAL_DIRECT_QUERY -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询个人直购次数前尚未登录角色")
                            val actSn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val state = try { JSONObject(database.loadRoleData(roleId, "item_exchange") ?: "{}") } catch (_: Exception) { JSONObject() }
                            val buys = state.optJSONObject("Buys") ?: state.optJSONObject("buys") ?: JSONObject()
                            val rule = try { ItemExchangeCatalog.loadDirectBuys(context)[actSn] } catch (error: Exception) {
                                ServerLog.add(context, "个人直购配置不可用：actSn=$actSn")
                                null
                            }
                            send(output, SC_PERSONAL_DIRECT_QUERY, Proto.message {
                                int32(1, actSn)
                                if (rule != null) {
                                    val awards = try { ItemExchangeCatalog.loadAwards(context) } catch (_: Exception) { emptyMap() }
                                    rule.limitNums.indices.filter { index ->
                                        awards[rule.awardSns[index]]?.isNotEmpty() == true
                                    }.forEach { index -> bytes(2, Proto.message {
                                        int32(1, index); int32(2, buys.optInt("$actSn:$index", 0))
                                    }) }
                                }
                            })
                        }
                        CS_ITEM_EXCHANGE_DO -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("兑换物品前尚未登录角色")
                            val activitySn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val exchangeSn = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val count = (Proto.readVarintField(payload, 3) ?: 0L).toInt()
                            val state = try { JSONObject(database.loadRoleData(roleId, "item_exchange") ?: "{}") } catch (_: Exception) { JSONObject() }
                            val oldCount = (state.optJSONObject("Times") ?: state.optJSONObject("times") ?: JSONObject()).optInt(exchangeSn.toString(), 0)
                            var result: GameDatabase.ItemExchangeTransactionResult? = null
                            var grantsForAward = emptyList<GameDatabase.ItemExchangeGrant>()
                            var rewardItemSns = emptySet<Int>()
                            try {
                                val rule = ItemExchangeCatalog.loadExchanges(context)[exchangeSn]
                                val awards = ItemExchangeCatalog.loadAwards(context)
                                if (rule != null && rule.exchangeGroup == activitySn && count in 1..99 && awards[rule.awardSn]?.isNotEmpty() == true) {
                                    val rows = awards.getValue(rule.awardSn)
                                    val itemCatalog = ItemRecoveryCatalog
                                    val overlaps = rows.asSequence().map { it.itemSn }.distinct()
                                        .filter { it !in 1100..1199 }
                                        .mapNotNull { sn -> itemCatalog.overlapOrNull(context, sn)?.let { sn to it } }.toMap()
                                    val qualities = if (rows.any { it.itemSn !in 1100..1199 }) itemCatalog.qualityValues(context) else emptyMap()
                                    val grants = ItemExchangeCatalog.resolveGrants(rule.awardSn, awards, overlaps, qualities)
                                    if (grants != null) {
                                        grantsForAward = grants
                                        rewardItemSns = grants.map { it.itemSn }.toSet()
                                        result = database.transactItemExchange(
                                            roleId, "times", exchangeSn.toString(), count, rule.maxTimes,
                                            rule.materialCounts, grants
                                        )
                                    }
                                }
                            } catch (error: Exception) {
                                ServerLog.add(context, "兑换执行拒绝：roleId=$roleId activity=$activitySn sn=$exchangeSn error=" + error.javaClass.simpleName)
                            }
                            if (result != null) {
                                result!!.inventoryChanges.forEach { send(output, SC_ITEM_CHANGE, scItemChange(it, from = 1, roleId = roleId)) }
                                result!!.currencyBalances.forEach { (key, balance) ->
                                    send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(key, balance))
                                }
                            }
                            val award = if (result != null) dItemExchangeAward(
                                grantsForAward, count, result!!.inventoryChanges
                            ) else ByteArray(0)
                            send(output, SC_ITEM_EXCHANGE_DO, Proto.message {
                                int32(1, activitySn)
                                bytes(2, Proto.message { int32(1, exchangeSn); int32(2, result?.newCount ?: oldCount) })
                                if (result != null) bytes(3, award)
                            })
                            val status = if (result != null) "成功" else "拒绝"
                            ServerLog.add(context, "兑换$status：roleId=$roleId activity=$activitySn sn=$exchangeSn count=$count")
                        }
                        CS_PERSONAL_DIRECT_BUY -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("领取个人直购奖励前尚未登录角色")
                            val actSn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val index = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val state = try { JSONObject(database.loadRoleData(roleId, "item_exchange") ?: "{}") } catch (_: Exception) { JSONObject() }
                            val buys = state.optJSONObject("Buys") ?: state.optJSONObject("buys") ?: JSONObject()
                            val counterKey = "$actSn:$index"
                            val oldCount = buys.optInt(counterKey, 0)
                            var result: GameDatabase.ItemExchangeTransactionResult? = null
                            var grantsForAward = emptyList<GameDatabase.ItemExchangeGrant>()
                            var rewardItemSns = emptySet<Int>()
                            try {
                                val rule = ItemExchangeCatalog.loadDirectBuys(context)[actSn]
                                if (rule != null && index in rule.awardSns.indices &&
                                    rule.awardSns.size == rule.giftSns.size &&
                                    rule.awardSns.size == rule.limitNums.size && rule.limitNums[index] > 0 && rule.giftSns[index] == 0) {
                                    val awardSn = rule.awardSns[index]
                                    val awards = ItemExchangeCatalog.loadAwards(context)
                                    if (awards[awardSn]?.isNotEmpty() == true) {
                                        val rows = awards.getValue(awardSn)
                                        val itemCatalog = ItemRecoveryCatalog
                                        val overlaps = rows.asSequence().map { it.itemSn }.distinct()
                                            .filter { it !in 1100..1199 }
                                            .mapNotNull { sn -> itemCatalog.overlapOrNull(context, sn)?.let { sn to it } }.toMap()
                                        val qualities = if (rows.any { it.itemSn !in 1100..1199 }) itemCatalog.qualityValues(context) else emptyMap()
                                        val grants = ItemExchangeCatalog.resolveGrants(awardSn, awards, overlaps, qualities)
                                        if (grants != null) {
                                            grantsForAward = grants
                                            rewardItemSns = grants.map { it.itemSn }.toSet()
                                            // GiftSn is a payment-product identifier, not proof of payment.
                                            // This test-server claim path does not fake a payment callback.
                                            result = database.transactItemExchange(
                                                roleId, "buys", counterKey, 1, rule.limitNums[index], emptyMap(), grants
                                            )
                                        }
                                    }
                                }
                            } catch (error: Exception) {
                                ServerLog.add(context, "个人直购领取拒绝：roleId=$roleId actSn=$actSn index=$index error=" + error.javaClass.simpleName)
                            }
                            if (result != null) {
                                result!!.inventoryChanges.forEach { send(output, SC_ITEM_CHANGE, scItemChange(it, from = 1, roleId = roleId)) }
                                result!!.currencyBalances.forEach { (key, balance) ->
                                    send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(key, balance))
                                }
                            }
                            val award = if (result != null) dItemExchangeAward(
                                grantsForAward, 1, result!!.inventoryChanges
                            ) else ByteArray(0)
                            send(output, SC_PERSONAL_DIRECT_BUY, Proto.message {
                                int32(1, actSn); int32(2, index); int32(3, result?.newCount ?: oldCount)
                                if (result != null) bytes(4, award)
                            })
                            val status = if (result != null) "领取成功" else "领取拒绝"
                            ServerLog.add(context, "个人直购$status：roleId=$roleId actSn=$actSn index=$index")
                        }
                        CS_SHOP_BUY -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("购买商品前尚未登录角色")
                            val goodsSn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val requestedCount = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val silent = (Proto.readVarintField(payload, 3) ?: 0L) != 0L
                            val goods = ShopGoodsCatalog.load(context)[goodsSn]
                            var resultCode = 1
                            var purchase: GameDatabase.ShopPurchaseResult? = null
                            if (goods != null && requestedCount in 1..999) {
                                val giveCount = requestedCount.toLong() * goods.onePointNum.toLong()
                                if (currentLevel < goods.minLevel) {
                                    resultCode = 4
                                } else if (giveCount <= Int.MAX_VALUE.toLong()) {
                                    purchase = database.purchaseShopGoods(
                                        roleId = roleId,
                                        goodsSn = goods.goodsSn,
                                        count = requestedCount,
                                        currencyKey = goods.currency,
                                        unitPrice = goods.price,
                                        itemSn = goods.itemSn,
                                        itemCount = giveCount.toInt(),
                                        overlap = goods.itemOverlap,
                                        itemQuality = goods.itemQuality,
                                        biggestNumber = goods.biggestNumber
                                    )
                                    resultCode = purchase.resultCode
                                }
                            }
                            if (resultCode == 0 && purchase != null) {
                                send(output, SC_REFRESH_CURRENCY,
                                    scRefreshCurrencyUpdate(purchase.currencyKey, purchase.currencyBalance))
                                purchase.inventoryChange?.let {
                                    send(output, SC_ITEM_CHANGE, scItemChange(it, from = 1, roleId = roleId))
                                }
                                send(output, SC_SYNC_SHOP_LIMIT, scShopLimitSnapshot(roleId))
                                ServerLog.add(context, "商店购买成功：roleId=" + roleId + " goods=" + goodsSn +
                                    " count=" + requestedCount + " currency=" + purchase.currencyKey +
                                    " balance=" + purchase.currencyBalance)
                            } else {
                                ServerLog.add(context, "商店购买拒绝：roleId=" + roleId + " goods=" + goodsSn +
                                    " count=" + requestedCount + " result=" + resultCode)
                            }
                            send(output, SC_SHOP_BUY, Proto.message {
                                int32(1, goodsSn)
                                int32(2, requestedCount)
                                int32(3, resultCode)
                                bool(4, silent)
                            })
                        }
                        CS_QUERY_SHOP_LIMIT -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询商店限购前尚未登录角色")
                            send(output, SC_SYNC_SHOP_LIMIT, scShopLimitSnapshot(roleId))
                        }
                        CS_PRODUCE_ITEM -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("生产物品前尚未登录角色")
                            val recipeSn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val count = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            if (recipeSn <= 0 || count !in 1..99) {
                                ServerLog.add(context, "道具生产拒绝：roleId=" + roleId + " recipe=" + recipeSn + " count=" + count)
                            } else {
                                // Missing/corrupt catalogs must reject this operation without tearing down
                                // the player's TCP session. Never substitute an incomplete fallback catalog.
                                val recipe = try {
                                    ProduceItemCatalog.load(context)[recipeSn]
                                } catch (error: Exception) {
                                    ServerLog.add(context, "道具生产配置加载失败：recipe=" + recipeSn + " error=" + error.javaClass.simpleName)
                                    null
                                }
                                val roleLevel = database.findRoleById(roleId)?.level ?: currentLevel
                                val product = recipe?.let { selected ->
                                    try {
                                        ProduceProductCatalog.load(context)[selected.awardSn]
                                    } catch (error: Exception) {
                                        ServerLog.add(context, "道具生产产物配置加载失败：recipe=" + recipeSn + " award=" + selected.awardSn + " error=" + error.javaClass.simpleName)
                                        null
                                    }
                                }
                                if (recipe == null || roleLevel < recipe.minimumLevel || product == null) {
                                    ServerLog.add(context, "道具生产拒绝：roleId=" + roleId + " recipe=" + recipeSn + " level=" + roleLevel + " product=" + (recipe?.awardSn ?: 0))
                                } else {
                                    val requirements = try {
                                        recipe.materialCounts.mapValues { (_, perCraft) ->
                                            Math.multiplyExact(perCraft, count)
                                        }
                                    } catch (_: ArithmeticException) {
                                        emptyMap()
                                    }
                                    if (requirements.isNotEmpty()) {
                                        val changes = database.produceInventoryItems(
                                            roleId = roleId,
                                            recipeSn = recipeSn,
                                            requirements = requirements,
                                            productSn = product.sn,
                                            productCount = count,
                                            overlap = product.overlap,
                                            quality = product.quality
                                        )
                                        if (changes != null) {
                                            changes.forEach { change ->
                                                send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
                                            }
                                            val produced = changes.lastOrNull {
                                                !it.isDeleted && it.item.itemSn == product.sn
                                            }
                                            if (produced != null) {
                                                // SCProduceItem(30041): field 1=DAward, field 2=result.
                                                // DAward.field 1 repeats DItem; the persisted itemId is reused.
                                                val producedMagicInfo = if (
                                                    produced.item.bagType == 1 &&
                                                    isClientMagicTreasure(produced.item.itemSn) &&
                                                        MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(context, produced.item.itemSn)
                                                ) dMagicWeaponInfoBytes(roleId, produced.item.itemId, produced.item.itemSn) else null
                                                val award = Proto.message {
                                                    bytes(1, dItemBytes(produced.item, producedMagicInfo))
                                                }
                                                send(output, SC_PRODUCE_ITEM, Proto.message {
                                                    bytes(1, award)
                                                    int32(2, 0)
                                                })
                                                ServerLog.add(context, "道具生产成功：roleId=" + roleId + " recipe=" + recipeSn + " count=" + count + " product=" + product.sn)
                                            } else {
                                                ServerLog.add(context, "道具生产异常：roleId=" + roleId + " recipe=" + recipeSn + " 缺少产物delta")
                                            }
                                        } else {
                                            ServerLog.add(context, "道具生产拒绝：roleId=" + roleId + " recipe=" + recipeSn + " 材料不足或背包叠加上限")
                                        }
                                    }
                                }
                            }
                        }
                        31435 -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("切换称号特效前尚未登录角色")
                            val titleSn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val magic = Proto.readVarintField(payload, 2) == 1L
                            val accepted = database.setTitleMagic(roleId, titleSn, magic)
                            send(output, SC_MAGIC_TITLE, Proto.message {
                                int32(1, titleSn)
                                bool(2, accepted && magic)
                            })
                            ServerLog.add(
                                context,
                                "称号特效开关：roleId=$roleId titleSn=$titleSn magic=$magic accepted=$accepted"
                            )
                        }
                        31424 -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("穿戴称号前尚未登录角色")
                            val titleSn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val wear = Proto.readVarintField(payload, 2) == 1L
                            val result = database.setTitleWearing(
                                roleId, titleSn, wear, System.currentTimeMillis() / 1000L
                            )
                            send(output, SC_WEAR_TITLE, Proto.message {
                                int32(1, titleSn)
                                bool(2, result.accepted && wear)
                            })
                            if (result.accepted && wear) {
                                // Keep the client's visible-title state in sync with the persisted
                                // Wearing/Magic pair; do not require a title item to initialize it.
                                send(output, SC_MAGIC_TITLE, Proto.message {
                                    int32(1, titleSn)
                                    bool(2, true)
                                })
                            }
                            if (result.accepted) {
                                val resources = synchronized(stateLock) {
                                    maxHp = roleMaxHp(currentLevel, roleId)
                                    maxMp = roleMaxMp(currentLevel, roleId)
                                    currentHp = minOf(currentHp, maxHp)
                                    currentMp = minOf(currentMp, maxMp)
                                    publishPeerState(roleId)
                                    currentHp to currentMp
                                }
                                // Recalculate and synchronize the complete derived attribute set,
                                // then send authoritative current resources separately (never heal).
                                send(output, SC_QUERY_ATTRIBUTES, scQueryAttributes(currentLevel, roleId))
                                send(output, SC_UPDATE_SCENE_OBJECT_ATTR, scUpdateSceneObjectAttr(roleId, currentLevel))
                                send(output, SC_UPDATE_HP, Proto.message {
                                    int64(1, roleId); int32(2, 2); float32(4, resources.first); int64(5, roleId)
                                })
                                send(output, SC_UPDATE_MANA, Proto.message { float32(1, resources.second) })
                                send(output, SC_SCENE_ROLE_UPDATE, scSceneRoleUpdate(roleId))
                            }
                            ServerLog.add(
                                context,
                                "称号穿戴处理：roleId=$roleId titleSn=$titleSn wear=$wear " +
                                    "accepted=${result.accepted} wearing=${result.wearing} reason=${result.reason}"
                            )
                        }
                        CS_GATHER_MAGIC_WEAPON_EXP -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("法宝聚灵前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val bagType = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val result = database.consumeMagicWeaponExpItems(
                                roleId, itemId, bagType, mapOf(203659 to 500L, 203660 to 5_500L),
                                MagicWeaponLevelCatalog.rules()
                            )
                            if (result == null) {
                                send(output, SC_GATHER_MAGIC_WEAPON_EXP, Proto.message { int32(2, 1) })
                                ServerLog.add(context, "法宝聚灵拒绝：roleId=$roleId itemId=$itemId bagType=$bagType reason=no_valid_exp_items_or_invalid_weapon")
                            } else {
                                result.consumed.forEach { change ->
                                    send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
                                }
                                val info = if (MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(context, result.weapon.itemSn)) {
                                    dMagicWeaponInfoBytes(roleId, itemId, result.weapon.itemSn)
                                } else null
                                send(output, SC_GATHER_MAGIC_WEAPON_EXP, Proto.message {
                                    bytes(1, dItemBytes(result.weapon, info))
                                    int32(2, 0)
                                })
                                if (bagType == 3) {
                                    synchronized(stateLock) {
                                        maxHp = roleMaxHp(currentLevel, roleId)
                                        maxMp = roleMaxMp(currentLevel, roleId)
                                        currentHp = minOf(currentHp, maxHp)
                                        currentMp = minOf(currentMp, maxMp)
                                    }
                                    send(output, SC_QUERY_ATTRIBUTES, scQueryAttributes(currentLevel, roleId))
                                    send(output, SC_UPDATE_SCENE_OBJECT_ATTR, scUpdateSceneObjectAttr(roleId, currentLevel))
                                    send(output, SC_UPDATE_HP, Proto.message {
                                        int64(1, roleId); int32(2, 2); float32(4, currentHp); int64(5, roleId)
                                    })
                                }
                                ServerLog.add(context, "法宝聚灵成功：roleId=$roleId itemId=$itemId itemSn=${result.weapon.itemSn} consumed=${result.consumed.size} levelAfter=${result.levelAfter} expAfter=${result.expAfter} attributesRefreshed=${bagType == 3}")
                            }
                        }
                        CS_MAGIC_WEAPON_BLOOD_REFINE -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("法宝血炼前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val bagType = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val costItemSn = (Proto.readVarintField(payload, 3) ?: 0L).toInt()
                            // Blood-refine probability/count-band semantics and the authoritative
                            // result algorithm are not verified. Fail closed before inventory,
                            // currency, persisted BloodRefineList, or combat attributes are touched.
                            val currentItem = magicWeaponItemSnapshotForError(roleId, itemId, bagType)
                            send(output, SC_MAGIC_WEAPON_BLOOD_REFINE, Proto.message {
                                if (currentItem != null) bytes(1, currentItem)
                                int32(2, 1)
                            })
                            ServerLog.add(
                                context,
                                "法宝血炼拒绝且未扣费：roleId=$roleId itemId=$itemId bagType=$bagType costItemSn=$costItemSn reason=roll_algorithm_not_verified itemSnapshotIncluded=${currentItem != null}"
                            )
                        }
                        CS_MAGIC_WEAPON_ENCHANT -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("法宝灌魔前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val bagType = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val costItemSn = (Proto.readVarintField(payload, 3) ?: 0L).toInt()
                            val rule = MagicWeaponEnchantCatalog.get(costItemSn)
                            // The original client expects actual ExSkillList/JobSkillList rolls in
                            // DMagicWeaponInfo. The authoritative server-side skill selection,
                            // weighting and persistence contract is not yet verified. Reject before
                            // touching inventory or currency; never charge for a marker-only result.
                            val reason = if (rule == null) "unknown_enchant_material" else "skill_roll_not_implemented"
                            val currentItem = magicWeaponItemSnapshotForError(roleId, itemId, bagType)
                            send(output, SC_MAGIC_WEAPON_ENCHANT, Proto.message {
                                if (currentItem != null) bytes(1, currentItem)
                                int32(2, 1)
                            })
                            ServerLog.add(context, "法宝灌魔拒绝且未扣费：roleId=$roleId itemId=$itemId bagType=$bagType costItemSn=$costItemSn reason=$reason itemSnapshotIncluded=${currentItem != null}")
                        }
                        CS_ITEM_USE -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("使用物品前尚未登录角色")
                            val itemId = Proto.readVarintField(payload, 1) ?: 0L
                            val requestedCount = (Proto.readVarintField(payload, 2) ?: 1L).toInt()
                            // Invalid counts are rejected; never silently consume one item.
                            val count = requestedCount
                            val ownedItem = database.listInventory(roleId).firstOrNull {
                                it.itemId == itemId || (itemId in 1..Int.MAX_VALUE.toLong() && it.itemSn == itemId.toInt())
                            }
                            // Transactions require the inventory row ID, not the config item SN.
                            val inventoryItemId = ownedItem?.itemId ?: itemId
                            val itemSn = ownedItem?.itemSn ?: 0
                            // Original SQLite useEffect is authoritative; legacy TSV instant/tick
                            // values conflict with the client (203479 is 427 HP, not 60).
                            val hpHealPerItem = if (itemSn > 0) ItemRecoveryCatalog.hpHeal(context, itemSn) else 0
                            val mpHealPerItem = if (itemSn > 0) ItemRecoveryCatalog.mpHeal(context, itemSn) else 0
                            val restoresFullHp = itemSn > 0 && ItemEffectCatalog.restoresFullHp(context, itemSn)
                            val restoresFullMp = itemSn > 0 && ItemEffectCatalog.restoresFullMp(context, itemSn)
                            val fixedAward = if (itemSn > 0) ItemEffectCatalog.fixedAward(context, itemSn) else emptyList()
                            val titleSn = if (itemSn > 0) ItemEffectCatalog.unlockTitle(context, itemSn) else 0
                            val auraRule = if (itemSn > 0) AuraConsumableCatalog.get(context, itemSn) else null
                            val magicWeaponEnergyRule = if (itemSn > 0) MagicWeaponEnergyCatalog.get(context, itemSn) else null
                            val equippedMagicWeapon = database.listEquipment(roleId).firstOrNull {
                                it.slotId == 311 && isClientMagicTreasure(it.itemSn)
                            }
                            val magicWeaponState = equippedMagicWeapon?.let {
                                database.magicWeaponEnergyState(roleId, it.itemId)
                            }
                            val magicWeaponMaxEnergy = magicWeaponState?.let {
                                MagicWeaponEnergyCatalog.maxEnergy(context, it.level)
                            } ?: 0L
                            val recoverySupported = hpHealPerItem > 0 || mpHealPerItem > 0 || restoresFullHp || restoresFullMp
                            val awardSupported = fixedAward.isNotEmpty()
                            val titleSupported = titleSn > 0
                            val auraSupported = auraRule != null
                            val enoughItems = ownedItem != null && count > 0 && count <= ownedItem.count
                            val recoveryResult = if (enoughItems && recoverySupported && magicWeaponEnergyRule == null) {
                                database.consumeInventoryItemAndRecoverHp(
                                    roleId, inventoryItemId, count, hpHealPerItem, maxHp,
                                    restoreHpFully = restoresFullHp,
                                    restoreMpTo = if (restoresFullMp) maxMp else null,
                                    mpHealPerItem = mpHealPerItem,
                                    maxMp = maxMp
                                )
                            } else null
                            val titleResult = if (enoughItems && !recoverySupported && !awardSupported &&
                                titleSupported && magicWeaponEnergyRule == null && count == 1) {
                                database.consumeInventoryItemAndUnlockTitle(roleId, inventoryItemId, titleSn)
                            } else null
                            val awardResult = if (enoughItems && !recoverySupported && !titleSupported &&
                                !auraSupported && magicWeaponEnergyRule == null && awardSupported && count == 1) {
                                database.consumeInventoryItemAndGrantFixedAward(roleId, inventoryItemId, count, fixedAward)
                            } else null
                            val auraResult = if (enoughItems && !recoverySupported && !titleSupported &&
                                !awardSupported && magicWeaponEnergyRule == null && auraRule != null && count == 1) {
                                database.consumeInventoryItemAndActivateAura(roleId, inventoryItemId, auraRule, System.currentTimeMillis())
                            } else null
                            val magicWeaponEnergyResult = if (
                                enoughItems && magicWeaponEnergyRule != null &&
                                !recoverySupported && !awardSupported && !titleSupported && !auraSupported &&
                                equippedMagicWeapon != null && magicWeaponState != null &&
                                magicWeaponState.energy < magicWeaponMaxEnergy
                            ) {
                                database.consumeInventoryItemAndRestoreMagicWeaponEnergy(
                                    roleId, inventoryItemId, count,
                                    equippedMagicWeapon.itemId, equippedMagicWeapon.itemSn,
                                    magicWeaponEnergyRule.energy,
                                    MagicWeaponEnergyCatalog.maxEnergyByLevel(context)
                                )
                            } else null
                            val ok = recoveryResult != null || awardResult != null || titleResult != null ||
                                auraResult != null || magicWeaponEnergyResult != null
                            if (recoveryResult != null) {
                                send(output, SC_ITEM_CHANGE, scItemChange(recoveryResult.change, from = 1, roleId = roleId))
                                val recoveryAura = ItemRecoveryCatalog.recoveryAura(context, itemSn)
                                if (recoveryAura != null) {
                                    send(output, SC_AURA_BEGAN, AuraProtocolCodec.began(
                                        roleId, recoveryAura.auraSn, recoveryAura.durationMs
                                    ))
                                    scheduleRecoveryAura(
                                        output, roleId, recoveryAura, maxHp, maxMp,
                                        { !client.isClosed && activeRoleId == roleId }
                                    ) { hp, mp ->
                                        synchronized(stateLock) {
                                            currentHp = hp
                                            currentMp = mp
                                            if (recoveryAura.isHp) {
                                                send(output, SC_UPDATE_HP, Proto.message {
                                                    int64(1, roleId); int32(2, 2)
                                                    float32(4, currentHp); int64(5, roleId)
                                                })
                                            } else {
                                                send(output, SC_UPDATE_MANA, Proto.message { float32(1, currentMp) })
                                                ServerLog.add(context, "MP周期回复同步：roleId=$roleId packet=$SC_UPDATE_MANA currentMp=$currentMp")
                                            }
                                        }
                                    }
                                }
                                synchronized(stateLock) {
                                    if (hpHealPerItem > 0 || restoresFullHp) {
                                        currentHp = recoveryResult.hpAfter
                                        send(output, SC_UPDATE_HP, Proto.message {
                                            int64(1, roleId)
                                            int32(2, 2)
                                            float32(4, currentHp)
                                            int64(5, roleId)
                                        })
                                    }
                                    if (recoveryResult.mpAfter != null) {
                                        currentMp = recoveryResult.mpAfter
                                        send(output, SC_UPDATE_MANA, Proto.message { float32(1, currentMp) })
                                        ServerLog.add(context, "MP即时回复同步：roleId=$roleId itemSn=$itemSn packet=$SC_UPDATE_MANA currentMp=$currentMp")
                                    }
                                }
                                ServerLog.add(
                                    context,
                                    "物品使用结果：roleId=$roleId itemId=$itemId itemSn=$itemSn num=$count " +
                                        "consumed=true hpInstant=$hpHealPerItem mpInstant=$mpHealPerItem " +
                                        "fullMp=$restoresFullMp hpAfter=${recoveryResult.hpAfter} " +
                                        "mpAfter=${recoveryResult.mpAfter} persisted=true"
                                )
                            } else if (titleResult != null) {
                                send(output, SC_ITEM_CHANGE, scItemChange(titleResult.consumed, from = 1, roleId = roleId))
                                val titleBody = Proto.message {
                                    int32(1, titleResult.titleSn)
                                    int32(2, 0)
                                    bool(3, true)
                                }
                                send(output, SC_UNLOCK_TITLE, Proto.message { bytes(1, titleBody) })
                                // The item-use transaction has already persisted both Wearing and
                                // Magic. Replay the live wear/display notifications so the client
                                // equips and renders the title immediately without reopening the UI.
                                send(output, SC_WEAR_TITLE, Proto.message {
                                    int32(1, titleResult.titleSn)
                                    bool(2, true)
                                })
                                send(output, SC_MAGIC_TITLE, Proto.message {
                                    int32(1, titleResult.titleSn)
                                    bool(2, true)
                                })
                                // 31436 updates the title UI state only. The original client renders
                                // the in-world avatar from SCSceneRoleUpdate -> DHumanModel.TitleAvatar.
                                send(output, SC_SCENE_ROLE_UPDATE, scSceneRoleUpdate(roleId))
                                val refreshedAttributes = scQueryAttributes(currentLevel, roleId)
                                send(output, SC_QUERY_ATTRIBUTES, refreshedAttributes)
                                send(output, SC_UPDATE_SCENE_OBJECT_ATTR, scUpdateSceneObjectAttr(roleId, currentLevel))
                                // Attribute refresh can make the client recalculate its HP bar.
                                // Recompute the new maximum, but preserve the authoritative current HP:
                                // wearing a title must never act as a full heal.
                                val titleResources = synchronized(stateLock) {
                                    maxHp = roleMaxHp(currentLevel, roleId)
                                    maxMp = roleMaxMp(currentLevel, roleId)
                                    currentHp = minOf(currentHp, maxHp)
                                    currentMp = minOf(currentMp, maxMp)
                                    publishPeerState(roleId)
                                    currentHp to currentMp
                                }
                                send(output, SC_UPDATE_HP, Proto.message {
                                    int64(1, roleId); int32(2, 2)
                                    float32(4, titleResources.first); int64(5, roleId)
                                })
                                send(output, SC_UPDATE_MANA, Proto.message { float32(1, titleResources.second) })
                                ServerLog.add(
                                    context,
                                    "称号道具使用成功并自动穿戴：roleId=$roleId itemSn=$itemSn titleSn=$titleSn " +
                                        "consumed=1 persisted=true wearing=true magic=true currentHp=${titleResources.first} maxHp=$maxHp hpPreserved=true"
                                )
                            } else if (auraResult != null) {
                                send(output, SC_ITEM_CHANGE, scItemChange(auraResult.consumed, from = 1, roleId = roleId))
                                val refreshedAttributes = scQueryAttributes(currentLevel, roleId)
                                send(output, SC_QUERY_ATTRIBUTES, refreshedAttributes)
                                send(output, SC_UPDATE_SCENE_OBJECT_ATTR, scUpdateSceneObjectAttr(roleId, currentLevel))
                                val auraSnapshot = database.getActiveAuraSnapshots(roleId, System.currentTimeMillis())
                                    .firstOrNull { it.rule.auraSn == auraRule?.auraSn }
                                if (auraSnapshot != null) {
                                    send(output, SC_AURA_BEGAN, scAuraBegan(roleId, auraSnapshot, System.currentTimeMillis()))
                                    scheduleAuraExpiry(output, roleId, auraSnapshot) { !client.isClosed && activeRoleId == roleId }
                                }
                                ServerLog.add(
                                    context,
                                    "Aura道具使用成功：roleId=$roleId itemSn=$itemSn auraSn=${auraRule?.auraSn} " +
                                        "expiresInMs=${auraRule?.durationMs} replaced=${auraResult.replacedAuraSns} " +
                                        "attributesRefreshed=true persisted=true"
                                )
                            } else if (magicWeaponEnergyResult != null) {
                                send(output, SC_ITEM_CHANGE, scItemChange(magicWeaponEnergyResult.consumed, from = 1, roleId = roleId))
                                send(output, SC_MAGIC_WEAPON_ENERGY, Proto.message {
                                    int64(1, magicWeaponEnergyResult.weaponItemId)
                                    int64(2, magicWeaponEnergyResult.energyAfter)
                                    int32(3, 3) // EBagType.EQUIPMENT_TYPE
                                })
                                ServerLog.add(
                                    context,
                                    "法宝精力恢复成功：roleId=$roleId consumableSn=$itemSn consumed=$count " +
                                        "weaponItemId=${magicWeaponEnergyResult.weaponItemId} " +
                                        "weaponLevel=${magicWeaponEnergyResult.level} " +
                                        "energy=${magicWeaponEnergyResult.energyAfter}/${magicWeaponEnergyResult.maxEnergy} " +
                                        "persisted=true msgId=39209"
                                )
                            } else if (awardResult != null) {
                                send(output, SC_ITEM_CHANGE, scItemChange(awardResult.consumed, from = 1, roleId = roleId))
                                awardResult.rewards.forEach { change ->
                                    send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
                                }
                                ServerLog.add(
                                    context,
                                    "固定礼包使用成功：roleId=$roleId itemSn=$itemSn consumed=1 " +
                                        "rewardEntries=${awardResult.rewards.size} rewardCount=${fixedAward.sumOf { it.count }} " +
                                        "persisted=true"
                                )
                            } else {
                                val reason = when {
                                    ownedItem == null -> "背包不存在"
                                    count > ownedItem.count -> "数量不足"
                                    magicWeaponEnergyRule != null && equippedMagicWeapon == null -> "未装备法宝（需要装备槽311），道具未消费"
                                    magicWeaponEnergyRule != null && magicWeaponState != null &&
                                        magicWeaponState.energy >= magicWeaponMaxEnergy -> "法宝精力已满，道具未消费"
                                    magicWeaponEnergyRule != null -> "法宝精力恢复事务失败，道具未消费"
                                    recoverySupported -> "生命/法力恢复持久化失败"
                                    titleSupported && count != 1 -> "称号道具暂不支持批量使用"
                                    titleSupported -> "称号已经解锁或称号数据保存失败"
                                    auraSupported && count != 1 -> "Aura增益道具暂不支持批量使用"
                                    auraSupported -> "Aura状态保存失败、已存在同冲突组效果或道具未通过校验"
                                    awardSupported && count != 1 -> "固定礼包暂不支持批量开启"
                                    !awardSupported -> "物品效果尚未实现或奖励含随机/货币组"
                                    else -> "礼包奖励发放失败，事务已回滚"
                                }
                                ServerLog.add(
                                    context,
                                    "物品使用拒绝：roleId=$roleId itemId=$itemId num=$count " +
                                        "ownedItemSn=$itemSn hpHealPerItem=$hpHealPerItem " +
                                        "fullHp=$restoresFullHp fullMp=$restoresFullMp titleSn=$titleSn " +
                                        "fixedAwardEntries=${fixedAward.size} reason=$reason"
                                )
                            }
                            send(output, SC_ITEM_USE, Proto.message { int32(2, if (ok) 1 else 0) })
                            ServerLog.add(context, "CSItemUse：roleId=$roleId itemId=$itemId num=$count success=$ok")
                        }
                        CS_QUERY_ATTRIBUTES -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询角色属性前尚未登录角色")
                            val level = database.findRoleById(roleId)?.level ?: 1
                            send(output, SC_QUERY_ATTRIBUTES, scQueryAttributes(level, roleId))
                            ServerLog.add(context, "CSQueryAttributes：roleId=$roleId level=$level -> 33 attributes")
                        }
                        CS_QUERY_QUEST_LIST -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询任务前尚未登录角色")
                            val questState = database.ensureQuestState(roleId)
                            send(output, SC_QUERY_QUEST_LIST, scQueryQuestList(questState))
                            if (questState.questSn > 0 && questState.state >= 1) {
                                send(output, SC_UPDATE_QUEST, scUpdateQuest(questState))
                                send(output, SC_UPDATE_QUEST_GOAL, scUpdateQuestGoal(questState))
                            }
                        }
                        CS_NPC_DIALOG -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("NPC 对话前尚未登录角色")
                            val npcSn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val step = (Proto.readVarintField(payload, 3) ?: 0L).toInt()
                            val state = database.ensureQuestState(roleId)
                            val quest = QuestCatalog.bySn(state.questSn)
                            val matched = quest != null && state.state == 1 && quest.goalType == 1 && step == 2 &&
                                questNpcMatches(quest.npcSpawnSn, npcSn)
                            val rejectReason = when {
                                quest == null -> "任务配置不存在"
                                state.state != 1 -> "任务状态不是进行中"
                                quest.goalType != 1 -> "当前任务不是NPC对话目标"
                                step != 2 -> "NPC对话步骤不是END(2)"
                                quest.npcSpawnSn > 0 && npcSn > 0 && quest.npcSpawnSn != npcSn -> "NPC出生点ID不匹配"
                                else -> "matched"
                            }
                            ServerLog.add(
                                context,
                                "CSNpcDialog：npc=$npcSn step=$step quest=${state.questSn} state=${state.state} " +
                                    "goalType=${quest?.goalType ?: -1} expectedNpc=${quest?.npcSpawnSn ?: -1} " +
                                    "progress=${state.progress}/${quest?.need ?: 0} matched=$matched reason=$rejectReason"
                            )
                            if (matched) {
                                advanceQuest(output, roleId, state, 1, ::scheduleQuestCompletion)
                            }
                        }
                        CS_FINISH_QUEST_GOAL -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("推进任务前尚未登录角色")
                            val questSn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val goalSn = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val delta = (Proto.readVarintField(payload, 4) ?: 0L).toInt()
                            val state = database.ensureQuestState(roleId)
                            val quest = QuestCatalog.bySn(state.questSn)
                            val matched = quest != null && state.state == 1 && questSn == quest.sn && goalSn == quest.goalSn
                            val rejectReason = when {
                                quest == null -> "当前任务配置不存在"
                                state.state != 1 -> "任务状态不是进行中"
                                questSn != quest.sn -> "请求任务ID与当前任务不一致"
                                goalSn != quest.goalSn -> "请求目标ID与当前目标不一致"
                                else -> "matched"
                            }
                            ServerLog.add(
                                context,
                                "CSFinishQuestGoal：requestQuest=$questSn requestGoal=$goalSn delta=$delta " +
                                    "currentQuest=${state.questSn} state=${state.state} expectedGoal=${quest?.goalSn ?: -1} " +
                                    "goalType=${quest?.goalType ?: -1} progress=${state.progress}/${quest?.need ?: 0} " +
                                    "matched=$matched reason=$rejectReason"
                            )
                            if (matched) {
                                advanceQuest(output, roleId, state, if (delta > 0) delta else 1, ::scheduleQuestCompletion)
                            }
                        }
                        CS_ACCEPT_QUEST -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("接取任务前尚未登录角色")
                            val questSn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val state = database.ensureQuestState(roleId)
                            val quest = QuestCatalog.bySn(questSn)
                            val accepted = quest != null && questSn == state.questSn && state.state == 0
                            ServerLog.add(
                                context,
                                "CSAcceptQuest：request=$questSn current=${state.questSn} state=${state.state} " +
                                    "known=${quest != null} accepted=$accepted"
                            )
                            if (accepted) {
                                val updated = database.saveQuestState(roleId, quest!!.sn, 1, 0, System.currentTimeMillis() / 1000L)
                                ServerLog.add(context, "任务接取保存：quest=${updated.questSn} state=${updated.state} progress=${updated.progress}")
                                send(output, SC_UPDATE_QUEST, scUpdateQuest(updated))
                                send(output, SC_UPDATE_QUEST_GOAL, scUpdateQuestGoal(updated))
                            }
                        }
                        CS_SUBMIT_QUEST -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("提交任务前尚未登录角色")
                            val questSn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val updated = submitQuest(output, roleId, questSn, currentLevel, currentXp) { _, newMaxHp ->
                                synchronized(stateLock) {
                                    maxHp = newMaxHp
                                    currentHp = newMaxHp
                                }
                            }
                            currentLevel = updated.first
                            currentXp = updated.second
                        }
                        CS_GAME_OBJECT_TRIGGER -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("触发场景对象前尚未登录角色")
                            val objectId = Proto.readVarintField(payload, 1) ?: 0L
                            val response = Proto.message { int32(1, 0); int64(2, objectId) }
                            send(output, SC_GAME_OBJECT_TRIGGER, response)
                            ServerLog.add(context, "CSGameObjectTrigger：roleId=$roleId objectId=$objectId -> success")
                        }
                        CS_START_QING_GONG -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("轻功前尚未登录角色")
                            val qingGong = Proto.readBytesField(payload, 1) ?: byteArrayOf()
                            send(output, SC_START_QING_GONG, Proto.message { int64(1, roleId); bytes(2, qingGong) })
                            ServerLog.add(context, "CSStartQingGong：roleId=$roleId -> echo")
                        }
                        CS_MOVE_INPUT -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("移动前尚未登录角色")
                            // C# HandleMove echoes 60102 fields 1-4 in a 60103 frame, adding roleId/time.
                            val moveSync = MoveSyncProtocol.fromClient(roleId, payload)
                            // The source client's movement handler broadcasts 60103 to other
                            // scene peers; the moving client already predicts its own motion.
                            // Do not echo a server-built 60103 to its sender.
                            broadcastMoveSync(roleId, currentSceneSn, moveSync)
                            val position = Proto.readBytesField(payload, 1)
                            if (position != null) {
                                currentX = Proto.readFloatField(position, 1) ?: currentX
                                currentY = Proto.readFloatField(position, 2) ?: currentY
                                currentZ = Proto.readFloatField(position, 3) ?: currentZ
                                database.savePosition(roleId, currentX, currentY, currentZ)
                            }
                            // Dynamic monster enter/leave packets are temporarily withheld
                            // until DSceneUnit has been verified against the client schema.
                            publishPeerState(roleId)
                            ServerLog.add(context, "CSCharacterControllerMoveInput：roleId=$roleId pos=($currentX,$currentY,$currentZ) -> 已保存并同步给其他在线玩家")
                        }
                        CS_MOVE_STOP -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("停止移动前尚未登录角色")
                            val position = Proto.readBytesField(payload, 1)
                            if (position != null) {
                                currentX = Proto.readFloatField(position, 1) ?: currentX
                                currentY = Proto.readFloatField(position, 2) ?: currentY
                                currentZ = Proto.readFloatField(position, 3) ?: currentZ
                                database.savePosition(roleId, currentX, currentY, currentZ)
                            }
                            refreshSceneMonsters()
                            publishPeerState(roleId)
                            // C# HandleMoveStop broadcasts a zero-velocity 60103 endpoint correction to peers.
                            broadcastMoveSync(roleId, currentSceneSn, MoveSyncProtocol.stop(roleId, currentX, currentY, currentZ))
                            ServerLog.add(context, "CSCharacterControllerMoveStop：roleId=$roleId pos=($currentX,$currentY,$currentZ) -> 同屏零速度校正")
                        }
                        CS_SYNC_DIRECTION -> {
                            activeRoleId ?: throw IllegalStateException("同步朝向前尚未登录角色")
                            val direction = Proto.readBytesField(payload, 1)
                            if (direction != null) {
                                currentDirX = Proto.readFloatField(direction, 1) ?: currentDirX
                                currentDirY = Proto.readFloatField(direction, 2) ?: currentDirY
                                currentDirZ = Proto.readFloatField(direction, 3) ?: currentDirZ
                                val roleId = activeRoleId
                                // Keep the published scene snapshot in sync so peers entering view
                                // after this update receive the role's latest facing direction.
                                if (roleId != null) publishPeerState(roleId)
                                ServerLog.add(context, "角色朝向更新：roleId=$roleId msgId=$CS_SYNC_DIRECTION dir=($currentDirX,$currentDirY,$currentDirZ)")
                            } else {
                                ServerLog.add(context, "角色朝向消息缺少 field 1：payload=${payload.size} bytes")
                            }
                        }
                        CS_SYNC_POSITION -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("同步坐标前尚未登录角色")
                            val position = Proto.readBytesField(payload, 1)
                            if (position != null) {
                                currentX = Proto.readFloatField(position, 1) ?: currentX
                                currentY = Proto.readFloatField(position, 2) ?: currentY
                                currentZ = Proto.readFloatField(position, 3) ?: currentZ
                                database.savePosition(roleId, currentX, currentY, currentZ)
                            }
                            val arg = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                            val syncPosition = PositionSyncProtocol.response(roleId, currentX, currentY, currentZ, arg)
                            send(output, SC_SYNC_POSITION, syncPosition)
                            // Match ZxGame/Scene.cs: broadcast the same 60101 correction to every
                            // online peer in this scene, not only to the requesting connection.
                            peersInScene(currentSceneSn, roleId).forEach { peer ->
                                try {
                                    send(peer.output, SC_SYNC_POSITION, syncPosition)
                                } catch (e: Exception) {
                                    ServerLog.add(context, "位置同步广播失败：roleId=${peer.roleId} mover=$roleId ${e.message}")
                                }
                            }
                            refreshSceneMonsters()
                            publishPeerState(roleId)
                            ServerLog.add(context, "CSSynchronizePosition：roleId=$roleId pos=($currentX,$currentY,$currentZ) arg=$arg")
                        }
                        CS_SCENE_OBJECTS_IN_VIEW -> {
                            val loggedInRoleId = activeRoleId
                            val requestedRoleId = Proto.readVarintField(payload, 1)
                            if (loggedInRoleId == null) {
                                ServerLog.add(context, "拒绝 CSSceneObjectsInView：当前 TCP 会话尚未成功登录角色")
                            } else if (requestedRoleId == null || requestedRoleId != loggedInRoleId) {
                                ServerLog.add(context, "拒绝 CSSceneObjectsInView：请求角色 ID 不匹配，requested=$requestedRoleId active=$loggedInRoleId")
                            } else {
                                // Match ZxGame/Program.cs:60002 uses forceResend=true because
                                // the client clears ActorMgr during scene loading. The per-session
                                // visibility cache must not suppress the post-load 60003 monster burst.
                                if (sentMonsterIds.isNotEmpty()) {
                                    SceneMonsterVisibility.resetForSceneReady(sentMonsterIds)
                                    synchronized(monsterStateLock) {
                                        monsterHp.clear()
                                        deadMonsterIds.clear()
                                        monsterRespawnAt.clear()
                                    }
                                }
                                val counts = refreshSceneMonsters()
                                publishPeerState(loggedInRoleId)
                                sendScenePeers(output, currentSceneSn, loggedInRoleId)
                                // 30210 restores the persisted title selection before scene loading, but
                                // the title renderer is refreshed by 31436. Send that display-only
                                // notification after the client confirms its scene objects are ready.
                                // Unlike 31425, 31436 does not replay the wear action/toast.
                                val readyTitleState = runCatching {
                                    JSONObject(database.loadRoleData(loggedInRoleId, "title") ?: "{}")
                                }.getOrDefault(JSONObject())
                                val readyWearTitleSn = readyTitleState.optInt("Wearing", 0)
                                val readyMagicTitleSn = readyWearTitleSn.takeIf {
                                    it > 0 && readyTitleState.optBoolean("Magic", false)
                                } ?: 0
                                if (readyMagicTitleSn > 0) {
                                    send(output, SC_MAGIC_TITLE, Proto.message {
                                        int32(1, readyMagicTitleSn)
                                        bool(2, true)
                                    })
                                    ServerLog.add(
                                        context,
                                        "场景加载后刷新称号显示：roleId=$loggedInRoleId titleSn=$readyMagicTitleSn msgId=31436"
                                    )
                                }
                                ServerLog.add(context, "处理 CSSceneObjectsInView：roleId=$requestedRoleId scene=$currentSceneSn pos=($currentX,$currentZ)；新增 ${counts.first} 个怪物，移除 ${counts.second} 个")
                                if (!questBootstrapSent) {
                                    val questState = database.ensureQuestState(requestedRoleId)
                                    sendQuestSnapshot(output, questState)
                                    questBootstrapSent = true
                                }
                                send(output, SC_AFTER_ROLE_ENTER, byteArrayOf())
                            }
                        }
                        CS_QUERY_SCENE_SUB_LINE -> {
                            val roleId = activeRoleId
                            if (roleId == null) {
                                ServerLog.add(context, "拒绝 CSQuerySceneSubLine：当前 TCP 会话尚未成功登录角色")
                            } else {
                                val requestedSceneSn = Proto.readVarintField(payload, 1) ?: currentSceneSn.toLong()
                                val page = SubLineRequestPolicy.page(
                                    Proto.readVarintField(payload, 2) ?: 0L
                                )
                                val pageSize = SubLineRequestPolicy.pageSize(
                                    Proto.readVarintField(payload, 3) ?: 10L
                                )
                                if (SubLineRequestPolicy.matchesActiveScene(requestedSceneSn, currentSceneSn)) {
                                    val response = scQuerySceneSubLine(currentSceneSn, page, pageSize)
                                    ServerLog.add(context, "处理 CSQuerySceneSubLine：roleId=$roleId sceneSn=$requestedSceneSn page=$page pageSize=$pageSize lines=1")
                                    send(output, SC_QUERY_SCENE_SUB_LINE, response)
                                } else {
                                    ServerLog.add(context, "拒绝 CSQuerySceneSubLine：请求场景不匹配 requested=$requestedSceneSn active=$currentSceneSn")
                                }
                            }
                        }
                        CS_QUERY_SUB_LINE_LOAD -> {
                            val roleId = activeRoleId
                            if (roleId == null) {
                                ServerLog.add(context, "拒绝 CSQuerySubLineLoad：当前 TCP 会话尚未成功登录角色")
                            } else {
                                ServerLog.add(context, "处理 CSQuerySubLineLoad：roleId=$roleId scene=$currentSceneSn line=1")
                                send(output, SC_REFRESH_SUB_LINE_LOAD, scRefreshSubLineLoad())
                            }
                        }
                        CS_SOLO_BOSS_SWEEP_UP -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("个人首领扫荡前尚未登录角色")
                            val sn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val definition = bossSoloDefinitions.firstOrNull { it.sn == sn }
                            val config = dungeonQueryCatalog[sn]
                            val awardRows = definition?.let { bossSoloAwards[it.sureAward] }.orEmpty()
                            val result = bossSoloDungeonLedger.sweep(
                                roleId, currentLevel, definition, config, awardRows, bossSoloDailyMax,
                                System.currentTimeMillis() / 1000L
                            )
                            if (result.result == 0) {
                                result.balances.forEach { (currencyKey, balance) ->
                                    send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(currencyKey, balance))
                                }
                            }
                            send(output, SC_SOLO_BOSS_SWEEP_UP, Proto.message {
                                int32(1, sn)
                                int32(2, result.result)
                                int32(3, result.remaining)
                                if (result.result == 0) result.awards.forEach { award ->
                                    bytes(4, Proto.message {
                                        int32(1, award.currencyKey)
                                        int32(2, award.amount)
                                        int32(3, 0)
                                        int32(4, award.awardSn)
                                    })
                                }
                            })
                            ServerLog.add(context, "个人首领扫荡：roleId=$roleId sn=$sn result=${result.result} left=${result.remaining} awards=${result.awards.size}")
                        }
                        CS_GET_BOSS_SOLO_INFO -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询个人首领信息前尚未登录角色")
                            val snapshot = bossSoloDungeonLedger.personalInfo(
                                roleId, bossSoloDefinitions, dungeonQueryCatalog, bossSoloDailyMax
                            )
                            send(output, SC_GET_BOSS_SOLO_INFO, Proto.message {
                                int32(1, snapshot.dailyMax)
                                int32(2, snapshot.dailyUsed)
                                snapshot.rows.forEach { (sn, status) ->
                                    bytes(3, Proto.message {
                                        int32(1, sn)
                                        int32(2, status.times)
                                        if (status.passed) bool(3, true)
                                        if (status.todayPassed) bool(4, true)
                                        if (status.historyTime > 0L) int64(5, status.historyTime)
                                    })
                                }
                            })
                            ServerLog.add(context, "个人首领信息查询：roleId=$roleId rows=${snapshot.rows.size} daily=${snapshot.dailyUsed}/${snapshot.dailyMax}")
                        }
                        CS_QUERY_CHALLENGE_TOWER -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询挑战塔前尚未登录角色")
                            val (passed, todayMax) = challengeTowerLedger.query(roleId)
                            send(output, SC_QUERY_CHALLENGE_TOWER, Proto.message {
                                int32(1, passed)
                                int32(2, todayMax)
                            })
                        }
                        CS_START_DUNGEON -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("进入副本前尚未登录角色")
                            val sn = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                            val config = dungeonCatalog[sn]
                            val result = dungeonLedger.enter(roleId, currentLevel, sn, config)
                            if (result == 0 && config != null) {
                                val left = dungeonLedger.remaining(roleId, config)
                                val soloConfig = dungeonQueryCatalog[sn]
                                    ?: DungeonQueryDefinition(sn, config.maxTimes, config.type)
                                val solo = bossSoloDungeonLedger.info(roleId, soloConfig)
                                send(output, SC_SYNC_DUNGEON_TIMES, Proto.message {
                                    int32(1, config.type)
                                    bytes(2, Proto.message {
                                        int32(1, sn); int32(2, left)
                                        if (solo.passed) bool(3, true)
                                        if (solo.todayPassed) bool(4, true)
                                        if (solo.historyTime > 0L) int64(5, solo.historyTime)
                                    })
                                })
                                send(output, SC_ENTER_DUNGEON_CHECK, Proto.message {
                                    int32(1, sn)
                                    int64(2, System.currentTimeMillis())
                                })
                            }
                            send(output, SC_START_DUNGEON, Proto.message { int32(1, result) })
                            if (result == 0 && config != null) {
                                send(output, SC_QUERY_DUNGEON_INFO, Proto.message {
                                    bytes(1, Proto.message {
                                        int32(1, sn)
                                        int32(2, dungeonLedger.remaining(roleId, config))
                                        val soloConfig = dungeonQueryCatalog[sn]
                                            ?: DungeonQueryDefinition(sn, config.maxTimes, config.type)
                                        val solo = bossSoloDungeonLedger.info(roleId, soloConfig)
                                        if (solo.passed) bool(3, true)
                                        if (solo.todayPassed) bool(4, true)
                                        if (solo.historyTime > 0L) int64(5, solo.historyTime)
                                    })
                                })
                            }
                            ServerLog.add(context, "副本进入校验：roleId=$roleId sn=$sn level=$currentLevel result=$result")
                        }
                        CS_CONFIRM_DUNGEON -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("副本结算前尚未登录角色")
                            val confirm = (Proto.readVarintField(payload, 1) ?: 0L) != 0L
                            val ok = dungeonLedger.confirm(roleId, confirm)
                            if (ok) {
                                val updated = grantExperience(output, roleId, currentLevel, currentXp, 100) { _, newMaxHp ->
                                    synchronized(stateLock) {
                                        maxHp = newMaxHp
                                        currentHp = newMaxHp
                                    }
                                }
                                currentLevel = updated.first
                                currentXp = updated.second
                                val balance = database.addCurrency(roleId, 1103, 500L)
                                send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(1103, balance))
                            }
                            send(output, SC_CONFIRM_DUNGEON, Proto.message {
                                int32(1, if (ok) 0 else 1)
                                int64(2, roleId)
                                bool(3, confirm)
                            })
                            ServerLog.add(context, "副本结算：roleId=$roleId confirm=$confirm success=$ok")
                        }
                        CS_QUERY_DUNGEON_INFO -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询副本信息前尚未登录角色")
                            val requested = Proto.readRepeatedInt64Field(payload, 1).map { it.toInt() }.distinct()
                            send(output, SC_QUERY_DUNGEON_INFO, Proto.message {
                                requested.forEach { sn ->
                                    val config = dungeonQueryCatalog[sn] ?: return@forEach
                                    val solo = bossSoloDungeonLedger.info(roleId, config)
                                    bytes(1, Proto.message {
                                        int32(1, sn)
                                        int32(2, solo.times)
                                        if (solo.passed) bool(3, true)
                                        if (solo.todayPassed) bool(4, true)
                                        if (solo.historyTime > 0L) int64(5, solo.historyTime)
                                    })
                                }
                            })
                        }
                        CS_QUERY_DUNGEON_INSTANCE -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("查询副本实例前尚未登录角色")
                            send(output, SC_QUERY_DUNGEON_INSTANCE, Proto.message { int64(4, -1L) })
                            ServerLog.add(context, "副本实例状态：roleId=$roleId status=NONE（与原版C#一致）")
                        }
                        CS_GET_MAGIC_INFO -> {
                            val roleId = activeRoleId
                            if (roleId == null) {
                                ServerLog.add(context, "拒绝 CSGetMagicInfo：当前 TCP 会话尚未成功登录角色")
                            } else {
                                val role = database.findRoleById(roleId)
                                if (role == null) {
                                    ServerLog.add(context, "拒绝 CSGetMagicInfo：角色记录不存在 roleId=$roleId")
                                } else {
                                    ServerLog.add(context, "处理 CSGetMagicInfo：roleId=$roleId，返回已配置的初始技能槽")
                                    sendMagicSnapshots(output, roleId)
                                }
                            }
                        }
                        CS_MAGIC_WRAPPER_LEARN -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("武学学习前尚未登录角色")
                            val request = decodeMagicWrapperLearnRequest(payload)
                            val result = if (request == null) {
                                "请求字段无效"
                            } else {
                                val role = database.findRoleById(roleId)
                                val target = MagicCatalog.getBySkillIdAndLevel(context, request.skillId, request.nextLevel)
                                when {
                                    role == null -> "角色不存在"
                                    target == null -> "客户端原始配置不存在 skillId=${request.skillId} level=${request.nextLevel}"
                                    else -> {
                                        val currentMagic = database.listMagicLevels(roleId)
                                        val currentAddition = database.listMagicAdditionLevels(roleId)
                                        val allDefinitions = MagicCatalog.all(context)
                                        val definitionsBySn = allDefinitions.associateBy { it.sn }
                                        val learned = currentMagic.mapNotNull { (sn, level) ->
                                            val base = definitionsBySn[sn] ?: return@mapNotNull null
                                            // GetMagicUpPoint skips a learned entry when its exact skillId/level config is absent.
                                            MagicCatalog.getBySkillIdAndLevel(context, base.skillId, level)
                                        }
                                        val sameSkillRows = currentMagic.filter { (sn, _) ->
                                            definitionsBySn[sn]?.skillId == request.skillId
                                        }
                                        val currentEntry = sameSkillRows.entries.singleOrNull()
                                        val currentLevel = currentEntry?.value ?: 0
                                        // 32942 carries the requested wrapper level. The next learned
                                        // wrapper is the next configured level, not requireLevel (which
                                        // is a character/prerequisite condition threshold).
                                        val currentConfigLevel = currentLevel.takeIf { it > 0 } ?: 1
                                        val currentConfig = MagicCatalog.getBySkillIdAndLevel(
                                            context, request.skillId, currentConfigLevel
                                        )
                                        val additionLevel = currentAddition[request.skillId] ?: 0
                                        val expectedNextLevel = currentLevel + 1
                                        val roleTransJobNum = ProfessionCatalog.transJobNum(context, role.profession)
                                        val condition = when {
                                            sameSkillRows.size > 1 -> MagicLearningConditions.Result.TARGET_LEVEL_UNAVAILABLE
                                            currentConfig == null || expectedNextLevel <= 0 ||
                                                request.nextLevel != expectedNextLevel ->
                                                MagicLearningConditions.Result.TARGET_LEVEL_UNAVAILABLE
                                            !MagicLearningConditions.canAdvance(
                                                currentLevel,
                                                additionLevel,
                                                currentConfig.maxLevel
                                            ) ->
                                                MagicLearningConditions.Result.TARGET_LEVEL_UNAVAILABLE
                                            else -> MagicLearningConditions.evaluate(
                                                target = target,
                                                requestedTargetLevel = request.nextLevel,
                                                roleLevel = role.level,
                                                transJobNum = roleTransJobNum,
                                                learned = learned,
                                                definitionsBySn = definitionsBySn,
                                                additionLevelsBySkillId = currentAddition
                                            )
                                        }
                                        val availablePoints = target.takeIf { condition == MagicLearningConditions.Result.ALLOWED }?.let { config ->
                                            val base = MagicProgressionCatalog.basePoints(context, role.level, config.skillType)
                                            if (base == null) null else {
                                                val invested = MagicProgressionCatalog.clientInvestedPoints(
                                                    config.skillType,
                                                    config.jobLevel - 1,
                                                    learned,
                                                    currentAddition
                                                )
                                                MagicProgressionCatalog.clientAvailablePoints(base, invested.total)
                                            }
                                        }
                                        val finalCondition = when {
                                            condition != MagicLearningConditions.Result.ALLOWED -> condition
                                            availablePoints == null || availablePoints <= 0 ->
                                                MagicLearningConditions.Result.NO_AVAILABLE_POINTS
                                            else -> MagicLearningConditions.Result.ALLOWED
                                        }
                                        if (finalCondition != MagicLearningConditions.Result.ALLOWED) {
                                            "学习条件不满足：$finalCondition"
                                        } else {
                                            val nextMagic = currentMagic.toMutableMap()
                                            sameSkillRows.keys.forEach { nextMagic.remove(it) }
                                            nextMagic[target.sn] = request.nextLevel
                                            val committed = database.tryReplaceMagicLearningState(
                                                roleId,
                                                currentMagic,
                                                nextMagic,
                                                currentAddition,
                                                currentAddition
                                            )
                                            if (!committed) {
                                                "学习状态并发冲突或数据库提交失败"
                                            } else {
                                                val slotPayload = Proto.message {
                                                    int32(1, 0)
                                                    bytes(2, Proto.message {
                                                        int32(1, target.skillId)
                                                        int32(2, request.nextLevel)
                                                        bool(3, true)
                                                        int32(4, target.sn)
                                                        bool(5, false)
                                                    })
                                                }
                                                send(
                                                    output,
                                                    32943,
                                                    encodeScMagicWrapperLearn(slotPayload, emptyList(), currentAddition)
                                                )
                                                sendMagicSnapshots(output, roleId)
                                                ServerLog.add(
                                                    context,
                                                    "武学学习成功：roleId=$roleId skillId=${request.skillId} " +
                                                        "level=${request.nextLevel} wrapperSN=${target.sn} " +
                                                        "transJobNum=$roleTransJobNum"
                                                )
                                                "成功"
                                            }
                                        }
                                    }
                                }
                            }
                            if (result != "成功") {
                                // 32943 has no result-code field; an empty field-1 MagicSlot can crash
                                // the client's OnSCMagicWrapperLearn -> AddZhuXianMagic path.
                                // Reject silently at protocol level and retain the detailed server log.
                                val learningDiagnostics = if (request != null) {
                                    val currentMagic = database.listMagicLevels(roleId)
                                    val sameRows = currentMagic.filter { (sn, _) ->
                                        MagicCatalog.get(context, sn)?.skillId == request.skillId
                                    }
                                    val currentLevel = sameRows.entries.singleOrNull()?.value ?: 0
                                    val configLevel = currentLevel.takeIf { it > 0 } ?: 1
                                    val currentConfig = MagicCatalog.getBySkillIdAndLevel(context, request.skillId, configLevel)
                                    val additionLevel = database.getMagicAdditionLevel(roleId, request.skillId) ?: 0
                                    val expectedNext = currentConfig?.requireLevel?.minus(additionLevel)
                                    " skillId=${request.skillId} requestedLevel=${request.nextLevel} " +
                                        "currentLevel=$currentLevel wrapperSN=${sameRows.entries.singleOrNull()?.key ?: 0} " +
                                        "currentConfigRequireLevel=${currentConfig?.requireLevel ?: -1} " +
                                        "currentConfigMaxLevel=${currentConfig?.maxLevel ?: -1} " +
                                        "additionLevel=$additionLevel expectedNextLevel=${expectedNext ?: -1} " +
                                        "targetExists=${MagicCatalog.getBySkillIdAndLevel(context, request.skillId, request.nextLevel) != null} " +
                                        "matchingRows=${sameRows.size}"
                                } else ""
                                ServerLog.add(
                                    context,
                                    "武学学习拒绝：roleId=$roleId reason=$result$learningDiagnostics " +
                                        "payload=${payload.take(24).joinToString("") { "%02X".format(it.toInt() and 0xFF) }}"
                                )
                            }
                        }
                        CS_MAGIC_LEVELUP -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("技能升级前尚未登录角色")
                            val magicSn = Proto.readVarintField(payload, 1)?.toInt() ?: 0
                            val group = MagicCostCatalog.group(context, magicSn)
                            val rows = if (group > 0) MagicCostCatalog.rows(context, group) else emptyList()
                            val result = when {
                                !database.hasMagicLevel(roleId, magicSn) -> 1
                                rows.isEmpty() || rows.none { it.level == database.getMagicLevel(roleId, magicSn) } -> 1
                                else -> {
                                    val level = database.getMagicLevel(roleId, magicSn)
                                    val maxLevel = (rows.maxOfOrNull { it.level } ?: 0) + 1
                                    if (level >= maxLevel) {
                                        3
                                    } else {
                                        val costs = MagicCostCatalog.costsForLevel(rows, level)
                                        val enough = costs.all { (key, amount) -> database.getCurrency(roleId, key) >= amount }
                                        if (!enough) {
                                            2
                                        } else if (database.tryUpgradeMagic(roleId, magicSn, level, costs)) {
                                            costs.keys.sorted().forEach { key ->
                                                send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(key, database.getCurrency(roleId, key)))
                                            }
                                            0
                                        } else {
                                            2
                                        }
                                    }
                                }
                            }
                            send(output, 32904, Proto.message { int32(1, result) })
                            if (result == 0) {
                                sendMagicSnapshots(output, roleId)
                                ServerLog.add(context, "技能升级成功：roleId=$roleId magicSn=$magicSn group=$group -> level=${database.getMagicLevel(roleId, magicSn)}")
                            } else {
                                ServerLog.add(context, "技能升级拒绝：roleId=$roleId magicSn=$magicSn group=$group result=$result")
                            }
                        }
                        CS_MAGIC_EQUIP -> {
                            val roleId = activeRoleId ?: throw IllegalStateException("技能装配前尚未登录角色")
                            val rawRequested = Proto.readRepeatedInt32Field(payload, 1)
                            val group = Proto.readVarintField(payload, 2)?.toInt() ?: 0
                            // Cultivate groups 5/6/7 use nine cells. Ordinary programmes
                            // 1/2 always use the fixed ten-slot layout, padding omitted tail empties.
                            if (MagicTreasureCultivateEquip.isRequest(group, rawRequested.size, magicSlotLimit)) {
                                // Cultivate groups are identified by their protocol group,
                                // not by repeated-field length. Restore omitted trailing empties.
                                val requested = if (rawRequested.size <= 9) {
                                    rawRequested + List(9 - rawRequested.size) { -1 }
                                } else rawRequested
                                val result = handleMagicTreasureCultivateEquip(roleId, group, requested)
                                send(output, 32908, scMagicTreasureEquipAck(roleId, group, result))
                                ServerLog.add(
                                    context,
                                    "法宝培养技能装配${if (result == 0) "保存" else "拒绝"}：" +
                                        "roleId=$roleId itemSlot=311 group=$group result=$result skills=$requested"
                                )
                            } else {
                                val requested = normalizeMagicEquipRequestSlots(rawRequested)
                                val learnedLevels = database.listMagicLevels(roleId).filterValues { it >= 1 }
                                val learnedWrapperSns = learnedLevels.keys
                                val intrinsic = intrinsicMagicSkillLevels(roleId)
                                val availableWrapperSns = learnedWrapperSns + intrinsic.keys
                                val learnedAndIntrinsicBySkillId = resolveLearnedWrapperBySkillId(
                                    (learnedWrapperSns.mapNotNull { sn ->
                                        MagicCatalog.get(context, sn)?.let { definition ->
                                            Triple(definition.skillId, sn, definition.level)
                                        }
                                    } + intrinsic.map { (sn, pair) ->
                                        Triple(pair.first, sn, pair.second)
                                    })
                                )
                                val resolvedWrapperSns = resolveMagicEquipRequestSns(
                                    requested, availableWrapperSns, learnedAndIntrinsicBySkillId
                                )
                                // Ordinary martial slots accept learned skills and intrinsic skills
                                // supplied by the currently worn slot-311 magic treasure.
                                val result = if (resolvedWrapperSns == null) 1 else {
                                    handleMagicEquip(roleId, currentLevel, group, resolvedWrapperSns, intrinsic)
                                }
                                send(output, 32908, scMagicEquipAck(roleId, group, result))
                                if (result == 0) {
                                    sendMagicSnapshots(output, roleId)
                                    ServerLog.add(
                                        context,
                                        "技能装配保存：roleId=$roleId group=$group clientSkills=$requested wrapperSNs=$resolvedWrapperSns"
                                    )
                                } else {
                                    ServerLog.add(
                                        context,
                                        "技能装配拒绝：roleId=$roleId group=$group result=$result " +
                                            "clientSkills=$requested wrapperSNs=$resolvedWrapperSns"
                                    )
                                }
                            }
                        }
                        CS_CLIENT_PATCH_TEST -> {
                            val sequence = Proto.readVarintField(payload, 1)?.toInt() ?: 0
                            val requestText = Proto.readStringField(payload, 2).orEmpty()
                            ServerLog.add(context, "处理 CSClientPatchTest：sequence=$sequence textLength=${requestText.length}")
                            send(output, SC_CLIENT_PATCH_TEST, scClientPatchTest(sequence))
                        }
                        else -> {
                            // Source-faithful ProtocolMap fallback: only mapped client requests get a reply.
                            if (PROTOCOL_PACKET_TRACE) {
                                val payloadHex = payload.take(32).joinToString("") { "%02X".format(it.toInt() and 0xFF) }
                                val truncated = if (payload.size > 32) "..." else ""
                                ServerLog.add(context, "暂未实现客户端消息 msgId=$messageId payload=${payload.size} bytes hex=$payloadHex$truncated")
                            }
                            ProtocolReplyMap.reply(context, messageId, payload)?.let { reply ->
                                send(output, reply.scId, reply.body)
                            }
                        }
                    }
                }
            } catch (e: SocketTimeoutException) {
                ServerLog.add(context, "线路超时：conn=$sessionId roleId=${activeRoleId ?: boundRoleId ?: 0L} idleMs=${if (lastInboundAtMs > 0L) System.currentTimeMillis()-lastInboundAtMs else -1L} lastMsgId=$lastInboundMessageId rxFrames=$inboundFrameCount socketClosed=${client.isClosed}")
            } catch (e: EOFException) {
                ServerLog.add(context, "线路对端正常关闭输入：conn=$sessionId roleId=${activeRoleId ?: boundRoleId ?: 0L} rxFrames=$inboundFrameCount lastMsgId=$lastInboundMessageId")
            } catch (e: SocketException) {
                ServerLog.add(context, "线路Socket异常：conn=$sessionId roleId=${activeRoleId ?: boundRoleId ?: 0L} rxFrames=$inboundFrameCount lastMsgId=$lastInboundMessageId closed=${client.isClosed} error=${e.message}")
            } catch (e: Exception) {
                ServerLog.add(context, "线路会话异常：conn=$sessionId roleId=${activeRoleId ?: boundRoleId ?: 0L} rxFrames=$inboundFrameCount lastMsgId=$lastInboundMessageId type=${e.javaClass.simpleName} error=${e.message}")
            } finally {
                // Pending drop IDs are connection-local presentation state and must not
                // remain reachable after disconnect, logout, or role replacement.
                pendingDrops.clear()
                outputConnectionIds.remove(output)
                ServerLog.add(context, "线路会话结束：conn=$sessionId activeRole=${activeRoleId ?: 0L} boundRole=${boundRoleId ?: 0L} rxFrames=$inboundFrameCount lastMsgId=$lastInboundMessageId socketConnected=${client.isConnected} socketClosed=${client.isClosed} inputShutdown=${client.isInputShutdown} outputShutdown=${client.isOutputShutdown}")
                // Only the currently registered socket may persist. A superseded connection
                // must never write stale HP/MP, XP, level or position over the new session.
                val roleId = boundRoleId
                if (roleId != null && onlineRoleSockets.remove(roleId, client)) {
                    onlinePeers.remove(roleId)?.let { broadcastPeerLeave(it) }
                    // Refresh online/offline indicators for the remaining party members.
                    pushPartyPanel(partyLedger.teamFor(roleId))
                    onlineMonsterViews.remove(roleId, sentMonsterIds)
                    onlineDropViews.remove(roleId, sentDropIds)
                    try {
                        check(database.saveRoleProgress(
                            roleId, currentLevel, currentXp.coerceAtLeast(0f),
                            currentHp.coerceAtLeast(0f), currentMp.coerceAtLeast(0f)
                        )) { "角色进度行不存在或存档参数非法" }
                        database.setCurrency(roleId, 1104, currentXp.toLong().coerceAtLeast(0L))
                        database.savePosition(roleId, currentX, currentY, currentZ)
                        ServerLog.add(context, "角色断线状态已保存：roleId=$roleId level=$currentLevel xp=$currentXp scene=$currentSceneSn")
                    } catch (e: Exception) {
                        ServerLog.add(context, "角色断线存档失败：roleId=$roleId ${e.message}")
                    }
                }
            }
        }
        sockets.remove(socket)
        ServerLog.add(context, "游戏 TCP 客户端断开")
    }

    private fun peersInScene(sceneSn: Int, exceptRoleId: Long, lineId: Int = onlinePeers[exceptRoleId]?.lineId ?: 1): List<OnlinePeerState> =
        onlinePeers.values.filter { it.roleId != exceptRoleId && it.sceneSn == sceneSn && it.lineId == lineId && it.socket.isConnected && !it.socket.isClosed }

    /**
     * Emit one compact diagnostic after a successful equipment change. This records the
     * persisted client slot IDs and the exact DHumanModel payload size without changing
     * the wire response; it lets a real client test distinguish missing persistence from
     * a model-render/update problem.
     */
    private fun logEquipmentModelState(roleId: Long, sceneSn: Int, action: String) {
        val equipped = database.listEquipment(roleId).sortedBy { it.slotId }
        val slots = equipped.joinToString(",") {
            "${it.slotId}:${it.itemSn}:${it.itemId}:${it.refineLevel}"
        }.ifEmpty { "empty" }
        val modelBytes = scHumanModel(roleId).size
        ServerLog.add(
            context,
            "装备模型数据：action=$action roleId=$roleId scene=$sceneSn equippedCount=${equipped.size} slots=[$slots] humanModelBytes=$modelBytes"
        )
    }

    /** Source Equip.BroadcastModelUpdate also notifies every other player in the same scene. */
    private fun broadcastEquipmentModel(roleId: Long, sceneSn: Int) {
        val peers = peersInScene(sceneSn, roleId)
        if (peers.isEmpty()) return
        val body = scSceneRoleUpdate(roleId)
        peers.forEach { peer ->
            try {
                send(peer.output, SC_SCENE_ROLE_UPDATE, body)
            } catch (e: Exception) {
                ServerLog.add(context, "装备外观同步失败：targetRoleId=$roleId recipientRoleId=${peer.roleId} ${e.message}")
            }
        }
        ServerLog.add(context, "装备外观同步：roleId=$roleId scene=$sceneSn recipients=${peers.size}")
    }

    private fun peerRole(peer: OnlinePeerState): ScenePeerProtocol.Role = ScenePeerProtocol.Role(
        peer.roleId, peer.name, peer.profession, peer.level,
        peer.hp, peer.maxHp, peer.mp, peer.maxMp, peer.xp,
        peer.x, peer.y, peer.z, peer.dirX, peer.dirY, peer.dirZ,
        scHumanModel(peer.roleId)
    )

    private fun broadcastPeerEnter(joined: OnlinePeerState) {
        val peers = peersInScene(joined.sceneSn, joined.roleId, joined.lineId)
        if (peers.isEmpty()) return
        val body = ScenePeerProtocol.enterView(listOf(peerRole(joined)))
        peers.forEach { peer ->
            try { send(peer.output, SC_SCENE_OBJECT_ENTER_VIEW, body) }
            catch (e: Exception) { ServerLog.add(context, "同伴入场广播失败：roleId=${peer.roleId} ${e.message}") }
        }
        ServerLog.add(context, "同伴入场广播：roleId=${joined.roleId} scene=${joined.sceneSn} recipients=${peers.size}")
    }

    private fun sceneDummyRole(role: GameDatabase.Role): ScenePeerProtocol.Role {
        val position = database.getPosition(role.id)
            ?: error("场景展示角色缺少位置：roleId=${role.id}")
        val attributes = roleAttributes(role.level, role.id).toMap()
        val maxHp = attributes[10] ?: 150f
        val maxMp = attributes[710] ?: 120f
        val progress = database.getRoleProgress(role.id)
        return ScenePeerProtocol.Role(
            role.id, role.name, role.profession, role.level,
            maxHp, maxHp, maxMp, maxMp, progress?.xp ?: 0f,
            position.x, position.y, position.z, 0f, 0f, 1f,
            scHumanModel(role.id)
        )
    }

    private fun sendScenePeers(output: OutputStream, sceneSn: Int, exceptRoleId: Long) {
        val livePeers = peersInScene(sceneSn, exceptRoleId).map(::peerRole)
        val fixturePeers = if (sceneSn == 301) runCatching {
            database.ensureSceneDummyFixtures(context)
            database.listSceneDummyRoles(sceneSn).filter { it.id != exceptRoleId }.map(::sceneDummyRole)
        }.onFailure {
            ServerLog.add(context, "场景展示角色初始化失败：scene=${sceneSn} ${it.message}")
        }.getOrDefault(emptyList()) else emptyList()
        val peers = ScenePeerProtocol.mergeRoles(livePeers, fixturePeers)
        if (peers.isEmpty()) return
        send(output, SC_SCENE_OBJECT_ENTER_VIEW, ScenePeerProtocol.enterView(peers))
        ServerLog.add(
            context,
            "场景同伴快照：scene=${sceneSn} self=${exceptRoleId} live=${livePeers.size} fixtures=${fixturePeers.size} total=${peers.size}"
        )
    }

    private fun broadcastMoveSync(moverRoleId: Long, sceneSn: Int, payload: ByteArray) {
        val peers = peersInScene(sceneSn, moverRoleId)
        peers.forEach { peer ->
            try { send(peer.output, SC_MOVE_SYNC, payload) }
            catch (e: Exception) { ServerLog.add(context, "玩家移动同步广播失败：roleId=${peer.roleId} mover=$moverRoleId ${e.message}") }
        }
        if (peers.isNotEmpty()) ServerLog.add(context, "玩家移动同步：mover=$moverRoleId scene=$sceneSn recipients=${peers.size}")
    }

    private fun broadcastPeerLeave(left: OnlinePeerState) {
        val peers = peersInScene(left.sceneSn, left.roleId, left.lineId)
        if (peers.isEmpty()) return
        val body = ScenePeerProtocol.leaveView(listOf(left.roleId))
        peers.forEach { peer ->
            try { send(peer.output, SC_SCENE_OBJECT_LEAVE_VIEW, body) }
            catch (e: Exception) { ServerLog.add(context, "同伴离场广播失败：roleId=${peer.roleId} ${e.message}") }
        }
        ServerLog.add(context, "同伴离场广播：roleId=${left.roleId} scene=${left.sceneSn} recipients=${peers.size}")
    }

    private fun sendMailList(roleId: Long, output: OutputStream) {
        val now = System.currentTimeMillis() / 1000L
        val delivered = database.deliverUnionAuctionOutboxToMail(roleId, now)
        val root = org.json.JSONObject(database.loadRoleData(roleId, "mail") ?: "{}")
        val mails = root.optJSONArray("Mails") ?: org.json.JSONArray()
        val byType = (0 until mails.length()).mapNotNull { mails.optJSONObject(it) }
            .groupBy { it.optInt("Type", 1) }.toSortedMap()
        send(output, 30401, Proto.message {
            byType.forEach { (type, rows) ->
                bytes(1, Proto.message {
                    rows.forEach { mail ->
                        bytes(1, Proto.message {
                            val mailId = mail.optLong("Id", 0L)
                            int64(1, mailId)
                            string(2, mail.optString("From", ""))
                            int32(3, if (mail.optBoolean("Claimed", false)) 2 else if (mail.optBoolean("Read", false)) 1 else 0)
                            string(4, mail.optString("Title", ""))
                            string(5, mail.optString("Content", ""))
                            val attachments = mail.optJSONArray("Items") ?: org.json.JSONArray()
                            for (index in 0 until attachments.length()) {
                                val item = attachments.optJSONObject(index) ?: continue
                                val sn = item.optInt("Sn", 0)
                                val count = item.optInt("Num", 0)
                                if (sn <= 0 || count <= 0) continue
                                bytes(6, Proto.message {
                                    int64(1, sn.toLong())
                                    int32(2, sn)
                                    int32(3, count)
                                    int32(7, 1)
                                })
                            }
                            // The source DMail contract has no copper field. Copper-only
                            // messages use a synthetic DItem attachment with currency SN 1103.
                            if (attachments.length() == 0 && mail.optLong("Copper", 0L) > 0L) {
                                bytes(6, Proto.message {
                                    int64(1, 1103L)
                                    int32(2, 1103)
                                    int32(3, mail.optLong("Copper", 0L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
                                    int32(7, 1)
                                })
                            }
                            int64(7, mail.optLong("Date", 0L))
                            int32(8, 1)
                            int64(11, mail.optLong("EndTime", 0L))
                            int32(12, mail.optInt("MailType", 1))
                        })
                    }
                    int32(2, type)
                    bool(3, true)
                })
            }
        })
        ServerLog.add(context, "邮件列表推送：roleId=$roleId count=${mails.length()} auctionDelivered=$delivered")
    }


    private fun isPartyMessage(id: Int): Boolean = id in setOf(
        30601, 30603, 30605, 30607, 30609, 30611, 30616, 30618, 30626, 30628, 30647, 30656, 30658, 30666, 30672, 30696, 30635, 30653, 30620, 30629, 30630, 30667, 30669, 30679, 30681, 30683, 30685, 30689, 30691, 30693, 30554, 61409
    )

    private fun persistPartyLedger() {
        check(database.saveServerData("parties", partyLedger.encode())) { "party ledger persistence failed" }
    }

    private fun persistSharedDropLedger() {
        check(database.saveSharedDropLedger(sharedDropLedger.encode())) { "shared drop ledger persistence failed" }
    }

    private fun partyMemberPayload(team: PartyLedger.Team, roleId: Long, index: Int): ByteArray {
        val peer = onlinePeers[roleId]
        val role = database.findRoleById(roleId)
        val name = peer?.name ?: role?.name ?: "侠客$roleId"
        val level = peer?.level ?: role?.level ?: 1
        val profession = peer?.profession ?: role?.profession ?: 1
        return Proto.message {
            int64(1, team.id); int64(2, roleId); int32(3, level); string(4, name)
            int32(9, index); int32(10, if (peer != null && !peer.socket.isClosed) 1 else 0)
            int32(11, if (roleId == team.leaderId) 3 else team.followStates[roleId] ?: 0)
            int32(12, team.voiceStates[roleId] ?: 1)
            float32(13, peer?.hp ?: 150f); float32(14, peer?.maxHp ?: 150f); int32(15, profession)
        }
    }

    private fun partyTeamInfo(team: PartyLedger.Team): ByteArray = Proto.message {
        bytes(1, Proto.message {
            int64(1, team.id); int64(2, team.leaderId); bool(3, team.applyAuto)
            int32(4, team.goalSn); int32(5, 5); int32(8, team.minLevel); int32(9, team.maxLevel)
            bool(10, team.openRobot); int32(11, team.teamType)
            team.viceLeaders.forEach { int64(12, it) }
            string(13, team.name); string(14, team.password); int32(15, team.pickFlag)
        })
        team.members.forEachIndexed { index, roleId -> bytes(2, partyMemberPayload(team, roleId, index + 1)) }
    }

    private fun partyPanel(team: PartyLedger.Team?): ByteArray = Proto.message {
        int64(1, team?.id ?: 0L)
        team?.members?.forEachIndexed { index, roleId -> bytes(2, partyMemberPayload(team, roleId, index + 1)) }
    }

    private fun sendPartyPanel(roleId: Long) {
        val team = synchronized(partyLedgerLock) { partyLedger.teamFor(roleId) }
        val payload = partyPanel(team)
        onlinePeers[roleId]?.let { peer ->
            try { send(peer.output, 30695, Proto.message { int64(1, team?.id ?: 0L) }); send(peer.output, 30697, payload) } catch (_: Exception) { }
        }
    }

    private fun pushPartyPanel(team: PartyLedger.Team?) {
        if (team == null) return
        val payload = partyPanel(team)
        team.members.forEach { roleId ->
            onlinePeers[roleId]?.let { peer ->
                try { send(peer.output, 30695, Proto.message { int64(1, team.id) }); send(peer.output, 30697, payload) } catch (_: Exception) { }
            }
        }
    }

    private fun sendPartyToRole(roleId: Long, messageId: Int, payload: ByteArray) {
        onlinePeers[roleId]?.let { peer -> try { send(peer.output, messageId, payload) } catch (_: Exception) { } }
    }

    private fun handlePartyMessage(messageId: Int, payload: ByteArray, roleId: Long, output: OutputStream) {
        synchronized(partyLedgerLock) {
            when (messageId) {
                30601 -> {
                    val team = partyLedger.create(roleId,
                        (Proto.readVarintField(payload, 2) ?: 0L).toInt(),
                        (Proto.readVarintField(payload, 3) ?: 1L).toInt(),
                        (Proto.readVarintField(payload, 4) ?: 99L).toInt(),
                        Proto.readStringField(payload, 8).orEmpty().ifBlank { "队伍" })
                    if (team != null) persistPartyLedger()
                    send(output, 30602, Proto.message {
                        int32(1, if (team == null) 1 else 0)
                        if (team != null) bytes(2, partyTeamInfo(team))
                        bool(3, Proto.readVarintField(payload, 6) == 1L)
                    })
                    pushPartyPanel(team)
                }
                30603, 30672 -> {
                    val ids = if (messageId == 30603)
                        ProtoWireRuntime.repeatedInt64(ProtoWireRuntime.decode(payload), 2)
                    else listOf(Proto.readVarintField(payload, 1) ?: 0L)
                    val applied = mutableListOf<Long>()
                    val joined = mutableListOf<PartyLedger.Team>()
                    ids.forEach { id ->
                        val target = partyLedger.team(id)
                        val joinedTeam = if (messageId == 30603 && target?.autoAccept == true)
                            partyLedger.join(id, roleId) else null
                        if (joinedTeam != null) {
                            applied.add(id)
                            joined.add(joinedTeam)
                        } else if (partyLedger.apply(id, roleId) != null) {
                            applied.add(id)
                        }
                    }
                    if (applied.isNotEmpty()) persistPartyLedger()
                    send(output, 30604, Proto.message {
                        int32(1, 0); ids.forEach { int64(2, it) }
                    })
                    joined.forEach { team ->
                        sendPartyToRole(roleId, 30661, Proto.message { bytes(1, partyTeamInfo(team)) })
                        team.members.filter { it != roleId }.forEach { member ->
                            sendPartyToRole(member, 30664, Proto.message {
                                bytes(1, partyMemberPayload(team, roleId, team.members.indexOf(roleId) + 1))
                            })
                        }
                        pushPartyPanel(team)
                    }
                    applied.filter { id -> joined.none { it.id == id } }.forEach { id ->
                        val leader = partyLedger.team(id)?.leaderId ?: 0L
                        sendPartyToRole(leader, 30654, Proto.message {
                            bytes(1, Proto.message {
                                int32(1, 1); int64(2, roleId)
                                int32(3, onlinePeers[roleId]?.level ?: database.findRoleById(roleId)?.level ?: 1)
                                string(4, onlinePeers[roleId]?.name ?: database.findRoleById(roleId)?.name.orEmpty())
                                int32(9, onlinePeers[roleId]?.profession ?: database.findRoleById(roleId)?.profession ?: 1)
                            })
                        })
                    }
                }
                30607 -> {
                    val applicant = Proto.readVarintField(payload, 1) ?: 0L
                    val agree = Proto.readVarintField(payload, 2) == 1L
                    val team = partyLedger.teamFor(roleId)
                    val updated = if (team != null) partyLedger.approve(team.id, roleId, applicant, agree) else null
                    if (updated != null) persistPartyLedger()
                    send(output, 30608, Proto.message { int32(1, if (updated == null) 1 else 0); int64(2, applicant) })
                    if (updated != null && agree && applicant in updated.members) {
                        sendPartyToRole(applicant, 30661, Proto.message { bytes(1, partyTeamInfo(updated)) })
                        pushPartyPanel(updated)
                    }
                }
                30609 -> send(output, 30610, Proto.message { int32(1, 0); int32(2, 1) })
                30611 -> {
                    val invited = Proto.readVarintField(payload, 1) ?: 0L
                    val inviteType = (Proto.readVarintField(payload, 2) ?: 1L).toInt()
                    val team = partyLedger.teamFor(roleId)
                    val inviteeTeam = partyLedger.teamFor(invited)
                    send(output, 30612, Proto.message {
                        int32(1, if (team == null) 1 else 0)
                        int64(2, invited)
                        string(3, onlinePeers[invited]?.name ?: database.findRoleById(invited)?.name.orEmpty())
                    })
                    if (team != null && inviteeTeam == null && team.members.size < 5) {
                        if (inviteType == 2 && roleId != team.leaderId) {
                            sendPartyToRole(team.leaderId, 30665, Proto.message {
                                int64(1, invited)
                                string(2, onlinePeers[invited]?.name ?: database.findRoleById(invited)?.name.orEmpty())
                                int64(3, roleId)
                                int32(4, onlinePeers[invited]?.level ?: database.findRoleById(invited)?.level ?: 1)
                                int32(5, onlinePeers[invited]?.profession ?: database.findRoleById(invited)?.profession ?: 1)
                                int32(6, onlinePeers[invited]?.profession ?: database.findRoleById(invited)?.profession ?: 1)
                            })
                        } else {
                            sendPartyToRole(invited, 30610, Proto.message { int32(1, 0); int32(2, 1); int64(4, team.id) })
                        }
                    }
                }
                30656 -> {
                    val invited = Proto.readVarintField(payload, 1) ?: 0L
                    val team = partyLedger.teamFor(roleId)
                    val targetOnline = onlinePeers[invited]
                    if (team != null && team.members.size < 5 && targetOnline != null && partyLedger.teamFor(invited) == null) {
                        sendPartyToRole(invited, 30657, Proto.message {
                            string(2, onlinePeers[roleId]?.name ?: database.findRoleById(roleId)?.name.orEmpty())
                            int64(3, roleId)
                        })
                    }
                }
                30658 -> {
                    val accept = Proto.readVarintField(payload, 1) == 1L
                    val inviterId = Proto.readVarintField(payload, 2) ?: 0L
                    val inviterTeam = partyLedger.teamFor(inviterId)
                    val joined = if (accept && inviterTeam != null) partyLedger.join(inviterTeam.id, roleId) else null
                    if (joined != null) {
                        persistPartyLedger()
                        sendPartyToRole(roleId, 30661, Proto.message { bytes(1, partyTeamInfo(joined)) })
                        joined.members.filter { it != roleId }.forEach { member ->
                            sendPartyToRole(member, 30664, Proto.message { bytes(1, partyMemberPayload(joined, roleId, joined.members.size)) })
                        }
                        pushPartyPanel(joined)
                        onlinePeers[roleId]?.let { peer ->
                            try { send(peer.output, 30695, Proto.message { int64(1, joined.id) }) } catch (_: Exception) { }
                        }
                    }
                }
                30616 -> {
                    val teamId = Proto.readVarintField(payload, 1) ?: 0L
                    val agree = Proto.readVarintField(payload, 2) == 1L
                    val team = if (agree) partyLedger.join(teamId, roleId) else partyLedger.team(teamId)
                    if (agree && team != null) persistPartyLedger()
                    send(output, 30617, Proto.message { int32(1, if (team == null) 1 else 0); int64(2, teamId); bool(3, agree) })
                    if (agree && team != null) {
                        sendPartyToRole(roleId, 30661, Proto.message { bytes(1, partyTeamInfo(team)) })
                        pushPartyPanel(team)
                    }
                }
                30618 -> {
                    val old = partyLedger.teamFor(roleId)
                    val updated = partyLedger.leave(roleId)
                    persistPartyLedger()
                    val leader = updated?.leaderId ?: 0L
                    val body = Proto.message { int32(1, 0); int64(2, roleId); int64(3, leader); int32(4, 0) }
                    old?.members?.forEach { sendPartyToRole(it, 30619, body) }
                    send(output, 30619, body)
                    onlinePeers[roleId]?.let { peer -> try { send(peer.output, 30695, Proto.message { int64(1, 0L) }) } catch (_: Exception) { } }
                    pushPartyPanel(updated)
                }
                30626 -> {
                    val kicked = Proto.readVarintField(payload, 1) ?: 0L
                    val before = partyLedger.teamFor(roleId)
                    val updated = partyLedger.kick(roleId, kicked)
                    if (updated != null || (before != null && partyLedger.teamFor(kicked) == null)) persistPartyLedger()
                    val body = Proto.message { int32(1, 0); int64(2, kicked); int64(3, 0); int32(4, 2) }
                    sendPartyToRole(kicked, 30619, body)
                    before?.members?.filter { it != kicked }?.forEach { sendPartyToRole(it, 30619, body) }
                    pushPartyPanel(updated)
                }
                30628 -> {
                    val newLeader = Proto.readVarintField(payload, 1) ?: 0L
                    val before = partyLedger.teamFor(roleId)
                    val updated = partyLedger.transferLeadership(roleId, newLeader)
                    if (updated != null) persistPartyLedger()
                    if (updated != null) {
                        val body = Proto.message { int64(1, newLeader); int64(2, roleId); int32(3, if (onlinePeers[roleId] != null) 1 else 0) }
                        updated.members.forEach { sendPartyToRole(it, 30662, body) }
                        pushPartyPanel(updated)
                    }
                }
                30647 -> {
                    val goal = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                    val teams = partyLedger.allTeams().filter { goal == 0 || it.goalSn == goal }
                    send(output, 30648, Proto.message {
                        int32(1, goal); teams.forEach { bytes(2, partyTeamInfo(it)) }
                    })
                }
                61409 -> {
                    // Source PlayerStates.cs: EFollowState None=0, FollowLeader=1, OutLine=2, Leader=3.
                    val requested = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                    val party = partyLedger.teamFor(roleId)
                    val error = when {
                        requested !in 0..2 -> 1
                        party == null -> 2
                        requested == 1 && party.leaderId == roleId -> 3
                        else -> 0
                    }
                    if (error != 0) {
                        send(output, 30652, Proto.message { int32(1, error); int32(2, requested) })
                    } else {
                        val affected = if (party!!.leaderId == roleId) party.members.filter { it != roleId } else listOf(roleId)
                        val updated = partyLedger.setFollowStates(party.id, affected, requested)
                        if (updated != null) persistPartyLedger()
                        val response = Proto.message { int32(1, 0); int32(2, requested); affected.forEach { int64(3, it) } }
                        send(output, 30652, response)
                        party.members.filter { it != roleId }.forEach { sendPartyToRole(it, 30652, response) }
                        pushPartyPanel(updated)
                    }
                }
                30653 -> {
                    // Source TeamGroup.cs: toggle AutoAccept; enabling moves pending applicants into the party.
                    val enabled = (Proto.readVarintField(payload, 1) ?: 0L) != 0L
                    val before = partyLedger.teamFor(roleId)?.takeIf { it.leaderId == roleId }
                    val updated = before?.let { partyLedger.setAutoAccept(it.id, roleId, enabled) }
                    if (updated != null) persistPartyLedger()
                    if (updated != null && enabled) {
                        val joinedIds = before!!.applicants.filter { it in updated.members }
                        joinedIds.forEach { applicant ->
                            sendPartyToRole(applicant, 30661, Proto.message { bytes(1, partyTeamInfo(updated)) })
                            updated.members.filter { it != applicant }.forEach { member ->
                                sendPartyToRole(member, 30664, Proto.message {
                                    bytes(1, partyMemberPayload(updated, applicant, updated.members.indexOf(applicant) + 1))
                                })
                            }
                        }
                        if (joinedIds.isNotEmpty()) pushPartyPanel(updated)
                    } else if (updated != null && !enabled) {
                        val applicant = updated.applicants.firstOrNull()
                        if (applicant != null) {
                            val peer = onlinePeers[applicant]
                            val role = database.findRoleById(applicant)
                            sendPartyToRole(roleId, 30654, Proto.message {
                                bytes(1, Proto.message {
                                    int32(1, 1); int64(2, applicant)
                                    int32(3, peer?.level ?: role?.level ?: 1)
                                    string(4, peer?.name ?: role?.name.orEmpty())
                                    int32(9, peer?.profession ?: role?.profession ?: 1)
                                })
                            })
                        }
                    }
                }
                30620 -> {
                    // Source Party.cs: leader call; notify only currently-online teammates.
                    val team = partyLedger.teamFor(roleId)?.takeIf { it.leaderId == roleId }
                    team?.members?.filter { it != roleId }?.forEach { memberId ->
                        sendPartyToRole(memberId, 30622, Proto.message {
                            string(1, onlinePeers[roleId]?.name ?: database.findRoleById(roleId)?.name.orEmpty())
                        })
                    }
                }
                30630 -> {
                    // Source Party.cs: member applies to become captain; leader receives 30632.
                    val team = partyLedger.teamFor(roleId)
                    val error = if (team == null || team.leaderId == roleId || team.members.size < 2) 1 else 0
                    send(output, 30631, Proto.message { int32(1, error) })
                    if (error == 0 && team != null) {
                        sendPartyToRole(team.leaderId, 30632, Proto.message {
                            int64(1, roleId)
                            string(2, onlinePeers[roleId]?.name ?: database.findRoleById(roleId)?.name.orEmpty())
                        })
                    }
                }
                30629 -> {
                    // Source Party.cs: only the current leader can approve a current member.
                    val applicant = Proto.readVarintField(payload, 1) ?: 0L
                    val agree = Proto.readVarintField(payload, 2) == 1L
                    val before = partyLedger.teamFor(roleId)?.takeIf { it.leaderId == roleId }
                    val updated = if (agree && before != null && applicant in before.members)
                        partyLedger.transferLeadership(roleId, applicant) else null
                    if (updated != null) {
                        persistPartyLedger()
                        val body = Proto.message {
                            int64(1, applicant); int64(2, roleId)
                            int32(3, if (onlinePeers[roleId] != null) 1 else 0)
                        }
                        updated.members.forEach { sendPartyToRole(it, 30662, body) }
                        pushPartyPanel(updated)
                    }
                }
                30667 -> {
                    // Source Party.cs: start auto-match, response 30668{goalSn,startTime}.
                    val requestedGoal = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                    val team = partyLedger.teamFor(roleId)?.takeIf { it.leaderId == roleId }
                    val updated = team?.let { partyLedger.setAutoMatch(it.id, roleId, true, requestedGoal) }
                    if (updated != null) persistPartyLedger()
                    send(output, 30668, Proto.message {
                        int32(1, updated?.goalSn ?: requestedGoal)
                        int32(2, (System.currentTimeMillis() / 1000L).toInt())
                    })
                }
                30669 -> {
                    // Source Party.cs: cancel auto-match; response echoes type and goal.
                    val type = (Proto.readVarintField(payload, 1) ?: 1L).toInt()
                    val goal = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
                    val team = partyLedger.teamFor(roleId)?.takeIf { it.leaderId == roleId }
                    val updated = team?.let { partyLedger.setAutoMatch(it.id, roleId, false, null) }
                    if (updated != null) persistPartyLedger()
                    send(output, 30670, Proto.message { int32(1, type); int32(2, goal) })
                }
                30679, 30689 -> {
                    val type = if (messageId == 30679) 1 else 0
                    val before = partyLedger.teamFor(roleId)?.takeIf { it.leaderId == roleId }
                    val updated = before?.let { partyLedger.changeTeamType(it.id, roleId, type) }
                    if (updated != null) {
                        persistPartyLedger()
                        val body = Proto.message { bytes(1, partyTeamInfo(updated)) }
                        val responseId = if (type == 1) 30680 else 30690
                        updated.members.forEach { sendPartyToRole(it, responseId, body) }
                        pushPartyPanel(updated)
                    }
                }
                30681 -> {
                    val team = partyLedger.teamFor(roleId)
                    val now = System.currentTimeMillis() / 1000L
                    val updated = team?.let { partyLedger.startReady(it.id, roleId, now, 30) }
                    if (updated != null) {
                        persistPartyLedger()
                        val name = onlinePeers[roleId]?.name ?: database.findRoleById(roleId)?.name ?: "侠客$roleId"
                        val body = Proto.message { string(1, name) }
                        updated.members.forEach { sendPartyToRole(it, 30682, body) }
                    }
                }
                30691 -> {
                    val agree = (Proto.readVarintField(payload, 1) ?: 0L) != 0L
                    val team = partyLedger.teamFor(roleId)
                    val updated = team?.let { partyLedger.replyReady(it.id, roleId, agree) }
                    if (updated != null) {
                        persistPartyLedger()
                        val body = Proto.message { int64(1, roleId); bool(2, agree) }
                        updated.members.forEach { sendPartyToRole(it, 30692, body) }
                    }
                }
                30683, 30685 -> {
                    val memberId = Proto.readVarintField(payload, 1) ?: 0L
                    val promote = messageId == 30683
                    val team = partyLedger.teamFor(roleId)?.takeIf { it.leaderId == roleId }
                    val updated = team?.let { partyLedger.promoteVice(it.id, roleId, memberId, promote, 2) }
                    if (updated != null) {
                        persistPartyLedger()
                        val body = Proto.message { int64(1, memberId) }
                        val responseId = if (promote) 30684 else 30686
                        updated.members.forEach { sendPartyToRole(it, responseId, body) }
                        pushPartyPanel(updated)
                    }
                }
                30693 -> {
                    val state = (Proto.readVarintField(payload, 1) ?: 0L).toInt()
                    val team = partyLedger.teamFor(roleId)
                    val updated = team?.let { partyLedger.setVoice(it.id, roleId, state) }
                    if (updated != null) {
                        persistPartyLedger()
                        val body = Proto.message { int64(1, roleId); int32(2, state) }
                        updated.members.forEach { sendPartyToRole(it, 30694, body) }
                        pushPartyPanel(updated)
                    }
                }
                30554 -> {
                    val teamId = Proto.readVarintField(payload, 1) ?: 0L
                    val team = partyLedger.team(teamId)
                    if (team == null) send(output, 30555, ByteArray(0))
                    else {
                        val leaderName = onlinePeers[team.leaderId]?.name
                            ?: database.findRoleById(team.leaderId)?.name.orEmpty()
                        send(output, 30555, Proto.message {
                            bytes(1, Proto.message {
                                int64(1, team.id); string(2, team.name); int64(3, team.leaderId)
                                int32(4, 0); team.members.forEach { int64(5, it) }
                                int32(6, team.members.count { onlinePeers[it] != null }); string(7, leaderName)
                            })
                        })
                    }
                }
                30635 -> {
                    // CSTeamSettings request: fields 1..4, 8..11.
                    // SCTeamSettings response: fields 1..5, 9..13 (field 12 is PickFlag).
                    val before = partyLedger.teamFor(roleId)?.takeIf { it.leaderId == roleId }
                    val updated = before?.let { team ->
                        partyLedger.updateSettings(
                            team.id, roleId,
                            Proto.readVarintField(payload, 1)?.toInt(),
                            Proto.readVarintField(payload, 2)?.let { it != 0L },
                            Proto.readVarintField(payload, 3)?.toInt(),
                            Proto.readVarintField(payload, 4)?.toInt(),
                            Proto.readVarintField(payload, 8)?.let { it != 0L },
                            Proto.readStringField(payload, 9),
                            Proto.readStringField(payload, 10),
                            Proto.readVarintField(payload, 11)?.toInt()
                        )
                    }
                    if (updated != null) persistPartyLedger()
                    send(output, 30636, Proto.message {
                        int32(1, updated?.goalSn ?: 0)
                        bool(2, updated?.applyAuto ?: false)
                        int32(3, updated?.minLevel ?: 1)
                        int32(4, updated?.maxLevel ?: 99)
                        if (updated?.autoMatch == true) int32(5, (System.currentTimeMillis() / 1000L).toInt())
                        bool(9, updated?.openRobot ?: false)
                        string(10, updated?.name.orEmpty())
                        string(11, updated?.password.orEmpty())
                        int32(12, updated?.pickFlag ?: 0)
                    })
                }
                30605 -> {
                    // Source Party.cs: 30606 f1=errCode, f2=repeated DHumanSummary.
                    // DHumanSummary fields are serverId=1, humanId=2, level=3, name=4, profession=9.
                    val team = partyLedger.teamFor(roleId)?.takeIf { it.leaderId == roleId }
                    send(output, 30606, Proto.message {
                        int32(1, 0)
                        team?.applicants.orEmpty().forEach { applicantId ->
                            val peer = onlinePeers[applicantId]
                            val role = database.findRoleById(applicantId)
                            bytes(2, Proto.message {
                                int32(1, 1)
                                int64(2, applicantId)
                                int32(3, peer?.level ?: role?.level ?: 1)
                                string(4, peer?.name ?: role?.name ?: "侠客$applicantId")
                                int32(9, peer?.profession ?: role?.profession ?: 1)
                            })
                        }
                    })
                }
                30666 -> {
                    val target = Proto.readVarintField(payload, 1) ?: 0L
                    val team = partyLedger.teamFor(target)
                    val applied = team?.let { partyLedger.apply(it.id, roleId) }
                    if (applied != null) persistPartyLedger()
                    send(output, 30604, Proto.message { int32(1, if (applied == null) 1 else 0); if (applied != null) int64(2, applied.id) })
                }
                30696 -> send(output, 30697, partyPanel(partyLedger.teamFor(roleId)))
            }
        }
    }

    private fun bindOnlineRole(roleId: Long, socket: Socket, monsterView: MutableSet<Long>, dropView: MutableSet<Long>, connectionId: Long) {
        onlinePeers.remove(roleId) // the previous connection is no longer a visible scene peer
        onlineMonsterViews[roleId] = monsterView
        onlineDropViews[roleId] = dropView
        val previous = onlineRoleSockets.put(roleId, socket)
        if (previous != null && previous !== socket) {
            ServerLog.add(context, "同角色新连接接管：roleId=$roleId newConn=$connectionId oldRemote=${previous.inetAddress.hostAddress}:${previous.port}，关闭旧连接")
            try { previous.close() } catch (_: Exception) { }
        }
    }

    private fun restoreRoleVitals(roleId: Long): Pair<Float, Float>? {
        val saved = database.loadRoleData(roleId, "core_progress") ?: return null
        val values = saved.split(',', limit = 2)
        if (values.size != 2) return null
        val hp = values[0].toFloatOrNull()?.takeIf { it.isFinite() && it >= 0f } ?: return null
        val mp = values[1].toFloatOrNull()?.takeIf { it.isFinite() && it >= 0f } ?: return null
        return hp to mp
    }

    private fun broadcastPeerMessage(
        targetRoleId: Long,
        messageId: Int,
        payload: ByteArray,
        radius: Float = 130f
    ) {
        val target = onlinePeers[targetRoleId] ?: return
        val radius2 = radius * radius
        onlinePeers.values.toList().forEach { peer ->
            if (peer.roleId == targetRoleId || peer.sceneSn != target.sceneSn || peer.lineId != target.lineId || peer.socket.isClosed) return@forEach
            val dx = peer.x - target.x
            val dz = peer.z - target.z
            if (dx * dx + dz * dz > radius2) return@forEach
            try { send(peer.output, messageId, payload) } catch (_: Exception) { }
        }
    }

    private fun broadcastMonsterMessage(
        sceneSn: Int,
        spawn: SceneMonsterSpawn,
        exceptRoleId: Long?,
        messageId: Int,
        payload: ByteArray,
        radius: Float = 130f,
        visibilityMonsterId: Long? = null,
        visibilityAdded: Boolean = true,
        lineId: Int = 1
    ) {
        val radius2 = radius * radius
        val currentPosition = sceneMonsterRuntime.snapshot(sceneSn, spawn.spawnSn.toLong(), lineId)
        val monsterX = currentPosition?.x ?: spawn.x
        val monsterZ = currentPosition?.z ?: spawn.z
        onlinePeers.values.toList().forEach { peer ->
            if (peer.sceneSn != sceneSn || peer.lineId != lineId || peer.roleId == exceptRoleId || peer.socket.isClosed) return@forEach
            val dx = peer.x - monsterX
            val dz = peer.z - monsterZ
            if (dx * dx + dz * dz > radius2) return@forEach
            // Damage, effects and AI updates are sent only to current observers; enter/leave
            // messages intentionally establish or remove that observer membership.
            if (visibilityMonsterId == null && onlineMonsterViews[peer.roleId]?.contains(spawn.spawnSn.toLong()) != true) return@forEach
            try {
                send(peer.output, messageId, payload)
                visibilityMonsterId?.let { monsterId ->
                    onlineMonsterViews[peer.roleId]?.let { view ->
                        if (visibilityAdded) view.add(monsterId) else view.remove(monsterId)
                    }
                }
            } catch (_: Exception) { }
        }
    }

    private fun unionInfoPayload(union: UnionRecord): ByteArray {
        val leader = database.findRoleById(union.leaderId)
        return Proto.message {
            int64(1, union.id)
            string(2, union.name)
            int64(3, union.leaderId)
            string(5, leader?.name.orEmpty())
            int32(6, 1)
            int32(7, union.members.size)
            string(8, union.declaration)
            int64(19, union.leaderId)
            string(20, leader?.name.orEmpty())
            string(21, union.notice)
            int64(15, union.fund)
            bytes(26, Proto.message { int32(1, 1); int32(2, 1) })
        }
    }

    private fun unionMemberPayload(member: UnionMemberRecord): ByteArray? {
        val role = database.findRoleById(member.roleId) ?: return null
        val human = Proto.message {
            int32(1, 1)
            int64(2, role.id)
            int32(3, role.level)
            string(4, role.name)
            int32(9, role.profession)
        }
        return Proto.message {
            bytes(1, human)
            int32(2, member.position)
        }
    }

    private fun unionMyInfoPayload(ledger: UnionMembershipLedger, roleId: Long): ByteArray {
        val union = ledger.unionOf(roleId) ?: return ByteArray(0)
        val member = union.members.firstOrNull { it.roleId == roleId } ?: return ByteArray(0)
        return Proto.message {
            bytes(1, unionInfoPayload(union))
            unionMemberPayload(member)?.let { bytes(2, it) }
        }
    }

    private fun unionAuctionItemInfo(item: UnionAuctionItem): ByteArray = Proto.message {
        bytes(1, Proto.message {
            int64(1, item.itemId)
            int32(2, item.sn)
            int32(3, item.num)
            int32(7, 1)
            int32(11, item.quality)
        })
        int64(2, item.inTime)
        int64(3, item.bidder)
        int32(4, item.price)
        int64(5, item.bidTime)
    }

    /** Protocol runtime for UnionAuction.cs 31668-31671. */
    private fun handleUnionAuctionMessage(messageId: Int, payload: ByteArray, roleId: Long, output: OutputStream) {
        synchronized(unionAuctionLock) {
            val membership = UnionMembershipLedger.decode(database.loadServerData("unions"))
            val union = membership.unionOf(roleId)
            val ledger = UnionAuctionLedger.decode(database.loadServerData("union_auction"))
            val now = System.currentTimeMillis()
            if (messageId == CS_UNION_AUCTION_LIST) {
                // Match UnionAuction.cs lazy timeout settlement: remove expired lots once,
                // and durably enqueue winner delivery before exposing the refreshed list.
                val due = ledger.settleDue(now)
                if (due.isNotEmpty()) {
                    val committed = database.commitUnionAuctionSettlement(
                        ledger.encode(), due, now / 1000L
                    )
                    if (!committed) {
                        send(output, 31669, Proto.message {})
                        ServerLog.add(context, "帮派拍卖到期结算落库失败：roleId=" + roleId + " lots=" + due.size)
                        return
                    }
                }
                val rows = if (union == null) emptyList() else ledger.activeItems(union.id, now)
                send(output, 31669, Proto.message { rows.forEach { bytes(1, unionAuctionItemInfo(it)) } })
                return
            }
            val itemId = Proto.readVarintField(payload, 1) ?: 0L
            val price = (Proto.readVarintField(payload, 2) ?: 0L).toInt()
            val nowBidder = Proto.readVarintField(payload, 3) ?: 0L
            if (union == null) {
                send(output, 31671, Proto.message { int32(1, 1) })
                return
            }
            val balance = database.getCurrency(roleId, 1106)
            val result = ledger.bid(union.id, roleId, itemId, price, nowBidder, balance, now)
            if (result.errorCode != 0 || result.item == null) {
                send(output, 31671, Proto.message { int32(1, result.errorCode) })
                return
            }
            val deltas = linkedMapOf(roleId to -result.spendAmount)
            if (result.refundRoleId > 0L && result.refundAmount > 0L) {
                deltas[result.refundRoleId] = (deltas[result.refundRoleId] ?: 0L) + result.refundAmount
            }
            val balances = database.commitUnionAuction(ledger.encode(), deltas)
            if (balances == null) {
                send(output, 31671, Proto.message { int32(1, 3) })
                return
            }
            send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(1106, balances[roleId] ?: 0L))
            if (result.refundRoleId > 0L && result.refundRoleId != roleId) {
                onlineRoleSockets[result.refundRoleId]?.let { peerSocket ->
                    try {
                        peerSocket.getOutputStream().let { peerOutput ->
                            send(peerOutput, SC_REFRESH_CURRENCY,
                                scRefreshCurrencyUpdate(1106, balances[result.refundRoleId] ?: 0L))
                        }
                    } catch (_: Exception) { /* durable refund remains available on next login */ }
                }
            }
            send(output, 31671, Proto.message {
                int32(1, 0)
                bytes(2, unionAuctionItemInfo(result.item))
            })
            ServerLog.add(context, "帮派拍卖竞价成功：roleId=$roleId itemId=$itemId price=$price")
        }
    }

    private fun handleUnionMessage(messageId: Int, payload: ByteArray, roleId: Long, output: OutputStream) {
        synchronized(unionMembershipLock) {
            var ledger = UnionMembershipLedger.decode(
                database.loadServerData("unions"),
                (database.loadServerData("union_id")?.toLongOrNull() ?: 0L) + 1L
            )
            when (messageId) {
                31601 -> {
                    val role = database.findRoleById(roleId) ?: return
                    val name = Proto.readStringField(payload, 1).orEmpty().ifBlank { "${role.name}的帮派" }
                    val result = ledger.create(roleId, name, database.getCurrency(roleId, 1103), 5_000L)
                    val balance = if (result.errorCode == 0)
                        database.commitUnionLedger(ledger.encode(), roleId, 5_000L, ledger.nextIdValue()) else null
                    if (result.errorCode == 0 && balance != null) {
                        send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(1103, balance))
                        send(output, 31602, unionMyInfoPayload(ledger, roleId))
                        ServerLog.add(context, "帮派创建成功：roleId=$roleId unionId=${result.unionId} name=$name")
                    } else {
                        send(output, 31602, ByteArray(0))
                        ServerLog.add(context, "帮派创建失败：roleId=$roleId name=$name")
                    }
                }
                31603 -> {
                    val unionId = Proto.readVarintField(payload, 1) ?: 0L
                    val result = ledger.apply(roleId, unionId)
                    if (result.errorCode == 0) database.commitUnionLedger(ledger.encode(), nextUnionId = ledger.nextIdValue())
                    send(output, 31604, Proto.message { int64(1, unionId) })
                }
                31613 -> {
                    val ids = ProtoWireRuntime.repeatedInt64(ProtoWireRuntime.decode(payload), 1)
                    val type = (Proto.readVarintField(payload, 2) ?: 1L).toInt()
                    val result = ledger.decide(roleId, ids, type)
                    if (result.errorCode == 0) database.commitUnionLedger(ledger.encode())
                    send(output, 31614, Proto.message {
                        ids.forEach { int64(1, it) }
                        int32(2, type)
                        int32(3, result.memberCount)
                        int32(4, result.errorCode)
                    })
                }
                31607 -> {
                    val result = ledger.leave(roleId)
                    if (result.errorCode == 0) database.commitUnionLedger(ledger.encode())
                    send(output, 31608, Proto.message {
                        int64(1, roleId); int32(2, result.errorCode); int64(3, 0)
                    })
                }
                31609 -> {
                    val memberId = Proto.readVarintField(payload, 1) ?: 0L
                    val result = ledger.kick(roleId, memberId)
                    if (result.errorCode == 0) database.commitUnionLedger(ledger.encode())
                    send(output, 31610, Proto.message {
                        int64(1, memberId); int32(2, result.errorCode); int32(3, result.errorCode)
                    })
                }
                31617 -> send(output, 31618, unionMyInfoPayload(ledger, roleId))
                31619 -> {
                    val unions = ledger.allUnions()
                    val applied = ledger.appliedUnionIds(roleId).toSet()
                    send(output, 31620, Proto.message {
                        unions.forEach { bytes(1, unionInfoPayload(it)) }
                        for (appliedId: Long in applied) int64(2, appliedId)
                        int64(3, 0)
                    })
                }
                31633 -> {
                    val union = ledger.unionOf(roleId)
                    send(output, 31634, Proto.message {
                        int32(1, if (union == null) 1 else 0)
                        val memberRows: List<UnionMemberRecord> = union?.members ?: emptyList()
                        for (member in memberRows) {
                            val encoded = unionMemberPayload(member)
                            if (encoded != null) bytes(2, encoded)
                        }
                    })
                }
            }
        }
    }

    private fun send(output: OutputStream, messageId: Int, payload: ByteArray) {
        val frameLength = HEADER_SIZE + payload.size
        synchronized(output) {
            val header = ByteBuffer.allocate(HEADER_SIZE).order(ByteOrder.BIG_ENDIAN)
                .putInt(frameLength).putInt(messageId).array()
            output.write(header)
            output.write(payload)
            output.flush()
        }
        val connectionId = outputConnectionIds[output]
        if (connectionId != null) {
            // Output writes are serialized above; this records the actual frame boundary on this connection.
            ServerLog.add(context, "线路发包：conn=$connectionId msgId=$messageId frameBytes=$frameLength payloadBytes=${payload.size}")
        }
        if (PROTOCOL_PACKET_TRACE) {
            ServerLog.add(context, "TCP 发送 msgId=$messageId，payload=${payload.size} bytes")
        }
    }

    private fun scLogin(): ByteArray = Proto.message {
        int32(1, 0)
        string(2, "")
        int64(3, 0)
        // Match the supplied C# SCLogin handler: serverTime is Unix milliseconds.
        int64(4, System.currentTimeMillis())
        int32(5, 8)
    }
    /** SCAccountReconnectResult(30104): fields 1/4/5/6 are ResultCode/ServerTime/TimeZone/Serverid. */
    private fun scAccountReconnectResult(resultCode: Int): ByteArray = Proto.message {
        int32(1, resultCode)
        if (resultCode == 0) {
            int64(4, System.currentTimeMillis())
            int32(5, 8)
            int32(6, 1001)
        }
    }

    private fun scCharacterQuery(roles: List<GameDatabase.Role>): ByteArray = Proto.message {
        roles.forEach { roleData ->
            val fashionState = runCatching {
                JSONObject(database.loadRoleData(roleData.id, "fashion_state") ?: "{}")
            }.getOrDefault(JSONObject())
            val wornArray = fashionState.optJSONArray("WornFashion") ?: JSONArray()
            val wornExteriorSns = (0 until wornArray.length())
                .map { wornArray.optInt(it) }.filter { it > 0 }.distinct().sorted()
            bytes(1, Proto.message {
                int64(1, roleData.id)
                string(2, roleData.name)
                int32(3, roleData.characterSn)
                int32(4, roleData.profession)
                int32(5, roleData.level)
                if (roleData.characterDiy.isNotEmpty()) bytes(7, Proto.message { string(1, roleData.characterDiy) })
                int64(14, roleData.lastLoginAt)
                // SCCharacterQuery.DCharacter field 10 is repeated DExterior.
                // UI_ChooseCharacter passes this list directly to its preview actor.
                wornExteriorSns.forEach { exteriorSn ->
                    bytes(10, Proto.message {
                        int32(1, exteriorSn)
                        bool(2, true)
                        int64(3, -1L)
                    })
                }
                if (wornExteriorSns.isNotEmpty()) bool(28, true)
                // Match legacy Build60001.Build30202 defaults while preserving saved customization.
                int32(25, roleData.faceId.takeIf { it != 0 } ?: 10001)
                int32(26, roleData.hairId.takeIf { it != 0 } ?: 10015)
                if (roleData.deleteOverTime != 0L) int64(15, roleData.deleteOverTime)
            })
            ServerLog.add(
                context,
                "角色列表时装预览：roleId=${roleData.id} worn=${wornExteriorSns.joinToString(",")} " +
                    "exteriorCount=${wornExteriorSns.size} fashionVisible=${wornExteriorSns.isNotEmpty()}"
            )
        }
    }
    private fun scCharacterCreateFailure(): ByteArray = Proto.message {
        int32(1, 1)
    }

    private fun scCharacterCreate(roleData: GameDatabase.Role): ByteArray {
        val role = Proto.message {
            int64(1, roleData.id)
            string(2, roleData.name)
            int32(3, roleData.characterSn)
            int32(4, roleData.profession)
            int32(5, roleData.level)
            if (roleData.characterDiy.isNotEmpty()) bytes(7, Proto.message { string(1, roleData.characterDiy) })
            int64(14, roleData.lastLoginAt)
            if (roleData.faceId != 0) int32(25, roleData.faceId)
            if (roleData.hairId != 0) int32(26, roleData.hairId)
            if (roleData.deleteOverTime != 0L) int64(15, roleData.deleteOverTime)
        }
        return Proto.message {
            int32(1, 0)
            bytes(2, role)
        }
    }

    private fun scCharacterLogin(errorCode: Int = 0): ByteArray = Proto.message {
        int32(1, errorCode)
        // Legacy Login.cs sets Result and ServerTimeZone only; BanEndTime (field 2)
        // is absent, not explicitly serialized as zero.
        int32(3, 8)
    }

    private fun scInitRoleBase(roleData: GameDatabase.Role, roleLevel: Int): ByteArray {
        require(roleLevel >= 1) { "人物初始化等级必须大于0：roleId=${roleData.id}, level=$roleLevel" }
        // Match ZxGame/Build60001.cs Build30209: the C# server sends these
        // nested protobuf blocks and uses Unix milliseconds for all three times.
        val magicInfo = "0A1A0897F8FFFFFFFFFFFFFF01120D08C5A9071001180120F5B9DC050A0E0800120A080110011801206528000A0F0801120B080C1001180120B1092800"
            .chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val dressSelect = byteArrayOf(0x08, 0x03, 0x10, 0x00, 0x18, 0x02)
        val now = System.currentTimeMillis()
        val human = Proto.message {
            int64(1, roleData.id)
            string(2, roleData.name)
            int32(3, 1) // C# Build30209 hardcodes characterSn=1
            int32(4, roleData.profession)
            int32(5, roleLevel) // Use the canonical persisted role level for the client snapshot
            bytes(6, magicInfo)
            int64(8, now)
            bytes(9, dressSelect)
            float32(11, 150f)
            float32(12, 120f)
            float32(13, 0f)
        }
        return Proto.message {
            bytes(1, human)
            int64(2, now - 86_400_000L)
            int64(3, now)
            int32(4, 8)
            int32(5, 90)
            int32(6, 90)
            int32(8, 1)
            int32(9, 1)
        }
    }

    /**
     * SCInitRoleDetailData(30210): field numbers and initial bag descriptors
     * are aligned with the uploaded C# protocol implementation. Its
     * IsInitialized check validates present nested entries but does not
     * require BagList or UseInfoList to be non-empty.
     */
    private fun scInitRoleDetail(roleId: Long): ByteArray {
        // Byte-for-byte field structure follows ZxGame/Build60001.cs Build30210().
        // This is initial system state, not the live inventory snapshot (sent separately).
        val slots = intArrayOf(
            11, 21, 31, 41, 51, 61, 62, 211, 221, 231, 241, 251,
            311, 321, 331, 411, 421, 431, 441, 451, 461, 511
        )
        val functions = intArrayOf(
            1, 3, 10, 11, 13, 14, 18, 21, 23, 24, 25, 41, 42, 44,
            46, 68, 124, 125, 150, 174, 181, 184, 185, 187, 218, 262, 265
        )
        val cooldowns = arrayOf(
            intArrayOf(12, 0, 5, 0), intArrayOf(22, 0, 5, 0),
            intArrayOf(102, 0, 1, 0), intArrayOf(103, 0, -1, 0),
            intArrayOf(105, 0, -1, 0), intArrayOf(106, 0, -1, 0),
            intArrayOf(119, 0, -1, 0), intArrayOf(120, 0, 1, 0),
            intArrayOf(132, 0, -1, 0), intArrayOf(133, 0, -1, 0),
            intArrayOf(134, 0, -1, 0), intArrayOf(135, 0, -1, 0),
            intArrayOf(590, 0, -1, 0)
        )
        fun bag(type: Int, gridNum: Int? = null, unlockCount: Int = 0): ByteArray =
            Proto.message {
                int32(1, type)
                if (gridNum != null) bytes(2, Proto.message {
                    int32(1, 1)
                    int32(2, gridNum)
                    int32(3, unlockCount)
                })
            }
        val dressSelect = byteArrayOf(0x08, 0x03, 0x10, 0x00, 0x18, 0x02)
        val nowSec = System.currentTimeMillis() / 1000L
        val titleState = runCatching {
            JSONObject(database.loadRoleData(roleId, "title") ?: "{}")
        }.getOrDefault(JSONObject())
        val unlockedTitles = titleState.optJSONArray("Unlocked") ?: JSONArray()
        val expiryByTitle = titleState.optJSONObject("ExpireAt") ?: JSONObject()
        val redPointTitles = titleState.optJSONArray("RedPoint") ?: JSONArray()
        val validTitles = (0 until unlockedTitles.length()).mapNotNull { index ->
            val sn = unlockedTitles.optInt(index, 0)
            if (sn <= 0) return@mapNotNull null
            val expiry = expiryByTitle.optLong(sn.toString(), 0L)
            if (expiry > 0L && expiry <= nowSec) return@mapNotNull null
            sn to (expiry.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
        }
        val wornTitleSn = titleState.optInt("Wearing", 0).takeIf { worn ->
            validTitles.any { it.first == worn }
        } ?: 0
        val magicTitleSn = if (titleState.optBoolean("Magic", false)) wornTitleSn else 0
        return Proto.message {
            bytes(1, bag(1, 48, 0))
            bytes(1, bag(2, 30, 0))
            bytes(1, bag(10))
            bytes(1, bag(3, 48, 1))
            bytes(5, Proto.message {
                slots.forEach { slot ->
                    for (mode in 0..1) bytes(1, Proto.message {
                        int32(1, slot)
                        int32(2, 0)
                        int64(3, 0L)
                        int32(4, 0)
                        int32(5, 0)
                        int32(6, mode)
                    })
                }
                int32(2, 0)
            })
            bytes(7, Proto.message { int32(1, 0) })
            bytes(10, Proto.message {
                int32(1, 0)
                int32(3, 0)
                int32(4, 0)
                int32(6, 0)
            })
            bytes(12, Proto.message { int32(1, 0) })
            bytes(13, Proto.message {
                int32(1, 105001)
                int32(2, 1)
            })
            bytes(15, Proto.message { functions.forEach { int32(1, it) } })
            cooldowns.forEach { cd ->
                bytes(16, Proto.message {
                    int32(1, cd[0])
                    int32(2, cd[1])
                    int32(3, cd[2])
                    int32(4, cd[3])
                })
            }
            int32(19, 0)
            bytes(22, Proto.message {
                int32(2, 5)
                int32(3, 1)
                int32(4, 0)
                int32(5, 0)
                int32(6, 0)
            })
            bytes(24, Proto.message {
                int32(1, 0)
                int32(4, 0)
            })
            bytes(22, Proto.message {
                validTitles.forEach { (sn, expiry) ->
                    bytes(1, Proto.message {
                        int32(1, sn)
                        int32(2, expiry)
                        bool(3, (0 until redPointTitles.length()).any { redPointTitles.optInt(it) == sn })
                    })
                }
                int32(2, 0)
                int32(3, 0)
                bool(4, false)
                int32(5, wornTitleSn)
                int32(6, magicTitleSn)
            })
            bytes(36, dressSelect)
            int32(37, 1)
            int32(42, 0)
            int32(47, 100)
            int32(53, 0)
            int32(55, 0)
            int32(64, 0)
            int32(65, 0)
            int32(66, 0)
        }
    }

    private fun dMagicWeaponInfoBytes(roleId: Long, itemId: Long, itemSn: Int): ByteArray {
        val state = database.magicWeaponEnergyState(roleId, itemId)
        val defaults = MagicWeaponEnergyCatalog.weaponDefaults(context, itemSn)
        val intrinsicSkillWrapperAudit = defaults.exSkillList.joinToString(";") { (skillId, level) ->
            val wrapper = MagicCatalog.getBySkillIdAndLevel(context, skillId, level)
            "$skillId:$level->wrapper=${wrapper?.sn ?: 0}/type=${wrapper?.skillType ?: -1}"
        }
        ServerLog.add(
            context,
            "法宝固有技能数据准备：roleId=$roleId itemId=$itemId itemSn=$itemSn " +
                "skillCount=${defaults.exSkillList.size} " +
                "skills=${defaults.exSkillList.joinToString(",") { (skillId, level) -> "$skillId:$level" }} " +
                "wrapperMap=[$intrinsicSkillWrapperAudit]"
        )
        MagicWeaponAttributeCatalog.validateBaseAttributes(context, itemSn, defaults)
        val levelGrowth = MagicWeaponAttributeCatalog.levelGrowth(context, itemSn)
        val bloodRefine = database.magicWeaponBloodRefine(roleId, itemId)
        val ownerName = database.findRoleById(roleId)?.name.orEmpty()
        // The original client ItemInfo.IsHasOwner requires both HasOwnerId and OwnerId.
        // Keep an explicit trace so a missing owner field can be distinguished from a
        // client-side config/eligibility gate when the wear button emits no request.
        ServerLog.add(
            context,
            "法宝归属字段发送：roleId=$roleId itemId=$itemId itemSn=$itemSn " +
                "ownerNamePresent=${ownerName.isNotBlank()} ownerIdField12=$roleId"
        )
        val enchantRoot = runCatching {
            JSONObject(database.loadRoleData(roleId, "magic_weapon_enchant").orEmpty())
        }.getOrDefault(JSONObject())
        val enchantState = enchantRoot.optJSONObject("Items")?.optJSONObject(itemId.toString()) ?: JSONObject()
        val qiGuangSn = enchantState.optInt("QiGuangSn", 0)
        val jobSkills = enchantState.optJSONArray("JobSkillList") ?: JSONArray()
        val jobSkillSummary = (0 until jobSkills.length()).mapNotNull { index ->
            jobSkills.optJSONObject(index)?.let { skill ->
                "${skill.optInt("Key")}:${skill.optInt("Value")}"
            }
        }
        ServerLog.add(
            context,
            "法宝详情技能列表隔离：roleId=$roleId itemId=$itemId itemSn=$itemSn " +
                "field9=ExSkillList count=${defaults.exSkillList.size} " +
                "skills=${defaults.exSkillList.joinToString(",") { "${it.first}:${it.second}" }} " +
                "field10=JobSkillList count=${jobSkillSummary.size} " +
                "skills=${jobSkillSummary.joinToString(",")} " +
                "qiGuangSn=$qiGuangSn"
        )
        return Proto.message {
            int32(1, state.level)
            int64(2, state.exp)
            int64(3, state.energy)
            string(4, ownerName)
            int32(5, defaults.createSn)
            defaults.baseAttributes.forEach { float32(6, it) }
            levelGrowth.forEach { float32(7, it) }
            bloodRefine.forEach { float32(8, it) }
            // DMagicWeaponInfo.field9 is repeated DIntKeyIntValue. Preserve every
            // intrinsic skill and level directly decoded from original conf_Equipment.
            defaults.exSkillList.forEach { (skillId, skillLevel) ->
                bytes(9, Proto.message { int32(1, skillId); int32(2, skillLevel) })
            }
            // JobSkillList is DMagicWeaponInfo.field10 (DIntKeyIntValue).
            for (index in 0 until jobSkills.length()) {
                val skill = jobSkills.optJSONObject(index) ?: continue
                bytes(10, Proto.message {
                    int32(1, skill.optInt("Key"))
                    int32(2, skill.optInt("Value"))
                })
            }
            // QiGuangSn is a separate client marker, not the skill attachment itself.
            int32(11, qiGuangSn)
            int64(12, roleId)
        }
    }

    /**
     * Magic treasures are defined by conf_MagicTreasure, not guaranteed to have a
     * conf_Equipment row in every client resource build. Prefer the ordinary equipment
     * position when present, but retain the source-verified magic-treasure SN catalog
     * as the fallback used by the dedicated magic-weapon protocol.
     */
    private fun isClientMagicTreasure(itemSn: Int): Boolean =
        EquipmentCatalog.get(context, itemSn)?.pos == 31 ||
            MagicWeaponEnergyCatalog.isMagicWeapon(itemSn)

    private fun dItemBytes(
        item: GameDatabase.InventoryItem,
        magicWeaponInfo: ByteArray? = null
    ): ByteArray {
        val encoded = Proto.message {
            int64(1, item.itemId)
            int32(2, item.itemSn)
            int32(3, item.count)
            int32(7, item.bagType)
            int32(10, item.pageId)
            int32(11, item.quality)
            if (magicWeaponInfo != null) bytes(19, magicWeaponInfo)
        }
        if (isClientMagicTreasure(item.itemSn)) {
            val itemFields = runCatching { ProtoWireRuntime.decode(encoded) }.getOrDefault(emptyList())
            val finalMagicInfo = ProtoWireRuntime.bytes(itemFields, 19)
            val magicFields = finalMagicInfo?.let {
                runCatching { ProtoWireRuntime.decode(it) }.getOrDefault(emptyList())
            }.orEmpty()
            val skillPairs = magicFields.filter {
                it.number == 9 && it.value is ProtoWireRuntime.Value.Bytes
            }.mapNotNull { field ->
                val pairBytes = (field.value as ProtoWireRuntime.Value.Bytes).value
                val pairFields = runCatching { ProtoWireRuntime.decode(pairBytes) }.getOrNull() ?: return@mapNotNull null
                val skillId = ProtoWireRuntime.varint(pairFields, 1)?.toInt() ?: return@mapNotNull null
                val skillLevel = ProtoWireRuntime.varint(pairFields, 2)?.toInt() ?: return@mapNotNull null
                "$skillId:$skillLevel"
            }
            ServerLog.add(
                context,
                "法宝最终DItem协议字节核验：itemId=${item.itemId} itemSn=${item.itemSn} " +
                    "bagType=${item.bagType} itemBytes=${encoded.size} " +
                    "field19Present=${finalMagicInfo != null} exSkillCount=${skillPairs.size} " +
                    "skills=${skillPairs.joinToString(",")}"
            )
        }
        return encoded
    }

    /** Return the unchanged current magic-treasure DItem on a rejected operation when
     * the requested item instance can be located. This keeps the response's item
     * snapshot populated without mutating inventory or magic-treasure state.
     */
    private fun magicWeaponItemSnapshotForError(
        roleId: Long,
        itemId: Long,
        bagType: Int
    ): ByteArray? = when (bagType) {
        1 -> database.listInventory(roleId).firstOrNull {
            it.itemId == itemId && it.bagType == 1 &&
                isClientMagicTreasure(it.itemSn) &&
                MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(context, it.itemSn)
        }?.let { item ->
            val info = dMagicWeaponInfoBytes(roleId, item.itemId, item.itemSn)
            dItemBytes(item, info)
        }
        3 -> database.listEquipment(roleId).firstOrNull {
            it.itemId == itemId && it.slotId == 311 &&
                isClientMagicTreasure(it.itemSn)
        }?.let { equipped ->
            dEquipmentItemBytes(roleId, equipped)
        }
        else -> null
    }

    private fun dEquipmentItemBytes(
        roleId: Long,
        equipped: GameDatabase.EquippedItem,
        quality: Int = equipped.quality
    ): ByteArray {
        val item = GameDatabase.InventoryItem(
            equipped.itemId, equipped.itemSn, 1, 3, 0, quality
        )
        val magicInfo = if (equipped.slotId == 311 &&
            isClientMagicTreasure(equipped.itemSn) &&
                MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(context, equipped.itemSn)
        ) dMagicWeaponInfoBytes(roleId, equipped.itemId, equipped.itemSn) else null
        return dItemBytes(item, magicInfo)
    }

    private fun scEquipmentItemChange(
        roleId: Long,
        equipped: GameDatabase.EquippedItem,
        quality: Int
    ): ByteArray = Proto.message {
        bytes(1, dEquipmentItemBytes(roleId, equipped, quality))
        int32(4, 0)
    }

    /** DAward mirrors the source server's reward summary, including currency rows. */
    private fun dItemExchangeAward(
        grants: List<GameDatabase.ItemExchangeGrant>,
        requestedCount: Int,
        changes: List<GameDatabase.InventoryChange>
    ): ByteArray {
        val totals = linkedMapOf<Pair<Int, Int>, Int>()
        grants.forEach { grant ->
            val key = grant.itemSn to grant.quality
            totals[key] = Math.addExact(totals.getOrDefault(key, 0), Math.multiplyExact(grant.count, requestedCount))
        }
        return Proto.message {
            totals.toSortedMap(compareBy<Pair<Int, Int>>({ it.first }, { it.second })).forEach { (key, count) ->
                val (itemSn, quality) = key
                val itemId = changes.firstOrNull { !it.isDeleted && it.item.itemSn == itemSn }?.item?.itemId ?: 0L
                bytes(1, Proto.message {
                    int64(1, itemId)
                    int32(2, itemSn)
                    int32(3, count)
                    int32(7, 1)
                    int32(10, 0)
                    int32(11, quality)
                })
            }
        }
    }

    /**
     * SC_PUT_ON_OR_TAKE_OFF_EQUIPMENT (37401).
     * Outer field 1 is DEquipCommon; its field 1 repeats DEquipSlotInfo.
     * DEquipSlotInfo: 1=slotId, 2=stateBits, 3=itemId, 4=itemSn, 5=refineLv.
     * Include touched empty slots so the client clears removed equipment.
     */
    private fun fashionGemSnapshot(roleId: Long, fashionSn: Int): GameDatabase.FashionGemResult {
        val root=runCatching { JSONObject(database.loadRoleData(roleId,"fashion_gem") ?: "{}") }.getOrDefault(JSONObject())
        val arr=root.optJSONObject("Gems")?.optJSONArray(fashionSn.toString())
        val slots=(0..2).map { arr?.optInt(it,0) ?: 0 }
        val level=root.optJSONObject("Enhance")?.optInt(fashionSn.toString(),0) ?: 0
        return GameDatabase.FashionGemResult(slots,level,emptyList())
    }

    /** Permanent unlocked suit record; DExterior fields are Sn=1, Wear=2, ExpiredTime=3. */
    private fun scActivatedFashion(fashionSn: Int, wear: Boolean = false): ByteArray = Proto.message {
        bytes(2,Proto.message {
            int32(1,fashionSn)
            bool(2,wear)
            int64(3,-1L)
        })
    }

    /** DSingleFashion: power, DExterior, unpacked gemSns, worstedLevel. */
    private fun scSingleFashion(fashionSn: Int, gems: List<Int>, enhanceLevel: Int): ByteArray = Proto.message {
        int64(1,enhanceLevel.coerceAtLeast(0)*100L)
        bytes(2,Proto.message { int32(1,fashionSn) })
        gems.filter { it>0 }.forEach { int32(3,it) }
        int32(4,enhanceLevel.coerceAtLeast(0))
    }

    private fun scEquipmentCommon(roleId: Long, touchedSlots: Collection<Int>): ByteArray {
        val slots = sortedMapOf<Int, GameDatabase.EquippedItem>()
        database.listEquipment(roleId).forEach { slots[it.slotId] = it }
        // The original client InitEquipData processes SlotInfosList sequentially and calls
        // EquipSlot.Clear() for every record before applying its ItemId. Sending two records
        // for one slot (scheme 0 with the item, then scheme 1 without ItemId) therefore clears
        // the just-applied equipment locally. Send exactly one record per slot for the active
        // scheme (0), including empty slots so GetEquipSlotPos can resolve first-time equips.
        // Always advertise the canonical magic-treasure slot even if a stale/custom conf_EquipmentPos
        // resource omits it. The client resolves first-time wear targets from empty SlotInfos too.
        val slotIds = (EquipmentPositionCatalog.allClientSlotIds(context) + setOf(311) + slots.keys + touchedSlots.filter { it >= 0 }).toSortedSet()
        if (slotIds.isEmpty()) slotIds.add(0)
        return Proto.message {
            // DEquipCommon.curEquipSlot: EEquipSlot.Main = 0.
            int32(2, 0)
            slotIds.forEach { slotId ->
                val equipped = slots[slotId]
                // Client ItemMod.GetEquipSlotPos(TargetPos) searches DEquipSlotInfo.ItemId,
                // not the persistent item instance ID. For example, magic TargetPos=31 must
                // be present here even when empty; its physical client slot is SlotId=311.
                // The equipped instance itself is resolved from the separate bagType=3 list.
                bytes(1, Proto.message {
                    int32(1, slotId)
                    // Original client ItemInfo.IsEquipLoseEfficacy checks bit (1 << 1).
                    int32(2, if (equipped != null) EQUIP_STATE_EFFICACY_VALID else 0)
                    // DEquipSlotInfo field 3 is ItemId (int64), not equipment type.
                    // The client checks HasItemId and resolves the equipped instance from bagType=3.
                    if (equipped != null) {
                        int64(3, equipped.itemId)
                        int32(4, equipped.itemSn)
                        int32(5, equipped.refineLevel)
                    }
                    int32(6, 0)
                })
            }
        }
    }

    /** SC_ITEM_CHANGE equipment-bag refresh with embedded EquipComm (field 6). */
    private fun scEquipmentBagRefresh(
        roleId: Long,
        touchedSlots: Collection<Int>,
        qualityByItemSn: Map<Int, Int> = emptyMap(),
        addedItems: Collection<GameDatabase.InventoryItem> = emptyList(),
        removedItems: Collection<GameDatabase.InventoryItem> = emptyList()
    ): ByteArray = Proto.message {
        // Ordinary bag returns (e.g. replaced equipment) are safe AddList entries.
        addedItems.forEach { added -> bytes(1, dItemBytes(added)) }
        database.listEquipment(roleId).sortedBy { it.slotId }.forEach { equipped ->
            bytes(2, dEquipmentItemBytes(
                roleId, equipped, qualityByItemSn[equipped.itemSn] ?: equipped.quality
            ))
        }
        // DelList must be embedded even when the resulting equipment bag is empty.
        // This keeps the equipment-bag list present for the client's OnSCItemChange
        // refresh gate while the same packet carries the now-empty EquipComm.
        removedItems.forEach { removed -> bytes(3, dItemBytes(removed)) }
        int32(4, 0)
        bytes(6, scEquipmentCommon(roleId, touchedSlots))
    }

    /** SCEquipComm(37421) wraps the same DEquipCommon payload used by 37401. */
    private fun scEquipmentLoginSnapshot(
        roleId: Long,
        touchedSlots: Collection<Int> = emptyList()
    ): ByteArray = Proto.message { bytes(1, scEquipmentCommon(roleId, touchedSlots)) }

    /** SC_PUT_ON_OR_TAKE_OFF_EQUIPMENT (37401). */
    private fun scEquipmentSnapshot(roleId: Long, touchedSlots: Collection<Int>): ByteArray =
        Proto.message { bytes(1, scEquipmentCommon(roleId, touchedSlots)) }

    private fun scItemChange(
        change: GameDatabase.InventoryChange,
        from: Int = 1,
        roleId: Long? = null
    ): ByteArray {
        // Both the ordinary bag (bagType=1) and the dedicated equipment bag
        // (bagType=3) carry live DItem instances. Keep MagicWeaponInfo attached
        // while an item moves between those bags; only delete notifications omit it.
        val isMagicTreasure = isClientMagicTreasure(change.item.itemSn)
        val hasVerifiedDefaults = isMagicTreasure &&
            MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(context, change.item.itemSn)
        val shouldAttachMagicInfo = roleId != null && !change.isDeleted &&
            change.item.bagType in setOf(1, 3) && isMagicTreasure && hasVerifiedDefaults
        if (isMagicTreasure) {
            ServerLog.add(
                context,
                "法宝背包穿戴前置核验：roleId=${roleId ?: -1} itemId=${change.item.itemId} " +
                    "itemSn=${change.item.itemSn} deleted=${change.isDeleted} isNew=${change.isNew} " +
                    "bagType=${change.item.bagType} count=${change.item.count} " +
                    "clientMagicTreasure=$isMagicTreasure verifiedDefaults=$hasVerifiedDefaults " +
                    "magicInfoField19=$shouldAttachMagicInfo"
            )
        }
        val magicInfo = if (shouldAttachMagicInfo) {
            dMagicWeaponInfoBytes(roleId!!, change.item.itemId, change.item.itemSn)
        } else null
        val itemBytes = dItemBytes(change.item, magicInfo)
        return Proto.message {
            when {
                change.isDeleted -> bytes(3, itemBytes)
                change.isNew -> bytes(1, itemBytes)
                else -> bytes(2, itemBytes)
            }
            int32(4, from)
        }
    }

    /** SCSyncShopLimit (30363): repeated DGoodsBuyRecord fields goodsSn=1, times=2. */
    private fun scShopLimitSnapshot(roleId: Long): ByteArray = Proto.message {
        database.loadShopLimit(roleId).toSortedMap().forEach { (goodsSn, times) ->
            bytes(1, Proto.message { int32(1, goodsSn); int32(2, times) })
        }
    }

    private fun scRefreshCurrencyExpSnapshot(roleId: Long): ByteArray = Proto.message {
        bytes(1, Proto.message { int32(1, 1104); int64(2, database.getCurrency(roleId, 1104)) })
        // Match Login.cs: the EXP-only initialization is sent separately with silent=true.
        bool(4, true)
    }

    /**
     * Login currency snapshot: restore every persisted non-EXP currency, not only copper.
     * EXP (1104) is intentionally sent in its own silent packet to match Login.cs.
     * Copper (1103) remains present even for legacy roles with no currency row.
     */
    private fun scRefreshCurrencySnapshot(roleId: Long): ByteArray {
        val currencies = database.listCurrencies(roleId).toMutableMap()
        currencies.remove(1104)
        currencies.putIfAbsent(1103, database.getCurrency(roleId, 1103))
        return Proto.message {
            currencies.toSortedMap().forEach { (key, value) ->
                bytes(1, Proto.message { int32(1, key); int64(2, value) })
            }
        }
    }

    private fun scRefreshCurrencyUpdate(currencyKey: Int, value: Long, delta: Long = 0L): ByteArray = Proto.message {
        bytes(1, Proto.message { int32(1, currencyKey); int64(2, value) })
        if (currencyKey == 1104 && delta > 0L) int64(5, delta)
    }
    private data class MagicDef(val sn: Int, val skillId: Int, val requireLevel: Int)

    // Full source-exported magic.tsv catalog (1,815 rows); unknown SNs remain rejected.
    private fun magicDef(sn: Int): MagicDef? =
        MagicCatalog.get(context, sn)?.let { MagicDef(it.sn, it.skillId, it.requireLevel) }

    /** Intrinsic skill wrappers supplied by the currently worn magic treasure (slot 311). */
    private fun intrinsicMagicSkillLevels(roleId: Long, auditTag: String? = null): Map<Int, Pair<Int, Int>> {
        val worn = database.listEquipment(roleId).firstOrNull { it.slotId == 311 }
        if (worn == null) {
            if (auditTag != null) ServerLog.add(context, "法宝固有技能空槽追踪：roleId=$roleId tag=$auditTag slot311=EMPTY reason=no_equipped_item")
            return emptyMap()
        }
        val defaults = MagicWeaponEnergyCatalog.weaponDefaults(context, worn.itemSn)
        val resolved = linkedMapOf<Int, Pair<Int, Int>>()
        val details = defaults.exSkillList.mapIndexed { index, pair ->
            val (skillId, level) = pair
            val wrapper = MagicCatalog.getBySkillIdAndLevel(context, skillId, level)
            val reason = when {
                wrapper == null -> "wrapper_not_found"
                wrapper.skillType != 5 -> "wrapper_type_${wrapper.skillType}_not_5"
                wrapper.sn <= 0 -> "invalid_wrapper_sn"
                else -> { resolved[wrapper.sn] = skillId to level; "resolved_wrapper_${wrapper.sn}" }
            }
            "exSkill[$index]=$skillId/$level:$reason"
        }
        if (auditTag != null) ServerLog.add(context, "法宝固有技能空槽追踪：roleId=$roleId tag=$auditTag slot311=${worn.slotId} itemSn=${worn.itemSn} sourceCount=${defaults.exSkillList.size} resolvedCount=${resolved.size} details=[${details.joinToString(";")}] ")
        return resolved
    }

    private val magicSlotLimit: Int
        get() = MagicParameterCatalog.intValue(context, "Skill_slots_number")

    private fun loadMagicEquipGroups(roleId: Long): JSONObject {
        val raw = database.loadRoleData(roleId, "magic_equip") ?: return JSONObject()
        return try { JSONObject(raw).optJSONObject("Slots") ?: JSONObject() } catch (_: Exception) { JSONObject() }
    }

    private fun magicEquipList(
        roleId: Long,
        group: Int = 0,
        fallbackToOtherGroups: Boolean = true
    ): List<Int> {
        val slots = loadMagicEquipGroups(roleId)
        val groups = buildMap {
            val keys = slots.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val groupKey = key.toIntOrNull() ?: continue
                val list = slots.optJSONArray(key) ?: continue
                put(groupKey, (0 until list.length()).map { list.optInt(it) })
            }
        }
        return selectMagicEquipGroup(groups, group, fallbackToOtherGroups)
    }

    private fun loadMagicTreasureCultivateGroups(roleId: Long): JSONObject {
        val raw = database.loadRoleData(roleId, "magic_treasure_cultivate_equip") ?: return JSONObject()
        return try { JSONObject(raw).optJSONObject("Slots") ?: JSONObject() } catch (_: Exception) { JSONObject() }
    }

    private fun handleMagicTreasureCultivateEquip(roleId: Long, group: Int, skillIds: List<Int>): Int {
        val wornTreasureSn = database.listEquipment(roleId).firstOrNull { it.slotId == 311 }?.itemSn ?: 0
        val resolved = MagicTreasureCultivateEquip.resolve(
            wornTreasureSn, group, skillIds
        ) { skillId, masteryLevel ->
            MagicCatalog.getBySkillIdAndLevel(context, skillId, masteryLevel)
        } ?: return 1
        val slots = loadMagicTreasureCultivateGroups(roleId).apply {
            put(group.toString(), JSONArray().also { array -> skillIds.forEach { array.put(it) } })
        }
        return if (database.saveRoleData(
                roleId, "magic_treasure_cultivate_equip", JSONObject().put("Slots", slots).toString()
            )) 0 else 3
    }

    private fun scMagicTreasureEquipAck(roleId: Long, group: Int, result: Int): ByteArray {
        var effectiveResult = result
        var slots = ByteArray(0)
        if (result == 0) {
            val saved = loadMagicTreasureCultivateGroups(roleId).optJSONArray(group.toString())
            val skillIds = saved?.let { array -> (0 until array.length()).map { array.optInt(it, -1) } }
                ?: List(9) { -1 }
            val wornTreasureSn = database.listEquipment(roleId).firstOrNull { it.slotId == 311 }?.itemSn ?: 0
            val resolved = MagicTreasureCultivateEquip.resolve(
                wornTreasureSn, group, skillIds
            ) { skillId, masteryLevel ->
                MagicCatalog.getBySkillIdAndLevel(context, skillId, masteryLevel)
            }
            if (resolved == null) {
                effectiveResult = 1
            } else {
                // The first two cells of every cultivate group are automatic slots
                // backed by the currently worn treasure's authoritative ExSkillList.
                // They are not persisted as manual cultivate choices.
                val intrinsic = intrinsicMagicSkillLevels(roleId, "32908 group=$group").entries.take(2)
                val intrinsicSlots = intrinsic.mapIndexed { index, entry ->
                    val (wrapperSn, skill) = entry
                    val (skillId, level) = skill
                    val magic = Proto.message {
                        int32(1, skillId)
                        int32(2, level)
                        bool(3, true)
                        int32(4, wrapperSn)
                        bool(5, false)
                    }
                    val loc = requireNotNull(MagicTreasureCultivateEquip.locForGroupSlot(group, index))
                    loc to encodeDMagicSlot(magic, loc)
                }
                val manualSlots = resolved.map { skill ->
                    val magic = Proto.message {
                        int32(1, skill.skillId)
                        int32(2, skill.masteryLevel)
                        bool(3, true)
                        int32(4, skill.wrapperSn)
                        bool(5, false)
                    }
                    skill.loc to encodeDMagicSlot(magic, skill.loc)
                }
                slots = Proto.message {
                    (intrinsicSlots + manualSlots).forEach { (_, encoded) -> bytes(2, encoded) }
                }
                val audit = (intrinsicSlots.mapIndexed { index, pair ->
                    "intrinsic${index + 1}=loc${pair.first}"
                } + resolved.map { skill ->
                    "manual=loc${skill.loc}:${skill.skillId}/${skill.masteryLevel}/${skill.wrapperSn}"
                }).joinToString(";")
                ServerLog.add(context, "法宝培养技能回包槽位核验：roleId=$roleId group=$group slots=$audit")
            }
        }
        val ack = Proto.message { int32(1, effectiveResult) } + slots + Proto.message { int32(3, group) }
        val slotCount = validateScMagicEquipAckPayload(ack)
        ServerLog.add(context, "32908回包最终wire校验：roleId=$roleId group=$group result=$effectiveResult slots=$slotCount requiredLocAndMagic=present")
        return ack
    }

    private fun handleMagicEquip(
        roleId: Long,
        roleLevel: Int,
        group: Int,
        sns: List<Int>,
        intrinsicSkills: Map<Int, Pair<Int, Int>> = intrinsicMagicSkillLevels(roleId)
    ): Int {
        if (group !in setOf(1, 2)) return 3
        if (sns.size > magicSlotLimit) return 3
        val occupiedSns = sns.filter { it != -1 }
        if (occupiedSns.distinct().size != occupiedSns.size) return 2
        // Empty slots retain their positions. Intrinsic type-5 wrappers are valid only
        // while supplied by the currently worn magic treasure; ordinary wrappers must
        // still be learned and satisfy their character-level requirement.
        if (occupiedSns.any { sn ->
                val intrinsic = intrinsicSkills[sn]
                val definition = MagicCatalog.get(context, sn)
                when {
                    definition == null -> true
                    definition.skillType == 5 -> intrinsic == null
                    !isMagicEquipSkillTypeAllowed(definition.skillType) -> true
                    else -> !database.hasMagicLevel(roleId, sn) || database.getMagicLevel(roleId, sn) < 1
                }
            }) return 1
        if (occupiedSns.any { sn ->
                val definition = MagicCatalog.get(context, sn) ?: return@any true
                definition.skillType != 5 && definition.requireLevel > roleLevel
            }) return 1
        val root = JSONObject().put("Slots", loadMagicEquipGroups(roleId).apply {
            put(group.toString(), JSONArray().also { array -> sns.forEach { sn -> array.put(sn) } })
        })
        return if (database.saveRoleData(roleId, "magic_equip", root.toString())) 0 else 3
    }

    private fun magicSlotsBytes(
        roleId: Long,
        sns: List<Int>,
        outerField: Int,
        allowedSkillTypes: Set<Int> = setOf(1, 2, 3),
        locBySn: Map<Int, Int>? = null,
        additionalSkillLevels: Map<Int, Int> = emptyMap()
    ): ByteArray {
        // Ordinary learned wrappers use role_magic. Intrinsic wrappers may be serialized
        // from the currently worn treasure's authoritative ExSkillList instead.
        val unlockedSns = sns.filter { sn ->
            val definition = MagicCatalog.get(context, sn)
            val suppliedLevel = additionalSkillLevels[sn]
            val level = suppliedLevel ?: if (database.hasMagicLevel(roleId, sn)) database.getMagicLevel(roleId, sn) else 0
            level >= 1 && definition != null && definition.skillType in allowedSkillTypes &&
                (definition.skillType == 5 && suppliedLevel != null ||
                    definition.skillType != 5 && database.hasMagicLevel(roleId, sn))
        }.distinct()
        val chunks = unlockedSns.mapIndexed { index, sn ->
            // In SCGetMagicInfo, every learned wrapper must be present so the client can
            // rebuild its learned-skill dictionary. Only equipped wrappers carry Loc.
            val loc = if (locBySn == null) index else locBySn[sn]
            val def = requireNotNull(magicDef(sn)) { "Original conf_MagicWrapper missing for equipped skill SN=$sn" }
            // Read the persisted level once so the database value used for the
            // packet and the value audited below cannot diverge within this snapshot.
            val databaseLevel = additionalSkillLevels[sn] ?: database.getMagicLevel(roleId, sn)
            val magic = Proto.message {
                int32(1, def.skillId)
                int32(2, databaseLevel)
                bool(3, true)
                int32(4, sn)
                bool(5, false)
            }
            // Audit the actual serialized DMagic, not just the values before encoding.
            // This catches field-number/type regressions that can make the client see level 0.
            val wireFields = ProtoWireRuntime.decode(magic)
            val wireSkillId = ProtoWireRuntime.varint(wireFields, 1)?.toInt()
            val wireLevel = ProtoWireRuntime.varint(wireFields, 2)?.toInt()
            val wireRealSn = ProtoWireRuntime.varint(wireFields, 4)?.toInt()
            val wireMatchesDatabase = wireSkillId == def.skillId &&
                wireLevel == databaseLevel && wireRealSn == sn
            ServerLog.add(
                context,
                "DMagic最终编码核验：roleId=$roleId sn=$sn dbLevel=$databaseLevel " +
                    "wireSkillId=$wireSkillId wireLevel=$wireLevel wireRealSn=$wireRealSn " +
                    "match=$wireMatchesDatabase"
            )
            check(wireMatchesDatabase) {
                "DMagic wire mismatch: roleId=$roleId sn=$sn dbLevel=$databaseLevel " +
                    "skillId=$wireSkillId level=$wireLevel realSn=$wireRealSn"
            }
            encodeDMagicSlot(magic, loc)
        }
        return Proto.message { chunks.forEach { bytes(outerField, it) } }
    }

    private fun scMagicEquipAck(roleId: Long, group: Int, result: Int): ByteArray {
        val equippedSlots = if (result == 0) magicEquipList(roleId, group, fallbackToOtherGroups = false) else emptyList()
        val ackLocations = magicEquipSlotLocations(equippedSlots, group)
        val intrinsic = intrinsicMagicSkillLevels(roleId)
        val slots = if (result == 0) magicSlotsBytes(
            roleId, equippedSlots, 2,
            allowedSkillTypes = setOf(1, 2, 3, 5),
            locBySn = ackLocations,
            additionalSkillLevels = intrinsic.mapValues { it.value.second }
        ) else ByteArray(0)
        val ackSlotAudit = ackLocations.toSortedMap().entries.joinToString(",") { (sn, loc) -> "$loc:$sn" }
        ServerLog.add(context, "技能装配回包槽位映射：roleId=$roleId group=$group result=$result slots=[$ackSlotAudit]")
        // Protobuf field order is not significant; concatenate the repeated field-2 payload
        // between the scalar result and slotGroup messages.
        val ack = Proto.message { int32(1, result) } + slots + Proto.message { int32(3, group) }
        val slotCount = validateScMagicEquipAckPayload(ack)
        ServerLog.add(context, "32908回包最终wire校验：roleId=$roleId group=$group result=$result slots=$slotCount requiredLocAndMagic=present")
        return ack
    }

    /**
     * SCGetMagicInfo(32902): field 1 is repeated DMagicSlot and field 2
     * is repeated DIntKeyIntValue (skillId -> addition level), per original client.
     */
    private fun scGetMagicInfo(roleId: Long): ByteArray {
        // Exact client IL for OnSCGetMagicInfo (0x06007ECB) clears the learned-wrapper
        // dictionary, then rebuilds it by calling AddZhuXianMagic for every field-1 entry.
        // Field 1 must therefore also carry intrinsic skillType=5 wrappers from the
        // currently equipped slot-311 treasure. The treasure UI resolves ExSkillList via
        // SkillCultivateMod.GetSkillBySn; DItem.ExSkillList alone does not populate this
        // dictionary. Keep these entries at Loc=-1 so they never occupy ordinary combat slots.
        val poolCandidates = MagicWeaponSkillPoolCatalog.allSkills().flatMap { (poolSn, skills) ->
            skills.mapNotNull { candidate ->
                MagicCatalog.getBySkillIdAndLevel(context, candidate.skillId, candidate.masteryLevel)?.let { wrapper ->
                    Triple(poolSn, candidate, wrapper)
                }
            }
        }
        val poolTypeAudit = poolCandidates.groupingBy { it.third.skillType }.eachCount().toSortedMap()
        val poolSampleAudit = poolCandidates.distinctBy { it.third.sn }.take(32).joinToString(";") {
            "pool=${it.first}/skill=${it.second.skillId}/level=${it.second.masteryLevel}/wrapper=${it.third.sn}/type=${it.third.skillType}"
        }
        ServerLog.add(
            context,
            "法宝技能池字典预检：candidateCount=${poolCandidates.size} typeCounts=$poolTypeAudit " +
                "ordinary32902Eligible=${poolCandidates.count { it.third.skillType in setOf(1, 2, 3) }} " +
                "sample=[$poolSampleAudit]"
        )
        val learnedLevels = database.listMagicLevels(roleId)
        val allLearnedAudit = learnedLevels.entries.sortedBy { it.key }.joinToString(";") { (sn, level) ->
            val definition = MagicCatalog.get(context, sn)
            "$sn/level=$level/skill=${definition?.skillId}/type=${definition?.skillType}/included=${definition?.skillType in setOf(1, 2, 3)}"
        }
        ServerLog.add(context, "武学同步过滤审计：roleId=$roleId rawCount=${learnedLevels.size} raw=[$allLearnedAudit]")
        val learnedWrappers = learnedLevels.entries
            .filter { (sn, level) -> level >= 1 && MagicCatalog.get(context, sn)?.skillType in setOf(1, 2, 3) }
            .mapNotNull { (sn, level) ->
                MagicCatalog.get(context, sn)?.let { Triple(it.skillId, sn, level) }
            }
        // The selected list is used only to assign Loc values. A persisted empty
        // combat bar remains empty, while learned wrappers are still sent with Loc=-1
        // so ClearZhuXianSkill + AddZhuXianMagic does not erase their learned state.
        val persistedEquipState = database.loadRoleData(roleId, "magic_equip")
        val hasPersistedEquipState = persistedEquipState != null
        val loadedEquipGroups = loadMagicEquipGroups(roleId)
        val equipGroups = buildMap {
            val keys = loadedEquipGroups.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val groupKey = key.toIntOrNull() ?: continue
                val list = loadedEquipGroups.optJSONArray(key) ?: continue
                put(groupKey, (0 until list.length()).map { list.optInt(it) })
            }
        }
        val initialSkillLevel = learnedLevels[101] ?: 0
        val equipGroupAudit = equipGroups.toSortedMap().entries.joinToString(";") { (group, sns) ->
            "$group=[${sns.joinToString(",")}]"
        }
        ServerLog.add(
            context,
            "武学槽位原始状态审计：roleId=$roleId persisted=$hasPersistedEquipState " +
                "rawState=${persistedEquipState ?: "<none>"} initialSN101Level=$initialSkillLevel " +
                "groups=[$equipGroupAudit]"
        )
        val persistedSelectedSlots = selectMagicEquipSnapshot(
            hasPersistedState = hasPersistedEquipState,
            groups = equipGroups,
            initialSkillLevel = initialSkillLevel,
            defaultGroup = 1
        )
        val equippedSns = persistedSelectedSlots.filter { sn ->
            sn != -1 && learnedLevels[sn]?.let { it >= 1 } == true &&
                MagicCatalog.get(context, sn)?.skillType in setOf(1, 2, 3)
        }
        val selected = equippedSns.distinct()
        // The original client stores AddZhuXianMagic entries by SkillId. Sending
        // multiple wrapper SNs for one SkillId makes later entries overwrite the
        // equipped wrapper (and its Loc) in the UI dictionary.
        val learnedSns = selectMagicInfoWrapperSns(learnedWrappers, selected.toSet())
        val levels = learnedSns.joinToString(",") { sn ->
            "${magicDef(sn)?.skillId ?: 0}:${learnedLevels[sn] ?: 0}@$sn"
        }
        ServerLog.add(
            context,
            "武学槽位状态同步：roleId=$roleId learnedCount=${learnedSns.size} " +
                "equippedCount=${equippedSns.size} wrappers=[$levels]"
        )
        val intrinsicWrapperSns = intrinsicMagicSkillLevels(roleId).keys
        val slotLocations = magicEquipSlotLocations(
            persistedSelectedSlots,
            group = 1
        ).filterKeys { it in selected || it in intrinsicWrapperSns }
        val slotLocationAudit = slotLocations.toSortedMap().entries.joinToString(",") { (sn, loc) -> "$loc:$sn" }
        val ordinaryGroup = 1
        ServerLog.add(context, "武学同步Loc位置核验：roleId=$roleId group=$ordinaryGroup slots=[$slotLocationAudit]")
        val ordinarySlotList = magicSlotsBytes(
            roleId, learnedSns, 1,
            allowedSkillTypes = setOf(1, 2, 3),
            locBySn = slotLocations
        )

        val equippedTreasure = database.listEquipment(roleId).firstOrNull { it.slotId == 311 &&
            isClientMagicTreasure(it.itemSn) && MagicWeaponEnergyCatalog.hasVerifiedWeaponDefaults(context, it.itemSn)
        }
        val treasureSkillEntries = equippedTreasure?.let { equipped ->
            MagicWeaponEnergyCatalog.weaponDefaults(context, equipped.itemSn).exSkillList.mapNotNull { (skillId, level) ->
                val wrapper = MagicCatalog.getBySkillIdAndLevel(context, skillId, level)
                    ?.takeIf { it.skillType == 5 && it.sn > 0 }
                    ?: return@mapNotNull null
                // The client indexes ZhuXian skills by conf_MagicWrapper.sn, not skillId.
                // Keep different wrappers even when they share a skillId with ordinary skills
                // or another intrinsic entry; only duplicate wrapper SNs collide client-side.
                val magic = Proto.message {
                    int32(1, wrapper.skillId)
                    int32(2, level)
                    bool(3, true)
                    int32(4, wrapper.sn)
                    bool(5, false)
                }
                // Keep the intrinsic dictionary entry at the ordinary assembly Loc
                // when this intrinsic skill is equipped there; otherwise keep Loc=-1.
                Triple(wrapper.sn, skillId, encodeDMagicSlot(magic, slotLocations[wrapper.sn] ?: -1))
            }
        }.orEmpty().distinctBy { it.first }.map { it.third }
        val treasureSkillAudit = equippedTreasure?.let { equipped ->
            MagicWeaponEnergyCatalog.weaponDefaults(context, equipped.itemSn).exSkillList.joinToString(";") { (skillId, level) ->
                val wrapper = MagicCatalog.getBySkillIdAndLevel(context, skillId, level)
                "$skillId:$level->${wrapper?.sn ?: 0}/type=${wrapper?.skillType ?: -1}"
            }
        }.orEmpty()
        ServerLog.add(
            context,
            "法宝技能字典同步：roleId=$roleId equippedItem=${equippedTreasure?.itemId ?: 0} " +
                "itemSn=${equippedTreasure?.itemSn ?: 0} entries=${treasureSkillEntries.size} " +
                "skills=[$treasureSkillAudit] loc=-1"
        )
        // Concatenating protobuf messages preserves repeated field 1 semantics.
        val slotList = ordinarySlotList + Proto.message {
            treasureSkillEntries.forEach { bytes(1, it) }
        }
        val additionLevels = database.listMagicAdditionLevels(roleId)
        ServerLog.add(context, "武学附加等级同步：roleId=$roleId count=${additionLevels.size} values=${additionLevels.toSortedMap()}")
        return encodeScGetMagicInfo(slotList, additionLevels)
    }

    /**
     * SCMagicQuery(61018) rebuilds SkillMgr combat-skill objects.
     * Unlike 32902, it contains only equipped slots with Loc >= 0.
     * A Loc=-1 sentinel clears stale combat skills when the bar is empty.
     */
    private fun scMagicQuery(roleId: Long): ByteArray {
        val learnedLevels = database.listMagicLevels(roleId)
        val learnedSns = learnedLevels.entries
            .filter { (sn, level) -> level >= 1 && MagicCatalog.get(context, sn)?.skillType in setOf(1, 2, 3) }
            .map { it.key }
            .toSet()
        val intrinsic = intrinsicMagicSkillLevels(roleId)
        val persistedEquipState = database.loadRoleData(roleId, "magic_equip")
        val groupsJson = loadMagicEquipGroups(roleId)
        val groups = buildMap {
            val keys = groupsJson.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val group = key.toIntOrNull() ?: continue
                val slots = groupsJson.optJSONArray(key) ?: continue
                put(group, (0 until slots.length()).map { slots.optInt(it) })
            }
        }
        val selectedSlots = selectMagicEquipSnapshot(
            hasPersistedState = persistedEquipState != null,
            groups = groups,
            initialSkillLevel = learnedLevels[101] ?: 0,
            defaultGroup = 1
        )
        val equipped = selectedSlots.filter { sn ->
            sn != -1 && (
                sn in learnedSns && (learnedLevels[sn] ?: 0) >= 1 ||
                    sn in intrinsic
                )
        }.distinct()
        val locations = magicEquipSlotLocations(selectedSlots, group = 1).filterKeys { it in equipped }
        val slotList = if (equipped.isEmpty()) {
            Proto.message {
                val emptyMagic = Proto.message {
                    int32(1, 0)
                    int32(2, 0)
                    bool(3, true)
                    int32(4, 0)
                    bool(5, false)
                }
                bytes(1, encodeDMagicSlot(emptyMagic, -1))
            }
        } else {
            magicSlotsBytes(
                roleId, equipped, 1,
                allowedSkillTypes = setOf(1, 2, 3, 5),
                locBySn = locations,
                additionalSkillLevels = intrinsic.mapValues { it.value.second }
            )
        }
        // SkillMgr.InitSkills is the original-client entry point that populates
        // SkillInfoAll by DMagicSlot.Loc. 32908 is a separate cultivate ACK and
        // does not populate this collection; include the three cultivate groups
        // in 61018 so GetSkill(200..226) can resolve their entries.
        val cultivatePackets = ArrayList<ByteArray>()
        val wornTreasureSn = database.listEquipment(roleId).firstOrNull { it.slotId == 311 }?.itemSn ?: 0
        val intrinsicEntries = intrinsic.entries.take(2)
        val cultivateGroups = loadMagicTreasureCultivateGroups(roleId)
        for (cultivateGroup in 5..7) {
            intrinsicEntries.forEachIndexed { index, entry ->
                val (wrapperSn, skill) = entry
                val loc = requireNotNull(MagicTreasureCultivateEquip.locForGroupSlot(cultivateGroup, index))
                cultivatePackets += magicSlotsBytes(
                    roleId, listOf(wrapperSn), 1,
                    allowedSkillTypes = setOf(5),
                    locBySn = mapOf(wrapperSn to loc),
                    additionalSkillLevels = mapOf(wrapperSn to skill.second)
                )
            }
            val saved = cultivateGroups.optJSONArray(cultivateGroup.toString())
            val skillIds = saved?.let { array -> (0 until array.length()).map { array.optInt(it, -1) } }
                ?: List(9) { -1 }
            val resolved = MagicTreasureCultivateEquip.resolve(wornTreasureSn, cultivateGroup, skillIds) { skillId, masteryLevel ->
                MagicCatalog.getBySkillIdAndLevel(context, skillId, masteryLevel)
            }
            if (resolved == null) {
                ServerLog.add(context, "61018法宝培养槽跳过：roleId=$roleId group=$cultivateGroup reason=resolve_failed")
            } else {
                resolved.forEach { skill ->
                    cultivatePackets += magicSlotsBytes(
                        roleId, listOf(skill.wrapperSn), 1,
                        allowedSkillTypes = setOf(1, 2, 3),
                        locBySn = mapOf(skill.wrapperSn to skill.loc)
                    )
                }
            }
        }
        val completeSlotList = cultivatePackets.fold(slotList) { acc, packet -> acc + packet }
        ServerLog.add(
            context,
            "战斗技能同步61018：roleId=$roleId equipped=${equipped.size} " +
                "slots=${locations.toSortedMap().entries.joinToString(",") { (sn, loc) -> "$loc:$sn" }} " +
                "cultivatePackets=${cultivatePackets.size} cultivateGroups=5,6,7 " +
                "emptySentinel=${equipped.isEmpty()}"
        )
        return encodeScMagicQuery(completeSlotList)
    }

    private fun sendMagicSnapshots(output: OutputStream, roleId: Long) {
        send(output, SC_GET_MAGIC_INFO, scGetMagicInfo(roleId))
        send(output, SC_MAGIC_QUERY, scMagicQuery(roleId))
    }

    /**
     * Minimal single-player scene bootstrap. ConfData raw-script SQLite confirms
     * scene 301 = Scene_01_HYC_Final and enterPoint=(1188.5, 51.3000488, 1155.0).
     * DVector3 tags 1/2/3 fixed32 are confirmed by exact-build ARM64 WriteTo/MergeFrom disassembly.
     */
    /** SCQuerySceneSubLine(60044): sceneSn, repeated DSceneSummary, lineCount, page. */
    /** SCQueryAttributes(61351): source-backed DIntKeyFloatValue entries. */
    private fun equipmentBonuses(roleId: Long?): Map<Int, Float> {
        if (roleId == null || roleId <= 0L) return emptyMap()
        val equipped = database.listEquipment(roleId)
        val ordinary = EquipmentAttributeCatalog.bonus(
            context, equipped.filterNot { it.slotId == 311 }, database.loadEquipmentRandomAttr(roleId)
        )
        val magicTreasure = MagicWeaponAttributeCatalog.bonus(
            context, equipped,
            levelForItem = { itemId -> database.magicWeaponEnergyState(roleId, itemId).level },
            bloodRefineForItem = { itemId -> database.magicWeaponBloodRefine(roleId, itemId) }
        )
        return buildMap {
            ordinary.forEach { (key, value) -> put(key, (get(key) ?: 0f) + value) }
            magicTreasure.forEach { (key, value) -> put(key, (get(key) ?: 0f) + value) }
        }
    }

    private fun wornTitleBonuses(roleId: Long?): TitleAttributeBonuses {
        if (roleId == null || roleId <= 0L) return TitleAttributeBonuses(emptyMap(), emptyMap())
        val wornTitleSn = database.getWornTitle(roleId, System.currentTimeMillis() / 1000L)
        return TitleAttributeCatalog.bonuses(context, wornTitleSn)
    }

    private fun roleMaxHp(level: Int, roleId: Long?): Float =
        roleAttributes(level, roleId).firstOrNull { it.first == 10 }?.second ?: 150f

    private fun roleMaxMp(level: Int, roleId: Long?): Float =
        roleAttributes(level, roleId).firstOrNull { it.first == 710 }?.second ?: 120f

    private fun roleAttributes(level: Int, roleId: Long? = null): List<Pair<Int, Float?>> {
        // conf_LevelAttribute is the source of level/archetype growth stats; the previous
        // hardcoded attack=15 ignored the role's actual level-145 attack (671 for character 1).
        val role = roleId?.let { database.findRoleById(it) }
        val characterSn = role?.characterSn ?: 1
        val levelBase = LevelAttributeCatalog.attributes(context, level, characterSn)
        val hp = levelBase[10]?.takeIf { it > 0f } ?: (150f + maxOf(0, level - 1) * 30f)
        val mp = levelBase[710]?.takeIf { it > 0f } ?: 120f
        val attack = levelBase[70]?.takeIf { it > 0f } ?: 15f
        val defense = levelBase[90]?.takeIf { it > 0f } ?: 5f
        val hit = levelBase[110]?.takeIf { it > 0f } ?: 120f
        val dodge = levelBase[120]?.takeIf { it > 0f } ?: 75f
        val base = listOf(
            10 to hp, 20 to 1f, 30 to 4f, 50 to hp, 70 to attack, 90 to defense,
            110 to hit, 120 to dodge, 130 to 0f, 140 to 0f,
            150 to 100f, 160 to 0f, 170 to 15000f, 180 to 0f,
            270 to 5f, 280 to null, 510 to null, 650 to 1f,
            670 to 1f, 700 to 1f, 710 to mp, 720 to 4f, 730 to mp,
            760 to 0f, 770 to 0f, 1000 to 1f, 1030 to 1f, 1040 to 1f,
            1080 to 1f, 1160 to 100f, 1170 to 0f, 1180 to 1f, 1190 to 1f,
            1200 to 1f, 1210 to 0f, 1220 to 0f, 1260 to 0f, 1270 to 0f, 1280 to 0f,
            3110 to 0f,
            1290 to 0f, 1300 to 0f
        )
        // Resolve the role's current profession through the original conf_TransJob
        // table, then project only learned passive wrappers for that basicJob.
        // Treasure formulas use these source-defined keys: 3120/3130/3140/3150/3160.
        val roleJob = role?.profession?.let { professionSn ->
            OriginalClientConfigCatalog.row(
                context, "conf_TransJob", "sn=?", arrayOf(professionSn.toString())
            )?.get("basicJob") as? Number
        }?.toInt()?.takeIf { it in 1..4 }
        val passiveBonuses = if (roleId != null && roleJob != null) {
            MagicPassiveAttributeCatalog.bonuses(context, database.listMagicLevels(roleId), roleJob)
        } else emptyMap()
        val combinedBonuses = linkedMapOf<Int, Float>().apply {
            equipmentBonuses(roleId).forEach { (key, value) -> put(key, (this[key] ?: 0f) + value) }
            passiveBonuses.forEach { (key, value) -> put(key, (this[key] ?: 0f) + value) }
        }
        val titleBonuses = wornTitleBonuses(roleId)
        val equipped = EquipmentAttributeCatalog.merge(base, combinedBonuses)
        val titleScaled = TitleAttributeMath.applyPercent(equipped, titleBonuses.percent)
        val titled = EquipmentAttributeCatalog.merge(titleScaled, titleBonuses.fixed)
        val activeAuras = roleId?.let { database.getActiveAuras(it, System.currentTimeMillis()) }.orEmpty()
        return AuraAttributeMath.apply(titled, activeAuras, AuraAttributeMath.sourceMappings(context))
    }

    private fun attributeEntry(key: Int, value: Float?): ByteArray = Proto.message {
        int32(1, key)
        if (value != null) float32(2, value)
    }

    private fun scQueryAttributes(level: Int, roleId: Long? = null): ByteArray = Proto.message {
        roleAttributes(level, roleId).forEach { (key, value) -> bytes(1, attributeEntry(key, value)) }
    }

    private fun scAuraBegan(roleId: Long, snapshot: GameDatabase.AuraSnapshot, nowMs: Long): ByteArray =
        AuraProtocolCodec.began(
            roleId, snapshot.rule.auraSn, (snapshot.expiresAtMs - nowMs).coerceAtLeast(0L)
        )

    private fun sendActiveAuraSnapshot(output: OutputStream, roleId: Long) {
        val nowMs = System.currentTimeMillis()
        database.getActiveAuraSnapshots(roleId, nowMs).forEach { snapshot ->
            val remainingMs = snapshot.expiresAtMs - nowMs
            if (remainingMs > 0L) send(output, SC_AURA_BEGAN, scAuraBegan(roleId, snapshot, nowMs))
        }
    }

    /**
     * Recovery consumables are client-visible Auras too: *do_hp_increase and
     * *do_mp_increase carry Aura SNs. Send the original Aura lifecycle and apply
     * its source-defined periodic ticks separately from the immediate recovery.
     */
    private fun scheduleRecoveryAura(
        output: OutputStream,
        roleId: Long,
        aura: ItemRecoveryAura,
        maxHp: Float,
        maxMp: Float,
        isSessionActive: () -> Boolean,
        onTick: (Float, Float) -> Unit
    ) {
        Thread({
            try {
                val tickCount = (aura.durationMs / aura.tickIntervalMs).toInt()
                repeat(tickCount) {
                    Thread.sleep(aura.tickIntervalMs.toLong())
                    if (!isSessionActive()) return@Thread
                    val applied = database.applyRecoveryTick(
                        roleId,
                        if (aura.isHp) aura.tickAmount else 0,
                        if (aura.isHp) 0 else aura.tickAmount,
                        maxHp,
                        maxMp
                    ) ?: return@Thread
                    onTick(applied.first, applied.second)
                    ServerLog.add(
                        context,
                        "恢复Aura持续回复：roleId=$roleId auraSn=${aura.auraSn} " +
                            "resource=${if (aura.isHp) "HP" else "MP"} tick=${aura.tickAmount} " +
                            "current=${if (aura.isHp) applied.first else applied.second}"
                    )
                }
                if (isSessionActive()) {
                    send(output, SC_AURA_ENDED, AuraProtocolCodec.ended(roleId, aura.auraSn.toLong()))
                    ServerLog.add(context, "恢复Aura结束同步：roleId=$roleId auraSn=${aura.auraSn}")
                }
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            } catch (e: Exception) {
                ServerLog.add(context, "恢复Aura处理失败：roleId=$roleId auraSn=${aura.auraSn} reason=${e.message}")
            }
        }, "recovery-aura-$roleId-${aura.auraSn}").apply { isDaemon = true }.start()
    }

    private fun scheduleAuraExpiry(
        output: OutputStream,
        roleId: Long,
        snapshot: GameDatabase.AuraSnapshot,
        isSessionActive: () -> Boolean
    ) {
        val delay = (snapshot.expiresAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
        Thread({
            try {
                Thread.sleep(delay)
                if (!isSessionActive()) return@Thread
                val stillActive = database.getActiveAuras(roleId, System.currentTimeMillis())
                    .any { it.auraSn == snapshot.rule.auraSn }
                if (stillActive) return@Thread
                send(output, SC_AURA_ENDED, AuraProtocolCodec.ended(roleId, snapshot.rule.auraSn.toLong()))
                ServerLog.add(context, "Aura到期同步：roleId=$roleId auraSn=${snapshot.rule.auraSn}")
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            } catch (e: Exception) {
                ServerLog.add(context, "Aura到期同步结束：roleId=$roleId auraSn=${snapshot.rule.auraSn} reason=${e.message}")
            }
        }, "aura-expiry-$roleId-${snapshot.rule.auraSn}").apply { isDaemon = true }.start()
    }


    private fun scUpdateSceneObjectAttr(roleId: Long, level: Int): ByteArray = Proto.message {
        int64(1, roleId)
        int32(2, 1)
        roleAttributes(level, roleId).forEach { (key, value) -> bytes(3, attributeEntry(key, value)) }
        bool(4, false)
    }

    private fun scRoleDeath(spawn: SceneMonsterSpawn, count: Int): ByteArray = Proto.message {
        int64(1, spawn.creatureSn.toLong())
        string(2, spawn.name)
        int32(3, 2)
        int32(7, 0)
        int32(12, count)
    }

    /** 60003 DSceneUnit(field 15=DDropItem) for a shared, world-visible ground drop. */
    private fun scSceneDropEnterView(drops: List<Pair<SharedDropLedger.DropRecord, SceneMonsterSpawn>>): ByteArray = Proto.message {
        drops.forEach { (record, spawn) ->
            val ownerName = database.findRoleById(record.assignedRoleId)?.name.orEmpty()
            val direction = Proto.message { float32(1, 0f); float32(2, 0f); float32(3, 1f) }
            val position = Proto.message {
                float32(1, record.dropX ?: spawn.x)
                float32(2, (record.dropY ?: spawn.y) + 0.15f)
                float32(3, record.dropZ ?: spawn.z)
            }
            val base = Proto.message {
                int64(1, record.dropId)
                int32(2, record.itemSn)
                string(3, "drop")
                bytes(4, direction)
                bytes(5, position)
                int32(8, 14) // EWorldObjectType.DROP
            }
            val dropItem = Proto.message {
                int32(1, record.itemSn)
                int64(2, record.assignedRoleId)
                string(3, ownerName)
                int32(4, record.itemCount)
                if (record.teamId > 0L) int64(5, record.teamId)
                int32(9, spawn.creatureSn)
                record.eligibleRoleIds.forEach { int64(11, it) }
            }
            val unit = Proto.message { bytes(1, base); bytes(15, dropItem) }
            bytes(2, unit)
        }
    }

    private fun broadcastSceneDrop(record: SharedDropLedger.DropRecord, spawn: SceneMonsterSpawn) {
        val body = scSceneDropEnterView(listOf(record to spawn))
        val radius2 = 130f * 130f
        onlinePeers.values.toList().forEach { peer ->
            if (peer.sceneSn != record.sceneSn || peer.lineId != record.lineId || peer.roleId !in record.eligibleRoleIds || peer.socket.isClosed) return@forEach
            val dx = peer.x - (record.dropX ?: spawn.x)
            val dz = peer.z - (record.dropZ ?: spawn.z)
            if (dx * dx + dz * dz > radius2) return@forEach
            val visible = onlineDropViews[peer.roleId] ?: return@forEach
            if (!visible.add(record.dropId)) return@forEach
            try { send(peer.output, SC_SCENE_OBJECT_ENTER_VIEW, body) }
            catch (_: Exception) { visible.remove(record.dropId) }
        }
    }

    private fun broadcastSceneDropLeave(record: SharedDropLedger.DropRecord) {
        val body = scSceneObjectLeaveView(listOf(record.dropId))
        record.eligibleRoleIds.forEach { roleId ->
            val visible = onlineDropViews[roleId] ?: return@forEach
            if (!visible.remove(record.dropId)) return@forEach
            val peer = onlinePeers[roleId] ?: return@forEach
            if (peer.sceneSn == record.sceneSn && peer.lineId == record.lineId && !peer.socket.isClosed) try { send(peer.output, SC_SCENE_OBJECT_LEAVE_VIEW, body) } catch (_: Exception) { }
        }
    }

    private fun scMonsterDropAward(spawn: SceneMonsterSpawn, record: SharedDropLedger.DropRecord): ByteArray = Proto.message {
        bytes(1, Proto.message {
            float32(1, record.dropX ?: spawn.x)
            float32(2, (record.dropY ?: spawn.y) + 0.5f)
            float32(3, record.dropZ ?: spawn.z)
        })
        bytes(2, Proto.message {
            int32(1, record.itemSn); int32(2, record.itemCount); int32(3, 0); int64(5, record.dropId)
        })
        int32(3, 0)
        int64(4, 0)
    }

    private fun questGoalBytes(quest: QuestDefinition, progress: Int, acceptTimeSeconds: Long): ByteArray = Proto.message {
        int32(1, quest.goalSn)
        int32(2, progress)
        if (acceptTimeSeconds > 0L) int64(4, acceptTimeSeconds * 1000L)
    }

    private fun questInfoBytes(state: GameDatabase.QuestState, forceZeroTime: Boolean = false): ByteArray {
        val quest = QuestCatalog.bySn(state.questSn) ?: return byteArrayOf()
        return Proto.message {
            int32(1, quest.sn)
            int32(2, state.state)
            if (state.acceptTimeSeconds > 0L || forceZeroTime) int64(3, state.acceptTimeSeconds * 1000L)
            if (!forceZeroTime && state.state != 3) bytes(4, questGoalBytes(quest, state.progress, state.acceptTimeSeconds))
            if (!forceZeroTime && state.state != 3) { int32(5, 0); int32(6, 0) }
        }
    }

    private fun scQueryQuestList(state: GameDatabase.QuestState): ByteArray = Proto.message {
        val quest = QuestCatalog.bySn(state.questSn)
        val groups = listOf(1, 2, 23, 24, 3, 18, 21, 11, 22, 5)
        groups.forEach { type ->
            bytes(1, Proto.message {
                int32(1, type)
                if (quest != null && quest.type == type && state.state >= 1 && state.state <= 2) {
                    bytes(3, questInfoBytes(state))
                }
            })
        }
    }

    private fun scUpdateQuest(state: GameDatabase.QuestState, forceZeroTime: Boolean = false): ByteArray = Proto.message {
        val info = questInfoBytes(state, forceZeroTime)
        if (info.isNotEmpty()) bytes(1, info)
    }

    private fun scUpdateQuestGoal(state: GameDatabase.QuestState): ByteArray = Proto.message {
        val quest = QuestCatalog.bySn(state.questSn) ?: return@message
        val update = Proto.message {
            int32(1, quest.sn)
            bytes(2, questGoalBytes(quest, state.progress, state.acceptTimeSeconds))
        }
        bytes(1, update)
    }

    private fun scUpdateQuestChain(): ByteArray = Proto.message {
        int32(1, 1001)
        int32(2, 0)
        int32(3, 0)
        int32(4, 0)
        int32(5, 0)
        int32(6, 0)
        int32(8, 1)
    }

    /** Send the same complete quest snapshot on first entry and every quest-chain transition. */
    private fun sendQuestSnapshot(output: OutputStream, state: GameDatabase.QuestState) {
        send(output, SC_UPDATE_QUEST_CHAIN, scUpdateQuestChain())
        send(output, SC_QUERY_QUEST_LIST, scQueryQuestList(state))
        if (state.questSn > 0 && state.state >= 1) {
            send(output, SC_UPDATE_QUEST, scUpdateQuest(state))
            send(output, SC_UPDATE_QUEST_GOAL, scUpdateQuestGoal(state))
        }
        ServerLog.add(context, "任务完整状态同步：quest=${state.questSn} state=${state.state} progress=${state.progress}")
    }

    private fun advanceQuest(
        output: OutputStream,
        roleId: Long,
        current: GameDatabase.QuestState,
        progressDelta: Int,
        onFinished: (QuestDefinition) -> Unit
    ) = QuestSubmissionGate.run {
        // Progress callbacks can race with submission or arrive late from a
        // previous goal. Re-read persisted state while holding the same gate.
        val latest = database.getQuestState(roleId) ?: return@run
        if (latest.questSn != current.questSn || latest.state != 1) {
            ServerLog.add(
                context,
                "忽略过期任务进度：roleId=$roleId requestQuest=${current.questSn} " +
                    "latestQuest=${latest.questSn} latestState=${latest.state}"
            )
            return@run
        }
        val quest = QuestCatalog.bySn(latest.questSn) ?: return@run
        // All callers report an increment (one kill/dialog step or the
        // client's CSFinishQuestGoal.Progress delta). Apply it to the freshly
        // read persisted value inside the gate so concurrent events are not lost.
        val progress = advanceQuestProgress(latest.progress, progressDelta, quest.need)
        val nextState = if (progress >= quest.need) 2 else latest.state
        ServerLog.add(
            context,
            "任务推进开始：roleId=$roleId quest=${quest.sn} state=${latest.state}->${nextState} " +
                "progress=${latest.progress}->${progress}/${quest.need}"
        )
        val updated = database.saveQuestState(roleId, quest.sn, nextState, progress, latest.acceptTimeSeconds)
        ServerLog.add(
            context,
            "任务状态已保存：roleId=$roleId quest=${updated.questSn} state=${updated.state} " +
                "progress=${updated.progress}/${quest.need}"
        )
        send(output, SC_UPDATE_QUEST_GOAL, scUpdateQuestGoal(updated))
        if (nextState == 2 && latest.state < 2) {
            send(output, SC_UPDATE_QUEST, scUpdateQuest(updated))
            ServerLog.add(context, "任务进入完成态并已写出更新：roleId=$roleId quest=${quest.sn}")
            onFinished(quest)
        }
    }

    /**
     * Port of ZxGame/Combat.cs AddExp: quest and kill EXP share the same
     * level-up, HP/attribute refresh, 61307 and 30344 protocol sequence.
     */
    private fun grantExperience(
        output: OutputStream,
        roleId: Long,
        startingLevel: Int,
        startingXp: Float,
        expDelta: Int,
        onLevelUp: (Int, Float) -> Unit
    ): Pair<Int, Float> {
        var level = startingLevel
        var xp = startingXp + expDelta.toFloat()
        var guard = 0
        while (xp.toDouble() >= expForLevel(level).toDouble() && guard++ < 30) {
            xp -= expForLevel(level).toFloat()
            level++
            val newMaxHp = roleMaxHp(level, roleId)
            onLevelUp(level, newMaxHp)
            database.updateRoleLevel(roleId, level)
            send(output, SC_LEVELUP, Proto.message { int32(1, level) })
            send(output, SC_UPDATE_HP, Proto.message { int64(1, roleId); int32(2, 2); float32(4, newMaxHp); int64(5, roleId) })
            send(output, SC_QUERY_ATTRIBUTES, scQueryAttributes(level, roleId))
            send(output, SC_UPDATE_SCENE_OBJECT_ATTR, scUpdateSceneObjectAttr(roleId, level))
        }
        check(database.saveRoleExperience(roleId, level, xp)) {
            "角色经验存档失败 roleId=$roleId"
        }
        database.setCurrency(roleId, 1104, xp.toLong())
        send(output, SC_UPDATE_XP, Proto.message { float32(1, xp) })
        send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(1104, xp.toLong(), expDelta.toLong()))
        return level to xp
    }

    private fun grantQuestReward(
        output: OutputStream,
        roleId: Long,
        quest: QuestDefinition,
        currentLevel: Int,
        currentXp: Float,
        onLevelUp: (Int, Float) -> Unit
    ): Pair<Int, Float> {
        // Persist item rewards before advancing quest state or granting the other rewards.
        // A failed inventory write must not be silently treated as a completed reward.
        quest.rewardItems.forEachIndexed { rewardIndex, reward ->
            require(reward.count > 0 && reward.overlap > 0) {
                "任务奖励配置无效：quest=${quest.sn} itemSn=${reward.sn} count=${reward.count} overlap=${reward.overlap}"
            }
            // Main-story quests are one-shot. Persist a stable per-role/per-quest/per-reward
            // ledger key so a reconnect or process restart between item grant and quest-state
            // advancement cannot silently grant the same reward twice.
            val grantKey = "quest:${roleId}:${quest.sn}:$rewardIndex:${reward.sn}"
            val changes = database.addInventoryItems(
                roleId, reward.sn, reward.count, reward.quality, reward.overlap,
                grantKey = grantKey
            )
            if (changes == null) {
                ServerLog.add(
                    context,
                    "任务物品奖励入库失败：roleId=$roleId quest=${quest.sn} itemSn=${reward.sn} " +
                        "count=${reward.count} quality=${reward.quality} overlap=${reward.overlap}；停止任务推进"
                )
                throw IllegalStateException("任务物品奖励入库失败：quest=${quest.sn} itemSn=${reward.sn}")
            }
            changes.forEach { change ->
                send(output, SC_ITEM_CHANGE, scItemChange(change, from = 1, roleId = roleId))
            }
            val persistedCount = database.listInventory(roleId)
                .filter { it.itemSn == reward.sn }.sumOf { it.count }
            ServerLog.add(
                context,
                "任务物品奖励已入库：roleId=$roleId quest=${quest.sn} itemSn=${reward.sn} " +
                    "grant=${reward.count} persisted=$persistedCount changes=${changes.size} grantKey=$grantKey"
            )
        }
        // Source Quest.cs: Exp <= 0 (including an explicit zero) uses the level-based fallback.
        // Title experience percent applies to quest rewards as well as monster-kill rewards.
        val baseExpDelta = questExperienceReward(quest.rewardExp, currentLevel)
        val titleExpBonus = wornTitleBonuses(roleId).percent[ExperienceBonusMath.EXPERIENCE_ATTRIBUTE_KEY] ?: 0f
        val expDelta = ExperienceBonusMath.apply(baseExpDelta, titleExpBonus)
        ServerLog.add(context, "任务经验奖励：roleId=" + roleId + " quest=" + quest.sn +
            " baseExp=" + baseExpDelta + " exp=" + expDelta + " titleExpBonus=" + titleExpBonus)
        val updated = grantExperience(output, roleId, currentLevel, currentXp, expDelta, onLevelUp)
        if (quest.rewardCopper > 0) {
            val total = database.addCurrency(roleId, 1103, quest.rewardCopper.toLong())
            send(output, SC_REFRESH_CURRENCY, scRefreshCurrencyUpdate(1103, total))
        }
        return updated
    }

    private fun submitQuest(
        output: OutputStream,
        roleId: Long,
        questSn: Int,
        currentLevel: Int,
        currentXp: Float,
        onLevelUp: (Int, Float) -> Unit
    ): Pair<Int, Float> = QuestSubmissionGate.run {
        // Auto-submit and client CSSubmitQuest can race. Serialize the complete
        // reward + state-transition sequence so only the first request can
        // consume the current quest; a late duplicate then sees the next quest.
    
            val current = database.ensureQuestState(roleId)
            val quest = QuestCatalog.bySn(current.questSn)
            // Match C# HandleSubmitQuest: validate only that the requested quest is current.
            if (quest == null || quest.sn != questSn) {
                ServerLog.add(context, "拒绝 CSSubmitQuest：request=$questSn current=${current.questSn} state=${current.state}")
                return@run currentLevel to currentXp
            }
            ServerLog.add(context, "CSSubmitQuest：request=$questSn state=${current.state} goalType=${quest.goalType} progress=${current.progress}/${quest.need}")
            val updatedExp = grantQuestReward(output, roleId, quest, currentLevel, currentXp, onLevelUp)
            // Submitted confirmation has state=3 and explicit acceptTime=0.
            val submittedInfo = Proto.message { int32(1, quest.sn); int32(2, 3); int64(3, 0) }
            send(output, SC_UPDATE_QUEST, Proto.message { bytes(1, submittedInfo) })
            val next = QuestCatalog.nextOf(quest.sn)
            if (next == null) {
                database.saveQuestState(roleId, 0, -1, 0, 0)
                ServerLog.add(context, "主线任务已完成：${quest.sn}")
            } else {
                val now = System.currentTimeMillis() / 1000L
                val updated = database.saveQuestState(roleId, next.sn, 1, 0, now)
                sendQuestSnapshot(output, updated)
                ServerLog.add(context, "任务提交：${quest.sn} -> ${next.sn}（经验、货币、物品奖励已同步）")
            }
            updatedExp
        }
    /** SCSceneObjectEnterView(60003): field 2 is repeated DSceneUnit. */
    private fun scGuideAck(guideSn: Int, result: Int): ByteArray = Proto.message {
        int32(1, guideSn)
        int32(2, result)
    }

    /** SCTriggerGuide(33902): eight chapter-progress DIntKeyIntValue entries from the C# source. */
    private fun scTriggerGuide(): ByteArray = Proto.message {
        val progress = listOf(1 to 101, 2 to 207, 3 to 306, 4 to 406, 5 to 502, 6 to 603, 7 to 704, 8 to 812)
        progress.forEach { (key, value) ->
            bytes(1, Proto.message {
                int32(1, key)
                int32(2, value)
            })
        }
    }

    private fun loadTeamTaskIds(): Set<Int> {
        return try {
            context.assets.open("data/team_tasks.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.filter { it.isNotBlank() && !it.startsWith("#") }
                    .mapNotNull { it.substringBefore('\t').toIntOrNull() }
                    .filter { it > 0 }.toSet()
            }.also { ServerLog.add(context, "已加载 conf_TeamTask 有效目标：${it.size} 项") }
        } catch (ex: Exception) {
            ServerLog.add(context, "读取 conf_TeamTask 失败，关闭队伍推荐以避免无效目标：${ex.message}")
            emptySet()
        }
    }

    private fun loadMagicCombatConfigs(): Map<Int, MagicCombatConfig> {
        return try {
            MagicCombatCatalog.all(context).also { loaded ->
                ServerLog.add(context, "已从原始客户端 SQLite conf_Magic 加载战斗参数：${loaded.size} 个技能")
            }
        } catch (ex: Exception) {
            ServerLog.add(context, "原始 conf_Magic 加载失败，拒绝使用无配置技能：${ex.message}")
            emptyMap()
        }
    }

    private fun withCreatureCombatStats(spawn: SceneMonsterSpawn): SceneMonsterSpawn {
        val stats = creatureCombatCatalog.get(spawn.creatureSn) ?: return spawn
        return spawn.copy(maxHp = stats.maxHp, attack = stats.attack, defense = stats.defense)
    }

    private fun loadSceneMonsterSpawns(): List<SceneMonsterSpawn> {
        val loaded = mutableListOf<SceneMonsterSpawn>()
        for (sceneSn in SUPPORTED_MONSTER_SCENE_SNS.sorted()) {
            try {
                val rows = if (sceneSn == TEST_SCENE_SN) {
                    val compressed = ByteArrayOutputStream()
                    for (part in 0..3) context.assets.open("scene_301.tsv.gz.part$part").use { it.copyTo(compressed) }
                    GZIPInputStream(ByteArrayInputStream(compressed.toByteArray()))
                        .bufferedReader(Charsets.UTF_8).useLines { lines ->
                            lines.mapNotNull { line ->
                                if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
                                val p = line.split('\t')
                                if (p.size < 15) return@mapNotNull null
                                val rowSceneSn = p[1].toIntOrNull() ?: return@mapNotNull null
                                val type = p[3].toIntOrNull() ?: return@mapNotNull null
                                val spawnCause = p[13].toIntOrNull() ?: 0
                                if (rowSceneSn != sceneSn || type != 2 || spawnCause == 5) return@mapNotNull null
                                val spawnSn = p[0].toIntOrNull() ?: return@mapNotNull null
                                val creatureSn = p[2].toIntOrNull() ?: return@mapNotNull null
                                val level = p[5].toIntOrNull() ?: 1
                                val stats = creatureCombatCatalog.get(creatureSn)
                                SceneMonsterSpawn(
                                    spawnSn, creatureSn, level,
                                    p[7].toFloatOrNull() ?: 0f, p[8].toFloatOrNull() ?: 0f, p[9].toFloatOrNull() ?: 0f, p[12],
                                    p.getOrNull(14)?.toIntOrNull() ?: 0,
                                    stats?.maxHp ?: (60f + maxOf(0, level - 1) * 30f),
                                    stats?.attack ?: 0, stats?.defense ?: 0, sceneSn
                                )
                            }.toList()
                        }
                } else {
                    val encoded = context.assets.open("data/scene_$sceneSn.tsv.gz.b64")
                        .bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val compressed = java.util.Base64.getMimeDecoder().decode(encoded)
                    GZIPInputStream(ByteArrayInputStream(compressed))
                        .bufferedReader(Charsets.UTF_8).useLines { lines ->
                            lines.mapNotNull { line ->
                                if (line.isBlank()) return@mapNotNull null
                                val p = line.split('\t')
                                if (p.size < 9 || p[0].toIntOrNull() != sceneSn) return@mapNotNull null
                                val spawnSn = p[1].toIntOrNull() ?: return@mapNotNull null
                                val creatureSn = p[2].toIntOrNull() ?: return@mapNotNull null
                                val level = p[3].toIntOrNull() ?: 1
                                val stats = creatureCombatCatalog.get(creatureSn)
                                SceneMonsterSpawn(
                                    spawnSn, creatureSn, level,
                                    p[4].toFloatOrNull() ?: 0f, p[5].toFloatOrNull() ?: 0f, p[6].toFloatOrNull() ?: 0f, p[7],
                                    p[8].toIntOrNull() ?: 0,
                                    stats?.maxHp ?: (60f + maxOf(0, level - 1) * 30f),
                                    stats?.attack ?: 0, stats?.defense ?: 0, sceneSn
                                )
                            }.toList()
                        }
                }
                val expectedCount = SceneMonsterSpawnManifest.expectedMonsterCount(sceneSn)
                check(rows.size == expectedCount) {
                    "scene_$sceneSn 怪物刷新点数量不匹配：expected=$expectedCount actual=${rows.size}"
                }
                loaded += rows
                ServerLog.add(context, "已加载 scene_$sceneSn 全图怪物刷新点：${rows.size} 个")
            } catch (ex: Exception) {
                ServerLog.add(context, "读取 scene_$sceneSn 刷新表失败：${ex.message}")
            }
        }
        return loaded
    }

    private fun nearbySceneMonsters(sceneSn: Int, centerX: Float, centerZ: Float, radius: Float = 100f, lineId: Int = 1): List<SceneMonsterSpawn> {
        if (sceneSn !in SUPPORTED_MONSTER_SCENE_SNS) return emptyList()
        return sceneMonsterSpawnIndex.inScene(sceneSn).filter { spawn ->
            val position = sceneMonsterRuntime.snapshot(sceneSn, spawn.spawnSn.toLong(), lineId)
            val dx = (position?.x ?: spawn.x) - centerX
            val dz = (position?.z ?: spawn.z) - centerZ
            dx * dx + dz * dz <= radius * radius
        }
    }

    private fun scSceneObjectLeaveView(ids: List<Long>): ByteArray = Proto.message {
        ids.forEach { int64(2, it) }
    }

    private fun scSceneObjectEnterView(
        monsters: List<SceneMonsterSpawn>,
        currentHpBySpawn: Map<Long, Float> = emptyMap(),
        currentPositionBySpawn: Map<Long, Pair<Float, Float>> = emptyMap()
    ): ByteArray = Proto.message {
        monsters.forEach { spawn ->
            val direction = Proto.message { float32(1, 0f); float32(2, 0f); float32(3, 1f) }
            val currentPosition = currentPositionBySpawn[spawn.spawnSn.toLong()]
            val position = Proto.message {
                float32(1, currentPosition?.first ?: spawn.x)
                float32(2, spawn.y)
                float32(3, currentPosition?.second ?: spawn.z)
            }
            val maxHp = spawn.maxHp
            val sceneObject = Proto.message {
                int64(1, spawn.spawnSn.toLong())
                int32(2, spawn.creatureSn)
                string(3, spawn.name)
                bytes(4, direction)
                bytes(5, position)
                int32(6, spawn.level)
                int32(8, 2)
                float32(10, maxHp)
                float32(11, currentHpBySpawn[spawn.spawnSn.toLong()] ?: maxHp)
                int32(12, 2)
                float32(16, 3.5f)
            }
            val creature = Proto.message { int32(3, spawn.spawnSn) }
            val unit = Proto.message { bytes(1, sceneObject); bytes(2, creature) }
            bytes(2, unit)
        }
    }
    /**
     * 60044: expose the one ordinary runtime line currently supported by this server.
     * Do not advertise conf_Scene.subline capacity as independently running lines:
     * only line 1 is enabled; additional lines remain closed pending end-to-end validation.
     * Request fields: sceneSn=1, page=2, pageSize=3.
     * Response fields: sceneSn=1, repeated DSceneSummary=2, lineCount=3, page=4.
     */
    private fun scQuerySceneSubLine(sceneSn: Int, page: Int, pageSize: Int): ByteArray = Proto.message {
        int32(1, sceneSn)
        if (page == 0 && pageSize > 0) bytes(2, sceneSummary())
        int32(3, 1)
        int32(4, page)
    }

    /**
     * 60100: acknowledge the selected ordinary line with DSceneSummary field 1.
     * This server currently runs a single ordinary line; dungeon instances remain separate.
     */
    private fun scRefreshSubLineLoad(): ByteArray = Proto.message {
        bytes(1, sceneSummary())
    }

    /** SCClientPatchTest(65002): echoes sequence and test marker, with positive Unix server time. */
    private fun scClientPatchTest(sequence: Int): ByteArray = Proto.message {
        int32(1, sequence)
        string(2, "test")
        int64(3, System.currentTimeMillis() / 1000L)
    }

    /** DSceneSummary: lineNum=1, load=LIGHT_LOAD(1), isPkLine defaults false. */
    private fun sceneSummary(): ByteArray = Proto.message {
        int32(1, 1)
        int32(2, 1)
    }

    /** DHumanModel field 1 contains the real equipped slot list for 60001/60003. */
    /**
     * SCSceneRoleUpdate(60025): f1 role ID, f2 role struct containing HumanModel,
     * f3 dataTypeSet. Original ActorMgr applies HumanModel.SlotsList only when
     * (dataTypeSet & 1) != 0, then calls UpdateCharacter().
     */
    private fun scSceneRoleUpdate(roleId: Long): ByteArray = Proto.message {
        int64(1, roleId)
        bytes(2, Proto.message { bytes(6, scHumanModel(roleId)) })
        int32(3, 1) // DATA_TYPE_MODEL: required for the client to apply equipment slots
    }

    /** DTitleAvatar: 1=show, 2=speed, 3=type, 4=titleSns, 5=magicTitleSn. */
    private fun scTitleAvatar(roleId: Long): ByteArray {
        val nowSec = System.currentTimeMillis() / 1000L
        val state = runCatching {
            JSONObject(database.loadRoleData(roleId, "title") ?: "{}")
        }.getOrDefault(JSONObject())
        val unlocked = state.optJSONArray("Unlocked") ?: JSONArray()
        val expiryByTitle = state.optJSONObject("ExpireAt") ?: JSONObject()
        val validTitles = (0 until unlocked.length()).mapNotNull { index ->
            val sn = unlocked.optInt(index, 0)
            if (sn <= 0) return@mapNotNull null
            val expiry = expiryByTitle.optLong(sn.toString(), 0L)
            if (expiry > 0L && expiry <= nowSec) null else sn
        }
        val wearing = state.optInt("Wearing", 0).takeIf { it in validTitles } ?: 0
        val magicTitleSn = if (wearing > 0 && state.optBoolean("Magic", false)) wearing else 0
        return Proto.message {
            bool(1, true)
            int32(2, 0)
            int32(3, 0)
            validTitles.forEach { int32(4, it) }
            int32(5, magicTitleSn)
        }
    }

    /**
     * SCQueryHumanDetail(30371), matching the original generated client schema:
     * 1=summary, 2=repeated attributes, 4=DRoleEquipInfo (items field 1,
     * EquipComm field 2), 16=EXP, 19=DMagicInfo.
     * Only public summary/attributes/equipped items are exposed; bag inventory
     * and account/session data are never included.
     */
    private fun scQueryHumanDetail(role: GameDatabase.Role): ByteArray {
        val roleId = role.id
        val equipped = database.listEquipment(roleId).sortedBy { it.slotId }
        val wornTitle = database.getWornTitle(roleId, System.currentTimeMillis() / 1000L)
        return Proto.message {
            bytes(1, Proto.message {
                int32(1, role.serverId)
                int64(2, role.id)
                int32(3, role.level)
                string(4, role.name)
                int32(8, role.characterSn)
                int32(9, role.profession)
                int32(10, wornTitle)
                int64(15, synchronized(partyLedgerLock) { partyLedger.teamFor(roleId)?.id ?: 0L })
                int32(18, role.serverId)
                int32(19, 1)
                int32(21, wornTitle)
            })
            roleAttributes(role.level, roleId).forEach { (key, value) ->
                if (value != null && value.isFinite()) {
                    bytes(2, Proto.message {
                        int32(1, key)
                        float32(2, value)
                    })
                }
            }
            bytes(4, Proto.message {
                equipped.forEach { item -> bytes(1, dEquipmentItemBytes(roleId, item)) }
                // InventoryTagMod.GetEquipSlot requires both ItemsList and EquipComm.
                bytes(2, scEquipmentCommon(roleId, emptyList()))
            })
            int64(16, database.getCurrency(roleId, 1104))
            bytes(19, scGetMagicInfo(roleId))
        }
    }

    private fun scHumanModel(roleId: Long): ByteArray {
        // The original client builds the in-world avatar from DHumanModel.ExteriorsList (field 4),
        // not from the fashion collection messages 35502/35503. Persisted worn IDs are exterior SNs.
        val fashionState = runCatching {
            JSONObject(database.loadRoleData(roleId, "fashion_state") ?: "{}")
        }.getOrDefault(JSONObject())
        val wornArray = fashionState.optJSONArray("WornFashion") ?: JSONArray()
        val wornExteriorSns = (0 until wornArray.length())
            .map { wornArray.optInt(it) }.filter { it > 0 }.distinct().sorted()
        // Equipment rows persist the client slot ID (11, 21, ...), as resolved by
        // EquipmentPositionCatalog during CS_PUT_ON_EQUIPMENT. Do not convert it again:
        // multiplying by 10 + 1 turns slot 11 into 111, which is absent from this model template.
        // The client model template contains all 22 slots, including explicit zero-valued empty slots.
        val modelSlotIds = intArrayOf(
            11, 21, 31, 41, 51, 61, 62, 211, 221, 231, 241,
            251, 311, 321, 331, 411, 421, 431, 441, 451, 461, 511
        )
        val equippedByModelSlot = database.listEquipment(roleId).associateBy { it.slotId }
        return Proto.message {
            modelSlotIds.forEach { modelSlotId ->
                val equipped = equippedByModelSlot[modelSlotId]
                bytes(1, Proto.message {
                    int32(1, modelSlotId)
                    int32(2, if (equipped != null) 1 else 0)
                    int64(3, equipped?.itemId ?: 0L)
                    int32(4, equipped?.itemSn ?: 0)
                    int32(5, equipped?.refineLevel ?: 0)
                    int32(6, 0) // slotSettingType; source template explicitly serializes zero
                })
            }
            // DHumanModel field 4 is repeated DExterior; ActorMgr applies this list to the scene actor.
            wornExteriorSns.forEach { exteriorSn ->
                bytes(4, Proto.message {
                    int32(1, exteriorSn)
                    bool(2, true)
                    int64(3, -1L)
                })
            }
            // DHumanModel field 6 is DTitleAvatar (verified from the original managed client).
            // Do not put the old generic metadata message here: the client parses this field
            // as title display state and reads MagicTitleSn from DTitleAvatar field 5.
            bytes(6, scTitleAvatar(roleId))
            bytes(9, Proto.message {
                int32(1, 1)
                int32(2, 1)
            })
            int32(13, 0) // backSkinSn
            int32(14, 0) // aureoleSn
            int32(15, 0) // aureoleWeaponSn
            int32(16, 10001) // faceId
            int32(17, 10015) // hairId
        }
    }

    private fun scRoleEnterScene(
        roleData: GameDatabase.Role,
        sceneSn: Int,
        x: Float,
        y: Float,
        z: Float,
        hp: Float,
        maxHp: Float,
        mp: Float,
        maxMp: Float,
        xp: Float,
        maxXp: Float,
        changeType: Int = 1,
        lineId: Int = 1,
        teamId: Long = 0L
    ): ByteArray {
        // Field layout follows the supplied C# Build60001.BuildEnterScene implementation.
        val spawn = Proto.message {
            float32(1, x)
            float32(2, y)
            float32(3, z)
        }
        val direction = Proto.message {
            float32(1, 0f)
            float32(2, 0f)
            float32(3, 1f)
        }
        val aura = Proto.message {
            int64(1, -1L)
            int32(2, 1013)
            int64(3, roleData.id)
            int64(4, roleData.id)
            int32(5, 1)
            int32(6, 0)
            int32(8, 1)
            int32(11, 1)
        }
        val sceneObject = Proto.message {
            int64(1, roleData.id)
            int32(2, 1) // source template scene-object SN
            string(3, roleData.name)
            bytes(4, direction)
            bytes(5, spawn)
            int32(6, roleData.level)
            int32(8, 1) // EWorldObjectType.HUMAN
            float32(10, hp)
            float32(11, maxHp)
            int32(12, 1) // faction
            bytes(13, aura)
            float32(14, xp)
            float32(15, maxXp)
            float32(16, 5f)
            float32(17, 0f)
            int32(18, 0)
            int32(20, 0)
            float32(22, mp)
            float32(23, maxMp)
            int32(24, 100)
        }
        val pkPolicy = PkModeCatalog.scenePolicy(context, sceneSn)
        val savedPkSelection = database.loadRoleData(roleData.id, "pk_mode_selected")
            ?.toIntOrNull()
            ?.let { PkModeCatalog.selection(context, it) }
            ?.let { selection -> pkPolicy?.let { PkModeCatalog.resolve(it, selection) } }
            ?.selection
        val initialPkSelection = pkPolicy?.let { PkModeCatalog.initialSelection(context, it) }
        val scenePkMode = savedPkSelection?.pkSn
            ?: initialPkSelection?.pkSn
            ?: pkPolicy?.initialMode
            ?: 1
        val scenePkModeSelected = savedPkSelection?.selectedSn
            ?: initialPkSelection?.selectedSn
            ?: 1
        val sceneRoleStruct = Proto.message {
            bytes(1, sceneObject)
            int64(2, teamId)
            bytes(6, scHumanModel(roleData.id))
            int32(9, 0) // power
            int32(13, scenePkMode) // actual conf_PKModeSelected.pkSn bit flag
            int32(14, 0) // evil
            int32(16, roleData.profession)
            int32(24, scenePkModeSelected) // selected conf_PKModeSelected.sn row ID
            int32(25, 0) // isServerHosting
        }
        val sceneRole = Proto.message {
            float32(1, hp)
            float32(2, xp)
            float32(3, 0f)
            bytes(4, spawn)
            bytes(5, sceneRoleStruct)
            float32(8, 4f)
            float32(9, 0f)
            float32(10, 5f)
            float32(11, mp)
            bytes(12, direction)
        }
        val stage = Proto.message {
            // ClientPatch.DungeonTravelGuard requires floor(DStage.Id / 1000) == DStage.Sn.
            int64(1, SceneStageIdentity.encode(sceneSn, lineId))
            int32(2, sceneSn)
            bytes(3, spawn)
            bytes(4, direction)
            int32(5, lineId)
        }
        return Proto.message {
            bytes(1, stage)
            bytes(2, sceneRole)
            int32(4, changeType) // LOGIN=1; WORLD_MAP_TRANSFER=9
            int32(6, 1) // hostingServerMsg
        }
    }

    private fun readExactOrEof(input: InputStream, size: Int): ByteArray? {
        val result = ByteArray(size)
        var offset = 0
        while (offset < size) {
            val n = input.read(result, offset, size - offset)
            if (n < 0) {
                if (offset == 0) return null
                throw EOFException("帧长度字段不完整")
            }
            offset += n
        }
        return result
    }

    private fun readExact(input: InputStream, size: Int): ByteArray =
        readExactOrEof(input, size) ?: throw EOFException("TCP 帧内容不完整")

    private fun uint32(bytes: ByteArray, offset: Int): Long =
        ((bytes[offset].toLong() and 0xffL) shl 24) or
        ((bytes[offset + 1].toLong() and 0xffL) shl 16) or
        ((bytes[offset + 2].toLong() and 0xffL) shl 8) or
        (bytes[offset + 3].toLong() and 0xffL)

    internal object Proto {
        class Writer {
            private val out = java.io.ByteArrayOutputStream()
            fun int32(field: Int, value: Int) = varintField(field, value.toLong())
            fun int64(field: Int, value: Long) = varintField(field, value)
            fun bool(field: Int, value: Boolean) = varintField(field, if (value) 1L else 0L)
            fun string(field: Int, value: String) = bytes(field, value.toByteArray(Charsets.UTF_8))
            fun bytes(field: Int, value: ByteArray) {
                tag(field, 2)
                writeVarint(value.size.toLong())
                out.write(value)
            }
            fun float32(field: Int, value: Float) {
                tag(field, 5)
                val b = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(value).array()
                out.write(b)
            }
            fun float64(field: Int, value: Double) {
                tag(field, 1)
                val b = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(value).array()
                out.write(b)
            }
            private fun varintField(field: Int, value: Long) {
                tag(field, 0)
                writeVarint(value)
            }
            private fun tag(field: Int, wire: Int) = writeVarint(((field shl 3) or wire).toLong())
            private fun writeVarint(input: Long) {
                var value = input
                while (value and -128L != 0L) {
                    out.write(((value and 0x7fL) or 0x80L).toInt())
                    value = value ushr 7
                }
                out.write(value.toInt())
            }
            fun toByteArray(): ByteArray = out.toByteArray()
        }

        fun message(block: Writer.() -> Unit): ByteArray =
            Writer().apply(block).toByteArray()

        fun readBytesField(data: ByteArray, wanted: Int): ByteArray? {
            var p = 0
            while (p < data.size) {
                val (tag, next) = readVarint(data, p); p = next
                val field = (tag ushr 3).toInt()
                when ((tag and 7L).toInt()) {
                    0 -> p = readVarint(data, p).second
                    1 -> p += 8
                    2 -> {
                        val (len, afterLen) = readVarint(data, p); p = afterLen
                        val n = len.toInt()
                        if (n < 0 || p + n > data.size) return null
                        if (field == wanted) return data.copyOfRange(p, p + n)
                        p += n
                    }
                    5 -> p += 4
                    else -> return null
                }
                if (p > data.size) return null
            }
            return null
        }

        fun readFloatField(data: ByteArray, wanted: Int): Float? {
            var p = 0
            while (p < data.size) {
                val (tag, next) = readVarint(data, p); p = next
                val field = (tag ushr 3).toInt()
                when ((tag and 7L).toInt()) {
                    0 -> p = readVarint(data, p).second
                    1 -> p += 8
                    2 -> {
                        val (len, afterLen) = readVarint(data, p); p = afterLen + len.toInt()
                    }
                    5 -> {
                        if (p + 4 > data.size) return null
                        if (field == wanted) {
                            val bits = (data[p].toInt() and 0xff) or
                                ((data[p + 1].toInt() and 0xff) shl 8) or
                                ((data[p + 2].toInt() and 0xff) shl 16) or
                                ((data[p + 3].toInt() and 0xff) shl 24)
                            return Float.fromBits(bits)
                        }
                        p += 4
                    }
                    else -> return null
                }
                if (p > data.size) return null
            }
            return null
        }

        fun readStringField(data: ByteArray, wanted: Int): String? {
            var p = 0
            while (p < data.size) {
                val (tag, next) = readVarint(data, p); p = next
                val field = (tag ushr 3).toInt()
                when ((tag and 7L).toInt()) {
                    0 -> p = readVarint(data, p).second
                    1 -> p += 8
                    2 -> {
                        val (len, afterLen) = readVarint(data, p); p = afterLen
                        val n = len.toInt()
                        if (n < 0 || p + n > data.size) return null
                        if (field == wanted) return String(data, p, n, Charsets.UTF_8)
                        p += n
                    }
                    5 -> p += 4
                    else -> return null
                }
            }
            return null
        }

        fun readVarintField(data: ByteArray, wanted: Int): Long? {
            var p = 0
            while (p < data.size) {
                val (tag, next) = readVarint(data, p); p = next
                val field = (tag ushr 3).toInt()
                when ((tag and 7L).toInt()) {
                    0 -> {
                        val (value, end) = readVarint(data, p); p = end
                        if (field == wanted) return value
                    }
                    1 -> p += 8
                    2 -> {
                        val (len, end) = readVarint(data, p); p = end + len.toInt()
                    }
                    5 -> p += 4
                    else -> return null
                }
                if (p > data.size) return null
            }
            return null
        }

        /**
         * Reads protobuf repeated integer fields in both legal encodings:
         * unpacked wire-type 0 and packed wire-type 2. The original client
         * generated readers explicitly accept both forms for equipment lists.
         */
        fun readRepeatedBytesField(data: ByteArray, wanted: Int): List<ByteArray> {
            val values = mutableListOf<ByteArray>()
            var p = 0
            while (p < data.size) {
                val (tag, next) = readVarint(data, p); p = next
                val field = (tag ushr 3).toInt()
                when ((tag and 7L).toInt()) {
                    0 -> p = readVarint(data, p).second
                    1 -> p += 8
                    2 -> {
                        val (len, afterLen) = readVarint(data, p); p = afterLen
                        val n = len.toInt()
                        if (n < 0 || p + n > data.size) throw IllegalArgumentException("protobuf repeated bytes 截断")
                        if (field == wanted) values += data.copyOfRange(p, p + n)
                        p += n
                    }
                    5 -> p += 4
                    else -> throw IllegalArgumentException("protobuf wire type 非法")
                }
                if (p > data.size) throw IllegalArgumentException("protobuf 字段截断")
            }
            return values
        }

        fun readRepeatedInt64Field(data: ByteArray, wanted: Int): List<Long> =
            readRepeatedIntegerField(data, wanted)

        fun readRepeatedInt32Field(data: ByteArray, wanted: Int): List<Int> =
            readRepeatedIntegerField(data, wanted).map { value ->
                if (value < Int.MIN_VALUE.toLong() || value > 0xffffffffL) {
                    throw IllegalArgumentException("protobuf int32 超出范围")
                }
                value.toInt()
            }

        private fun readRepeatedIntegerField(data: ByteArray, wanted: Int): List<Long> {
            require(wanted > 0) { "protobuf field number 非法" }
            val values = mutableListOf<Long>()
            var p = 0
            while (p < data.size) {
                val (tag, afterTag) = readVarint(data, p)
                p = afterTag
                val field = (tag ushr 3).toInt()
                val wire = (tag and 7L).toInt()
                require(field > 0) { "protobuf tag 非法" }
                when (wire) {
                    0 -> {
                        val (value, end) = readVarint(data, p)
                        p = end
                        if (field == wanted) values.add(value)
                    }
                    1 -> {
                        require(p + 8 <= data.size) { "protobuf fixed64 截断" }
                        p += 8
                    }
                    2 -> {
                        val (length, afterLength) = readVarint(data, p)
                        require(length >= 0L && length <= (data.size - afterLength).toLong()) {
                            "protobuf length-delimited 字段截断"
                        }
                        val end = afterLength + length.toInt()
                        if (field == wanted) {
                            var packed = afterLength
                            while (packed < end) {
                                val (value, next) = readVarint(data, packed)
                                require(next <= end) { "protobuf packed varint 越界" }
                                values.add(value)
                                packed = next
                            }
                        }
                        p = end
                    }
                    5 -> {
                        require(p + 4 <= data.size) { "protobuf fixed32 截断" }
                        p += 4
                    }
                    else -> throw IllegalArgumentException("protobuf wire type 不支持：$wire")
                }
            }
            return values
        }

        private fun readVarint(data: ByteArray, start: Int): Pair<Long, Int> {
            var result = 0L
            var shift = 0
            var p = start
            while (p < data.size && shift < 64) {
                val b = data[p++].toInt() and 0xff
                result = result or ((b and 0x7f).toLong() shl shift)
                if (b and 0x80 == 0) return result to p
                shift += 7
            }
            throw IllegalArgumentException("protobuf varint 非法")
        }
    }
}
