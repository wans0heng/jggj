package net.zxgl.testserver

import android.content.Context

internal data class MagicProgressionPoints(
    val level: Int,
    val skillPoint: Int,
    val bookPoint: Int
)

/**
 * Base martial-skill/book points from the original client's conf_Levelup.
 *
 * HeroMod.GetMagicUpPoint reads ConfLevelup.Get(HeroMod.Level), then adds
 * skillPoint for skillType=1 or bookPoint for skillType=2 before accounting
 * for points already invested in learned wrappers.
 */
internal object MagicProgressionCatalog {
    private const val SOURCE_TABLE = "conf_Levelup"
    private const val EXPECTED_ROWS = 200

    @Volatile private var loaded = false
    private val byLevel = mutableMapOf<Int, MagicProgressionPoints>()

    @Synchronized private fun load(context: Context) {
        if (loaded) return
        val parsed = mutableMapOf<Int, MagicProgressionPoints>()
        OriginalClientConfigCatalog.query(
            context, SOURCE_TABLE, arrayOf("sn", "skillPoint", "bookPoint")
        ).use { cursor ->
            val levelColumn = cursor.getColumnIndexOrThrow("sn")
            val skillPointColumn = cursor.getColumnIndexOrThrow("skillPoint")
            val bookPointColumn = cursor.getColumnIndexOrThrow("bookPoint")
            while (cursor.moveToNext()) {
                val level = cursor.getInt(levelColumn)
                val points = MagicProgressionPoints(
                    level = level,
                    skillPoint = cursor.getInt(skillPointColumn),
                    bookPoint = cursor.getInt(bookPointColumn)
                )
                require(level > 0 && points.skillPoint >= 0 && points.bookPoint >= 0) {
                    "Original $SOURCE_TABLE invalid row: $points"
                }
                require(parsed.put(level, points) == null) {
                    "Original $SOURCE_TABLE contains duplicate level=$level"
                }
            }
        }
        require(parsed.size == EXPECTED_ROWS && parsed.keys == (1..EXPECTED_ROWS).toSet()) {
            "Original $SOURCE_TABLE level coverage mismatch: expected=1..$EXPECTED_ROWS actual=" + parsed.keys.sorted()
        }
        byLevel.putAll(parsed)
        loaded = true
    }

    fun get(context: Context, level: Int): MagicProgressionPoints? {
        if (level <= 0) return null
        load(context)
        return byLevel[level]
    }

    fun basePoints(context: Context, level: Int, skillType: Int): Int? {
        val points = get(context, level) ?: return null
        return clientBasePoints(points.skillPoint, points.bookPoint, skillType)
    }

    internal fun clientBasePoints(skillPoint: Int, bookPoint: Int, skillType: Int): Int? =
        when (skillType) {
            1 -> skillPoint.takeIf { it >= 0 }
            2 -> bookPoint.takeIf { it >= 0 }
            else -> null
        }

    /** Mirrors HeroMod.GetMagicUpPoint's learned-wrapper accumulation. */
    internal data class InvestedPoints(val total: Int, val stage: Int)

    internal fun clientInvestedPoints(
        skillType: Int,
        stageJobLevel: Int,
        learned: Collection<MagicDefinition>,
        additionLevelsBySkillId: Map<Int, Int>
    ): InvestedPoints {
        if (skillType != 1 && skillType != 2) return InvestedPoints(0, 0)
        var total = 0
        var stage = 0
        learned.forEach { definition ->
            if (definition.skillType == skillType) {
                val invested = definition.level - (additionLevelsBySkillId[definition.skillId] ?: 0)
                total += invested
                if (definition.jobLevel == stageJobLevel) stage += invested
            }
        }
        return InvestedPoints(total, stage)
    }

    internal fun clientAvailablePoints(basePoints: Int, investedPoints: Int): Int =
        basePoints - investedPoints
}
