package net.zxgl.testserver

import android.content.Context
import java.io.ByteArrayInputStream
import java.util.Base64
import java.util.zip.GZIPInputStream

internal data class CreatureCombatStats(val maxHp: Float, val attack: Int, val defense: Int)

internal class CreatureCombatCatalog private constructor(
    private val statsByCreature: Map<Int, CreatureCombatStats>
) {
    fun get(creatureSn: Int): CreatureCombatStats? = statsByCreature[creatureSn]

    companion object {
        fun load(context: Context): CreatureCombatCatalog = try {
            val encoded = context.assets.open("data/creature_combat.tsv.gz.b64")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            val compressed = Base64.getMimeDecoder().decode(encoded)
            val text = GZIPInputStream(ByteArrayInputStream(compressed))
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            fromTsv(text)
        } catch (_: Exception) {
            empty()
        }

        internal fun fromTsv(text: String): CreatureCombatCatalog {
            val rows = text.lineSequence().mapNotNull { line ->
                if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
                val p = line.split('\t')
                if (p.size < 5) return@mapNotNull null
                val creatureSn = p[0].toIntOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
                val hp = p[2].toFloatOrNull()?.takeIf { it.isFinite() && it > 0f } ?: return@mapNotNull null
                val attack = p[3].toIntOrNull()?.takeIf { it >= 0 } ?: return@mapNotNull null
                val defense = p[4].toIntOrNull()?.takeIf { it >= 0 } ?: return@mapNotNull null
                creatureSn to CreatureCombatStats(hp, attack, defense)
            }.toMap()
            return CreatureCombatCatalog(rows)
        }

        private fun empty() = CreatureCombatCatalog(emptyMap())
    }
}
