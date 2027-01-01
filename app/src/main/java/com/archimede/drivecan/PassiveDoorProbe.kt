package com.archimede.drivecan

internal const val DOOR_PROBE_DURATION_MS = 90_000L

/** Structural screening only. No raw bytes or decoded door states leave this layer.
 * COMPACT: static OEM parser evidence, not proof of actual IPC transport.
 * NORMALIZED: previous defensive candidate, not confirmed complete framing.
 */
internal enum class PassiveDoorShape { MALFORMED, OTHER_TYPE, IGNORED, COMPACT_2E, NORMALIZED_6E }
internal fun screenPassiveDoorFrame(frame: ByteArray?): PassiveDoorShape {
    if (frame == null || frame.size !in 3..64) return PassiveDoorShape.MALFORMED
    val header = frame[0].toInt() and 0xff
    val type = frame[1].toInt() and 0xff
    val shape = when (header) {
        0x2e -> if (frame.size == 3) PassiveDoorShape.COMPACT_2E else PassiveDoorShape.MALFORMED
        0x6e -> if (frame.size in 4..64) PassiveDoorShape.NORMALIZED_6E else PassiveDoorShape.MALFORMED
        else -> PassiveDoorShape.MALFORMED
    }
    return if (shape == PassiveDoorShape.MALFORMED) shape
        else if (type != 0x03) PassiveDoorShape.OTHER_TYPE else shape
}
internal fun validPassiveEndpoint(action: String, extra: String): Boolean =
    action.length in 8..128 && action.contains('.') && Regex("[A-Za-z0-9_.-]+").matches(action) &&
        extra.length in 1..96 && Regex("[A-Za-z0-9_.-]+").matches(extra)

internal data class PassiveDoorStats(
    val received: Long = 0, val valid: Long = 0, val discarded: Long = 0,
    val compact: Long = 0, val normalized: Long = 0,
    val malformed: Long = 0, val other: Long = 0, val ignored: Long = 0,
    val lastCandidateArrivalMs: Long? = null,
    val frameworkSenderAvailable: Boolean = false
) {
    private fun next(value: Long) = if (value == Long.MAX_VALUE) value else value + 1
    fun observe(shape: PassiveDoorShape, arrival: Long, senderAvailable: Boolean): PassiveDoorStats {
        if (arrival < 0) return this
        // Every callback during the window is counted, even a missing or rejected payload.
        val updated = copy(received = next(received))
        return when (shape) {
            PassiveDoorShape.MALFORMED -> updated.copy(discarded = next(discarded), malformed = next(malformed))
            PassiveDoorShape.OTHER_TYPE -> updated.copy(discarded = next(discarded), other = next(other))
            PassiveDoorShape.IGNORED -> updated.copy(discarded = next(discarded), ignored = next(ignored))
            PassiveDoorShape.COMPACT_2E, PassiveDoorShape.NORMALIZED_6E -> updated.copy(
                valid = next(valid),
                compact = if (shape == PassiveDoorShape.COMPACT_2E) next(compact) else compact,
                normalized = if (shape == PassiveDoorShape.NORMALIZED_6E) next(normalized) else normalized,
                lastCandidateArrivalMs = maxOf(arrival, lastCandidateArrivalMs ?: 0L),
                frameworkSenderAvailable = senderAvailable)
        }
    }
}
