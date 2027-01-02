package com.archimede.drivecan.probe

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.archimede.drivecan.probe.nwd.ProbeBinderClient
import com.archimede.drivecan.probe.nwd.ProbeBindState

/**
 * DriveCAN Probe -- diagnostic-only client for com.nwd.can.setting/CanService.
 * Read-only: no CAN write, no OEM credential, no sendCanData/initSdkCfg call.
 * See /docs/NWD_CAN_BINDER_CONTRACT.md in DriveHub for the verified contract
 * this client implements.
 */
class ProbeActivity : ComponentActivity() {

    private lateinit var client: ProbeBinderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        client = ProbeBinderClient(applicationContext)
        setContent { ProbeScreen(client) }
    }

    override fun onDestroy() {
        client.disconnect()
        super.onDestroy()
    }
}

@Composable
private fun ProbeScreen(client: ProbeBinderClient) {
    var tick by remember { mutableStateOf(0) }
    client.setOnStateChanged { tick++ }
    val context = LocalContext.current
    val state = client.state
    val counters = client.counters
    val carInfo = client.lastCarInfo
    val entries = remember(tick) { client.logEntries() }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("DriveCAN Probe -- diagnostica CanService (sola lettura)", style = MaterialTheme.typography.titleMedium)
                Text("Stato bind: $state")
                Text(
                    "Contatori: CarInfo=${counters.carInfoReceived} " +
                        "CanData=${counters.canDataReceived} TPMS=${counters.tpmsReceived} " +
                        "Amp=${counters.ampReceived} Errori=${counters.errors}",
                )
                if (carInfo != null) {
                    Text(
                        "Ultimo CarInfo: speed=${carInfo.mInstantanSpeed} rpm=${carInfo.mEngineSpeed} " +
                            "coolant=${carInfo.mCoolantTemp} fuel=${carInfo.mOilSurplus} " +
                            "mile=${carInfo.mDrivingMile} doorOpenRaw=0x${"%02x".format(carInfo.mDoorOpen)}",
                    )
                } else {
                    Text("Ultimo CarInfo: nessuno ricevuto")
                }
                Column(horizontalAlignment = androidx.compose.ui.Alignment.Start) {
                    Button(onClick = { client.connect() }) { Text("Connetti / registra callback") }
                    Button(onClick = { client.disconnect() }) { Text("Disconnetti") }
                    Button(onClick = { exportLog(context, client) }) { Text("Esporta log") }
                }
                Text("Log (piu' recente in alto):", style = MaterialTheme.typography.titleSmall)
                LazyColumn {
                    items(entries) { e ->
                        Text("${e.timestamp}  [${e.channel}]  ${e.detail}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

private fun exportLog(context: Context, client: ProbeBinderClient) {
    // Plain-text export, nothing beyond what is already shown on screen
    // (timestamp, channel, decoded/raw detail). Written under this app's own
    // files dir and shared via FileProvider (no external storage permission).
    val text = client.logEntries().joinToString("\n") { "${it.timestamp}\t${it.channel}\t${it.detail}" }
    val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ITALY).format(Date())
    val dir = File(context.filesDir, "logs").apply { mkdirs() }
    val file = File(dir, "drivecan-probe-log-$stamp.txt")
    file.writeText(text)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Esporta log DriveCAN Probe"))
}
