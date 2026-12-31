package com.archimede.drivecan

/** Bluetooth name alone is not evidence; even cached SPP is only a candidate. */
internal enum class AdapterKind(val label: String, val selectable: Boolean) {
    GENERIC("Bluetooth generico • non selezionabile", false),
    SPP_CANDIDATE("SPP rilevato • OBD non verificato", true),
    UNCLASSIFIED("Tipo non verificato • seleziona solo se è un adattatore OBD", true),
    VERIFIED("Risposta OBD verificata durante questa apertura", true)
}
internal fun classifyAdapter(knownGeneric: Boolean, cachedSpp: Boolean, verified: Boolean): AdapterKind =
    when {
        knownGeneric -> AdapterKind.GENERIC
        verified -> AdapterKind.VERIFIED
        cachedSpp -> AdapterKind.SPP_CANDIDATE
        else -> AdapterKind.UNCLASSIFIED
    }

internal fun isElmStyleIdentity(raw: String): Boolean {
    if (raw.length > 2048 || !raw.endsWith(">") || raw.count { it == '>' } != 1) return false
    val lines = raw.dropLast(1).replace('\r','\n').lines().map { it.trim().uppercase(java.util.Locale.ROOT) }
        .filter { it.isNotEmpty() && it != "ATI" }
    return lines.size == 1 && Regex("^(ELM327|STN[0-9]{3,5}|VLINKER|OBDLINK)([^A-Z0-9].*)?$").matches(lines.single())
}
