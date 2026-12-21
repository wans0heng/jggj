package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestCatalogTest {
    @Test
    fun questSubmissionGateSerializesConcurrentSubmitters() {
        val active = java.util.concurrent.atomic.AtomicInteger()
        val maximumActive = java.util.concurrent.atomic.AtomicInteger()
        val completed = java.util.concurrent.atomic.AtomicInteger()
        val workers = List(8) {
            Thread {
                QuestSubmissionGate.run {
                    val now = active.incrementAndGet()
                    maximumActive.updateAndGet { previous -> maxOf(previous, now) }
                    try {
                        Thread.sleep(10L)
                        completed.incrementAndGet()
                    } finally {
                        active.decrementAndGet()
                    }
                }
            }.apply { start() }
        }
        workers.forEach { it.join() }
        assertEquals(8, completed.get())
        assertEquals(1, maximumActive.get())
    }

    @Test
    fun questProgressAppliesEachConcurrentEventAsAnIncrementAndCapsAtNeed() {
        var progress = 0
        progress = advanceQuestProgress(progress, 1, 10)
        progress = advanceQuestProgress(progress, 1, 10)
        progress = advanceQuestProgress(progress, 3, 10)
        assertEquals(5, progress)
        progress = advanceQuestProgress(progress, 20, 10)
        assertEquals(10, progress)
        assertEquals(10, advanceQuestProgress(10, 1, 10))
        assertEquals(10, advanceQuestProgress(1, Int.MAX_VALUE, 10))
        assertEquals(1, advanceQuestProgress(-5, 0, 10))
    }

    @Test
    fun parsesSourceQuestColumnsAndRewardItems() {
        val quests = """
questSn	name	type	preQuest	goalSn	goalType	goalNum	npcSn	monSn	killCount	rewardSn	priority
10001	开端	1	-1	100011	1	0	30111001	0	0	1021001	2
10002	山猪	1	10001	100021	2	10	0	30121001	10	1021002	2
""".trimIndent()
        val rewards = """
questSn	exp	copper	items
10001	0	0	310601:1
10002	150	20	203562:2;203930:1
""".trimIndent()

        val parsed = QuestCatalog.parse(quests, rewards)
        assertEquals(2, parsed.rows.size)
        val first = parsed.rows[0]
        assertEquals(10001, first.sn)
        assertEquals("开端", first.name)
        assertEquals(100011, first.goalSn)
        assertEquals(30111001, first.npcSpawnSn)
        assertEquals(1, first.need)
        assertEquals(0, first.rewardExp ?: -1)

        val kill = parsed.rows[1]
        assertEquals(10, kill.need)
        assertEquals(30121001, kill.monsterSn)
        assertEquals(150, kill.rewardExp ?: -1)
        assertEquals(20, kill.rewardCopper)
        assertEquals(listOf(203562, 203930), kill.rewardItems.map { it.sn })
        assertEquals(listOf(3, 2), kill.rewardItems.map { it.quality })
        assertEquals(listOf(999, 999), kill.rewardItems.map { it.overlap })
    }

    @Test
    fun preservesSourceRewardFallbackAndMissingItemDefaults() {
        val parsed = QuestCatalog.parse(
            "questSn\tname\ttype\tpreQuest\tgoalSn\tgoalType\tgoalNum\tnpcSn\tmonSn\tkillCount\trewardSn\tpriority\n" +
                "10003\t支线\t2\t0\t100031\t3\t1\t0\t0\t0\t0\t5",
            "questSn\texp\tcopper\titems\n10003\t0\t7\t203327:1"
        )
        val row = parsed.rows.single()
        assertEquals(0, row.rewardExp ?: -1)
        assertEquals(7, row.rewardCopper)
        assertEquals(0, row.rewardItems.single().quality)
        assertEquals(999, row.rewardItems.single().overlap)
    }
    @Test
    fun npcMatchingMirrorsOriginalCSharpZeroIdCompatibility() {
        assertTrue(questNpcMatches(30111003, 0))
        assertTrue(questNpcMatches(30111003, 30111003))
        assertTrue(questNpcMatches(0, 30111003))
        assertFalse(questNpcMatches(30111003, 30111002))
    }

    @Test
    fun mainQuestSuccessorsFollowPreQuestChainAndKeepFirstConfiguredChild() {
        fun quest(sn: Int, preQuest: Int, type: Int = 1) = QuestDefinition(
            sn = sn, name = "q$sn", type = type, preQuest = preQuest,
            goalSn = sn * 10, goalType = 1, goalNum = 1, npcSpawnSn = 0,
            monsterSn = 0, killCount = 0, rewardSn = 0, priority = 1,
            rewardExp = null, rewardCopper = 0, rewardItems = emptyList()
        )

        val rows = listOf(
            quest(10001, -1),
            quest(10002, 10001),
            quest(10003, 10002),
            quest(10004, 10003),
            quest(20002, 10001, type = 2)
        )
        val next = QuestCatalog.buildNextMainQuestIndex(rows)

        assertEquals(10002, next[10001]?.sn)
        assertEquals(10003, next[10002]?.sn)
        assertEquals(10004, next[10003]?.sn)
        assertEquals(setOf(10001, 10002, 10003), next.keys)
    }

    @Test
    fun bundledMainQuestChainFrom10001Through10004MatchesSourceAssets() {
        fun readAsset(name: String): String {
            val file = java.io.File("src/main/assets/data/$name.gz.b64")
            assertTrue("missing bundled asset: ${file.path}", file.isFile)
            val encoded = file.readText(Charsets.US_ASCII).filterNot { it.isWhitespace() }
            val compressed = java.util.Base64.getDecoder().decode(encoded)
            return java.util.zip.GZIPInputStream(compressed.inputStream())
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
        }

        val parsed = QuestCatalog.parse(
            readAsset("quests.tsv"),
            readAsset("quest_rewards.tsv")
        )
        val next = QuestCatalog.buildNextMainQuestIndex(parsed.rows)
        assertEquals(10002, next[10001]?.sn)
        assertEquals(10003, next[10002]?.sn)
        assertEquals(10004, next[10003]?.sn)
    }

}
