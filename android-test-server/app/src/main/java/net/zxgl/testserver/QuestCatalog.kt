package net.zxgl.testserver

/**
 * Verified opening main-quest rows from the supplied C# QuestData.tsv.
 * Goal type 1 is NPC dialogue; type 2 is a kill-count goal.
 */
data class QuestRewardItem(val sn: Int, val count: Int, val quality: Int, val overlap: Int)

data class QuestDefinition(
    val sn: Int,
    val name: String,
    val type: Int,
    val preQuest: Int,
    val goalSn: Int,
    val goalType: Int,
    val npcSpawnSn: Int,
    val monsterSn: Int,
    val need: Int,
    val rewardExp: Int?,
    val rewardCopper: Int,
    val rewardItems: List<QuestRewardItem>
)

object QuestCatalog {
    private val rows = listOf(
        QuestDefinition(10001, "局势·开端", 1, -1, 100011, 1, 30111001, 0, 1, 0, 0, listOf(QuestRewardItem(310601, 1, 0, 1))),
        QuestDefinition(10002, "局势·寻访林宗德", 1, 10001, 100021, 1, 30111002, 0, 1, 100, 0, listOf(QuestRewardItem(10010111, 1, 0, 1))),
        QuestDefinition(10003, "局势·寻访任予璇", 1, 10002, 100031, 1, 30111003, 0, 1, 50, 3, listOf(QuestRewardItem(10010331, 1, 0, 1))),
        QuestDefinition(10004, "局势·寻访柳申仪", 1, 10003, 100041, 1, 30111004, 0, 1, 50, 0, listOf(QuestRewardItem(203930, 1, 2, 999))),
        QuestDefinition(10005, "局势·寻访蒋子真", 1, 10004, 100051, 1, 30111005, 0, 1, 50, 0, listOf(QuestRewardItem(10010231, 1, 0, 1), QuestRewardItem(203931, 1, 2, 999))),
        QuestDefinition(10006, "局势·寻访毕纬天", 1, 10005, 100061, 1, 30111006, 0, 1, 150, 0, listOf(QuestRewardItem(10010431, 1, 0, 1))),
        QuestDefinition(10007, "议论·神器", 1, 10006, 100071, 1, 30111006, 0, 1, null, 0, emptyList()),
        QuestDefinition(10008, "议论·寻访仙工秒歌", 1, 10007, 100081, 1, 30111007, 0, 1, 0, 0, listOf(QuestRewardItem(203310, 10, 0, 999))),
        QuestDefinition(10009, "议论·寻访傅应龙", 1, 10008, 100091, 1, 30111008, 0, 1, null, 0, emptyList()),
        QuestDefinition(10010, "议论·回访周一仙", 1, 10009, 100101, 1, 30111001, 0, 1, 0, 0, listOf(QuestRewardItem(203310, 10, 0, 999))),
        QuestDefinition(10011, "议论·山猪", 1, 10010, 100111, 2, 0, 30121001, 10, 300, 10, listOf(QuestRewardItem(203562, 1, 3, 999)))
    )

    fun bySn(sn: Int): QuestDefinition? = rows.firstOrNull { it.sn == sn }
    fun firstMain(): QuestDefinition? = rows.firstOrNull { it.type == 1 && it.preQuest <= 0 }
    fun nextOf(sn: Int): QuestDefinition? = rows.firstOrNull { it.preQuest == sn && it.type == 1 }
}

/** C# Quest.cs fallback: a missing or non-positive configured EXP grants 30 + level * 20. */
internal fun questExperienceReward(configuredExp: Int?, level: Int): Int =
    configuredExp?.takeIf { it > 0 } ?: (30 + level * 20)
