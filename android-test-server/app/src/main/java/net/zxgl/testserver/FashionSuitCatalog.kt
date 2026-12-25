package net.zxgl.testserver

/** Exact activation costs decoded from the original client's conf_FashionSuit (320 rows, 32 suffixes × 10 suit families). */
internal object FashionSuitCatalog {
    data class Cost(val itemSn: Int, val count: Int)
    data class Definition(val cost1: Cost?, val cost2: Cost)

    private val type0 = mapOf(
        1 to 310404, 2 to 310405, 3 to 310301, 4 to 310302, 5 to 310305, 6 to 310303,
        7 to 310415, 8 to 310402, 9 to 310504, 10 to 310406, 11 to 310505, 12 to 310304,
        13 to 310306, 14 to 310403, 15 to 310502, 16 to 310407, 17 to 310413, 18 to 310307,
        19 to 310501, 20 to 310401, 21 to 310410, 22 to 310503, 23 to 310417, 24 to 310416,
        25 to 310420, 26 to 310421, 55 to 310506, 56 to 310422, 57 to 310423, 58 to 310425,
        59 to 310427, 60 to 310428
    )
    private val type1 = mapOf(
        1 to 310104, 2 to 310105, 3 to 310001, 4 to 310002, 5 to 310005, 6 to 310003,
        7 to 310414, 8 to 310102, 9 to 310204, 10 to 310106, 11 to 310205, 12 to 310004,
        13 to 310006, 14 to 310103, 15 to 310202, 16 to 310107, 17 to 310412, 18 to 310007,
        19 to 310201, 20 to 310101, 21 to 310409, 22 to 310203, 23 to 310408, 24 to 310418,
        25 to 310419, 26 to 310411, 55 to 310206, 56 to 310108, 57 to 310109, 58 to 310424,
        59 to 310426, 60 to 310429
    )

    fun resolve(fashionSn: Int): Definition? {
        if (fashionSn <= 0) return null
        val suffix = fashionSn % 1000
        val family = (fashionSn / 10_000) % 10
        val material = (if (family % 2 == 0) type0 else type1)[suffix] ?: return null
        val premiumCount = when (suffix) { 4, 6 -> 20; 15, 19, 21 -> 200; 16, 20 -> 100; else -> 0 }
        val cost1 = if (premiumCount > 0) Cost(203326, premiumCount) else null
        return Definition(cost1, Cost(material, 1))
    }

    /** Resolve FashionSuit.suit exterior IDs from the original 320-row client table. */
    fun suitParts(fashionSn: Int): List<Int> {
        // conf_FashionData single-piece SNs can numerically collide with the
        // conf_FashionSuit family/suffix formula. They must never be expanded
        // into suit exterior parts (e.g. 1100055 -> 21000311/21000312).
        if (FashionDataCatalog.entry(fashionSn) != null) return emptyList()
        if (resolve(fashionSn) == null) return emptyList()
        val familyKey = fashionSn / 1_000
        val suffix = fashionSn % 1_000
        val ordinaryBase = familyKey * 10_000
        val mapped = when (suffix) {
            in 1..5 -> suffix
            6 -> 14
            7 -> 15
            8 -> 16
            9 -> 17
            10 -> 19
            in 11..26 -> suffix + 9
            55 -> 31
            56 -> 2
            57 -> 1
            58 -> 26
            59 -> 3
            60 -> 36
            else -> return emptyList()
        }
        val base = if (suffix in 55..59) (familyKey / 10 + 100) * 100_000 else ordinaryBase
        val first = base + mapped * 10 + 1
        return if (suffix == 3 && familyKey <= 110) listOf(first, first + 1, first + 4) else listOf(first, first + 1)
    }

    /** The client sends only the selected material SN; resolve it to exactly one configured cost. */
    fun selectedCost(fashionSn: Int, activeItemSn: Int): Cost? {
        val definition = resolve(fashionSn) ?: return null
        return when (activeItemSn) {
            definition.cost1?.itemSn -> definition.cost1
            definition.cost2.itemSn -> definition.cost2
            else -> null
        }
    }
}
