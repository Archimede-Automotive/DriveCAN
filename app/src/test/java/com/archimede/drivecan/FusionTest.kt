package com.archimede.drivecan
import org.junit.Assert.*
import org.junit.Test
class FusionTest {
 private fun sample(origin:Origin,time:Long,quality:Quality=Quality.REAL)=Measurement("speed",42.0,"km/h",origin,time,quality)
 @Test fun prefersCan(){ val can=sample(Origin.QS8_DECODER,100);val obd=sample(Origin.OBD_STANDARD,200);assertEquals(can,Fusion.choose(listOf(can,obd),300));assertEquals(obd,Fusion.choose(listOf(can,obd),300,false)) }
 @Test fun staleFallsBack(){ val can=sample(Origin.QS8_DECODER,100);val obd=sample(Origin.OBD_STANDARD,40000);assertEquals(obd,Fusion.choose(listOf(can,obd),41000)) }
 @Test fun rejectsEstimate(){ assertNull(Fusion.choose(listOf(sample(Origin.ESTIMATED,100,Quality.ESTIMATED)),200)) }
}
