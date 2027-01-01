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

@Composable internal fun PassiveDoorDiagnosticPanel(receiver: PassiveDoorReceiver, now: Long, sdkActive: Boolean) {
    var action by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }
    val stats = receiver.stats
    Text("Portiere • broadcast diagnostico",fontSize=24.sp,fontWeight=FontWeight.Bold)
    Text("Solo a veicolo fermo. Inserire azione e chiave byte[] confermate da evidenza autorizzata; nessun default ipotizzato.")
    OutlinedTextField(value=action,onValueChange={action=it.take(128)},label={Text("Azione broadcast verificata")},
        enabled=!receiver.active&&!sdkActive,singleLine=true,modifier=Modifier.fillMaxWidth())
    OutlinedTextField(value=extra,onValueChange={extra=it.take(96)},label={Text("Chiave byte[] verificata")},
        enabled=!receiver.active&&!sdkActive,singleLine=true,modifier=Modifier.fillMaxWidth())
    if (receiver.active) OutlinedButton(onClick={receiver.stop()}) { Text("Ferma ascolto") }
    else OutlinedButton(enabled=!sdkActive&&validPassiveEndpoint(action,extra),onClick={receiver.start(action,extra)}) { Text("Avvia ascolto passivo (90 s)") }
    Text(receiver.message,color=Color(GtPalette.AMBER))
    DoorProbeCounts(stats, now)
    Text(if(stats.frameworkSenderAvailable) "Identità framework disponibile, certificato non verificato" else "Provenienza non autenticata")
    Text("Compatibilità strutturale, non autenticità o supporto veicolo. Sei stati UNKNOWN; nessun dato inoltrato a DriveHome. Nessun popup, nessuna simulazione.")
}

@Composable private fun DoorProbeCounts(stats: PassiveDoorStats, now: Long) {
    Text("Ricevuti: ${stats.received} • validi per forma: ${stats.valid} • scartati: ${stats.discarded}")
    Text("2E 03 (3 byte): ${stats.compact} • 6E 03 (candidato): ${stats.normalized}")
    Text("Malformati: ${stats.malformed} • altro tipo: ${stats.other} • ignorati: ${stats.ignored}")
    val age = stats.lastCandidateArrivalMs?.let { if (now >= it) (now-it)/1000 else null }
    Text("Ultimo candidato locale: "+(age?.let { "$it s fa" } ?: "Nessuno"))
}

@Composable internal fun SdkDoorDiagnosticPanel(sdk: DoorSdkDiagnostic, now: Long, broadcastActive: Boolean) {
    Text("Portiere • SDK Binder",fontSize=24.sp,fontWeight=FontWeight.Bold)
    Text("CanService • addDoorCallBack → onDistributeCanData",color=Color(GtPalette.SECONDARY),fontSize=16.sp)
    Text("Solo a veicolo fermo. Controllo metadati e permessi con identità DriveCAN.")
    if (sdk.active) OutlinedButton(onClick={sdk.stop()}) { Text("Ferma diagnostica SDK") }
    else OutlinedButton(enabled=!broadcastActive,onClick={sdk.start()}) {
        Text(if(sdk.bridgeAvailable) "Verifica e avvia se autorizzato (90 s)" else "Verifica accesso SDK")
    }
    val access = sdk.access
    Text(when(access.status) {
        SdkManifestAccess.NOT_CHECKED -> "Servizio non verificato"
        SdkManifestAccess.UNAVAILABLE -> "Servizio non disponibile / non visibile"
        SdkManifestAccess.DISABLED -> "Servizio o applicazione disabilitati"
        SdkManifestAccess.NOT_EXPORTED -> "Servizio non esportato"
        SdkManifestAccess.PERMISSION_DENIED -> "Permesso richiesto non concesso a DriveCAN"
        SdkManifestAccess.PERMISSION_GRANTED -> "Permesso manifest concesso • accesso SDK non provato"
        SdkManifestAccess.NO_PERMISSION -> "Nessun permesso manifest specifico • accesso SDK non provato"
    })
    access.permission?.let { Text("Permesso manifest: $it",fontSize=16.sp) }
    Text(sdk.message,color=Color(GtPalette.AMBER))
    if (!sdk.bridgeAvailable) Text("SDK autorizzato e contratto di rimozione non ancora convalidati: nessuna sottoscrizione Binder.",color=Color(GtPalette.SECONDARY))
    DoorProbeCounts(sdk.snapshot(), now)
    Text("Dati soltanto diagnostici. Nessuna apertura reale o freschezza attribuita; sei UNKNOWN. Nessun popup.")
}
