package com.archimede.drivecan

internal data class DoorIpcReadStats(val accepted: Long = 0, val denied: Long = 0,
    val incompatible: Long = 0, val lastAcceptedElapsedMs: Long? = null)

/** In-memory counters only, independent of provider observations. Never logs caller or payload. */
internal class DoorIpcReadCounter {
    private var stats = DoorIpcReadStats()
    private fun next(value: Long) = if (value == Long.MAX_VALUE) value else value + 1
    @Synchronized fun accepted(now: Long) {
        if (now <= 0) return
        stats = stats.copy(accepted = next(stats.accepted),
            lastAcceptedElapsedMs = maxOf(now, stats.lastAcceptedElapsedMs ?: 0))
    }
    @Synchronized fun denied() { stats = stats.copy(denied = next(stats.denied)) }
    @Synchronized fun incompatible() { stats = stats.copy(incompatible = next(stats.incompatible)) }
    @Synchronized fun snapshot() = stats
}
internal object DoorIpcDiagnostics {
    private val counter = DoorIpcReadCounter()
    fun accepted(now: Long) = counter.accepted(now)
    fun denied() = counter.denied()
    fun incompatible() = counter.incompatible()
    fun snapshot() = counter.snapshot()
}
