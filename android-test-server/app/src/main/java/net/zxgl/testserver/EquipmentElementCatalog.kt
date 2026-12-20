package net.zxgl.testserver

/** Values resolved from conf_EquipmentElementAttrN.tsv and conf_EquipmentElementN.tsv. */
internal object EquipmentElementCatalog {
    data class AppendCost(
        val materialSn: Int, val materialCount: Int, val currencyKey: Int,
        val copper: Long, val successRate: Int, val removeCost: Long
    )
    // Source ElemAttrOf scans in source-table order and chooses the first level-1
    // row for each type. The source export resolves these 23 element item SNs to slot 1.
    private val elementTypes = setOf(
        203567, 203568, 203569, 203570, 203571, 203572, 203573, 203574,
        203575, 203576, 203577, 203578, 203579, 203580, 203581, 203582,
        203583, 203584, 203585, 203586, 203587, 203588, 203589
    )
    // First matching slot=1, level=1 row: material 203567 x1, currency 1103 x40,
    // 6000/10000 success, and 1103 x40 removal charge.
    fun resolve(elementSn: Int): AppendCost? =
        if (elementSn in elementTypes) AppendCost(203567, 1, 1103, 40L, 6000, 40L) else null
}
