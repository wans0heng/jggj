package net.zxgl.testserver

/**
 * Source-verified conf_MagicTreasureEnchant rows.
 * Skill generation is deliberately separate: these rows describe costs and random-rule selectors,
 * not the server-side random selection algorithm.
 */
internal object MagicWeaponEnchantCatalog {
    data class Rule(
        val itemSn: Int,
        val costNumber: Int,
        val currencySn: Int,
        val currencyAmount: Long,
        val skillRandomRule: Int
    )

    private val sourceRules = listOf(
        Rule(203680, 1, 1103, 100_000L, -1),
        Rule(203681, 1, 1103, 100_000L, 0),
        Rule(203682, 1, 1103, 100_000L, 1),
        Rule(203683, 1, 1103, 100_000L, 2),
        Rule(203684, 1, 1103, 100_000L, 3),
        Rule(203685, 1, 1103, 100_000L, 4)
    )

    private val byItemSn = sourceRules.associateBy(Rule::itemSn)

    fun get(itemSn: Int): Rule? = byItemSn[itemSn]

    fun all(): List<Rule> = sourceRules
}
