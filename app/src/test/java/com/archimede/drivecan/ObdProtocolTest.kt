package com.archimede.drivecan
import org.junit.Assert.*
import org.junit.Test
class ObdProtocolTest {
 @Test fun rpmAndSpeed() { assertEquals(1726.0, ObdProtocol.decode(0x0C, listOf(0x1A,0xF8))!!,0.001); assertEquals(88.0,ObdProtocol.decode(0x0D,listOf(88))!!,0.001) }
 @Test fun temperatureAndVoltage() { assertEquals(90.0,ObdProtocol.decode(0x05,listOf(130))!!,0.001); assertEquals(13.8,ObdProtocol.decode(0x42,listOf(0x35,0xE8))!!,0.001) }
 @Test fun invalidDataUnavailable() { assertNull(ObdProtocol.decode(0x0C,listOf(0x10))); assertNull(ObdProtocol.decode(0x0D,listOf(300))); assertNull(ObdProtocol.decode(0x99,listOf(1))) }
 @Test fun capabilityBitset() { val m=mapOf(0 to 0x00180000); assertTrue(ObdProtocol.hasSupport(0x0C,m)); assertTrue(ObdProtocol.hasSupport(0x0D,m)); assertFalse(ObdProtocol.hasSupport(0x05,m)) }
 @Test fun parseDoesNotAcceptGarbage() { assertNull(ObdProtocol.parseHex("NO DATA")); assertEquals(listOf(0x41,0x0C,0x1A,0xF8),ObdProtocol.parseHex("41 0C 1A F8")) }
 @Test fun completeSingleMode01Reply() {
  assertEquals(listOf(0x1A,0xF8),ObdProtocol.parseMode01Reply("010C\rSEARCHING...\r41 0C 1A F8\r>",0x0C))
  assertEquals(listOf(0,0x18,0,0),ObdProtocol.parseMode01Reply("410000180000\r>",0x00))
 }
 @Test fun incompleteOrAmbiguousRepliesAreRejected() {
  listOf("410C1AF8", "410C1A>", "410C1AF800>", "410D58>", "410C1AF8\r410C1AF8>", "NO DATA\r410C1AF8>", "410C1AF8>>", "410C1AF8\rERROR>").forEach {
   assertNull(it,ObdProtocol.parseMode01Reply(it,0x0C))
  }
  assertNull(ObdProtocol.parseMode01Reply("4100001800>",0x00))
  assertNull(ObdProtocol.decode(0x0D,listOf(88,0)))
 }
}
