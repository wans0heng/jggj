package net.zxgl.testserver

import android.content.Context

internal data class MagicDefinition(
    val sn: Int,
    val skillId: Int,
    val level: Int,
    val maxLevel: Int,
    val requireLevel: Int,
    val requireSkill: Int,
    val needLastJobLevelTotalPoint: Int,
    val job: Int,
    val jobLevel: Int,
    val initUnlock: Boolean,
    val skillType: Int
)

/**
 * Authoritative skill-wrapper catalog read directly from the original client's
 * conf_MagicWrapper SQLite table. No generated TSV or guessed defaults are used.
 */
internal object MagicCatalog {
    private const val SOURCE_TABLE = "conf_MagicWrapper"
    private const val EXPECTED_ROWS = 2554

    @Volatile private var loaded = false
    private val bySn = mutableMapOf<Int, MagicDefinition>()
    private val bySkillIdAndLevel = mutableMapOf<Pair<Int, Int>, MagicDefinition>()

    @Synchronized private fun load(context: Context) {
        if (loaded) return
        val parsed = mutableMapOf<Int, MagicDefinition>()
        val parsedBySkillIdAndLevel = mutableMapOf<Pair<Int, Int>, MagicDefinition>()
        OriginalClientConfigCatalog.query(
            context,
            SOURCE_TABLE,
            arrayOf(
                "sn", "skillId", "level", "maxLevel", "requireLevel", "requireSkill",
                "needLastJobLevelTotalPoint", "job", "jobLevel", "isInitUnlock", "skillType"
            )
        ).use { cursor ->
            val snColumn = cursor.getColumnIndexOrThrow("sn")
            val skillIdColumn = cursor.getColumnIndexOrThrow("skillId")
            val levelColumn = cursor.getColumnIndexOrThrow("level")
            val maxLevelColumn = cursor.getColumnIndexOrThrow("maxLevel")
            val requireLevelColumn = cursor.getColumnIndexOrThrow("requireLevel")
            val requireSkillColumn = cursor.getColumnIndexOrThrow("requireSkill")
            val lastJobPointsColumn = cursor.getColumnIndexOrThrow("needLastJobLevelTotalPoint")
            val jobColumn = cursor.getColumnIndexOrThrow("job")
            val jobLevelColumn = cursor.getColumnIndexOrThrow("jobLevel")
            val initUnlockColumn = cursor.getColumnIndexOrThrow("isInitUnlock")
            val skillTypeColumn = cursor.getColumnIndexOrThrow("skillType")
            while (cursor.moveToNext()) {
                val sn = cursor.getInt(snColumn)
                val definition = MagicDefinition(
                    sn = sn,
                    skillId = cursor.getInt(skillIdColumn),
                    level = cursor.getInt(levelColumn),
                    maxLevel = cursor.getInt(maxLevelColumn),
                    requireLevel = cursor.getInt(requireLevelColumn),
                    requireSkill = cursor.getInt(requireSkillColumn),
                    needLastJobLevelTotalPoint = cursor.getInt(lastJobPointsColumn),
                    job = cursor.getInt(jobColumn),
                    jobLevel = cursor.getInt(jobLevelColumn),
                    initUnlock = cursor.getInt(initUnlockColumn) != 0,
                    skillType = cursor.getInt(skillTypeColumn)
                )
                require(sn > 0 && definition.skillId > 0 && definition.level >= 0 &&
                    definition.requireLevel >= 0 && definition.requireSkill >= 0 &&
                    definition.needLastJobLevelTotalPoint >= 0 && definition.job >= 0 &&
                    definition.jobLevel >= 0) {
                    "Original $SOURCE_TABLE invalid row: sn=$sn skillId=${definition.skillId} " +
                        "level=${definition.level} requireLevel=${definition.requireLevel}"
                }
                require(parsed.put(sn, definition) == null) {
                    "Original $SOURCE_TABLE contains duplicate wrapper SN=$sn"
                }
                val skillLevelKey = definition.skillId to definition.level
                require(parsedBySkillIdAndLevel.put(skillLevelKey, definition) == null) {
                    "Original $SOURCE_TABLE contains duplicate skillId/level=$skillLevelKey"
                }
            }
        }
        require(parsed.size == EXPECTED_ROWS) {
            "Original $SOURCE_TABLE row count mismatch: expected=$EXPECTED_ROWS actual=${parsed.size}"
        }
        require(parsedBySkillIdAndLevel.size == EXPECTED_ROWS) {
            "Original $SOURCE_TABLE skillId/level index mismatch: expected=$EXPECTED_ROWS actual=${parsedBySkillIdAndLevel.size}"
        }
        bySn.putAll(parsed)
        bySkillIdAndLevel.putAll(parsedBySkillIdAndLevel)
        loaded = true
    }

    fun get(context: Context, sn: Int): MagicDefinition? {
        load(context)
        return bySn[sn]
    }

    fun getBySkillIdAndLevel(context: Context, skillId: Int, level: Int): MagicDefinition? {
        load(context)
        return bySkillIdAndLevel[skillId to level]
    }

    fun size(context: Context): Int {
        load(context)
        return bySn.size
    }

    fun all(context: Context): List<MagicDefinition> {
        load(context)
        return bySn.values.sortedBy { it.sn }
    }

    fun initiallyUnlocked(context: Context): List<MagicDefinition> {
        load(context)
        return bySn.values.filter { it.initUnlock }.sortedBy { it.sn }
    }
}


internal data class InitialMagicSeedResult(
    val insertedCount: Int,
    val failedSns: List<Int>
)

/**
 * Idempotently seeds only client-marked initial wrappers.
 * Existing learned levels are never reset or overwritten.
 */
internal fun seedInitialMagicSkills(
    database: GameDatabase,
    roleId: Long,
    definitions: List<MagicDefinition>
): InitialMagicSeedResult {
    if (roleId <= 0L) return InitialMagicSeedResult(0, definitions.map { it.sn })
    var inserted = 0
    val failed = mutableListOf<Int>()
    definitions.asSequence()
        .filter { it.initUnlock && it.level >= 1 && it.skillType in setOf(1, 2, 3) }
        .distinctBy { it.sn }
        .sortedBy { it.sn }
        .forEach { definition ->
            val exists = database.hasMagicLevel(roleId, definition.sn)
            val savedLevel = if (exists) database.getMagicLevel(roleId, definition.sn) else null
            // The original client explicitly marks this wrapper as initially unlocked.
            // A stale explicit zero row must not permanently suppress that birth skill.
            // Preserve every positive learned level; only repair the contradictory zero.
            if (!exists || savedLevel == 0) {
                if (database.setMagicLevel(roleId, definition.sn, definition.level)) {
                    inserted++
                } else {
                    failed += definition.sn
                }
            }
        }
    return InitialMagicSeedResult(inserted, failed)
}
