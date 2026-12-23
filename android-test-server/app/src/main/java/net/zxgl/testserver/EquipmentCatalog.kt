package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal data class EquipmentDef(
    val sn: Int, val pos: Int, val useLevel: Int, val profession: Int,
    val quality: Int, val sex: Int, val tier: Int, val xiuzhen: Int,
    val baseAttr: List<Int> = emptyList(),
    val baseAttrSectionMin: List<Float> = emptyList(),
    val baseAttrSectionMax: List<Float> = emptyList()
)

internal object EquipmentCatalog {
    @Volatile private var loaded = false
    private val bySn = mutableMapOf<Int, EquipmentDef>()

    @Synchronized private fun load(context: Context) {
        if (loaded) return
        val parsed = linkedMapOf<Int, EquipmentDef>()
        OriginalClientConfigCatalog.query(context, "conf_Equipment",
            arrayOf("sn", "pos", "useLevel", "profession", "quality", "sex", "tier",
                "baseAttr", "baseAttrSectionMin", "baseAttrSectionMax", "xiuzhen")).use { cursor ->
            val snCol = cursor.getColumnIndexOrThrow("sn")
            val posCol = cursor.getColumnIndexOrThrow("pos")
            val levelCol = cursor.getColumnIndexOrThrow("useLevel")
            val professionCol = cursor.getColumnIndexOrThrow("profession")
            val qualityCol = cursor.getColumnIndexOrThrow("quality")
            val sexCol = cursor.getColumnIndexOrThrow("sex")
            val tierCol = cursor.getColumnIndexOrThrow("tier")\n            val xiuzhenCol = cursor.getColumnIndexOrThrow("xiuzhen")
            val keysCol = cursor.getColumnIndexOrThrow("baseAttr")
            val minCol = cursor.getColumnIndexOrThrow("baseAttrSectionMin")
            val maxCol = cursor.getColumnIndexOrThrow("baseAttrSectionMax")
            while (cursor.moveToNext()) {
                val sn = cursor.getInt(snCol)
                val pos = cursor.getInt(posCol)
                require(sn > 0 && pos > 0) { "Invalid original equipment identity: sn=$sn pos=$pos" }
                require(!parsed.containsKey(sn)) { "Duplicate original equipment SN $sn" }
                val keys = readIntArray(cursor.getBlob(keysCol))
                val mins = readIntArray(cursor.getBlob(minCol)).map { it.toFloat() }
                val maxs = readIntArray(cursor.getBlob(maxCol)).map { it.toFloat() }
                require(keys.size == mins.size && keys.size == maxs.size) {
                    "Original equipment base attribute arrays mismatch for SN $sn"
                }
                parsed[sn] = EquipmentDef(sn, pos, cursor.getInt(levelCol),
                    cursor.getInt(professionCol), cursor.getInt(qualityCol),
                    cursor.getInt(sexCol), cursor.getInt(tierCol), cursor.getInt(xiuzhenCol), keys, mins, maxs)
            }
        }
        require(parsed.size == 7147) {
            "Original conf_Equipment catalog incomplete: expected 7147 rows, got ${parsed.size}"
        }
        bySn.clear()
        bySn.putAll(parsed)
        loaded = true
        ServerLog.add(context, "原始客户端装备配置已加载：conf_Equipment ${parsed.size} 条，SQLite SHA-256校验通过")
    }

    fun get(context: Context, sn: Int): EquipmentDef? {
        load(context)
        return bySn[sn]
    }

    /**
     * conf_Equipment.sex: 0=unrestricted, 1=male, 2=female.
     * conf_Character.sex: 1=male, 0=female. Resolve by the character SN
     * persisted at role creation; never infer sex from profession.
     */
    fun canUseSex(context: Context, characterSn: Int, equipmentSex: Int): Boolean {
        if (equipmentSex == 0) return true
        if (equipmentSex !in 1..2 || characterSn <= 0) return false
        val characterSex = OriginalClientConfigCatalog.query(
            context, "conf_Character", arrayOf("sn", "sex")
        ).use { cursor ->
            val snCol = cursor.getColumnIndexOrThrow("sn")
            val sexCol = cursor.getColumnIndexOrThrow("sex")
            var found: Int? = null
            while (cursor.moveToNext()) {
                if (cursor.getInt(snCol) == characterSn) {
                    found = cursor.getInt(sexCol)
                    break
                }
            }
            found
        } ?: return false
        return sexRestrictionMatches(characterSex, equipmentSex)
    }

    internal fun sexRestrictionMatches(characterSex: Int?, equipmentSex: Int): Boolean =
        when (equipmentSex) {
            0 -> true
            1 -> characterSex == 1
            2 -> characterSex == 0
            else -> false
        }

    private fun readIntArray(blob: ByteArray?): List<Int> {
        if (blob == null || blob.isEmpty()) return emptyList()
        require(blob.size >= 4) { "Invalid original equipment integer array header" }
        val buffer = ByteBuffer.wrap(blob).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        require(count >= 0 && blob.size == 4 + count * 4) {
            "Invalid original equipment integer array length: count=$count bytes=${blob.size}"
        }
        return List(count) { buffer.int }
    }
}
