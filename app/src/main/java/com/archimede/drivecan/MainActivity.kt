package com.archimede.drivecan

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

private val Night = Color(GtPalette.NIGHT)
private val Red = Color(GtPalette.ALERT)
private val Steel = Color(GtPalette.SECONDARY)
private val Green = Color(GtPalette.GREEN)
private val Amber = Color(GtPalette.AMBER)
private val extra = listOf("ODO totale","Trip A","Trip B","Consumo istantaneo","Consumo medio","Autonomia","Temperatura esterna","Porte","Fari","Climatizzazione","Comandi al volante","DTC")
class MainActivity : ComponentActivity() {
    private var allowed by mutableStateOf(false)
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = it }
    private lateinit var obd: ObdSession
    private lateinit var passive: PassiveDoorReceiver
    private lateinit var sdkDiagnostic: DoorSdkDiagnostic
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        obd = ObdSession(this)
        passive = PassiveDoorReceiver(this)
        sdkDiagnostic = DoorSdkDiagnostic(this)
        allowed = Build.VERSION.SDK_INT < 31 || ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        setContent { Dashboard() }
    }
    override fun onPause() { passive.stop(); sdkDiagnostic.stop(); super.onPause() }
    override fun onDestroy() { passive.stop(); sdkDiagnostic.stop(); obd.disconnect(); super.onDestroy() }

    @SuppressLint("MissingPermission")
    @Composable private fun Dashboard() {
        var page by remember { mutableIntStateOf(0) }
        val art = rememberGtArt()
        var history by remember { mutableStateOf<Map<String,List<Measurement>>>(emptyMap()) }
        var state by remember { mutableStateOf<String?>(null) }
        var busy by remember { mutableStateOf(false) }
        var enabled by remember { mutableStateOf(true) }
        val nwdDoorProvider = remember { NwdG5DoorProvider() }
        val externalDoorProvider = remember { ExternalObdDoorProvider() }
        DisposableEffect(nwdDoorProvider, externalDoorProvider) {
            onDispose { nwdDoorProvider.disconnect(); externalDoorProvider.disconnect() }
        }
        var preferCan by remember { mutableStateOf(true) }
        var selected by remember { mutableStateOf<BluetoothDevice?>(null) }
        var verifiedDevices by remember { mutableStateOf<Set<BluetoothDevice>>(emptySet()) }
        DisposableEffect(page) { onDispose { if (page == 3) { passive.stop(); sdkDiagnostic.stop() } } }
        var refresh by remember { mutableIntStateOf(0) }
        var samples by remember { mutableStateOf<Map<Pair<String,Origin>,Measurement>>(emptyMap()) }
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
        var elapsed by remember { mutableLongStateOf(android.os.SystemClock.elapsedRealtime()) }
        val scope = rememberCoroutineScope()
        val devices = remember(allowed, refresh) { if (allowed) obd.paired() else emptyList() }
        val candidates = remember(devices, verifiedDevices) { devices.associateWith { obd.kind(it, it in verifiedDevices) } }
        LaunchedEffect(candidates, enabled) { if (!enabled || selected?.let { candidates[it]?.selectable } != true) selected = null }
        LaunchedEffect(Unit) { while(true) { now=System.currentTimeMillis(); elapsed=android.os.SystemClock.elapsedRealtime(); delay(1000) } }
        val valid = samples.values.groupBy { it.key }.mapValues { Fusion.choose(it.value,now,preferCan) }
        val doorSnapshot = nwdDoorProvider.snapshot(elapsed)
        val externalDoors = externalDoorProvider.snapshot(elapsed)
        val canState = if (doorSnapshot.connection == DoorConnection.DISABLED)
            "Disattivato • accesso OEM non validato" else "Non verificato"
        val obdState = if (!enabled) "Disattivato" else if (busy) "Verifica in corso" else if (samples.isNotEmpty()) "Sessione chiusa" else "Non collegato"
        val exportReport = {
            val report = "DriveCAN "+BuildConfig.VERSION_NAME+"\nCAN NWD G5: "+canState+"\nOBD: "+obdState+"\n"+valid.entries.joinToString("\n"){it.key+": "+(it.value?.let{m->"${m.value} ${m.unit} (${m.origin})"}?:"non disponibile")}
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,report),"Esporta report"))
        }
        DriveCanTheme {
            Column(Modifier.fillMaxSize().background(Night).statusBarsPadding().navigationBarsPadding()) {
                val detailScroll=remember(page) { ScrollState(0) }
                val body=Modifier.weight(1f).fillMaxWidth()
                // Only detail pages scroll; the dashboard occupies the viewport above the dock.
                Column(body.then(if(page==0) Modifier else Modifier.verticalScroll(detailScroll)).padding(horizontal=8.dp, vertical=4.dp), verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    GtHeader(art, settingsSelected=page==5, onSettings={page=5})
                    if(page==0) {
                        GtDashboard(art, valid, canState, obdState, onStatus={page=3}, onTile={page=2}, modifier=Modifier.weight(1f))
                    } else if(page==1) {
                        Panel {
                            Text("◇  CAN-BUS NWD G5",fontSize=24.sp,fontWeight=FontWeight.Bold)
                            Text(canState,color=Amber,fontWeight=FontWeight.Bold)
                            Text("Provider sperimentale • nessuna sottoscrizione OEM attiva",color=Steel)
                            Text("Parametri ricevuti: 0  •  Latenza: —",color=Steel)
                            Text("Portiere • contratto v" + doorSnapshot.version, color=Steel)
                            VehicleDoor.entries.forEach { door ->
                                val currentState = doorSnapshot.stateAt(door, elapsed)
                                val label = when(currentState) {
                                    DoorState.OPEN -> "Aperta"
                                    DoorState.CLOSED -> "Chiusa"
                                    DoorState.UNKNOWN -> "Non disponibile"
                                }
                                Row(Modifier.fillMaxWidth().padding(vertical=6.dp), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                    Text(door.label, Modifier.weight(1f),fontSize=18.sp,fontWeight=FontWeight.Medium)
                                    Text(label, color=if(currentState == DoorState.OPEN) Red else Steel,fontSize=16.sp)
                                }
                            }
                            Text("Supporto, provenienza e freschezza non verificati.",color=Steel,fontSize=16.sp)
                            if (externalDoors.connection == DoorConnection.UNVERIFIED)
                                Text("Adattatore OBD: nessun PID portiere validato.",color=Steel,fontSize=16.sp)
                        }
                        Panel {
                            Text("▱  OBD-II",fontSize=24.sp,fontWeight=FontWeight.Bold)
                            Text(obdState,color=Steel)
                            state?.takeUnless { it == obdState }?.let { Text(it,color=Steel,fontSize=16.sp) }
                            if(enabled) {
                                if(!allowed) Button(onClick={permission.launch(Manifest.permission.BLUETOOTH_CONNECT)}) { Text("Autorizza Bluetooth") }
                                else {
                                    OutlinedButton(onClick={refresh++},enabled=!busy) { Text("Aggiorna dispositivi associati") }
                                    Text("Nessuna connessione automatica. Seleziona soltanto il tuo adattatore OBD.",color=Steel,fontSize=16.sp)
                                    devices.forEach { d ->
                                        val kind = candidates.getValue(d)
                                        Row(Modifier.fillMaxWidth().then(if(kind.selectable) Modifier.clickable(enabled=!busy){selected=d} else Modifier).padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically) {
                                            if (kind.selectable) RadioButton(selected=selected==d,onClick={selected=d},enabled=!busy)
                                            Column(Modifier.weight(1f)) {
                                                Text(d.name?:"Dispositivo Bluetooth",fontSize=18.sp)
                                                Text(kind.label,color=if(kind==AdapterKind.VERIFIED) Green else Steel,fontSize=16.sp)
                                            }
                                        }
                                    }
                                    Button(enabled=selected?.let { candidates[it]?.selectable }==true&&!busy,onClick={
                                        val device=selected
                                        if(device!=null && candidates[device]?.selectable==true) {
                                            busy=true; state="Connessione…"; samples=emptyMap()
                                            scope.launch {
                                                try { obd.connect(device,{msg->scope.launch { state=msg }},{m->scope.launch { samples=samples+((m.key to m.origin) to m); history=history+(m.key to ((history[m.key].orEmpty()+m).takeLast(60))) }}, { scope.launch { verifiedDevices=verifiedDevices+device } }) }
                                                finally { busy=false }
                                            }
                                        }
                                    }) { Text("Verifica adattatore e leggi dati") }
                                }
                            }
                        }
                        Panel {
                            Text("◇  Fusione dati",fontSize=23.sp,fontWeight=FontWeight.Bold)
                            Text("Selezione automatica della fonte valida",color=Steel)
                            (listOf("Velocità veicolo","Giri motore","Temperatura esterna","DTC","ODO totale")).forEach { key -> ValueRow(key,valid[key],samples.values.any{it.key==key}) }
                        }
                    } else if(page==2) {
                        Panel {
                            Text("PARAMETRI VEICOLO",color=Red,fontWeight=FontWeight.Bold,fontSize=22.sp)
                            (ObdProtocol.supported.map{it.key}+extra).distinct().forEach { key -> ValueRow(key,valid[key],samples.values.any{it.key==key}) }
                        }
                    } else if(page==3) {
                        Panel {
                            Text("Diagnostica",fontSize=24.sp,fontWeight=FontWeight.Bold)
                            Text("CAN-BUS NWD G5: "+canState,color=Amber)
                            Text("OBD-II: "+obdState)
                            state?.takeUnless { it == obdState }?.let { Text(it,color=Steel) }
                            Text("Campioni ricevuti: "+samples.size)
                            Text("DTC e centraline Ford: non ancora verificati",color=Steel)
                            OutlinedButton(onClick={page=1}) { Text("Sorgenti dati • CAN-BUS / OBD-II") }
                            OutlinedButton(onClick={page=4}) { Text("Profilo veicolo") }
                            OutlinedButton(onClick=exportReport) { Text("Esporta report") }
                        }
                        Panel { DoorIpcDiagnosticPanel(elapsed) }
                        Panel { PassiveDoorDiagnosticPanel(passive, elapsed, sdkDiagnostic.active) }
                        Panel { SdkDoorDiagnosticPanel(sdkDiagnostic, elapsed, passive.active) }
                    } else if(page==4) {
                        Panel {
                            Text("Ford Fiesta",fontSize=26.sp,fontWeight=FontWeight.Bold)
                            Text("Generazione e motore da identificare",color=Steel)
                            Text("OSSURET NWD G5 • schermo verticale")
                            Text("Non rimuovere il display Ford prima della verifica delle sue funzioni.",color=Amber)
                        }
                    } else if(page==6) {
                        Panel {
                            Text("Errori (DTC)",fontSize=24.sp,fontWeight=FontWeight.Bold)
                            Text("Stato non verificato",color=Amber,fontWeight=FontWeight.Bold)
                            Text("La lettura DTC non è ancora implementata. Non è possibile stabilire se siano presenti errori.",color=Steel)
                            Text("Nessuna cancellazione o modifica delle centraline.",color=Steel)
                            OutlinedButton(onClick={page=1}) { Text("Verifica sorgenti") }
                        }
                    } else if(page==7) {
                        GtGraphs(history)
                    } else {
                        Panel {
                            Text("Impostazioni",fontSize=24.sp,fontWeight=FontWeight.Bold)
                            Row(verticalAlignment=Alignment.CenterVertically) { Text("CAN-BUS NWD G5 sperimentale",Modifier.weight(1f)); Switch(checked=false,onCheckedChange=null,enabled=false) }
                            Row(verticalAlignment=Alignment.CenterVertically) { Text("OBD-II facoltativo",Modifier.weight(1f)); Switch(checked=enabled,enabled=!busy,onCheckedChange={enabled=it;if(!it){obd.disconnect();samples=emptyMap();state=null}}) }
                            Row(verticalAlignment=Alignment.CenterVertically) { Text("Preferisci CAN-BUS",Modifier.weight(1f)); Switch(checked=preferCan,onCheckedChange={preferCan=it}) }
                            Text("Solo lettura • Offline • v"+BuildConfig.VERSION_NAME,color=Steel)
                            Text("Il provider NWD G5 resta disabilitato fino alla verifica di accesso OEM autorizzato.",color=Amber)
                        }
                    }
                }
                GtDock(page=page,onPage={page=it})
            }
        }
    }
}
@Composable private fun Status(name:String,state:String,color:Color) {
    Column(horizontalAlignment=Alignment.CenterHorizontally) { Text(name,fontSize=16.sp,fontWeight=FontWeight.Bold);Text(state,color=color,fontSize=14.sp) }
}
@Composable private fun Panel(onClick:(()->Unit)?=null,content:@Composable ColumnScope.()->Unit) {
    val shape=RoundedCornerShape(18.dp)
    val modifier=Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(GtPalette.PANEL_TOP),Color(GtPalette.PANEL_BOTTOM))),shape).border(1.dp,Brush.verticalGradient(listOf(Color(0xFF777981),Red.copy(alpha=.65f))),shape)
    Column(if(onClick!=null)modifier.clickable(onClick=onClick).padding(14.dp) else modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp),content=content)
}
@Composable private fun ValueRow(key:String,m:Measurement?,had:Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(key,fontWeight=FontWeight.Medium)
            Text(if(m!=null) (if(m.origin==Origin.QS8_DECODER||m.origin==Origin.CAN_PASSIVE)"CAN-BUS" else "OBD-II")+" • Reale" else if(had)"Non aggiornato" else "Non disponibile",fontSize=14.sp,color=if(m!=null)Green else Steel)
        }
        Text(m?.let{"%.1f %s".format(it.value,it.unit)}?:"—",fontWeight=FontWeight.Bold)
    }
    HorizontalDivider(color=Steel.copy(alpha=.15f))
}
