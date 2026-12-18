package net.zxgl.testserver

/** Values ported from ZxProtocol/AotDataTypes.cs. */
enum class EWearShowPriority(val wireValue: Int) {
    WEAR_FASHION(1),
    WEAR_GOD_WEAPON(2),
    WEAR_EQUIP(3);

    companion object {
        fun fromWire(value: Int): EWearShowPriority? = entries.firstOrNull { it.wireValue == value }
    }
}
