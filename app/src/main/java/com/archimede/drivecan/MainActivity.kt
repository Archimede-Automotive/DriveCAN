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
import androidx.compose.foundation.rememberScrollState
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

private val Night = Color(0xFF080B11)
private val Red = Color(0xFFFF3549)
private val Steel = Color(0xFFBAC6D5)
private val Green = Color(0xFF57E783)
private val Amber = Color(0xFFFFC45B)
private val tabs = listOf("Home","Sorgenti","Parametri","Diagnostica","Veicolo","Impostazioni")
private val symbols = listOf("⌂","◇","◴","⚙","▱","☷")
private val extra = listOf("ODO totale","Trip A","Trip B","Consumo istantaneo","Consumo medio","Autonomia","Temperatura esterna","Porte","Fari","Climatizzazione","Comandi al volante","DTC")
class MainActivity : ComponentActivity() {
    private var allowed by mutableStateOf(false)
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = it }
    private lateinit var obd: ObdSession
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        obd = ObdSession(this)
        allowed = Build.VERSION.SDK_INT < 31 || ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        setContent { Dashboard() }
    }
    override fun onDestroy() { obd.disconnect(); super.onDestroy() }

    @SuppressLint("MissingPermission")
    @Composable private fun Dashboard() {
        var page by remember { mutableIntStateOf(0) }
        var state by remember { mutableStateOf("Assente") }
        var busy by remember { mutableStateOf(false) }
        var enabled by remember { mutableStateOf(true) }
        var canEnabled by remember { mutableStateOf(true) }
        var preferCan by remember { mutableStateOf(true) }
        var selected by remember { mutableStateOf<BluetoothDevice?>(null) }
        var refresh by remember { mutableIntStateOf(0) }
        var samples by remember { mutableStateOf<Map<Pair<String,Origin>,Measurement>>(emptyMap()) }
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
        val scope = rememberCoroutineScope()
        val devices = remember(allowed, refresh) { if (allowed) obd.paired() else emptyList() }
        LaunchedEffect(Unit) { while(true) { now=System.currentTimeMillis(); delay(1000) } }
        val valid = samples.values.groupBy { it.key }.mapValues { Fusion.choose(it.value,now,preferCan) }
        val canState = if (canEnabled) "Non verificato" else "Disattivato"
        val obdState = if (!enabled) "Disattivato" else if (busy) "Verifica in corso" else if (samples.isNotEmpty()) "Sessione chiusa" else "Assente"
        MaterialTheme(colorScheme=darkColorScheme(primary=Red,background=Night,surface=Color(0xFF151B25),onSurface=Color.White)) {
            Column(Modifier.fillMaxSize().background(Night).statusBarsPadding().navigationBarsPadding()) {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Header(page==0)
                    if(page==0) {
                        Panel {
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                                Status("CAN-BUS",canState,Amber)
                                Status("OBD-II",obdState,Steel)
                                Status("Solo lettura","Attivo",Green)
                            }
                            HorizontalDivider(color=Steel.copy(alpha=.2f))
                            Text("Ultimo campione: "+(samples.values.mapNotNull{it.timestampMs}.maxOrNull()?.let { java.text.DateFormat.getTimeInstance().format(java.util.Date(it)) } ?: "—"),color=Steel,fontSize=13.sp)
                        }
                        val names=listOf("Sorgenti dati","Parametri live","Diagnostica","Veicolo","Impostazioni","Esporta report")
                        val desc=listOf("CAN-BUS, OBD-II e fusione","Dati della vettura","Centraline e connessione","Ford Fiesta • profilo","Priorità e sorgenti","Report locale e compatibilità")
                        val icons=listOf("◇","◴","⚙","▱","☷","▤")
                        for(i in 0..2) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                            for(j in 0..1) {
                                val k=i*2+j
                                Box(Modifier.weight(1f)) {
                                    Panel(onClick={ if(k==5) {
                                        val report="DriveCAN 0.2.1\nCAN QS8: "+canState+"\nOBD: "+obdState+"\n"+valid.entries.joinToString("\n"){it.key+": "+(it.value?.let{m->"${m.value} ${m.unit} (${m.origin})"}?:"non disponibile")}
                                        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,report),"Esporta report"))
                                    } else page=k+1 }) {
                                        Text(icons[k],color=Red,fontSize=30.sp)
                                        Text(names[k],fontWeight=FontWeight.Bold,fontSize=19.sp)
                                        Text(desc[k],color=Steel,fontSize=12.sp)
                                    }
                                }
                            }
                        }
                    } else if(page==1) {
                        Panel {
                            Text("◇  CAN-BUS QS8",fontSize=24.sp,fontWeight=FontWeight.Bold)
                            Text(canState,color=Amber,fontWeight=FontWeight.Bold)
                            Text("Decoder autoradio QS8 • interfaccia proprietaria non ancora validata",color=Steel)
                            Text("Parametri ricevuti: 0  •  Latenza: —",color=Steel)
                        }
                        Panel {
                            Text("▱  OBD-II",fontSize=24.sp,fontWeight=FontWeight.Bold)
                            Text(obdState,color=Steel)
                            Text(state,color=Steel,fontSize=13.sp)
                            if(enabled) {
                                if(!allowed) Button(onClick={permission.launch(Manifest.permission.BLUETOOTH_CONNECT)}) { Text("Autorizza Bluetooth") }
                                else {
                                    OutlinedButton(onClick={refresh++},enabled=!busy) { Text("Aggiorna adattatori") }
                                    devices.forEach { d ->
                                        Row(Modifier.fillMaxWidth().clickable(enabled=!busy){selected=d},verticalAlignment=Alignment.CenterVertically) {
                                            RadioButton(selected=selected==d,onClick={selected=d},enabled=!busy)
                                            Text(d.name?:"Dispositivo Bluetooth")
                                        }
                                    }
                                    Button(enabled=selected!=null&&!busy,onClick={
                                        val device=selected
                                        if(device!=null) {
                                            busy=true; state="Connessione…"; samples=emptyMap()
                                            scope.launch {
                                                try { obd.connect(device,{msg->state=msg},{m->samples=samples+((m.key to m.origin) to m)}) }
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
                            Text("PARAMETRI VEICOLO",color=Red,fontWeight=FontWeight.Bold)
                            (ObdProtocol.supported.map{it.key}+extra).distinct().forEach { key -> ValueRow(key,valid[key],samples.values.any{it.key==key}) }
                        }
                    } else if(page==3) {
                        Panel {
                            Text("Diagnostica",fontSize=24.sp,fontWeight=FontWeight.Bold)
                            Text("CAN-BUS QS8: "+canState,color=Amber)
                            Text("OBD-II: "+obdState)
                            Text(state,color=Steel)
                            Text("Campioni ricevuti: "+samples.size)
                            Text("DTC e centraline Ford: non ancora verificati",color=Steel)
                        }
                    } else if(page==4) {
                        Panel {
                            Text("Ford Fiesta",fontSize=26.sp,fontWeight=FontWeight.Bold)
                            Text("Generazione e motore da identificare",color=Steel)
                            Text("OSSURET QS8 • schermo verticale")
                            Text("Non rimuovere il display Ford prima della verifica delle sue funzioni.",color=Amber)
                        }
                    } else {
                        Panel {
                            Text("Impostazioni",fontSize=24.sp,fontWeight=FontWeight.Bold)
                            Row(verticalAlignment=Alignment.CenterVertically) { Text("CAN-BUS QS8",Modifier.weight(1f)); Switch(checked=canEnabled,onCheckedChange={canEnabled=it}) }
                            Row(verticalAlignment=Alignment.CenterVertically) { Text("OBD-II facoltativo",Modifier.weight(1f)); Switch(checked=enabled,enabled=!busy,onCheckedChange={enabled=it;if(!it){obd.disconnect();samples=emptyMap();state="Disattivato"}}) }
                            Row(verticalAlignment=Alignment.CenterVertically) { Text("Preferisci CAN-BUS",Modifier.weight(1f)); Switch(checked=preferCan,onCheckedChange={preferCan=it}) }
                            Text("Solo lettura • Offline • v0.2.1",color=Steel)
                            Text("Il decoder QS8 non ha ancora un driver verificato.",color=Amber)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().background(Color(0xFF111721)).padding(vertical=8.dp),horizontalArrangement=Arrangement.SpaceEvenly) {
                    tabs.forEachIndexed { index,name ->
                        Column(Modifier.weight(1f).clickable{page=index}.padding(vertical=6.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                            Text(symbols[index],fontSize=23.sp,color=if(page==index)Red else Steel)
                            Text(name,fontSize=10.sp,color=if(page==index)Red else Steel,maxLines=1)
                        }
                    }
                }
            }
        }
    }
}
@Composable private fun Status(name:String,state:String,color:Color) {
    Column(horizontalAlignment=Alignment.CenterHorizontally) { Text(name,fontSize=13.sp,fontWeight=FontWeight.Bold);Text(state,color=color,fontSize=11.sp) }
}
@Composable private fun Panel(onClick:(()->Unit)?=null,content:@Composable ColumnScope.()->Unit) {
    val shape=RoundedCornerShape(18.dp)
    val modifier=Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFF202A39),Color(0xFF0D1119))),shape).border(1.dp,Brush.verticalGradient(listOf(Color(0xFF536275),Red.copy(alpha=.65f))),shape)
    Column(if(onClick!=null)modifier.clickable(onClick=onClick).padding(14.dp) else modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp),content=content)
}
@Composable private fun Header(hero:Boolean) {
    Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.fillMaxWidth()) {
        Text("A R C H I M E D E",fontSize=15.sp,color=Steel)
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text("▰ DRIVE",color=Color.White,fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,fontSize=40.sp)
            Text("CAN",color=Red,fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,fontSize=40.sp)
        }
        Text("Hub dati veicolo",color=Steel,fontStyle=FontStyle.Italic,fontSize=16.sp)
        if(hero) {
            Canvas(Modifier.fillMaxWidth().height(116.dp)) {
                val w=size.width; val h=size.height
                val body=Path().apply { moveTo(w*.08f,h*.77f);lineTo(w*.13f,h*.52f);lineTo(w*.31f,h*.36f);lineTo(w*.42f,h*.14f);lineTo(w*.65f,h*.14f);lineTo(w*.83f,h*.42f);lineTo(w*.92f,h*.58f);lineTo(w*.94f,h*.78f);close() }
                drawPath(body,Brush.verticalGradient(listOf(Color(0xFF4A5E76),Color(0xFF101722))))
                drawPath(body,Red,style=Stroke(2.dp.toPx()))
                drawLine(Red,Offset(0f,h*.9f),Offset(w,h*.9f),2.dp.toPx())
                listOf(.25f,.76f).forEach { x->drawCircle(Night,h*.17f,Offset(w*x,h*.77f));drawCircle(Steel,h*.10f,Offset(w*x,h*.77f),style=Stroke(2.dp.toPx())) }
            }
            Text("FORD FIESTA",fontStyle=FontStyle.Italic,fontWeight=FontWeight.Bold,color=Steel,fontSize=19.sp)
        }
    }
}
@Composable private fun ValueRow(key:String,m:Measurement?,had:Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(key,fontWeight=FontWeight.Medium)
            Text(if(m!=null) (if(m.origin==Origin.QS8_DECODER||m.origin==Origin.CAN_PASSIVE)"CAN-BUS" else "OBD-II")+" • Reale" else if(had)"Non aggiornato" else "Non disponibile",fontSize=11.sp,color=if(m!=null)Green else Steel)
        }
        Text(m?.let{"%.1f %s".format(it.value,it.unit)}?:"—",fontWeight=FontWeight.Bold)
    }
    HorizontalDivider(color=Steel.copy(alpha=.15f))
}
