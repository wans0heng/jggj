package net.zxgl.testserver

/**
 * Exact skillPool and ConfMagicTreasureSkillPool data decoded from the original client SQLite.
 * Profession SNs 1..5 map to pool SNs 10101..10401; 10001 is the shared basic pool.
 * This catalog does not infer how enchant random rules select/replace skills.
 */
internal object MagicWeaponSkillPoolCatalog {
    data class Skill(val skillId: Int, val masteryLevel: Int)
    private val pools: Map<Int, List<Skill>> = mapOf(
        10001 to listOf(12 to 2, 13 to 2, 14 to 2, 15 to 3),
        10101 to listOf(1007 to 4,1001 to 3,1003 to 5,1004 to 8,1006 to 6,1013 to 14,1010 to 9,1015 to 12,1012 to 11,1014 to 10,1021 to 17,1024 to 18,1019 to 15,1022 to 20,1023 to 16,1101 to 21,1103 to 22,1105 to 23,1107 to 24,1108 to 26,1801 to 27,1802 to 28,1803 to 29,1804 to 30),
        10201 to listOf(2001 to 3,2006 to 6,2008 to 5,2009 to 7,2004 to 8,2012 to 11,2010 to 9,2016 to 10,2015 to 12,2017 to 11,2023 to 16,2021 to 17,2025 to 16,2019 to 15,2024 to 18,2101 to 21,2102 to 22,2106 to 23,2107 to 24,2108 to 25,2801 to 27,2802 to 28,2803 to 29,2804 to 30),
        10301 to listOf(3003 to 5,3001 to 3,3006 to 6,3005 to 4,3004 to 8,3013 to 14,3010 to 9,3015 to 12,3012 to 11,3014 to 10,3021 to 17,3019 to 15,3022 to 20,3024 to 18,3023 to 16,3101 to 21,3103 to 22,3105 to 23,3107 to 24,3109 to 25,3801 to 27,3802 to 28,3803 to 29,3804 to 30),
        10401 to listOf(4007 to 4,4001 to 3,4004 to 8,4006 to 6,4005 to 4,4016 to 10,4010 to 9,4015 to 12,4013 to 14,4012 to 11,4018 to 13,4024 to 18,4025 to 16,4019 to 15,4022 to 20,4101 to 21,4103 to 22,4106 to 23,4107 to 24,4109 to 25,4801 to 27,4804 to 28,4802 to 29,4803 to 30)
    )

    fun poolSnForProfession(professionSn: Int): Int? =
        if (professionSn in 1..5) 10000 + professionSn * 100 + 1 else null

    fun skills(poolSn: Int): List<Skill> = pools[poolSn].orEmpty()
    fun forProfession(professionSn: Int): List<Skill> =
        poolSnForProfession(professionSn)?.let(::skills).orEmpty()
    fun sharedSkills(): List<Skill> = skills(10001)
}
