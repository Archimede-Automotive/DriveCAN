package com.archimede.drivecan.probe.nwd

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import com.nwd.can.sdk.outer.adil.ICanRemote4OuterFeature
import com.nwd.can.sdk.outer.adil.ICanRemoteModelCallback
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

/** Real, exported package/action observed via adb dumpsys on this NWD G5 unit. */
private const val CAN_SETTING_PACKAGE = "com.nwd.can.setting"
private const val CAN_SERVICE_CLASS = "com.nwd.can.service.CanService"
private const val CAN_SERVICE_ACTION = "com.nwd.can.service.impl.carcase.ACTION_CAN_SERVICE"

enum class ProbeBindState { IDLE, BINDING, BOUND, REGISTERED, DISCONNECTED, ERROR }

data class ProbeLogEntry(val timestamp: String, val channel: String, val detail: String)

data class ProbeCounters(
    val carInfoReceived: Int = 0,
    val doorCallbackCarInfoReceived: Int = 0,
    val canDataReceived: Int = 0,
    val tpmsReceived: Int = 0,
    val ampReceived: Int = 0,
    val errors: Int = 0,
)

/**
 * Read-only Binder client for com.nwd.can.setting / CanService. Binds with the
 * publicly exported action only, registers the three read-only callbacks that
 * are confirmed to carry zero authorization checks in the disassembled
 * CanAllInOne.apk (addCarInfoCallBack, addDoorCallBack, addCanDataCallBack --
 * see /docs/NWD_CAN_BINDER_CONTRACT.md), and never calls initSdkCfg,
 * sendCanData, sendAmpData or doCheckSumAndWriteData2Uart4CanBox (the only
 * write/credentialed paths found in the service).
 */
class ProbeBinderClient(private val context: Context) {

    var state: ProbeBindState = ProbeBindState.IDLE
        private set
    var counters: ProbeCounters = ProbeCounters()
        private set
    var lastCarInfo: CarInfoRaw? = null
        private set

    private val log = CopyOnWriteArrayList<ProbeLogEntry>()
    private val doorCallbackCarInfoCount = AtomicInteger(0)
    private val timeFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ITALY)

    private var remote: ICanRemote4OuterFeature? = null
    private var onStateChanged: (() -> Unit)? = null

    fun setOnStateChanged(cb: () -> Unit) {
        onStateChanged = cb
    }

    fun logEntries(): List<ProbeLogEntry> = log.toList()

    private fun appendLog(channel: String, detail: String) {
        log.add(0, ProbeLogEntry(timeFmt.format(Date()), channel, detail))
        while (log.size > 500) log.removeAt(log.size - 1)
        onStateChanged?.invoke()
    }

    private val callback = object : ICanRemoteModelCallback.Stub() {
        override fun onDistributeTpmsInfo(info: TPMSInfoRaw?) {
            counters = counters.copy(tpmsReceived = counters.tpmsReceived + 1)
            appendLog("TPMS", "ricevuto (non decodificato, fuori perimetro)")
        }

        override fun onDistributeAmpState(state: AmpStateRaw?) {
            counters = counters.copy(ampReceived = counters.ampReceived + 1)
            appendLog("Amp", "ricevuto (non decodificato, fuori perimetro)")
        }

        override fun onDistributeCarInfo(info: CarInfoRaw?) {
            if (info == null) return
            lastCarInfo = info
            counters = counters.copy(carInfoReceived = counters.carInfoReceived + 1)
            appendLog(
                "CarInfo",
                "speed=${info.mInstantanSpeed} rpm=${info.mEngineSpeed} " +
                    "coolant=${info.mCoolantTemp} fuel=${info.mOilSurplus} " +
                    "mile=${info.mDrivingMile} doorOpenRaw=0x${"%02x".format(info.mDoorOpen)}",
            )
        }

        override fun onDistributeCanData(data: ByteArray?) {
            if (data == null) return
            counters = counters.copy(canDataReceived = counters.canDataReceived + 1)
            val hex = data.joinToString(" ") { "%02x".format(it) }
            appendLog("CanData", "len=${data.size} hex=$hex")
        }
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            if (binder == null) {
                state = ProbeBindState.ERROR
                appendLog("Bind", "onServiceConnected con binder nullo")
                return
            }
            state = ProbeBindState.BOUND
            appendLog("Bind", "connesso a $name")
            remote = ICanRemote4OuterFeature.Stub.asInterface(binder)
            registerCallbacks()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            state = ProbeBindState.DISCONNECTED
            remote = null
            appendLog("Bind", "disconnesso da $name")
            onStateChanged?.invoke()
        }
    }

    private fun registerCallbacks() {
        val r = remote ?: return
        try {
            r.addCarInfoCallBack(callback)
            r.addDoorCallBack(callback)
            r.addCanDataCallBack(callback)
            state = ProbeBindState.REGISTERED
            appendLog("Register", "addCarInfoCallBack + addDoorCallBack + addCanDataCallBack OK")
        } catch (t: Throwable) {
            counters = counters.copy(errors = counters.errors + 1)
            state = ProbeBindState.ERROR
            appendLog("Register", "errore: ${t::class.simpleName}: ${t.message}")
        }
        onStateChanged?.invoke()
    }

    fun connect() {
        if (state == ProbeBindState.BINDING || state == ProbeBindState.BOUND || state == ProbeBindState.REGISTERED) return
        state = ProbeBindState.BINDING
        appendLog("Bind", "bindService verso $CAN_SETTING_PACKAGE/$CAN_SERVICE_CLASS")
        val intent = Intent(CAN_SERVICE_ACTION).apply {
            setClassName(CAN_SETTING_PACKAGE, CAN_SERVICE_CLASS)
        }
        val ok = try {
            context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        } catch (t: Throwable) {
            counters = counters.copy(errors = counters.errors + 1)
            appendLog("Bind", "eccezione bindService: ${t::class.simpleName}: ${t.message}")
            false
        }
        if (!ok) {
            state = ProbeBindState.ERROR
            appendLog("Bind", "bindService ha restituito false (servizio non trovato o non esportato)")
        }
        onStateChanged?.invoke()
    }

    fun disconnect() {
        val r = remote
        try {
            r?.removeCarInfoCallBack(callback)
            r?.removeDoorCallBack(callback)
            r?.removeCanDataCallBack(callback)
        } catch (t: Throwable) {
            appendLog("Unregister", "errore: ${t.message}")
        }
        try {
            context.unbindService(connection)
        } catch (t: Throwable) {
            appendLog("Unbind", "errore (probabilmente gia' scollegato): ${t.message}")
        }
        remote = null
        state = ProbeBindState.IDLE
        appendLog("Bind", "disconnesso su richiesta utente")
        onStateChanged?.invoke()
    }
}
