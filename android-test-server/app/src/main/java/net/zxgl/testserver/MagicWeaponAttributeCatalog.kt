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

    internal fun projectLevelGrowthRows(
        levels: IntArray,
        attributeIdsByLevel: List<IntArray>,
        additionsByLevel: List<IntArray>,
        maximaByLevel: List<IntArray>
    ): List<Float> {
        require(levels.contentEquals(IntArray(31) { it + 1 })) {
            "Magic treasure level rows must cover levels 1..31 exactly"
        }
        require(attributeIdsByLevel.size == 31 && additionsByLevel.size == 31 && maximaByLevel.size == 31) {
            "Magic treasure level attribute rows must contain exactly 31 levels"
        }
        val sourceIds = attributeIdsByLevel.first()
        val sourceMin = additionsByLevel.first()
        val sourceMax = maximaByLevel.first()
        require(attributeIdsByLevel.all { it.contentEquals(sourceIds) }) {
            "Magic treasure attribute IDs change between levels"
        }
        require(additionsByLevel.all { it.contentEquals(sourceMin) }) {
            "Magic treasure minimum level growth changes between levels"
        }
        require(maximaByLevel.all { it.contentEquals(sourceMax) }) {
            "Magic treasure maximum level growth changes between levels"
        }
        require(sourceMin.size == sourceMax.size && sourceMin.indices.all {
            sourceMin[it] >= 0 && sourceMax[it] >= sourceMin[it]
        }) { "Invalid magic treasure level growth bounds" }
        return projectLevelGrowth(sourceIds, sourceMin)
    }

    /** Resolve and cross-check all 31 original level rows, skipping defense-only ID 91. */
    fun levelGrowth(context: Context, itemSn: Int): List<Float> {
        require(MagicWeaponEnergyCatalog.isMagicWeapon(itemSn))
        val rows = mutableListOf<Triple<Int, IntArray, Pair<IntArray, IntArray>>>()
        OriginalClientConfigCatalog.query(
            context,
            "conf_MagicTreasureLevel",
            arrayOf("level", "attrId", "attrAddmin", "attrAddmax"),
            "magicTreasureId=?",
            arrayOf(itemSn.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val ids = decodeIntArray(cursor.getBlob(1))
                    ?: error("Invalid magic treasure attribute IDs for $itemSn")
                val minimum = decodeIntArray(cursor.getBlob(2))
                    ?: error("Invalid magic treasure minimum level attributes for $itemSn")
                val maximum = decodeIntArray(cursor.getBlob(3))
                    ?: error("Invalid magic treasure maximum level attributes for $itemSn")
                rows += Triple(cursor.getInt(0), ids, minimum to maximum)
            }
        }
        val sorted = rows.sortedBy { it.first }
        check(sorted.size == 31) { "Expected 31 original magic treasure levels for $itemSn, got ${sorted.size}" }
        return projectLevelGrowthRows(
            sorted.map { it.first }.toIntArray(),
            sorted.map { it.second },
            sorted.map { it.third.first },
            sorted.map { it.third.second }
        )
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
