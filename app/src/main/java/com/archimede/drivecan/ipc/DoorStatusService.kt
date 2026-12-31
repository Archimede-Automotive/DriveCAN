package com.archimede.drivecan.ipc

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Bundle
import android.os.IBinder
import android.os.SystemClock
import com.archimede.drivecan.*
import com.archimede.vehicle.ipc.*

/** Only Archimede snapshots: no OEM binding, OBD polling, command or network. */
class DoorStatusService : Service() {
    private val source = NwdG5DoorProvider()
    private val endpoint = object : IDoorStatus.Stub() {
        override fun readSnapshot(protocolVersion: Int): Bundle {
            val caller = Binder.getCallingUid()
            // onBind is invoked by system; the actual caller UID must be verified per transaction.
            if (verifiedUid(this@DoorStatusService, HOME_PACKAGE, HOME_CERT, caller) == null) {
                DoorIpcDiagnostics.denied()
                throw SecurityException("Unauthorized door consumer")
            }
            if (protocolVersion != DOOR_WIRE_VERSION) {
                DoorIpcDiagnostics.incompatible()
                throw IllegalArgumentException("Unsupported door protocol")
            }
            val now = SystemClock.elapsedRealtime()
            val snap = source.snapshot(now)
            val observations = VehicleDoor.entries.map { snap.observations.getValue(it) }
            val frame = DoorWireFrame(snap.version,snap.sessionId.orEmpty(),snap.sequence,
                snap.connection.name,snap.cadence.name,snap.continuity.name,VehicleDoor.entries.map { it.name },
                observations.map { it.support.name },observations.map { it.state.name },
                observations.map { it.source.name },observations.map { it.observedElapsedMs })
            check(frame.valid(now)) { "Invalid producer snapshot" }
            val response = frame.toBundle()
            DoorIpcDiagnostics.accepted(SystemClock.elapsedRealtime())
            return response
        }
    }
    override fun onBind(intent: Intent): IBinder = endpoint
    override fun onDestroy() { source.disconnect(); super.onDestroy() }
}
