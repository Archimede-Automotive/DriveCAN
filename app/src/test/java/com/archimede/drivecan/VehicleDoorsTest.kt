package com.archimede.drivecan

import org.junit.Assert.*
import org.junit.Test

class VehicleDoorsTest {
    // Synthetic format ONLY: [6E, payload length 1, 03, status].
    // Neither length byte nor absence of checksum is asserted for real NWD frames.
    private val fixtureVerifier = DoorFrameVerifier { it.size == 4 && it[1] == 1.toByte() }
    private fun fixture(status: Int) = byteArrayOf(0x6e, 1, 3, status.toByte())
    private fun bits(status: Int) = requireNotNull(NormalizedDoorBits.parse(fixture(status), fixtureVerifier))
    private fun session(supported: Set<VehicleDoor> = VehicleDoor.entries.toSet(), id: String = "fixture-session") =
        DoorSession(DoorSource.NWD_G5_OEM, id, supported.associateWith { DoorSupport.SUPPORTED })

    @Test fun allSixPositionsAndMultipleBitsUseNormalizedNotRawFordMapping() {
        val expected = listOf(VehicleDoor.FRONT_LEFT, VehicleDoor.FRONT_RIGHT, VehicleDoor.REAR_LEFT,
            VehicleDoor.REAR_RIGHT, VehicleDoor.HATCH, VehicleDoor.HOOD)
        expected.forEachIndexed { index, door ->
            val decoded = bits(1 shl (7 - index))
            assertEquals(DoorState.OPEN, decoded.stateFor(door))
            expected.filter { it != door }.forEach { assertEquals(DoorState.CLOSED, decoded.stateFor(it)) }
        }
        val multiple = bits(0x98)
        assertEquals(DoorState.OPEN, multiple.stateFor(VehicleDoor.FRONT_LEFT))
        assertEquals(DoorState.OPEN, multiple.stateFor(VehicleDoor.REAR_RIGHT))
        assertEquals(DoorState.OPEN, multiple.stateFor(VehicleDoor.HATCH))
        assertEquals(DoorState.CLOSED, multiple.stateFor(VehicleDoor.FRONT_RIGHT))
    }

    @Test fun malformedTruncatedWrongTypeWrongHeaderLengthAndVerifierRefusal() {
        listOf(byteArrayOf(), byteArrayOf(0x6e, 1, 3), byteArrayOf(0x6d, 1, 3, 0),
            byteArrayOf(0x6e, 1, 4, 0), byteArrayOf(0x6e, 2, 3, 0),
            byteArrayOf(0x6e, 1, 3, 0, 0), ByteArray(65)).forEach {
            assertNull(NormalizedDoorBits.parse(it, fixtureVerifier))
        }
        assertNull(NormalizedDoorBits.parse(fixture(0x80), DoorFrameVerifier { false }))
        assertNull(NormalizedDoorBits.parse(fixture(0x80), DoorFrameVerifier { throw IllegalArgumentException() }))
    }

    @Test fun disabledOemAndExternalDoorProvidersNeverInventData() {
        listOf(NwdG5DoorProvider(), ExternalObdDoorProvider()).forEach {
            val snapshot = it.snapshot(1000)
            assertNull(snapshot.sessionId)
            assertTrue(snapshot.observations.values.all { o -> o.state == DoorState.UNKNOWN &&
                o.support == DoorSupport.UNKNOWN && o.source == DoorSource.NONE })
        }
        assertEquals(DoorAvailability.DISABLED, NwdG5DoorProvider().snapshot(1000).availability)
    }

    @Test fun initialAndResetZeroAreUnknownButIndependentlyConfirmedCloseIsAllowed() {
        val s = session()
        assertTrue(s.snapshot(100).observations.values.all { it.state == DoorState.UNKNOWN })
        assertFalse(s.accept(bits(0), 100, 100, false))
        assertFalse(s.accept(bits(0x80), 101, 101, false))
        assertTrue(s.snapshot(101).observations.values.all { it.state == DoorState.UNKNOWN })
        assertTrue(s.accept(bits(0x80), 102, 102, true))
        assertEquals(DoorState.OPEN, s.snapshot(102).stateAt(VehicleDoor.FRONT_LEFT, 102))
        assertFalse(s.accept(bits(0), 103, 103, false))
        assertTrue(s.snapshot(103).observations.values.all { it.state == DoorState.UNKNOWN })
        assertTrue(s.accept(bits(0), 104, 104, true))
        assertTrue(s.snapshot(104).observations.values.all { it.state == DoorState.CLOSED })
    }

    @Test fun unverifiedHoodAndOtherCapabilitiesStayUnknownEvenWhenBitSet() {
        val s = session(setOf(VehicleDoor.HATCH))
        assertTrue(s.accept(bits(0xfc), 1000, 1000, true))
        val snapshot = s.snapshot(1000)
        assertEquals(DoorState.OPEN, snapshot.stateAt(VehicleDoor.HATCH, 1000))
        assertEquals(DoorSource.NWD_G5_OEM, snapshot.observations.getValue(VehicleDoor.HATCH).source)
        assertEquals(DoorSupport.UNKNOWN, snapshot.observations.getValue(VehicleDoor.HOOD).support)
        assertEquals(DoorState.UNKNOWN, snapshot.stateAt(VehicleDoor.HOOD, 1000))
        assertEquals(DoorState.UNKNOWN, snapshot.stateAt(VehicleDoor.FRONT_LEFT, 1000))
    }

    @Test fun explicitUnsupportedIsNotClosed() {
        val s = DoorSession(DoorSource.NWD_G5_OEM, "fixture", mapOf(VehicleDoor.HOOD to DoorSupport.UNSUPPORTED))
        assertTrue(s.accept(bits(4), 100, 100, true))
        val hood = s.snapshot(100).observations.getValue(VehicleDoor.HOOD)
        assertEquals(DoorSupport.UNSUPPORTED, hood.support)
        assertEquals(DoorState.UNKNOWN, hood.state)
    }

    @Test fun monotonicExpiryRejectsFutureOldAndDuplicateWithoutRefreshing() {
        val s = session()
        assertTrue(s.accept(bits(128), 1000, 1000, true))
        val sequence = s.snapshot(1000).sequence
        assertFalse(s.accept(bits(0), 1000, 1001, true))
        assertFalse(s.accept(bits(0), 999, 1001, true))
        assertFalse(s.accept(bits(0), 1002, 1001, true))
        assertFalse(s.accept(bits(0), 1001, 5000, true))
        assertEquals(sequence, s.snapshot(1001).sequence)
        assertEquals(DoorState.OPEN, s.snapshot(4500).stateAt(VehicleDoor.FRONT_LEFT, 4500))
        assertEquals(DoorAvailability.STALE, s.snapshot(4501).availability)
        assertEquals(DoorState.UNKNOWN, s.snapshot(4501).stateAt(VehicleDoor.FRONT_LEFT, 4501))
        assertEquals(1000L, s.snapshot(4501).observations.getValue(VehicleDoor.FRONT_LEFT).observedElapsedMs)
        assertEquals(DoorState.UNKNOWN, s.snapshot(999).stateAt(VehicleDoor.FRONT_LEFT, 999))
    }

    @Test fun disconnectAndNewSessionFailClosed() {
        val s = session()
        s.accept(bits(128), 100, 100, true)
        s.invalidate(101)
        assertFalse(s.accept(bits(128), 101, 101, true))
        assertEquals(DoorState.UNKNOWN, s.snapshot(101).stateAt(VehicleDoor.FRONT_LEFT, 101))
        s.disconnect()
        assertFalse(s.accept(bits(128), 102, 102, true))
        assertEquals(DoorAvailability.DISCONNECTED, s.snapshot(102).availability)
        assertNull(s.snapshot(102).sessionId)
        val next = session(id = "new-fixture")
        assertEquals("new-fixture", next.snapshot(103).sessionId)
        assertEquals(DoorState.UNKNOWN, next.snapshot(103).stateAt(VehicleDoor.FRONT_LEFT, 103))
    }
}
