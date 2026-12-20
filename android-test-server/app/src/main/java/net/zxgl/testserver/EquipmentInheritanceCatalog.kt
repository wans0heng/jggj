package net.zxgl.testserver

internal data class EquipmentInheritanceCost(
    val refineLevel: Int,
    val materialSn: Int,
    val materialCount: Int,
    val copper: Long
)

/** Exact type=1 rows from conf_EquipmentInheritance.tsv and conf_Param.tsv. */
internal object EquipmentInheritanceCatalog {
    const val minimumRefineLevel = 8
    const val materialSn = 200086

    private val typeOneRows = listOf(
        EquipmentInheritanceCost(8, materialSn, 4, 100_000_000L),
        EquipmentInheritanceCost(9, materialSn, 6, 200_000_000L),
        EquipmentInheritanceCost(10, materialSn, 10, 300_000_000L),
        EquipmentInheritanceCost(11, materialSn, 14, 400_000_000L),
        EquipmentInheritanceCost(12, materialSn, 22, 500_000_000L),
        EquipmentInheritanceCost(13, materialSn, 35, 500_000_000L),
        EquipmentInheritanceCost(14, materialSn, 40, 500_000_000L),
        EquipmentInheritanceCost(15, materialSn, 55, 500_000_000L),
        EquipmentInheritanceCost(16, materialSn, 60, 500_000_000L),
        EquipmentInheritanceCost(17, materialSn, 65, 500_000_000L),
        EquipmentInheritanceCost(18, materialSn, 70, 500_000_000L),
        EquipmentInheritanceCost(19, materialSn, 75, 500_000_000L),
        EquipmentInheritanceCost(20, materialSn, 80, 500_000_000L)
    )

    fun resolve(refineLevel: Int): EquipmentInheritanceCost? =
        typeOneRows.firstOrNull { it.refineLevel == refineLevel }
}
