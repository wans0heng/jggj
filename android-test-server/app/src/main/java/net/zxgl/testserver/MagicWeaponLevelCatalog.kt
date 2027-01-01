package net.zxgl.testserver

/** Exact conf_MagicTreasureLevel thresholds shared by all 18 original treasure SNs. */
internal object MagicWeaponLevelCatalog {
    data class Rule(val level: Int, val exp: Long, val playerLevel: Int)

    // Original conf_Param: MagicTreasure_AddEXP=1.
    const val INTRINSIC_SKILL_CAST_EXP: Long = 1L

    private val sourceRows = listOf(
        Rule(1, 0, 1), Rule(2, 350, 1), Rule(3, 600, 5), Rule(4, 860, 10),
        Rule(5, 1_130, 15), Rule(6, 1_420, 20), Rule(7, 1_720, 25), Rule(8, 2_030, 30),
        Rule(9, 2_350, 35), Rule(10, 2_690, 40), Rule(11, 3_030, 45), Rule(12, 3_390, 50),
        Rule(13, 3_940, 55), Rule(14, 4_350, 60), Rule(15, 4_780, 65), Rule(16, 5_220, 70),
        Rule(17, 5_680, 75), Rule(18, 6_160, 80), Rule(19, 6_630, 85), Rule(20, 7_130, 90),
        Rule(21, 7_660, 95), Rule(22, 8_190, 100), Rule(23, 8_750, 105), Rule(24, 9_330, 110),
        Rule(25, 9_920, 115), Rule(26, 10_550, 120), Rule(27, 11_240, 125), Rule(28, 11_970, 130),
        Rule(29, 12_840, 135), Rule(30, 13_900, 140), Rule(31, 20_000, 999)
    )

    fun rules(): Map<Int, Rule> = sourceRows.associateBy { it.level }

    fun rule(level: Int): Rule? = sourceRows.getOrNull(level - 1)
}
