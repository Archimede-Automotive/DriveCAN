package com.archimede.drivecan

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

private val canService = ComponentName("com.nwd.can.setting", "com.nwd.can.service.CanService")

/** Read-only metadata inspection using DriveCAN's own Android identity.
 * An exported service or a granted manifest permission alone never approves its protocol.
 */
internal fun inspectDoorSdkAccess(context: Context): SdkAccessReport = runCatching {
    val pm = context.packageManager
    @Suppress("DEPRECATION")
    val info = pm.getServiceInfo(canService, PackageManager.MATCH_DISABLED_COMPONENTS)
    if (info.packageName != canService.packageName || info.name != canService.className ||
        context.packageName != "com.archimede.drivecan") return@runCatching SdkAccessReport(SdkManifestAccess.UNAVAILABLE)
    fun enabled(setting: Int, declared: Boolean) = when (setting) {
        PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> declared
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
        else -> false
    }
    val appEnabled = enabled(pm.getApplicationEnabledSetting(canService.packageName), info.applicationInfo.enabled)
    val serviceEnabled = enabled(pm.getComponentEnabledSetting(canService), info.enabled)
    val permission = info.permission
    sdkAccessReport(true, appEnabled && serviceEnabled, info.exported, permission,
        permission != null && context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED)
}.getOrElse { SdkAccessReport(SdkManifestAccess.UNAVAILABLE) }

/** Future integration boundary, NOT an OEM interface declaration.
 * An authorized vendor SDK adapter must verify the installed server identity, explicit
 * permission for DriveCAN, complete callback ABI and supported removal method first.
 * subscribe creates only the documented read-only addDoorCallBack subscription; its
 * onDistributeCanData callback must supply the actual received byte array, and close()
 * must remove exactly that registration and unbind (including pending setup).
 * No credential, reflection, raw transact, OEM setting or CAN command belongs here.
 * No adapter is installed in 0.2.9; the runtime gate therefore remains closed.
 */
internal interface AuthorizedDoorSdkBridge {
    fun permitsOwnIdentity(context: Context, manifest: SdkAccessReport): Boolean
    fun subscribe(onDistributeCanData: (ByteArray?) -> Unit, onDisconnected: () -> Unit): AutoCloseable
}

/** Manual diagnostic only. Does not instantiate a VehicleDoorProvider. Main-thread control;
 * incoming callback counts use a synchronized token window and never retain the payload.
 */
internal class DoorSdkDiagnostic(
    private val context: Context,
    private val approvedBridge: AuthorizedDoorSdkBridge? = null
) {
    var access by mutableStateOf(SdkAccessReport())
        private set
    var active by mutableStateOf(false)
        private set
    var message by mutableStateOf("Verifica non avviata")
        private set
    val bridgeAvailable: Boolean get() = approvedBridge != null
    private val handler = Handler(Looper.getMainLooper())
    private val window = SdkDoorCallbackWindow()
    private var session: Any? = null
    private var registration: AutoCloseable? = null
    private var cleanupUnconfirmed = false
    private val timeout = Runnable { stop("Sessione SDK terminata") }
    fun snapshot() = window.snapshot()

    fun start() {
        if (active || cleanupUnconfirmed) return
        access = inspectDoorSdkAccess(context)
        val bridge = approvedBridge
        if (!access.manifestAllowsAttempt) {
            message = "Accesso manifest non disponibile • nessun bind"
            return
        }
        if (bridge == null || !runCatching { bridge.permitsOwnIdentity(context, access) }.getOrDefault(false)) {
            message = "Autorizzazione SDK non convalidata • nessun bind"
            return
        }
        // Reached only by a future, explicitly approved and verified SDK bridge.
        val now = SystemClock.elapsedRealtime()
        val token = window.begin(now)
        session = token
        active = true
        message = "Diagnostica SDK (massimo 90 secondi)"
        if (!handler.postDelayed(timeout, DOOR_PROBE_DURATION_MS)) {
            stop("Timeout non disponibile")
            return
        }
        try {
            registration = bridge.subscribe(
                onDistributeCanData = { bytes -> window.onDistributeCanData(token, bytes, SystemClock.elapsedRealtime()) },
                onDisconnected = {
                    window.end(token) // immediately invalidate even when called on a Binder thread
                    handler.post { if (session === token) stop("SDK disconnesso") }
                }
            )
            if (SystemClock.elapsedRealtime() - now >= DOOR_PROBE_DURATION_MS) stop("Sessione SDK terminata")
        } catch (_: Exception) {
            // Adapter contract requires rollback of a failed/partial subscription before throwing.
            stop("Sottoscrizione SDK non disponibile")
        }
    }

    fun stop(reason: String = "Diagnostica SDK fermata") {
        handler.removeCallbacks(timeout)
        val token = session ?: return
        session = null
        active = false
        window.end(token)
        val old = registration
        registration = null
        if (runCatching { old?.close() }.isFailure) {
            cleanupUnconfirmed = true
            message = "Rimozione SDK non confermata • nessun nuovo tentativo"
        } else message = reason
    }
}
