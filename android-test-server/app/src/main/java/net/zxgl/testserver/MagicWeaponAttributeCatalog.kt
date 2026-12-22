package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Projects original conf_MagicTreasure attributes into the exact EProp keys used
 * by the client. DMagicWeaponInfo arrays are ordered by conf_MagicTreasure.baseAttrId,
 * not by conf_MagicTreasureLevel.attrId (which also contains defense=91).
 */
internal object MagicWeaponAttributeCatalog {
    private val sourceAttributeIds = listOf(131, 141, 11, 711, 1261, 1281, 1301, 1271, 1291)

    internal fun projectLevelGrowth(attributeIds: IntArray, additions: IntArray): List<Float> {
        require(attributeIds.isNotEmpty() && attributeIds.size == additions.size)
        val byAttribute = attributeIds.indices.associate { attributeIds[it] to additions[it].toFloat() }
        require(byAttribute.size == attributeIds.size) { "Duplicate magic treasure level attribute ID" }
        return sourceAttributeIds.map { id ->
            byAttribute[id] ?: throw IllegalArgumentException("Missing original magic treasure level growth for attribute $id")
        }
    }

    /** Resolve level growth by attribute ID, skipping level-config-only defense=91. */
    fun levelGrowth(context: Context, itemSn: Int): List<Float> {
        require(MagicWeaponEnergyCatalog.isMagicWeapon(itemSn))
        OriginalClientConfigCatalog.query(
            context,
            "conf_MagicTreasureLevel",
            arrayOf("attrId", "attrAddmin"),
            "magicTreasureId=? AND level=1",
            arrayOf(itemSn.toString())
        ).use { cursor ->
            check(cursor.moveToFirst()) { "Missing original magic treasure level attributes for $itemSn" }
            val ids = decodeIntArray(cursor.getBlob(0))
                ?: error("Invalid magic treasure attribute IDs for $itemSn")
            val values = decodeIntArray(cursor.getBlob(1))
                ?: error("Invalid magic treasure level attributes for $itemSn")
            return projectLevelGrowth(ids, values)
        }
    }

    internal fun bonusFor(
        defaults: MagicWeaponEnergyCatalog.WeaponDefaults,
        currentLevel: Int,
        levelGrowth: List<Float>,
        bloodRefine: List<Float> = defaults.bloodRefine
    ): Map<Int, Float> {
        val level = currentLevel.coerceIn(1, 31)
        require(defaults.baseAttributes.size == sourceAttributeIds.size)
        require(bloodRefine.size == sourceAttributeIds.size)
        require(levelGrowth.size == sourceAttributeIds.size)
        return buildMap {
            sourceAttributeIds.forEachIndexed { index, sourceId ->
                val attributeKey = EquipmentAttributeCatalog.attributeKey(sourceId)
                    ?: error("Unmapped original magic treasure attribute $sourceId")
                val value = defaults.baseAttributes[index] +
                    levelGrowth[index] * level.toFloat() +
                    bloodRefine[index]
                require(value.isFinite()) { "Non-finite magic treasure attribute $sourceId" }
                put(attributeKey, value)
            }
        }
    }

    fun bonus(
        context: Context,
        equipped: List<GameDatabase.EquippedItem>,
        levelForItem: (Long) -> Int,
        bloodRefineForItem: (Long) -> List<Float> = { itemId ->
            // Legacy callers without a database callback retain source defaults.
            equipped.firstOrNull { it.itemId == itemId }?.let {
                MagicWeaponEnergyCatalog.weaponDefaults(context, it.itemSn).bloodRefine
            } ?: List(9) { 0f }
        }
    ): Map<Int, Float> {
        val result = linkedMapOf<Int, Float>()
        equipped.asSequence()
            .filter { it.slotId == 311 && MagicWeaponEnergyCatalog.isMagicWeapon(it.itemSn) }
            .forEach { item ->
                val defaults = MagicWeaponEnergyCatalog.weaponDefaults(context, item.itemSn)
                val growth = levelGrowth(context, item.itemSn)
                val itemBonus = bonusFor(defaults, levelForItem(item.itemId), growth, bloodRefineForItem(item.itemId))
                itemBonus.forEach { (key, value) -> result[key] = (result[key] ?: 0f) + value }
            }
        return result
    }

    private fun decodeIntArray(raw: ByteArray?): IntArray? {
        if (raw == null || raw.size < 4 || raw.size % 4 != 0) return null
        val buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        if (count <= 0 || count > 64 || raw.size != 4 + count * 4) return null
        return IntArray(count) { buffer.int }
    }
}
