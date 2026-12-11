package com.archimede.drivecan

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var permissionGranted by mutableStateOf(false)
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { permissionGranted = it }
    private lateinit var obd: ObdSession
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        obd = ObdSession(this)
        permissionGranted = Build.VERSION.SDK_INT < 31 || ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        if (!permissionGranted) permission.launch(Manifest.permission.BLUETOOTH_CONNECT)
        setContent { Dashboard() }
    }
    override fun onDestroy() { obd.disconnect(); super.onDestroy() }
    @android.annotation.SuppressLint("MissingPermission")
    @Composable private fun Dashboard() {
        var selected by remember { mutableStateOf<BluetoothDevice?>(null) }
        var state by remember { mutableStateOf("Non connesso") }
        var measurements by remember { mutableStateOf<Map<String, Measurement>>(emptyMap()) }
        var busy by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        val devices = remember(permissionGranted, state) { if (permissionGranted) obd.paired() else emptyList() }
        var now by remember { mutableStateOf(System.currentTimeMillis()) }
        LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); kotlinx.coroutines.delay(1000) } }
        val night = Color(0xFF080D17); val red = Color(0xFFFF4854)
        MaterialTheme(colorScheme = darkColorScheme(primary = red, background = night, surface = Color(0xFF151C2A))) {
            LazyColumn(Modifier.fillMaxSize().background(night).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Text("ARCHIMEDE  /  DRIVE CAN", color = red, fontSize = 13.sp)
                    Text("Diagnostica veicolo", fontSize = 27.sp)
                    Text("v0.1.0 • sola lettura • offline", color = Color.LightGray)
                }
                item {
                    Text("CONNESSIONE", color = red)
                    Text(state)
                    Text("Bluetooth Classic SPP · dispositivi già associati", color = Color.LightGray, fontSize = 12.sp)
                }
                if (!permissionGranted) {
                    item { Button(onClick = { permission.launch(Manifest.permission.BLUETOOTH_CONNECT) }) { Text("Autorizza Bluetooth") } }
                } else {
                    items(devices.size) { i ->
                        val d = devices[i]
                        Card(Modifier.fillMaxWidth().clickable(enabled = !busy) { selected = d }) {
                            Text((if (selected?.address == d.address) "●  " else "○  ") + (d.name ?: "Dispositivo Bluetooth") , Modifier.padding(14.dp))
                        }
                    }
                    item {
                        Button(enabled = selected != null && !busy, onClick = {
                            busy = true; measurements = emptyMap(); state = "Connessione…"
                            scope.launch {
                                obd.connect(selected!!, { state = it }, { measurement -> measurements = measurements + (measurement.key to measurement) })
                                busy = false
                            }
                        }) { Text("Verifica adattatore e leggi dati") }
                        Text("Per sicurezza la connessione si chiude dopo la lettura iniziale.", color = Color.LightGray, fontSize = 12.sp)
                    }
                }
                item { Text("PARAMETRI", color = red) }
                items(ObdProtocol.supported.size) { i ->
                    val p = ObdProtocol.supported[i]
                    val m = measurements[p.key]
                    val age = m?.timestampMs?.let { now - it } ?: Long.MAX_VALUE
                    val value = if (age < 30000 && m?.value != null) "%.1f %s".format(m.value, m.unit) else "Non disponibile / non aggiornato"
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(p.key)
                            Text(value, color = if (age < 30000) Color.White else Color.Gray)
                            Text(if (m != null) "OBD-II standard • lettura reale • timestamp registrato" else "Disponibilità non verificata", color = Color.LightGray, fontSize = 11.sp)
                        }
                    }
                }
                item {
                    Text("FUNZIONI NON ANCORA VALIDATE", color = red)
                    Text("ODO reale, Trip A/B, autonomia, DTC, comandi al volante, decoder QS8, HS/MS-CAN, stato porte e climatizzazione: non disponibili in questa versione.", color = Color.LightGray)
                    Spacer(Modifier.height(20.dp))
                    Text("Non sostituisce il quadro strumenti originale. Uso diagnostico da fermo.", color = Color.LightGray)
                }
            }
        }
    }
}
