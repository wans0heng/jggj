package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

data class QuestRewardItem(val sn: Int, val count: Int, val quality: Int, val overlap: Int)

data class QuestDefinition(
    val sn: Int,
    val name: String,
    val type: Int,
    val preQuest: Int,
    val goalSn: Int,
    val goalType: Int,
    val goalNum: Int,
    val npcSpawnSn: Int,
    val monsterSn: Int,
    val killCount: Int,
    val rewardSn: Int,
    val priority: Int,
    val rewardExp: Int?,
    val rewardCopper: Int,
    val rewardItems: List<QuestRewardItem>
) {
    // Exact QuestRow.Need rule from ZxGame/QuestData.cs.
    val need: Int get() = if (goalType == 2) maxOf(1, killCount) else 1
}

internal data class QuestCatalogData(
    val rows: List<QuestDefinition>,
    val rewards: Map<Int, Triple<Int, Int, List<QuestRewardItem>>>
)

/**
 * Runtime port of ZxGame/QuestData.cs, backed by the complete source TSV exports.
 * Duplicate handling intentionally mirrors the source dictionaries: last quest row wins
 * in bySn, first main-quest child wins in nextByPre, and last reward row wins.
 */
object QuestCatalog {
    private const val EXPECTED_QUEST_ROWS = 392
    private const val EXPECTED_REWARD_ROWS = 659

    // Values are read from the source items.tsv for every item referenced by quest rewards.
    // Items absent from conf_Item use the same GiveItem fallback as the C# server (quality=0, overlap=999).
    private val itemMeta = mapOf(
        1102 to (0 to 999999), 1104 to (0 to 1), 1106 to (0 to 1),
        203310 to (0 to 999), 203480 to (0 to 999), 203481 to (0 to 999),
        203482 to (0 to 999), 203483 to (0 to 999), 203485 to (0 to 999),
        203562 to (3 to 999), 203567 to (2 to 999), 203664 to (0 to 999),
        203688 to (3 to 999), 203817 to (0 to 999),
        203917 to (4 to 99), 203918 to (4 to 99), 203919 to (4 to 99),
        203920 to (4 to 99), 203921 to (4 to 99), 203930 to (2 to 999),
        203931 to (2 to 999), 310601 to (0 to 1), 310762 to (0 to 1),
        310782 to (0 to 1), 310783 to (0 to 1), 10010111 to (0 to 1),
        10010231 to (0 to 1), 10010331 to (0 to 1), 10010431 to (0 to 1),
        70013111 to (0 to 1)
    )

    @Volatile private var loaded = false
    private var allRows: List<QuestDefinition> = emptyList()
    private var bySnIndex: Map<Int, QuestDefinition> = emptyMap()
    private var nextByPreIndex: Map<Int, QuestDefinition> = emptyMap()

    @Synchronized
    fun load(context: Context) {
        if (loaded) return
        fun readGzipAsset(name: String): String {
            val assetPath = "data/$name.gz.b64"
            try {
                val encoded = context.applicationContext.assets.open(assetPath)
                    .bufferedReader(Charsets.US_ASCII).use { it.readText().trim() }
                val compressed = Base64.decode(encoded, Base64.DEFAULT)
                return GZIPInputStream(ByteArrayInputStream(compressed))
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
            } catch (ex: Exception) {
                throw IllegalStateException("任务配置压缩资源读取失败：$assetPath；${ex.javaClass.simpleName}: ${ex.message}", ex)
            }
        }
        val questsText = readGzipAsset("quests.tsv")
        val rewardsText = readGzipAsset("quest_rewards.tsv")
        val parsed = parse(questsText, rewardsText, itemMeta)
        require(parsed.rows.size == EXPECTED_QUEST_ROWS) {
            "quests.tsv row count mismatch: expected=$EXPECTED_QUEST_ROWS actual=${parsed.rows.size}"
        }
        require(parsed.rewards.size == EXPECTED_REWARD_ROWS) {
            "quest_rewards.tsv unique quest count mismatch: expected=$EXPECTED_REWARD_ROWS actual=${parsed.rewards.size}"
        }

        val bySnBuilder = linkedMapOf<Int, QuestDefinition>()
        parsed.rows.forEach { bySnBuilder[it.sn] = it }
        allRows = parsed.rows
        bySnIndex = bySnBuilder
        nextByPreIndex = buildNextMainQuestIndex(parsed.rows)
        loaded = true
    }

    /** Preserve source order: the original catalog's first main-quest child wins. */
    internal fun buildNextMainQuestIndex(rows: List<QuestDefinition>): Map<Int, QuestDefinition> {
        val next = linkedMapOf<Int, QuestDefinition>()
        rows.forEach { quest ->
            if (quest.type == 1 && quest.preQuest > 0 && !next.containsKey(quest.preQuest)) {
                next[quest.preQuest] = quest
            }
        }
        return next
    }

    internal fun parse(
        questsText: String,
        rewardsText: String,
        itemMetadata: Map<Int, Pair<Int, Int>> = itemMeta
    ): QuestCatalogData {
        val rewards = linkedMapOf<Int, Triple<Int, Int, List<QuestRewardItem>>>()
        rewardsText.lineSequence().filter { it.isNotBlank() && !it.startsWith("questSn") }.forEach { line ->
            val f = line.split('\t')
            require(f.size >= 4) { "quest_rewards.tsv malformed row" }
            val sn = f[0].toInt()
            val items = if (f[3].isBlank()) emptyList() else f[3].split(';').mapNotNull { token ->
                val pair = token.split(':')
                if (pair.size != 2) null else {
                    val itemSn = pair[0].toIntOrNull() ?: return@mapNotNull null
                    val count = pair[1].toIntOrNull() ?: return@mapNotNull null
                    val meta = itemMetadata[itemSn] ?: (0 to 999)
                    QuestRewardItem(itemSn, count, meta.first, meta.second)
                }
            }
            rewards[sn] = Triple(f[1].toInt(), f[2].toInt(), items)
        }

        val rows = questsText.lineSequence().filter { it.isNotBlank() && !it.startsWith("questSn") }.map { line ->
            val f = line.split('\t')
            require(f.size >= 12) { "quests.tsv malformed row" }
            val sn = f[0].toInt()
            val reward = rewards[sn]
            QuestDefinition(
                sn = sn,
                name = f[1],
                type = f[2].toInt(),
                preQuest = f[3].toInt(),
                goalSn = f[4].toInt(),
                goalType = f[5].toInt(),
                goalNum = f[6].toInt(),
                npcSpawnSn = f[7].toInt(),
                monsterSn = f[8].toInt(),
                killCount = f[9].toInt(),
                rewardSn = f[10].toInt(),
                priority = f[11].toInt(),
                rewardExp = reward?.first,
                rewardCopper = reward?.second ?: 0,
                rewardItems = reward?.third ?: emptyList()
            )
        }.toList()
        return QuestCatalogData(rows, rewards)
    }

    fun bySn(sn: Int): QuestDefinition? = bySnIndex[sn]

    fun firstMain(): QuestDefinition? = allRows
        .asSequence().filter { it.type == 1 && it.preQuest <= 0 }
        .sortedWith(compareBy<QuestDefinition> { it.priority }.thenBy { it.sn })
        .firstOrNull()

    fun nextOf(sn: Int): QuestDefinition? = nextByPreIndex[sn]

    fun size(): Int = allRows.size

    fun rewardCount(): Int = allRows.count { it.rewardExp != null || it.rewardCopper > 0 || it.rewardItems.isNotEmpty() }
}

/** C# Quest.cs fallback: a missing or non-positive configured EXP grants 30 + level * 20. */
internal fun questExperienceReward(configuredExp: Int?, level: Int): Int =
    configuredExp?.takeIf { it > 0 } ?: (30 + level * 20)

/** Match the original C# NPC gate: a missing client NPC id (0) does not reject the configured target. */
/** Apply a quest event delta to the latest persisted progress, capped by Need. */
internal fun advanceQuestProgress(currentProgress: Int, delta: Int, need: Int): Int {
    val safeNeed = need.coerceAtLeast(1)
    val safeProgress = currentProgress.coerceIn(0, safeNeed)
    val safeDelta = delta.coerceAtLeast(1)
    return (safeProgress.toLong() + safeDelta.toLong()).coerceAtMost(safeNeed.toLong()).toInt()
}

internal fun questNpcMatches(expectedNpcSpawnSn: Int, receivedNpcSpawnSn: Int): Boolean =
    expectedNpcSpawnSn <= 0 || receivedNpcSpawnSn <= 0 || expectedNpcSpawnSn == receivedNpcSpawnSn


/**
 * Serializes quest submission side effects across the server's auto-submit
 * worker and the client's CSSubmitQuest handler.
 */
internal object QuestSubmissionGate {
    private val lock = Any()

    fun <T> run(block: () -> T): T = synchronized(lock, block)
}
