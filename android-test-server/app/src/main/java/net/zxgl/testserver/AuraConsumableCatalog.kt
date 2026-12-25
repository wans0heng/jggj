package net.zxgl.testserver

import android.content.Context

/** Source-verified item -> Aura projection. This catalog does not activate effects by itself. */
internal object AuraConsumableCatalog {
    data class Rule(
        val itemSn: Int,
        val auraSn: Int,
        val durationMs: Long,
        val conflictGroup: Int,
        val groupPriority: Int,
        val timeWhenOffline: Boolean,
        val finishWhenOffline: Boolean,
        val finishWhenDead: Boolean,
        val effectAttribute1: Int,
        val effectValue1: Int,
        val effectAttribute2: Int,
        val effectValue2: Int
    )

    @Volatile private var cached: Map<Int, Rule>? = null

    fun get(context: Context, itemSn: Int): Rule? = load(context)[itemSn]

    internal fun parse(text: String): Map<Int, Rule> {
        val lines = text.lineSequence().filter { it.isNotBlank() && !it.startsWith("#") }.toList()
        require(lines.firstOrNull() ==
            "itemSn\tauraSn\tdurationMs\tconflictGroup\tgroupPriority\ttimeWhenOffline\tfinishWhenOffline\tfinishWhenDead\teffectAttribute1\teffectValue1\teffectAttribute2\teffectValue2"
        ) { "Unexpected Aura consumable catalog header" }
        return buildMap {
            lines.drop(1).forEachIndexed { index, line ->
                val p = line.split('\t')
                require(p.size == 12) { "Aura consumable row ${index + 2} must have 12 columns" }
                val itemSn = p[0].toIntOrNull() ?: error("Invalid item SN at row ${index + 2}")
                val auraSn = p[1].toIntOrNull() ?: error("Invalid Aura SN at row ${index + 2}")
                val duration = p[2].toLongOrNull() ?: error("Invalid duration at row ${index + 2}")
                val group = p[3].toIntOrNull() ?: error("Invalid conflict group at row ${index + 2}")
                val priority = p[4].toIntOrNull() ?: error("Invalid priority at row ${index + 2}")
                fun flag(column: Int): Boolean = when (p[column]) {
                    "0" -> false
                    "1" -> true
                    else -> throw IllegalArgumentException("Invalid boolean flag at row ${index + 2}")
                }
                val attr1 = p[8].toIntOrNull() ?: error("Invalid effect attribute at row ${index + 2}")
                val value1 = p[9].toIntOrNull() ?: error("Invalid effect value at row ${index + 2}")
                val attr2 = p[10].toIntOrNull() ?: error("Invalid second effect attribute at row ${index + 2}")
                val value2 = p[11].toIntOrNull() ?: error("Invalid second effect value at row ${index + 2}")
                require(itemSn > 0 && auraSn > 0 && duration > 0L && group > 0 && priority > 0 &&
                    attr1 > 0 && value1 > 0 && (attr2 == 0 && value2 == 0 || attr2 > 0 && value2 > 0)
                ) { "Invalid Aura consumable values at row ${index + 2}" }
                require(!containsKey(itemSn)) { "Duplicate Aura consumable item SN $itemSn" }
                put(itemSn, Rule(itemSn, auraSn, duration, group, priority,
                    flag(5), flag(6), flag(7), attr1, value1, attr2, value2))
            }
        }.also { require(it.size == 9) { "Expected 9 verified Aura consumables, got ${it.size}" } }
    }

    private fun load(context: Context): Map<Int, Rule> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: context.applicationContext.assets.open("data/item_aura_consumables.tsv")
                .bufferedReader(Charsets.UTF_8).use { parse(it.readText()) }
                .also { cached = it }
        }
    }
}
