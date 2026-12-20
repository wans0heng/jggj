package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DSceneVehicleTest {
    @Test
    fun passengerFieldsRoundTripWithPresenceAndResetSemantics() {
        val passenger = DPassenger().apply {
            setIndex(-3)
            setHumanData(ProtoByteString.copyFrom(byteArrayOf(0, 4, 255.toByte())))
        }
        val writer = ProtoWireRuntime.Writer()
        passenger.writeTo(writer)
        assertEquals(writer.position, passenger.serializedSize)

        val decoded = DPassenger.parseFrom(writer.toByteArray())
        assertTrue(decoded.hasIndex)
        assertEquals(-3, decoded.index)
        assertTrue(decoded.hasHumanData)
        assertEquals(passenger.humanData, decoded.humanData)
        assertEquals(passenger.serializedSize, decoded.serializedSize)

        decoded.reset()
        assertFalse(decoded.hasIndex)
        assertFalse(decoded.hasHumanData)
        assertEquals(-3, decoded.index)
        assertEquals(passenger.humanData, decoded.humanData)
        assertEquals(0, decoded.serializedSize)
    }

    @Test
    fun sceneVehicleRoundTripsRepeatedNestedPassengersAndScalars() {
        val first = DPassenger().apply {
            setIndex(1)
            setHumanData(ProtoByteString.copyFrom(byteArrayOf(1, 2)))
        }
        val second = DPassenger().apply { setIndex(2) }
        val message = DSceneVehicle().apply {
            setType(4)
            addPassenger(first)
            addPassenger(second)
            setReborn(true)
        }

        val writer = ProtoWireRuntime.Writer()
        message.writeTo(writer)
        assertEquals(writer.position, message.serializedSize)

        val decoded = DSceneVehicle.parseFrom(writer.toByteArray())
        assertTrue(decoded.hasType)
        assertEquals(4, decoded.type)
        assertTrue(decoded.hasReborn)
        assertTrue(decoded.reborn)
        assertEquals(2, decoded.passengers?.size)
        assertEquals(1, decoded.passengers?.get(0)?.index)
        assertEquals(ProtoByteString.copyFrom(byteArrayOf(1, 2)), decoded.passengers?.get(0)?.humanData)
        assertEquals(2, decoded.passengers?.get(1)?.index)
        assertFalse(decoded.passengers?.get(1)?.hasHumanData ?: true)
        assertEquals(message.serializedSize, decoded.serializedSize)
    }

    @Test
    fun sceneVehicleDefaultsAndResetMatchCSharpBackingValues() {
        val message = DSceneVehicle()
        assertEquals(1, message.type) // EVehicleType.Normal
        assertFalse(message.hasType)
        assertFalse(message.hasReborn)
        assertNull(message.passengers)

        message.setType(3)
        message.setReborn(true)
        message.addPassenger(DPassenger().apply { setIndex(8) })
        message.reset()

        assertFalse(message.hasType)
        assertFalse(message.hasReborn)
        assertEquals(3, message.type)
        assertTrue(message.reborn)
        assertNull(message.passengers)
        assertEquals(0, message.serializedSize)
    }

    @Test
    fun emptyPassengerMessageIsPreservedAsARepeatedEntry() {
        val writer = ProtoWireRuntime.Writer()
        writer.messageHeader(2, 0)
        val decoded = DSceneVehicle.parseFrom(writer.toByteArray())
        assertEquals(1, decoded.passengers?.size)
        assertEquals(0, decoded.passengers?.single()?.serializedSize)
        assertEquals(writer.position, decoded.serializedSize)
    }

    @Test
    fun passengerUnknownTagUsesSourceSwitchBehavior() {
        val decoded = DPassenger.parseFrom(byteArrayOf(0x60, 0x00))
        assertFalse(decoded.hasIndex)
        assertFalse(decoded.hasHumanData)
        assertEquals(0, decoded.serializedSize)
    }
}
