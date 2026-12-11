package com.archimede.drivecan

/** Fixed allowlist from SAE J1979 Mode 01. No Ford-specific commands. */
enum class Origin { OBD_STANDARD, FORD_SPECIFIC, CAN_PASSIVE, QS8_DECODER, CALCULATED, ESTIMATED }
enum class Quality { REAL, CALCULATED, ESTIMATED, UNAVAILABLE, STALE }
data class Measurement(val key: String, val value: Double?, val unit: String, val origin: Origin,
    val timestampMs: Long?, val quality: Quality, val description: String = "")

data class Pid(val code: Int, val key: String, val unit: String, val bytes: Int)
object ObdProtocol {
    val supported = listOf(
        Pid(0x04, "Carico motore", "%", 1),
        Pid(0x05, "Temperatura refrigerante", "°C", 1),
        Pid(0x0B, "Pressione aspirazione", "kPa", 1),
        Pid(0x0C, "Giri motore", "rpm", 2),
        Pid(0x0D, "Velocità veicolo", "km/h", 1),
        Pid(0x11, "Posizione farfalla", "%", 1),
        Pid(0x2F, "Livello carburante", "%", 1),
        Pid(0x42, "Tensione modulo", "V", 2),
        Pid(0x5C, "Temperatura olio", "°C", 1)
    )
    fun decode(pid: Int, bytes: List<Int>): Double? {
        val spec = supported.firstOrNull { it.code == pid } ?: return null
        if (bytes.size < spec.bytes || bytes.take(spec.bytes).any { it !in 0..255 }) return null
        val a = bytes[0]; val b = bytes.getOrElse(1) { 0 }
        return when(pid) {
            0x04, 0x11, 0x2F -> a * 100.0 / 255.0
            0x05, 0x5C -> (a - 40).toDouble()
            0x0B, 0x0D -> a.toDouble()
            0x0C -> (256 * a + b) / 4.0
            0x42 -> (256 * a + b) / 1000.0
            else -> null
        }
    }
    fun hasSupport(pid: Int, supports: Map<Int, Int>): Boolean {
        if (pid <= 0) return false
        val group = (pid - 1) / 32 * 32
        val bits = supports[group] ?: return false
        val bit = 31 - (pid - group - 1)
        return (bits ushr bit and 1) != 0
    }
    fun parseHex(line: String): List<Int>? {
        val normalized = line.trim().replace(" ", "").replace("\r", "").replace("\n", "")
        if (normalized.isEmpty() || normalized.length % 2 != 0 || !normalized.all { it in "0123456789ABCDEFabcdef" }) return null
        return normalized.chunked(2).map { it.toInt(16) }
    }
}
