package net.zxgl.testserver

import android.content.Context

/** Source-verified recovery values for Magic Weapon energy consumables.
 * This catalog is descriptive only: it does not consume an item or mutate weapon energy.
 */
internal object MagicWeaponEnergyCatalog {
    data class Rule(val itemSn: Int, val energy: Long)

    private val sourceValues = mapOf(
        203661 to 100_000L,
        203662 to 240_000L,
        203663 to 5_000L,
        203664 to 500L,
        203665 to 1_000L,
        203666 to 10_000L
    )

    @Volatile private var cached: Map<Int, Rule>? = null

    fun get(context: Context, itemSn: Int): Rule? = load(context)[itemSn]

    internal fun parse(text: String): Map<Int, Rule> {
        val lines = text.lineSequence().filter { it.isNotBlank() && !it.startsWith("#") }.toList()
        require(lines.firstOrNull() == "itemSn\tenergy") { "Unexpected magic weapon energy catalog header" }
        return buildMap {
            lines.drop(1).forEachIndexed { index, line ->
                val columns = line.split('\t')
                require(columns.size == 2) { "Magic weapon energy row ${index + 2} must have 2 columns" }
                val itemSn = columns[0].toIntOrNull() ?: error("Invalid item SN at row ${index + 2}")
                val energy = columns[1].toLongOrNull() ?: error("Invalid energy at row ${index + 2}")
                require(itemSn > 0 && energy > 0) { "Invalid magic weapon energy row ${index + 2}" }
                require(!containsKey(itemSn)) { "Duplicate magic weapon energy item SN $itemSn" }
                put(itemSn, Rule(itemSn, energy))
            }
        }.also { require(it == sourceValues.mapValues { (sn, value) -> Rule(sn, value) }) {
            "Magic weapon energy catalog must match the six source-verified items"
        } }
    }

    private fun load(context: Context): Map<Int, Rule> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: context.applicationContext.assets.open("data/item_magic_weapon_energy.tsv")
                .bufferedReader(Charsets.UTF_8).use { parse(it.readText()) }
                .also { cached = it }
        }
    }
}
