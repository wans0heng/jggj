package net.zxgl.testserver

import android.content.Context
import android.util.Base64
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

internal data class MagicDefinition(
    val sn: Int,
    val skillId: Int,
    val level: Int,
    val maxLevel: Int,
    val requireLevel: Int,
    val initUnlock: Boolean,
    val skillType: Int
)

/** Full magic.tsv source catalog. Parsing is strict so a truncated or mismatched asset fails closed. */
internal object MagicCatalog {
    private const val EXPECTED_ROWS = 1815
    @Volatile private var loaded = false
    private val bySn = mutableMapOf<Int, MagicDefinition>()

    @Synchronized private fun load(context: Context) {
        if (loaded) return
        val encoded = context.applicationContext.assets.open("data/magic.tsv.gz.b64")
            .bufferedReader(Charsets.US_ASCII).use { it.readText().trim() }
        val compressed = Base64.decode(encoded, Base64.DEFAULT)
        val text = GZIPInputStream(ByteArrayInputStream(compressed))
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val parsed = mutableMapOf<Int, MagicDefinition>()
        text.lineSequence().drop(1).filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
            val f = line.split('\t')
            require(f.size >= 8) { "magic.tsv malformed row" }
            val sn = f[0].toInt()
            val definition = MagicDefinition(
                sn = sn,
                skillId = f[1].toInt(),
                level = f[2].toInt(),
                maxLevel = f[3].toInt(),
                requireLevel = f[4].toInt(),
                initUnlock = f[6] == "1",
                skillType = f[7].toInt()
            )
            // max_level is retained as source metadata, but is not consumed by the
            // login/slot snapshot path. Do not reject an otherwise usable skill row
            // solely because max_level is lower than this row's level: the current
            // source export contains such a row (sn=1207), and this invariant is not
            // required to build DMagic. Keep validating the fields used by the client.
            require(sn > 0 && definition.skillId > 0 && definition.level > 0 &&
                definition.requireLevel >= 0) {
                "magic.tsv invalid definition sn=$sn skillId=${definition.skillId} " +
                    "level=${definition.level} maxLevel=${definition.maxLevel} " +
                    "requireLevel=${definition.requireLevel}"
            }
            require(parsed.put(sn, definition) == null) { "magic.tsv duplicate sn=$sn" }
        }
        require(parsed.size == EXPECTED_ROWS) {
            "magic.tsv row count mismatch: expected=$EXPECTED_ROWS actual=${parsed.size}"
        }
        bySn.putAll(parsed)
        loaded = true
    }

    fun get(context: Context, sn: Int): MagicDefinition? {
        load(context)
        return bySn[sn]
    }

    fun size(context: Context): Int {
        load(context)
        return bySn.size
    }
}
