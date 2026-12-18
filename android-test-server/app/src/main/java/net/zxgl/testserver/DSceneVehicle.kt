package net.zxgl.testserver

/**
 * Kotlin conversion of ZxProtocol/Messages/DSceneVehicle.cs.
 * This is a nested scene data object, not an independently dispatched packet.
 */
internal class DSceneVehicle {
    // C# enum default is EVehicleType.Normal (= 1); retain raw values so
    // unrecognized enum numbers round-trip exactly as the source enum cast does.
    var type: Int = 1
        private set
    var hasType: Boolean = false
        private set
    var passengers: MutableList<DPassenger>? = null
        private set
    var reborn: Boolean = false
        private set
    var hasReborn: Boolean = false
        private set

    val isInitialized: Boolean get() = true

    fun setType(value: Int) { type = value; hasType = true }
    fun setReborn(value: Boolean) { reborn = value; hasReborn = true }
    fun setPassengers(value: MutableList<DPassenger>?) { passengers = value }
    fun addPassenger(value: DPassenger) {
        if (passengers == null) passengers = ArrayList()
        passengers!!.add(value)
    }

    // C# Reset clears type/reborn presence and nulls the repeated list;
    // scalar backing values themselves are retained.
    fun reset() {
        hasType = false
        passengers = null
        hasReborn = false
    }

    fun writeTo(output: ProtoWireRuntime.Writer) {
        if (hasType) output.enum(1, type)
        passengers?.takeIf { it.isNotEmpty() }?.forEach { passenger ->
            output.messageHeader(2, passenger.serializedSize)
            passenger.writeTo(output)
        }
        if (hasReborn) output.bool(3, reborn)
    }

    fun mergeFrom(input: ProtoWireRuntime.Reader) {
        while (true) {
            val tag = input.readTag() ?: break
            when (tag) {
                8L -> setType(input.readEnum())
                18L -> {
                    val length = input.readRawVarint32()
                    if (length < 0L || length > Int.MAX_VALUE.toLong())
                        throw ProtoWireRuntime.ParseException("DSceneVehicle passenger 长度非法")
                    val oldLimit = input.pushLimit(length.toInt())
                    val passenger = DPassenger()
                    passenger.mergeFrom(input)
                    input.popLimit(oldLimit)
                    addPassenger(passenger)
                }
                24L -> setReborn(input.readBool())
                // Match C# switch without a default branch; do not skip payload.
                else -> Unit
            }
        }
    }

    val serializedSize: Int
        get() {
            var size = 0
            if (hasType) size += ProtoWireRuntime.computeEnumSize(1, type)
            passengers?.takeIf { it.isNotEmpty() }?.forEach {
                size += ProtoWireRuntime.computeMessageSize(2, it.serializedSize)
            }
            if (hasReborn) size += ProtoWireRuntime.computeBoolSize(3, reborn)
            return size
        }

    fun clearSerializedSize() {
        passengers?.forEach { it.clearSerializedSize() }
    }

    companion object {
        fun parseFrom(bytes: ByteArray): DSceneVehicle = DSceneVehicle().also {
            it.mergeFrom(ProtoWireRuntime.Reader(bytes))
        }
    }
}
