package com.archimede.vehicle.ipc

import android.os.Bundle

internal val DOOR_IDS = listOf("FRONT_LEFT", "FRONT_RIGHT", "REAR_LEFT", "REAR_RIGHT", "HATCH", "HOOD")
internal const val DOOR_WIRE_VERSION = 2
internal const val IPC_MAX_AGE = 3500L
internal data class DoorWireFrame(
    val version: Int, val sessionId: String, val sequence: Long,
    val sourceConnection: String, val cadence: String, val continuity: String,
    val doorIds: List<String>, val support: List<String>, val lastState: List<String>,
    val source: List<String>, val observedElapsedMs: List<Long>
) {
    fun valid(now: Long): Boolean {
        if (version != DOOR_WIRE_VERSION || now <= 0 || sequence < 0 ||
            sourceConnection !in setOf("DISABLED","UNVERIFIED","CONNECTED","DISCONNECTED") ||
            cadence !in setOf("UNKNOWN","PERIODIC","EVENT_ON_CHANGE") ||
            continuity !in setOf("UNVERIFIED","VERIFIED") ||
            doorIds != DOOR_IDS || listOf(support,lastState,source,observedElapsedMs).any { it.size != 6 }) return false
        if (sourceConnection == "CONNECTED") {
            if (sessionId.isBlank() || sessionId.length > 128) return false
        } else if (sessionId.isNotEmpty() || sequence != 0L || cadence != "UNKNOWN" ||
            continuity != "UNVERIFIED" || support.any { it != "UNKNOWN" } ||
            lastState.any { it != "UNKNOWN" }) return false
        return DOOR_IDS.indices.all { i ->
            support[i] in setOf("UNKNOWN","SUPPORTED","UNSUPPORTED") &&
                when (lastState[i]) {
                    "UNKNOWN" -> source[i] == "NONE" && observedElapsedMs[i] == 0L
                    "OPEN","CLOSED" -> support[i] == "SUPPORTED" &&
                        source[i] in setOf("NWD_G5_OEM","EXTERNAL_ADAPTER") &&
                        observedElapsedMs[i] > 0 && observedElapsedMs[i] <= now
                    else -> false
                }
        }
    }
}
private val keys = setOf("version","sessionId","sequence","sourceConnection","cadence","continuity",
    "doorIds","support","lastState","source","observedElapsedMs")
internal fun DoorWireFrame.toBundle(): Bundle = Bundle().apply {
    putInt("version",version); putString("sessionId",sessionId); putLong("sequence",sequence)
    putString("sourceConnection",sourceConnection); putString("cadence",cadence); putString("continuity",continuity)
    putStringArray("doorIds",doorIds.toTypedArray()); putStringArray("support",support.toTypedArray())
    putStringArray("lastState",lastState.toTypedArray()); putStringArray("source",source.toTypedArray())
    putLongArray("observedElapsedMs",observedElapsedMs.toLongArray())
}
@Suppress("DEPRECATION")
internal fun decodeDoorBundle(bundle: Bundle, now: Long): DoorWireFrame? = runCatching {
    if (bundle.keySet() != keys) return@runCatching null
    fun strings(key: String): List<String> {
        val a = bundle.get(key) as? Array<*> ?: error("wrong type")
        return a.map { it as? String ?: error("wrong type") }
    }
    DoorWireFrame(bundle.get("version") as Int, bundle.get("sessionId") as String,
        bundle.get("sequence") as Long, bundle.get("sourceConnection") as String,
        bundle.get("cadence") as String, bundle.get("continuity") as String,
        strings("doorIds"),strings("support"),strings("lastState"),strings("source"),
        (bundle.get("observedElapsedMs") as LongArray).toList()).takeIf { it.valid(now) }
}.getOrNull()
