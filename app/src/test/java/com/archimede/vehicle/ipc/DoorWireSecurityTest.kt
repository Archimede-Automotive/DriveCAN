package com.archimede.vehicle.ipc
import org.junit.Assert.*
import org.junit.Test
class DoorWireSecurityTest {
    @Test fun exactIdentityOnly() {
        assertTrue(matchesPeer(12345,12345,listOf(HOME_PACKAGE),false,HOME_PACKAGE,listOf(HOME_CERT),HOME_CERT))
        assertFalse(matchesPeer(12346,12345,listOf(HOME_PACKAGE),false,HOME_PACKAGE,listOf(HOME_CERT),HOME_CERT))
        assertFalse(matchesPeer(12345,12345,listOf(CAN_PACKAGE),false,HOME_PACKAGE,listOf(HOME_CERT),HOME_CERT))
        assertFalse(matchesPeer(12345,12345,listOf(HOME_PACKAGE,"another"),false,HOME_PACKAGE,listOf(HOME_CERT),HOME_CERT))
        assertFalse(matchesPeer(12345,12345,listOf(HOME_PACKAGE),true,HOME_PACKAGE,listOf(HOME_CERT),HOME_CERT))
        assertFalse(matchesPeer(12345,12345,listOf(HOME_PACKAGE),false,HOME_PACKAGE,listOf(CAN_CERT),HOME_CERT))
        assertFalse(matchesPeer(12345,12345,listOf(HOME_PACKAGE),false,HOME_PACKAGE,listOf(HOME_CERT,CAN_CERT),HOME_CERT))
        assertFalse(matchesPeer(12345,12345,listOf(HOME_PACKAGE),false,HOME_PACKAGE,listOf(""),""))
    }
    private fun disabled() = DoorWireFrame(2,"",0,"DISABLED","UNKNOWN","UNVERIFIED",DOOR_IDS,
        List(6){"UNKNOWN"},List(6){"UNKNOWN"},List(6){"NONE"},List(6){0L})
    @Test fun strictSchemaAndDisabledCannotInventState() {
        val f=disabled()
        assertTrue(f.valid(1000))
        assertFalse(f.copy(version=1).valid(1000))
        assertFalse(f.copy(doorIds=DOOR_IDS.reversed()).valid(1000))
        assertFalse(f.copy(lastState=List(6){"CLOSED"}).valid(1000))
        assertFalse(f.copy(source=List(6){"NWD_G5_OEM"}).valid(1000))
        assertFalse(f.copy(support=List(6){"SUPPORTED"}).valid(1000))
        assertFalse(f.copy(sessionId="s").valid(1000))
        assertFalse(f.copy(sequence=1).valid(1000))
        assertFalse(f.copy(observedElapsedMs=List(5){0L}).valid(1000))
    }
}
