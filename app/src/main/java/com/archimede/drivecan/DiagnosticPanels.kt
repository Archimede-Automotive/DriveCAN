package com.archimede.drivecan

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable internal fun DoorIpcDiagnosticPanel(now: Long) {
    val stats = DoorIpcDiagnostics.snapshot()
    // The existing UI clock drives re-reading these local counters, not the vehicle provider.
    Text("IPC autenticato v2",fontSize=24.sp,fontWeight=FontWeight.Bold)
    Text("Risposte preparate per DriveHome autenticato: "+stats.accepted)
    Text("Richieste rifiutate: "+stats.denied+" • versione incompatibile: "+stats.incompatible)
    val age = stats.lastAcceptedElapsedMs?.let { if (now >= it) (now-it)/1000 else null }
    Text("Ultima lettura autorizzata: "+(age?.let { "$it s fa" } ?: "Mai osservata"))
    Text("Solo UID/package/certificato verificati. Non prova ricezione lato DriveHome, sorgente CAN o freschezza dei dati veicolo.",
        color=Color(GtPalette.SECONDARY),fontSize=16.sp)
}

@Composable internal fun PassiveDoorDiagnosticPanel(receiver: PassiveDoorReceiver, now: Long) {
    var action by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }
    val stats = receiver.stats
    Text("Portiere • ricezione diagnostica",fontSize=24.sp,fontWeight=FontWeight.Bold)
    Text("Solo a veicolo fermo. Inserire azione e chiave byte[] confermate da evidenza autorizzata; nessun default ipotizzato.")
    OutlinedTextField(value=action,onValueChange={action=it.take(128)},label={Text("Azione broadcast verificata")},
        enabled=!receiver.active,singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(value=extra,onValueChange={extra=it.take(96)},label={Text("Chiave byte[] verificata")},
        enabled=!receiver.active,singleLine=true,modifier=Modifier.fillMaxWidth())
    if (receiver.active) OutlinedButton(onClick={receiver.stop()}) { Text("Ferma ascolto") }
    else OutlinedButton(enabled=validPassiveEndpoint(action,extra),onClick={receiver.start(action,extra)}) { Text("Avvia ascolto passivo (90 s)") }
    Text(receiver.message,color=Color(GtPalette.AMBER))
    Text("Ricevuti: ${stats.received} • compatibili con header/tipo: ${stats.candidates}")
    Text("Malformati: ${stats.malformed} • altro tipo: ${stats.other}")
    val age = stats.lastCandidateArrivalMs?.let { if (now >= it) (now-it)/1000 else null }
    Text("Ultimo candidato ricevuto localmente: "+(age?.let { "$it s fa" } ?: "Nessuno"))
    Text(if(stats.frameworkSenderAvailable) "Identità framework disponibile, certificato non verificato" else "Provenienza non autenticata")
    Text("Framing completo, supporto e freshness veicolo NON verificati. Sei stati UNKNOWN; nessun dato inoltrato a DriveHome. Nessun popup, nessuna simulazione.")
}
