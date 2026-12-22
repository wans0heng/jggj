package net.zxgl.testserver

import android.content.Context

/**
 * Projects the original conf_MagicTreasure base/level/blood-refine arrays into
 * server EProp keys. The client computes each displayed value as:
 * BaseAttr + LvlAttr * CurLevel + BloodRefine.
 */
internal object MagicWeaponAttributeCatalog {
    private val sourceAttributeIds = listOf(131, 141, 11, 711, 1261, 1281, 1301, 1271, 1291)

    internal fun bonusFor(defaults: MagicWeaponEnergyCatalog.WeaponDefaults, currentLevel: Int): Map<Int, Float> {
        val level = currentLevel.coerceIn(1, 31)
        require(defaults.baseAttributes.size == sourceAttributeIds.size)
        require(defaults.levelAttributes.size == sourceAttributeIds.size)
        require(defaults.bloodRefine.size == sourceAttributeIds.size)
        return buildMap {
            sourceAttributeIds.forEachIndexed { index, sourceId ->
                val attributeKey = EquipmentAttributeCatalog.attributeKey(sourceId) ?: return@forEachIndexed
                val value = defaults.baseAttributes[index] +
                    defaults.levelAttributes[index] * level.toFloat() +
                    defaults.bloodRefine[index]
                if (value.isFinite()) put(attributeKey, value)
            }
        }
    }

    internal fun bonus(
        context: Context,
        equipped: List<GameDatabase.EquippedItem>,
        levelForItem: (Long) -> Int
    ): Map<Int, Float> {
        val result = linkedMapOf<Int, Float>()
        equipped.asSequence()
            .filter { it.slotId == 311 && MagicWeaponEnergyCatalog.isMagicWeapon(it.itemSn) }
            .forEach { item ->
                val defaults = MagicWeaponEnergyCatalog.weaponDefaults(context, item.itemSn)
                val itemBonus = bonusFor(defaults, levelForItem(item.itemId))
                itemBonus.forEach { (key, value) -> result[key] = (result[key] ?: 0f) + value }
            }
        return result
    }
}
