package net.zxgl.testserver

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

internal data class DungeonDefinition(
    val sn: Int,
    val name: String,
    val sceneId: Int,
    val minLevel: Int,
    val maxLevel: Int,
    val maxTimes: Int,
    val type: Int
)

/** Loads the exact runtime projection used by ZxGame/GameConf.Load(): data/dungeons.tsv. */
internal object DungeonCatalog {
    fun load(context: Context): Map<Int, DungeonDefinition> =
        context.assets.open("data/dungeons.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.mapNotNull { line ->
                if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
                val p = line.split('\t')
                if (p.size < 7) return@mapNotNull null
                val sn = p[0].toIntOrNull() ?: return@mapNotNull null
                val row = DungeonDefinition(
                    sn = sn, name = p[1], sceneId = p[2].toIntOrNull() ?: 0,
                    minLevel = p[3].toIntOrNull() ?: 0, maxLevel = p[4].toIntOrNull() ?: 0,
                    maxTimes = p[5].toIntOrNull() ?: 0, type = p[6].toIntOrNull() ?: 1
                )
                row.takeIf { it.sceneId > 0 && it.minLevel >= 0 && it.maxLevel >= it.minLevel }
            }.associateBy { it.sn }
        }
}

/**
 * Source parity for ZxGame/DungeonReal.cs role_data(key="dungeon").
 * The state mutation and persistence are serialized per role; a reward is only
 * issued after the one-use entry credential has been committed.
 */
internal class DungeonLedger(private val database: GameDatabase) {
    private val locks = ConcurrentHashMap<Long, Any>()

    private fun todayYmd(): Int {
        val c = Calendar.getInstance()
        return c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH)
    }

    private fun lock(roleId: Long): Any = locks.computeIfAbsent(roleId) { Any() }

    private fun read(roleId: Long): JSONObject =
        runCatching { JSONObject(database.loadRoleData(roleId, "dungeon") ?: "{}") }
            .getOrElse { JSONObject() }

    private fun rollDay(state: JSONObject, today: Int): Boolean {
        if (state.optInt("LastYmd", 0) == today) return false
        state.put("LastYmd", today)
        state.put("Used", JSONObject())
        return true
    }

    private fun persist(roleId: Long, state: JSONObject) {
        check(database.saveRoleData(roleId, "dungeon", state.toString())) {
            "副本次数账本保存失败 roleId=$roleId"
        }
    }

    fun enter(roleId: Long, level: Int, sn: Int, config: DungeonDefinition?): Int =
        synchronized(lock(roleId)) {
            val state = read(roleId)
            val today = todayYmd()
            rollDay(state, today)
            val used = state.optJSONObject("Used") ?: JSONObject().also { state.put("Used", it) }
            val result = when {
                config == null -> 1
                level < config.minLevel || level > config.maxLevel -> 2
                config.maxTimes > 0 && used.optInt(sn.toString(), 0) >= maxOf(1, config.maxTimes) -> 3
                else -> 0
            }
            if (result == 0) used.put(sn.toString(), used.optInt(sn.toString(), 0) + 1)
            persist(roleId, state)
            result
        }

    fun remaining(roleId: Long, config: DungeonDefinition): Int =
        synchronized(lock(roleId)) {
            val state = read(roleId)
            if (rollDay(state, todayYmd())) persist(roleId, state)
            val used = state.optJSONObject("Used")?.optInt(config.sn.toString(), 0) ?: 0
            if (config.maxTimes > 0) maxOf(0, config.maxTimes - used) else config.maxTimes
        }

    fun confirm(roleId: Long, confirm: Boolean): Boolean {
        if (!confirm || roleId <= 0L) return false
        return synchronized(lock(roleId)) {
            val state = read(roleId)
            val today = todayYmd()
            val rolled = rollDay(state, today)
            val used = state.optJSONObject("Used") ?: JSONObject()
            val settled = state.optJSONObject("Settled") ?: JSONObject().also { state.put("Settled", it) }
            val prefix = "$today:"
            var pendingSn = 0
            val keys = used.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val sn = key.toIntOrNull() ?: continue
                if (used.optInt(key, 0) > settled.optInt(prefix + key, 0)) {
                    pendingSn = sn
                    break
                }
            }
            if (pendingSn == 0) {
                if (rolled) persist(roleId, state)
                return@synchronized false
            }
            val settlementKey = prefix + pendingSn
            settled.put(settlementKey, settled.optInt(settlementKey, 0) + 1)
            val cleared = state.optJSONArray("Cleared") ?: JSONArray().also { state.put("Cleared", it) }
            cleared.put(today)
            while (cleared.length() > 100) {
                val trimmed = JSONArray()
                for (i in 1 until cleared.length()) trimmed.put(cleared.get(i))
                state.put("Cleared", trimmed)
                break
            }
            val stale = settled.keys().asSequence().filter { !it.startsWith(prefix) }.toList()
            stale.forEach { settled.remove(it) }
            persist(roleId, state)
            true
        }
    }
}


internal data class DungeonQueryDefinition(val sn: Int, val maxTimes: Int, val type: Int)

/** RawConf(conf_Dungeon) projection used by DungeonQuery.cs; intentionally broader than GameConf.AllDungeons. */
internal object DungeonQueryCatalog {
    fun load(context: Context): Map<Int, DungeonQueryDefinition> =
        context.assets.open("data/dungeon_query.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.mapNotNull { line ->
                if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
                val p = line.split('\t')
                if (p.size < 3) return@mapNotNull null
                val sn = p[0].toIntOrNull() ?: return@mapNotNull null
                DungeonQueryDefinition(sn, p[1].toIntOrNull() ?: 0, p[2].toIntOrNull() ?: 1)
            }.associateBy { it.sn }
        }
}

internal data class SoloDungeonStatus(
    val times: Int,
    val passed: Boolean,
    val todayPassed: Boolean,
    val historyTime: Long
)

/** Read/write the same role_data("boss_solo") document consumed by BossPersonal.cs. */
internal class BossSoloDungeonLedger(private val database: GameDatabase) {
    private val locks = ConcurrentHashMap<Long, Any>()

    private fun today(): String {
        val c = Calendar.getInstance()
        return "%04d-%02d-%02d".format(
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun readAndRoll(roleId: Long): JSONObject {
        val state = runCatching {
            JSONObject(database.loadRoleData(roleId, "boss_solo") ?: "{}")
        }.getOrElse { JSONObject() }
        val date = today()
        if (state.optString("Date") != date) {
            state.put("Date", date)
            state.put("DailyUsed", 0)
            state.put("Times", JSONObject())
            state.put("TodayPassed", JSONObject())
            check(database.saveRoleData(roleId, "boss_solo", state.toString())) {
                "个人首领副本账本跨日重置保存失败 roleId=$roleId"
            }
        }
        return state
    }

    private fun status(state: JSONObject, config: DungeonQueryDefinition): SoloDungeonStatus {
        val key = config.sn.toString()
        val times = state.optJSONObject("Times")?.optInt(key, config.maxTimes) ?: config.maxTimes
        val passed = state.optJSONObject("Passed")?.optBoolean(key, false) ?: false
        val todayPassed = state.optJSONObject("TodayPassed")?.optBoolean(key, false) ?: false
        val historyTime = state.optJSONObject("HistoryTime")?.optLong(key, 0L) ?: 0L
        return SoloDungeonStatus(times, passed, todayPassed, historyTime)
    }

    fun info(roleId: Long, config: DungeonQueryDefinition): SoloDungeonStatus =
        synchronized(locks.computeIfAbsent(roleId) { Any() }) {
            status(readAndRoll(roleId), config)
        }

    fun personalInfo(
        roleId: Long,
        definitions: List<BossSoloDefinition>,
        dungeonConfigs: Map<Int, DungeonQueryDefinition>,
        dailyMax: Int
    ): BossSoloSnapshot = synchronized(locks.computeIfAbsent(roleId) { Any() }) {
        val state = readAndRoll(roleId)
        val rows = definitions.map { definition ->
            val config = dungeonConfigs[definition.sn]
                ?: DungeonQueryDefinition(definition.sn, 0, 1)
            definition.sn to status(state, config)
        }
        BossSoloSnapshot(dailyMax, state.optInt("DailyUsed", 0), rows)
    }
}


internal class ChallengeTowerLedger(private val database: GameDatabase, private val totalLevel: Int) {
    private val locks = ConcurrentHashMap<Long, Any>()

    private fun today(): String {
        val c = Calendar.getInstance()
        return "%04d-%02d-%02d".format(
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun query(roleId: Long): Pair<Int, Int> =
        synchronized(locks.computeIfAbsent(roleId) { Any() }) {
            val state = runCatching {
                JSONObject(database.loadRoleData(roleId, "challenge_tower") ?: "{}")
            }.getOrElse { JSONObject() }
            val date = today()
            if (state.optString("Date") != date) {
                state.put("Date", date)
                state.put("MaxLayerToday", 0)
                check(database.saveRoleData(roleId, "challenge_tower", state.toString())) {
                    "挑战塔每日账本保存失败 roleId=$roleId"
                }
            }
            state.optInt("PassedLayer", 0).coerceIn(0, totalLevel) to
                state.optInt("MaxLayerToday", 0).coerceIn(0, totalLevel)
        }
}


internal data class BossSoloDefinition(val sn: Int, val minLevel: Int, val sureAward: Int)
internal data class BossSoloSnapshot(val dailyMax: Int, val dailyUsed: Int, val rows: List<Pair<Int, SoloDungeonStatus>>)

/** conf_BossSolo + conf_GameDaily(sn=12) source projection. */
internal object BossSoloCatalog {
    fun dailyMax(context: Context): Int =
        context.assets.open("data/boss_solo_daily.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.filter { it.isNotBlank() && !it.startsWith("#") }
                .mapNotNull { line ->
                    val p = line.split('\t')
                    if (p.size < 2 || p[0].toIntOrNull() != 12) null else p[1].toIntOrNull()
                }.firstOrNull() ?: 0
        }

    fun load(context: Context): List<BossSoloDefinition> =
        context.assets.open("data/boss_solo.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.mapNotNull { line ->
                if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
                val p = line.split('\t')
                if (p.size < 3) return@mapNotNull null
                val sn = p[0].toIntOrNull() ?: return@mapNotNull null
                BossSoloDefinition(sn, p[1].toIntOrNull() ?: 0, p[2].toIntOrNull() ?: 0)
            }.toList()
        }
}

