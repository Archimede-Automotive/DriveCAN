package com.archimede.drivecan

import org.junit.Assert.*
import org.junit.Test

class DiagnosticPreparationTest {
    @Test fun genericPhoneNeverSelectableEvenWithSpp() {
        assertEquals(AdapterKind.GENERIC,classifyAdapter(true,true,true))
        assertFalse(classifyAdapter(true,true,false).selectable)
        assertEquals(AdapterKind.SPP_CANDIDATE,classifyAdapter(false,true,false))
        assertEquals(AdapterKind.UNCLASSIFIED,classifyAdapter(false,false,false))
        assertEquals(AdapterKind.VERIFIED,classifyAdapter(false,true,true))
    }
    @Test fun identityRequiresCompleteRecognizableReply() {
        assertTrue(isElmStyleIdentity("ATI\rELM327 v2.3\r>"))
        assertTrue(isElmStyleIdentity("STN1170 v4.0\r>"))
        assertFalse(isElmStyleIdentity("OK>"))
        assertFalse(isElmStyleIdentity("ELM327 v2.3"))
        assertFalse(isElmStyleIdentity("ERROR\rELM327 v2.3>"))
    }
    @Test fun candidateNeverBecomesRealDoorState() {
        assertEquals(PassiveDoorShape.MALFORMED, screenPassiveDoorFrame(null))
        assertEquals(PassiveDoorShape.MALFORMED, screenPassiveDoorFrame(byteArrayOf(0x6e,3,0)))
        assertEquals(PassiveDoorShape.MALFORMED, screenPassiveDoorFrame(ByteArray(65)))
        assertEquals(PassiveDoorShape.OTHER_TYPE, screenPassiveDoorFrame(byteArrayOf(0x6e,0,3,0)))
        val candidate = screenPassiveDoorFrame(byteArrayOf(0x6e,3,0,0))
        assertEquals(PassiveDoorShape.DOOR_CANDIDATE,candidate)
        val stats = PassiveDoorStats().observe(candidate,100,true)
        assertEquals(1L,stats.candidates)
        assertEquals(100L,stats.lastCandidateArrivalMs ?: -1L)
        val snapshot = NwdG5DoorProvider().snapshot(101)
        assertEquals(DoorConnection.DISABLED,snapshot.connection)
        assertTrue(VehicleDoor.entries.all { snapshot.stateAt(it,101)==DoorState.UNKNOWN })
    }
    @Test fun ipcCountersDoNotRenewObservationOrAcceptRejectedRead() {
        val c = DoorIpcReadCounter()
        c.denied(); c.incompatible()
        assertNull(c.snapshot().lastAcceptedElapsedMs)
        c.accepted(100); c.denied()
        assertEquals(1L,c.snapshot().accepted)
        assertEquals(100L,c.snapshot().lastAcceptedElapsedMs ?: -1L)
        assertEquals(2L,c.snapshot().denied)
        assertEquals(1L,c.snapshot().incompatible)
        assertFalse(isDoorIpcLive(c.snapshot().lastAcceptedElapsedMs,3601))
    }
    @Test fun endpointRequiresExplicitActionAndKey() {
        assertFalse(validPassiveEndpoint("",""))
        assertFalse(validPassiveEndpoint("com.example.FIXTURE",""))
        assertTrue(validPassiveEndpoint("com.example.FIXTURE","fixture_bytes"))
        assertFalse(validPassiveEndpoint("com.example.FIXTURE\n","bytes"))
    }
}
