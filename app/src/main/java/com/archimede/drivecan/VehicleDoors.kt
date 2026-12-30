package com.archimede.drivecan

/** Archimede data contract v1. The raw Ford Raise frame is NOT this protocol. */
internal enum class VehicleDoor(val label: String, val normalizedBit: Int) {
    FRONT_LEFT("Porta ant. sx", 7), FRONT_RIGHT("Porta ant. dx", 6),
    REAR_LEFT("Porta post. sx", 5), REAR_RIGHT("Porta post. dx", 4),
    HATCH("Portellone", 3), HOOD("Cofano", 2)
}
internal enum class DoorState { UNKNOWN, OPEN, CLOSED }
internal enum class DoorSupport { UNKNOWN, SUPPORTED, UNSUPPORTED }
internal enum class DoorSource { NONE, NWD_G5_OEM, EXTERNAL_ADAPTER }
internal enum class DoorAvailability { DISABLED, AWAITING_SAMPLE, AVAILABLE, STALE, DISCONNECTED, UNVERIFIED }
internal const val DOOR_CONTRACT_VERSION = 1
internal const val DOOR_MAX_AGE_MS = 3500L

internal data class DoorObservation(
    val support: DoorSupport = DoorSupport.UNKNOWN,
    val state: DoorState = DoorState.UNKNOWN,
    val observedElapsedMs: Long = 0,
    val source: DoorSource = DoorSource.NONE
) {
    fun stateAt(now: Long): DoorState =
        if (support == DoorSupport.SUPPORTED && source != DoorSource.NONE &&
            observedElapsedMs > 0 && now >= observedElapsedMs &&
            now - observedElapsedMs <= DOOR_MAX_AGE_MS) state else DoorState.UNKNOWN
}

internal data class VehicleDoorSnapshot(
    val version: Int = DOOR_CONTRACT_VERSION,
    val sessionId: String? = null,
    val sequence: Long = 0,
    val availability: DoorAvailability,
    val observations: Map<VehicleDoor, DoorObservation> =
        VehicleDoor.entries.associateWith { DoorObservation() }
) {
    fun stateAt(door: VehicleDoor, now: Long) =
        observations[door]?.stateAt(now) ?: DoorState.UNKNOWN
}

/** Independent, read-only provider boundary. No transport-specific detail in consumers. */
internal interface VehicleDoorProvider {
    val source: DoorSource
    fun snapshot(nowElapsedMs: Long): VehicleDoorSnapshot
    fun disconnect()
}

/** Deliberately non-activatable until an authorized OEM SDK/transport is validated.
 * No bind, SDK initialization, credentials, transaction IDs or CAN writes.
 */
internal class NwdG5DoorProvider : VehicleDoorProvider {
    override val source = DoorSource.NWD_G5_OEM
    override fun snapshot(nowElapsedMs: Long) =
        VehicleDoorSnapshot(availability = DoorAvailability.DISABLED)
    override fun disconnect() = Unit
}

/** The existing OBD Mode 01 transport remains independent; it has no verified door PIDs. */
internal class ExternalObdDoorProvider : VehicleDoorProvider {
    override val source = DoorSource.EXTERNAL_ADAPTER
    override fun snapshot(nowElapsedMs: Long) =
        VehicleDoorSnapshot(availability = DoorAvailability.UNVERIFIED)
    override fun disconnect() = Unit
}

/**
 * Full-frame verification must come from an authorized, version-specific transport.
 * There is intentionally no production implementation until length/checksum/trailer are
 * confirmed. Unit tests use a synthetic envelope; it is NOT an OEM framing assertion.
 */
internal fun interface DoorFrameVerifier {
    fun acceptsCompleteFrame(frame: ByteArray): Boolean
}

internal class NormalizedDoorBits private constructor(private val status: Int) {
    fun stateFor(door: VehicleDoor): DoorState =
        if (status and (1 shl door.normalizedBit) != 0) DoorState.OPEN else DoorState.CLOSED

    companion object {
        // Defensive bound, not a claimed OEM frame size. Type at index 2 is provisional.
        private const val MAX_FRAME_BYTES = 64
        fun parse(frame: ByteArray, verifier: DoorFrameVerifier): NormalizedDoorBits? {
            if (frame.size !in 4..MAX_FRAME_BYTES) return null
            val copy = frame.copyOf()
            if ((copy[0].toInt() and 0xff) != 0x6e ||
                (copy[2].toInt() and 0xff) != 0x03) return null
            val valid = try { verifier.acceptsCompleteFrame(copy.copyOf()) } catch (_: Exception) { false }
            if (!valid) return null
            return NormalizedDoorBits(copy[3].toInt() and 0xff)
        }
    }
}

/**
 * Volatile session normalizer for a FUTURE authenticated transport. A session is not
 * authentication; creation/ingress are internal and have no production caller at present.
 * Supported elements require independent vehicle evidence. A valid frame alone does not
 * establish that a reset/initial snapshot describes physical door positions.
 */
internal class DoorSession(
    private val source: DoorSource,
    private val sessionId: String,
    verifiedSupport: Map<VehicleDoor, DoorSupport>
) {
    private val support = VehicleDoor.entries.associateWith {
        verifiedSupport[it] ?: DoorSupport.UNKNOWN
    }
    private var sequence = 0L
    private var lastObserved = 0L
    private var observations = unknownObservations()
    private var availability = DoorAvailability.AWAITING_SAMPLE

    init {
        require(source != DoorSource.NONE && sessionId.isNotBlank())
    }

    private fun unknownObservations() = VehicleDoor.entries.associateWith {
        DoorObservation(support = support[it] ?: DoorSupport.UNKNOWN)
    }

    /**
     * confirmedVehicleEvent must be independently established by the validated transport,
     * not inferred from nonzero bits, callback delivery or successful parsing.
     * Unverified/reset events invalidate earlier data including all-zero.
     */
    @Synchronized fun accept(
        bits: NormalizedDoorBits,
        observedElapsedMs: Long,
        nowElapsedMs: Long,
        confirmedVehicleEvent: Boolean
    ): Boolean {
        if (availability == DoorAvailability.DISCONNECTED) return false
        if (!confirmedVehicleEvent) {
            invalidate(nowElapsedMs)
            return false
        }
        if (observedElapsedMs <= lastObserved || observedElapsedMs <= 0 ||
            nowElapsedMs < observedElapsedMs ||
            nowElapsedMs - observedElapsedMs > DOOR_MAX_AGE_MS) return false
        if (sequence == Long.MAX_VALUE) { disconnect(); return false }
        lastObserved = observedElapsedMs
        sequence++
        observations = VehicleDoor.entries.associateWith { door ->
            val capability = support.getValue(door)
            if (capability == DoorSupport.SUPPORTED)
                DoorObservation(capability, bits.stateFor(door), observedElapsedMs, source)
            else DoorObservation(capability)
        }
        availability = if (observations.values.any { it.state != DoorState.UNKNOWN })
            DoorAvailability.AVAILABLE else DoorAvailability.AWAITING_SAMPLE
        return true
    }

    @Synchronized fun invalidate(nowElapsedMs: Long) {
        if (availability == DoorAvailability.DISCONNECTED) return
        if (sequence == Long.MAX_VALUE) { disconnect(); return }
        sequence++
        observations = unknownObservations()
        availability = DoorAvailability.AWAITING_SAMPLE
        // Advance the watermark: delayed callbacks cannot resurrect a pre-reset sample.
        lastObserved = maxOf(lastObserved, nowElapsedMs)
    }

    @Synchronized fun disconnect() {
        observations = VehicleDoor.entries.associateWith { DoorObservation() }
        availability = DoorAvailability.DISCONNECTED
    }

    @Synchronized fun snapshot(nowElapsedMs: Long): VehicleDoorSnapshot {
        val current = observations.mapValues { (_, observation) ->
            observation.copy(state = observation.stateAt(nowElapsedMs))
        }
        val state = if (availability == DoorAvailability.AVAILABLE &&
            current.values.none { it.state != DoorState.UNKNOWN }) DoorAvailability.STALE
            else availability
        return VehicleDoorSnapshot(sessionId = if (state == DoorAvailability.DISCONNECTED) null else sessionId,
            sequence = sequence, availability = state, observations = current)
    }
}
