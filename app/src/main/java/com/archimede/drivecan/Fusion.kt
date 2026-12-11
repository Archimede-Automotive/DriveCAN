package com.archimede.drivecan

object Fusion {
    fun choose(samples: Collection<Measurement>, now: Long, preferCan: Boolean = true): Measurement? =
        samples.filter { it.value?.isFinite() == true && it.quality == Quality.REAL &&
            it.timestampMs != null && now - it.timestampMs in 0..30000 }
            .sortedWith(compareByDescending<Measurement> {
                val can = it.origin == Origin.QS8_DECODER || it.origin == Origin.CAN_PASSIVE
                can == preferCan
            }.thenByDescending { it.timestampMs }).firstOrNull()
}
