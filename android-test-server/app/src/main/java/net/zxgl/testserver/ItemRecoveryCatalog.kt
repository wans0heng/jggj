package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal data class ItemRecoveryAura(
    val auraSn: Int,
    val durationMs: Long,
    val immediateAmount: Int,
    val tickAmount: Int,
    val tickIntervalMs: Int,
    val isHp: Boolean
)

internal data class ItemRecoveryConfig(
    val overlap: Int,
    val recoverKey: Int,
    val recoverValue: Long,
    val quality: Int,
    val hpHeal: Int = 0,
    val mpHeal: Int = 0,
    val name: String = "",
    val itemType: Int = 0,
    val directUse: Int = 0,
    val useEffects: List<String> = emptyList()
)

/** Item metadata is sourced from the original client's conf_Item SQLite table only. */
object ItemRecoveryCatalog {
    @Volatile private var cached: Map<Int, ItemRecoveryConfig>? = null

    private fun loadConfigs(context: Context): Map<Int, ItemRecoveryConfig> {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: run {
                val parsed = linkedMapOf<Int, ItemRecoveryConfig>()
                OriginalClientConfigCatalog.query(context, "conf_Item",
                    arrayOf("sn", "itemName", "overlapNum", "itemQuality", "itemDirectlyUse",
                        "recoverMoney", "useEffect", "type")).use { cursor ->
                    val snCol = cursor.getColumnIndexOrThrow("sn")
                    val nameCol = cursor.getColumnIndexOrThrow("itemName")
                    val overlapCol = cursor.getColumnIndexOrThrow("overlapNum")
                    val qualityCol = cursor.getColumnIndexOrThrow("itemQuality")
                    val directCol = cursor.getColumnIndexOrThrow("itemDirectlyUse")
                    val recoverCol = cursor.getColumnIndexOrThrow("recoverMoney")
                    val effectCol = cursor.getColumnIndexOrThrow("useEffect")
                    val typeCol = cursor.getColumnIndexOrThrow("type")
                    while (cursor.moveToNext()) {
                        val sn = cursor.getInt(snCol)
                        require(sn > 0 && !parsed.containsKey(sn)) { "Invalid or duplicate original item SN $sn" }
                        val effect = decodeStringArray(cursor.getBlob(effectCol))
                        // Original SQLite stores useEffect as separate array entries:
                        // ["*do_hp_increase", "427"], not one comma-joined string.
                        fun effectAmount(name: String): Int {
                            val index = effect.indexOf(name)
                            return effect.getOrNull(index + 1)?.toIntOrNull()?.takeIf { it > 0 } ?: 0
                        }
                        val hpHeal = effectAmount("*do_hp_increase")
                        val mpHeal = effectAmount("*do_mp_increase")
                        val recover = decodeIntArray(cursor.getBlob(recoverCol))
                        val name = decodeStringArray(cursor.getBlob(nameCol)).firstOrNull().orEmpty()
                        parsed[sn] = ItemRecoveryConfig(
                            overlap = cursor.getInt(overlapCol),
                            recoverKey = recover.getOrNull(0) ?: 0,
                            recoverValue = recover.getOrNull(1)?.toLong() ?: 0L,
                            quality = cursor.getInt(qualityCol),
                            hpHeal = hpHeal,
                            mpHeal = mpHeal,
                            name = name,
                            itemType = cursor.getInt(typeCol),
                            directUse = cursor.getInt(directCol),
                            useEffects = effect
                        )
                    }
                }
                require(parsed.size == 4562) {
                    "Original conf_Item catalog incomplete: expected 4562 rows, got ${parsed.size}"
                }
                parsed.also {
                    cached = it
                    ServerLog.add(context, "原始客户端物品配置已加载：conf_Item ${it.size} 条")
                }
            }
        }
    }

    fun load(context: Context): Map<Int, Long> = loadConfigs(context).mapNotNull { (sn, row) ->
        // Never substitute item quality for an absent source recovery value.
        // Only entries explicitly defined by conf_Item.recoverMoney are recoverable.
        if (row.recoverKey > 0 && row.recoverValue > 0L) sn to row.recoverValue else null
    }.toMap()

    /** Decoded original-client useEffect array, preserving its individual string elements. */
    fun useEffects(context: Context, itemSn: Int): List<String> =
        loadConfigs(context)[itemSn]?.useEffects.orEmpty()

    /**
     * In original conf_Item, do_hp_increase and do_mp_increase values are Aura SNs,
     * never heal amounts. Resolve the actual immediate/tick values from conf_Aura
     * and conf_AuraEffect so an Aura ID cannot be mistaken for HP/MP points.
     */
    internal fun recoveryAura(context: Context, itemSn: Int): ItemRecoveryAura? {
        val effects = useEffects(context, itemSn)
        val hpIndex = effects.indexOf("*do_hp_increase")
        val mpIndex = effects.indexOf("*do_mp_increase")
        val isHp = hpIndex >= 0
        val index = if (isHp) hpIndex else mpIndex
        if (index < 0) return null
        val auraSn = effects.getOrNull(index + 1)?.toIntOrNull()?.takeIf { it > 0 } ?: return null
        val aura = OriginalClientConfigCatalog.row(
            context, "conf_Aura", "sn=?", arrayOf(auraSn.toString())
        ) ?: return null
        val duration = (aura["duration"] as? Number)?.toLong()?.takeIf { it > 0L } ?: return null
        val firstEffect = (aura["effectId1"] as? Number)?.toInt()?.takeIf { it > 0 } ?: return null
        val secondEffect = (aura["effectId2"] as? Number)?.toInt()?.takeIf { it > 0 } ?: return null
        fun effect(sn: Int): Map<String, Any?>? =
            OriginalClientConfigCatalog.row(context, "conf_AuraEffect", "sn=?", arrayOf(sn.toString()))
        val immediate = effect(firstEffect) ?: return null
        val periodic = effect(secondEffect) ?: return null
        val immediateAmount = (immediate["param2"] as? Number)?.toInt()?.takeIf { it > 0 } ?: return null
        val tickAmount = (periodic["param2"] as? Number)?.toInt()?.takeIf { it > 0 } ?: return null
        val tickInterval = (periodic["tickTime"] as? Number)?.toInt()?.takeIf { it > 0 } ?: return null
        return ItemRecoveryAura(auraSn, duration, immediateAmount, tickAmount, tickInterval, isHp)
    }

    fun hpHeal(context: Context, itemSn: Int): Int =
        recoveryAura(context, itemSn)?.takeIf { it.isHp }?.immediateAmount ?: 0

    fun mpHeal(context: Context, itemSn: Int): Int =
        recoveryAura(context, itemSn)?.takeUnless { it.isHp }?.immediateAmount ?: 0

    fun qualityValues(context: Context): Map<Int, Int> =
        loadConfigs(context).mapNotNull { (sn, row) -> if (row.quality > 0) sn to row.quality else null }.toMap()

    fun decomposeValue(context: Context, itemSn: Int): Pair<Int, Long>? =
        loadConfigs(context)[itemSn]?.let { row ->
            if (row.recoverKey > 0 && row.recoverValue > 0L) row.recoverKey to row.recoverValue else null
        }

    fun overlapOrNull(context: Context, itemSn: Int): Int? =
        loadConfigs(context)[itemSn]?.overlap?.takeIf { it > 0 }

    fun overlap(context: Context, itemSn: Int): Int =
        overlapOrNull(context, itemSn) ?: 999

    internal fun decodeIntArray(blob: ByteArray?): List<Int> {
        if (blob == null || blob.isEmpty()) return emptyList()
        require(blob.size >= 4) { "Invalid original client integer array header" }
        val buffer = ByteBuffer.wrap(blob).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        require(count >= 0 && blob.size == 4 + count * 4) {
            "Invalid original client integer array size: count=$count bytes=${blob.size}"
        }
        return List(count) { buffer.int }
    }

    internal fun decodeStringArray(blob: ByteArray?): List<String> {
        if (blob == null || blob.isEmpty()) return emptyList()
        require(blob.size >= 4) { "Invalid original client string array header" }
        val buffer = ByteBuffer.wrap(blob).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        require(count >= 0) { "Invalid original client string array count" }
        return buildList {
            repeat(count) {
                require(buffer.hasRemaining()) { "Truncated original client string array" }
                val length = buffer.get().toInt() and 0xff
                require(buffer.remaining() >= length) { "Truncated original client string value" }
                val bytes = ByteArray(length)
                buffer.get(bytes)
                add(bytes.toString(Charsets.UTF_8))
            }
            require(!buffer.hasRemaining()) { "Unexpected trailing original client string bytes" }
        }
    }
}
