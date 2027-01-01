package com.archimede.drivecan

/** Manifest visibility/permissions are necessary evidence, never proof of SDK authorization. */
internal enum class SdkManifestAccess {
    NOT_CHECKED, UNAVAILABLE, DISABLED, NOT_EXPORTED, PERMISSION_DENIED, PERMISSION_GRANTED, NO_PERMISSION
}
internal data class SdkAccessReport(
    val status: SdkManifestAccess = SdkManifestAccess.NOT_CHECKED,
    val permission: String? = null
) {
    val manifestAllowsAttempt: Boolean get() =
        status == SdkManifestAccess.PERMISSION_GRANTED || status == SdkManifestAccess.NO_PERMISSION
}
internal fun sdkAccessReport(available: Boolean, enabled: Boolean, exported: Boolean,
                             permission: String?, permissionGranted: Boolean): SdkAccessReport {
    if (!available) return SdkAccessReport(SdkManifestAccess.UNAVAILABLE)
    if (!enabled) return SdkAccessReport(SdkManifestAccess.DISABLED, permission)
    if (!exported) return SdkAccessReport(SdkManifestAccess.NOT_EXPORTED, permission)
    if (permission.isNullOrBlank()) return SdkAccessReport(SdkManifestAccess.NO_PERMISSION)
    return SdkAccessReport(if (permissionGranted) SdkManifestAccess.PERMISSION_GRANTED
        else SdkManifestAccess.PERMISSION_DENIED, permission)
}

/** A local counter window only, isolated from vehicle state and the IPC v2 producer.
 * A fresh token is required for every session; late/cross-session callbacks are dropped.
 * This class does not know Binder transaction IDs, credentials or OEM AIDL definitions.
 */
internal class SdkDoorCallbackWindow {
    private var token: Any? = null
    private var openedAt = 0L
    private var deadline = 0L
    private var stats = PassiveDoorStats()

    @Synchronized fun begin(now: Long): Any {
        require(now >= 0L && now <= Long.MAX_VALUE - DOOR_PROBE_DURATION_MS && token == null)
        val session = Any()
        token = session
        openedAt = now
        deadline = now + DOOR_PROBE_DURATION_MS
        stats = PassiveDoorStats()
        return session
    }
    @Synchronized fun onDistributeCanData(session: Any, frame: ByteArray?, now: Long) {
        if (token !== session || now < openedAt || now >= deadline) return
        stats = stats.observe(screenPassiveDoorFrame(frame), now, false)
    }
    @Synchronized fun end(session: Any) {
        if (token === session) token = null
    }
    @Synchronized fun snapshot(): PassiveDoorStats = stats
}
