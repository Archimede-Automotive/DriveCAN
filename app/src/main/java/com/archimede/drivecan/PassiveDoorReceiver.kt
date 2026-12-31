package com.archimede.drivecan

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** A short foreground-only diagnostic listener. Never calls OEM SDK, writes Settings,
 * sends broadcasts, starts services or passes a candidate to DoorSession/IPC.
 * Android 13 lacks getSentFromUid/getSentFromPackage: no authenticated provenance.
 */
internal class PassiveDoorReceiver(private val context: Context) {
    var active by mutableStateOf(false)
        private set
    var stats by mutableStateOf(PassiveDoorStats())
        private set
    var message by mutableStateOf("Non avviato")
        private set
    private var receiver: BroadcastReceiver? = null
    private val handler = Handler(Looper.getMainLooper())
    private val timeout = Runnable { stop("Sessione diagnostica terminata") }

    @Suppress("DEPRECATION")
    fun start(action: String, extra: String) {
        if (active || !validPassiveEndpoint(action, extra)) return
        stats = PassiveDoorStats()
        val end = SystemClock.elapsedRealtime() + 90_000L
        val candidate = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val now = SystemClock.elapsedRealtime()
                if (!active || receiver !== this || now >= end ||
                    intent.action != action || isInitialStickyBroadcast) return
                val bytes = runCatching { intent.getByteArrayExtra(extra) }.getOrNull()
                val senderAvailable = if (Build.VERSION.SDK_INT >= 34)
                    runCatching { sentFromUid >= 0 && !sentFromPackage.isNullOrBlank() }.getOrDefault(false)
                else false
                stats = stats.observe(screenPassiveDoorFrame(bytes), now, senderAvailable)
            }
        }
        try {
            // EXPORTED is needed for an external OEM candidate, not an authentication grant.
            // No required permission is assumed without documented evidence.
            ContextCompat.registerReceiver(context, candidate, IntentFilter(action), ContextCompat.RECEIVER_EXPORTED)
            receiver = candidate
            active = true
            message = "Ascolto diagnostico (massimo 90 secondi)"
            handler.postDelayed(timeout, 90_000L)
        } catch (_: Exception) {
            receiver = null
            active = false
            message = "Registrazione non disponibile"
        }
    }
    fun stop(reason: String = "Ricezione fermata") {
        handler.removeCallbacks(timeout)
        val old = receiver ?: return
        active = false
        receiver = null
        runCatching { context.unregisterReceiver(old) }
        message = reason
    }
}
