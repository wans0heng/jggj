package net.zxgl.testserver

import android.content.Context

internal data class MagicCombatDefinition(
    val sn: Int,
    val cdTimeMs: Long,
    val costMp: Float,
    val skillAttack: Float,
    val minDamage: Float
)

/** Runtime combat values read directly from the original client's conf_Magic table. */
internal object MagicCombatCatalog {
    private const val SOURCE_TABLE = "conf_Magic"
    private const val EXPECTED_ROWS = 2305

    @Volatile private var loaded = false
    private val bySn = mutableMapOf<Int, MagicCombatDefinition>()

    @Synchronized private fun load(context: Context) {
        if (loaded) return
        val parsed = mutableMapOf<Int, MagicCombatDefinition>()
        OriginalClientConfigCatalog.query(
            context, SOURCE_TABLE,
            arrayOf("sn", "cdTime", "costMp", "skillAttack", "minDamage")
        ).use { cursor ->
            val snIndex = cursor.getColumnIndexOrThrow("sn")
            val cdIndex = cursor.getColumnIndexOrThrow("cdTime")
            val mpIndex = cursor.getColumnIndexOrThrow("costMp")
            val attackIndex = cursor.getColumnIndexOrThrow("skillAttack")
            val damageIndex = cursor.getColumnIndexOrThrow("minDamage")
            while (cursor.moveToNext()) {
                val sn = cursor.getInt(snIndex)
                val cd = cursor.getLong(cdIndex)
                val mp = cursor.getFloat(mpIndex)
                val attack = cursor.getFloat(attackIndex)
                val damage = cursor.getFloat(damageIndex)
                // The original client uses negative cdTime sentinels (e.g. -60000); preserve them verbatim.
                require(sn > 0 && mp >= 0f && mp.isFinite() &&
                    attack.isFinite() && damage.isFinite() && damage >= 0f) {
                    "Invalid original $SOURCE_TABLE row sn=$sn"
                }
                require(parsed.put(sn, MagicCombatDefinition(sn, cd, mp, attack, damage)) == null) {
                    "Duplicate original $SOURCE_TABLE SN=$sn"
                }
            }
        }
        require(parsed.size == EXPECTED_ROWS) {
            "Original $SOURCE_TABLE row count mismatch: expected=$EXPECTED_ROWS actual=${parsed.size}"
        }
        bySn.putAll(parsed)
        loaded = true
    }

    fun get(context: Context, sn: Int): MagicCombatDefinition? {
        load(context)
        return bySn[sn]
    }

    fun size(context: Context): Int {
        load(context)
        return bySn.size
    }

    fun all(context: Context): Map<Int, MagicCombatDefinition> {
        load(context)
        return bySn.toMap()
    }
}
