package net.zxgl.testserver

/** Port of DWearShowPriority in ZxProtocol/AotDataTypes.cs. */
class DWearShowPriority {
    private var weaponValue = EWearShowPriority.WEAR_FASHION.wireValue
    private var clothesValue = EWearShowPriority.WEAR_FASHION.wireValue
    var hasWeapon = false
        private set
    var hasClothes = false
        private set

    var Weapon: Int
        get() = weaponValue
        set(value) { weaponValue = value; hasWeapon = true }
    var Clothes: Int
        get() = clothesValue
        set(value) { clothesValue = value; hasClothes = true }

    val isInitialized: Boolean get() = true
    val serializedSize: Int get() = encodedSize()

    private fun encodedSize(): Int {
        val w = ProtoWireRuntime.Writer()
        if (hasWeapon) w.enum(1, weaponValue)
        if (hasClothes) w.enum(2, clothesValue)
        return w.position
    }

    fun toByteArray(): ByteArray {
        val w = ProtoWireRuntime.Writer()
        if (hasWeapon) w.enum(1, weaponValue)
        if (hasClothes) w.enum(2, clothesValue)
        return w.toByteArray()
    }

    internal fun mergeFrom(reader: ProtoWireRuntime.Reader) {
        while (true) {
            when (reader.readTag() ?: return) {
                8L -> { weaponValue = reader.readEnum(); hasWeapon = true }
                16L -> { clothesValue = reader.readEnum(); hasClothes = true }
                else -> { /* Source switch has no default: consume only the tag. */ }
            }
        }
    }

    fun clearSerializedSize() = Unit

    fun reset() {
        hasWeapon = false; weaponValue = EWearShowPriority.WEAR_FASHION.wireValue
        hasClothes = false; clothesValue = EWearShowPriority.WEAR_FASHION.wireValue
    }

    companion object {
        fun parseFrom(bytes: ByteArray) = DWearShowPriority().also { it.mergeFrom(ProtoWireRuntime.Reader(bytes)) }
    }
}
