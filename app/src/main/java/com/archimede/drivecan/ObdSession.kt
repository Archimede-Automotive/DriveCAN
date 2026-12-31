package com.archimede.drivecan

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothManager
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import android.os.SystemClock
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

/** One adapter owner. Only a fixed short Mode 01 sample; no control/CAN writes. */
class ObdSession(private val context: Context) {
    companion object { private val SPP = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB") }
    private var socket: android.bluetooth.BluetoothSocket? = null
    private var input: InputStream? = null
    private var output: OutputStream? = null
    private val lock = Any()
    val adapter: BluetoothAdapter? get() = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    @SuppressLint("MissingPermission")
    fun paired(): List<BluetoothDevice> = try { adapter?.bondedDevices?.sortedBy { it.name ?: it.address } ?: emptyList() } catch (_: SecurityException) { emptyList() }

    @SuppressLint("MissingPermission")
    internal fun kind(device: BluetoothDevice, verified: Boolean): AdapterKind = try {
        val major = device.bluetoothClass?.majorDeviceClass
        val generic = major == BluetoothClass.Device.Major.PHONE ||
            major == BluetoothClass.Device.Major.COMPUTER || major == BluetoothClass.Device.Major.AUDIO_VIDEO
        classifyAdapter(generic, device.uuids?.any { it.uuid == SPP } == true, verified)
    } catch (_: SecurityException) { AdapterKind.GENERIC }

    @SuppressLint("MissingPermission")
    suspend fun connect(device: BluetoothDevice, report: (String) -> Unit, onValue: (Measurement) -> Unit,
                        onVerified: () -> Unit = {}) = withContext(Dispatchers.IO) {
        disconnect()
        if (!kind(device, false).selectable) { report("Dispositivo Bluetooth generico: nessuna prova eseguita"); return@withContext }
        try {
            val s = device.createRfcommSocketToServiceRecord(SPP)
            socket = s
            withTimeout(12000) { s.connect() }
            input = s.inputStream; output = s.outputStream
            report("SPP connesso. Verifica adattatore…")
            // AT commands configure the ELM-style adapter, not vehicle ECUs.
            command("ATZ"); command("ATE0")
            if (!isElmStyleIdentity(command("ATI"))) {
                report("Identità ELM/STN non verificata: nessuna richiesta OBD"); return@withContext
            }
            report("Risposta AT compatibile; verifica OBD standard…")
            command("ATL0"); command("ATS0"); command("ATH0"); command("ATSP0")
            // Only a fixed capability discovery path; no manufacturer-specific probes.
            val blocks = mutableMapOf<Int, Int>()
            for (base in listOf(0x00, 0x20, 0x40)) {
                if (base > 0 && !ObdProtocol.hasSupport(base, blocks)) break
                val raw = response("01%02X".format(base), base)
                if (raw.size != 4) break
                blocks[base] = (raw[0] shl 24) or (raw[1] shl 16) or (raw[2] shl 8) or raw[3]
            }
            if (0x00 !in blocks) {
                report("Adattatore non verificato: nessuna risposta OBD completa"); return@withContext
            }
            onVerified()
            report("Supporto OBD standard rilevato: " + ObdProtocol.supported.count { ObdProtocol.hasSupport(it.code, blocks) } + " parametri")
            for (pid in ObdProtocol.supported) {
                if (!ObdProtocol.hasSupport(pid.code, blocks)) continue
                val bytes = response("01%02X".format(pid.code), pid.code)
                val value = ObdProtocol.decode(pid.code, bytes) ?: continue
                onValue(Measurement(pid.key, value, pid.unit, Origin.OBD_STANDARD, System.currentTimeMillis(), Quality.REAL))
            }
            report("Lettura iniziale completata. Nessun monitoraggio CAN continuo attivo.")
        } catch (e: Exception) {
            report("Connessione o risposta non valida: " + e.javaClass.simpleName)
        } finally { disconnect() }
    }
    private fun command(c: String): String {
        val o = output ?: return ""
        val i = input ?: return ""
        synchronized(lock) {
            o.write((c + "\r").toByteArray(Charsets.US_ASCII)); o.flush()
            val out = StringBuilder(); val start = SystemClock.elapsedRealtime()
            while (SystemClock.elapsedRealtime() - start < 2800 && out.length < 2048) {
                if (i.available() > 0) {
                    val value = i.read()
                    if (value < 0) throw IOException("Adapter stream closed")
                    out.append(value.toChar())
                    if (value == 62) return out.toString().uppercase(java.util.Locale.ROOT)
                } else Thread.sleep(20)
            }
            // Never reuse a desynchronized connection or parse a partial response.
            throw IOException("Incomplete adapter response")
        }
    }
    private fun response(request: String, pid: Int): List<Int> {
        return ObdProtocol.parseMode01Reply(command(request), pid).orEmpty()
    }
    fun disconnect() { try { socket?.close() } catch (_: Exception) {}; socket = null; input = null; output = null }
}
