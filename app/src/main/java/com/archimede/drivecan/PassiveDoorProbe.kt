package com.archimede.drivecan

/** Structural screening only. No raw bytes or decoded door states leave this layer. */
internal enum class PassiveDoorShape { MALFORMED, OTHER_TYPE, DOOR_CANDIDATE }
internal fun screenPassiveDoorFrame(frame: ByteArray?): PassiveDoorShape {
    if (frame == null || frame.size !in 4..64 || (frame[0].toInt() and 255) != 0x6e)
        return PassiveDoorShape.MALFORMED
    return if ((frame[1].toInt() and 255) == 3) PassiveDoorShape.DOOR_CANDIDATE
        else PassiveDoorShape.OTHER_TYPE
}
internal fun validPassiveEndpoint(action: String, extra: String): Boolean =
    action.length in 8..128 && action.contains('.') && Regex("[A-Za-z0-9_.-]+").matches(action) &&
        extra.length in 1..96 && Regex("[A-Za-z0-9_.-]+").matches(extra)

internal data class PassiveDoorStats(
    val received: Long = 0, val candidates: Long = 0, val malformed: Long = 0,
    val other: Long = 0, val lastCandidateArrivalMs: Long? = null,
    val frameworkSenderAvailable: Boolean = false
) {
    private fun next(value: Long) = if (value == Long.MAX_VALUE) value else value + 1
    fun observe(shape: PassiveDoorShape, arrival: Long, senderAvailable: Boolean): PassiveDoorStats {
        if (arrival <= 0) return this
        val updated = copy(received = next(received))
        return when (shape) {
            PassiveDoorShape.MALFORMED -> updated.copy(malformed = next(malformed))
            PassiveDoorShape.OTHER_TYPE -> updated.copy(other = next(other))
            PassiveDoorShape.DOOR_CANDIDATE -> updated.copy(candidates = next(candidates),
                lastCandidateArrivalMs = arrival, frameworkSenderAvailable = senderAvailable)
        }
    }
}
