package net.zxgl.testserver

/** Source-verified single-fashion activation rows from original conf_FashionData. */
internal object FashionDataCatalog {
    data class Entry(val partSn: Int, val cost: FashionSuitCatalog.Cost)
    private val entries = mapOf(
        1100054 to Entry(11000244, FashionSuitCatalog.Cost(3010006, 1)),
        1100055 to Entry(11000245, FashionSuitCatalog.Cost(3010007, 1)),
        1100056 to Entry(11000246, FashionSuitCatalog.Cost(3010008, 1))
    )
    fun entry(fashionSn: Int): Entry? = entries[fashionSn]
    fun partSn(fashionSn: Int): Int? = entry(fashionSn)?.partSn
}
