package com.archimede.drivecan

import org.junit.Assert.*
import org.junit.Test

class DoorSdkProbePolicyTest {
    @Test fun manifestGateDoesNotConflateExportAndAuthorization() {
        val missing = sdkAccessReport(false,false,false,null,false)
        val disabled = sdkAccessReport(true,false,true,null,false)
        val privateService = sdkAccessReport(true,true,false,null,false)
        val denied = sdkAccessReport(true,true,true,"fixture.permission.READ",false)
        val granted = sdkAccessReport(true,true,true,"fixture.permission.READ",true)
        val exported = sdkAccessReport(true,true,true,null,false)
        assertEquals(SdkManifestAccess.UNAVAILABLE, missing.status)
        assertEquals(SdkManifestAccess.DISABLED, disabled.status)
        assertEquals(SdkManifestAccess.NOT_EXPORTED, privateService.status)
        assertEquals(SdkManifestAccess.PERMISSION_DENIED, denied.status)
        assertEquals(SdkManifestAccess.PERMISSION_GRANTED, granted.status)
        assertEquals(SdkManifestAccess.NO_PERMISSION, exported.status)
        assertTrue(listOf(missing,disabled,privateService,denied).none { it.manifestAllowsAttempt })
        assertTrue(granted.manifestAllowsAttempt)
        assertTrue(exported.manifestAllowsAttempt)
        // These are manifest-only facts; neither type represents verified SDK authority.
    }

    @Test fun callbackWindowCountsShapesAndStopsAtExactDeadline() {
        val w = SdkDoorCallbackWindow()
        val token = w.begin(100L)
        w.onDistributeCanData(token, byteArrayOf(0x2e,3,0), 99L)
        w.onDistributeCanData(token, null, 100L)
        w.onDistributeCanData(token, byteArrayOf(0x2e,3,0), 90_099L)
        w.onDistributeCanData(token, byteArrayOf(0x2e,3,1), 90_100L)
        assertEquals(2L,w.snapshot().received)
        assertEquals(1L,w.snapshot().valid)
        assertEquals(1L,w.snapshot().discarded)
        assertEquals(1L,w.snapshot().compact)
        w.end(token)
        w.onDistributeCanData(token, byteArrayOf(0x2e,3,1), 90_101L)
        assertEquals(2L,w.snapshot().received)
        val next = w.begin(90_200L)
        w.onDistributeCanData(token, byteArrayOf(0x2e,3,1), 90_201L)
        assertEquals(0L,w.snapshot().received)
        w.end(token) // delayed old disconnect must not invalidate the current window
        w.onDistributeCanData(next, byteArrayOf(0x6e,3,0,0), 90_202L)
        assertEquals(1L,w.snapshot().normalized)
        w.end(next)
        w.onDistributeCanData(next, byteArrayOf(0x2e,3,1), 90_203L)
        assertEquals(1L,w.snapshot().received)
        val provider = NwdG5DoorProvider().snapshot(90_204L)
        assertEquals(DoorConnection.DISABLED,provider.connection)
        assertTrue(VehicleDoor.entries.all { provider.stateAt(it,90_204L)==DoorState.UNKNOWN })
    }
}
