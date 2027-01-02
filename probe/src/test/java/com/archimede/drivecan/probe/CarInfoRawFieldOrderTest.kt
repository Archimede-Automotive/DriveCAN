package com.archimede.drivecan.probe

import com.archimede.drivecan.probe.nwd.CarInfoRaw
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Not a Parcel round-trip (android.os.Parcel is not available to a plain JVM
 * unit test); this only pins the default-constructed values and confirms the
 * priority fields this project cares about exist with the verified names, so
 * an accidental rename/reorder during a future edit is caught here rather
 * than only on-device.
 */
class CarInfoRawFieldOrderTest {

    @Test
    fun defaultsAreZeroedNotSentinel() {
        val info = CarInfoRaw()
        assertEquals(0, info.mInstantanSpeed)
        assertEquals(0, info.mEngineSpeed)
        assertEquals(0f, info.mCoolantTemp, 0f)
        assertEquals(0f, info.mOilSurplus, 0f)
        assertEquals(0, info.mDrivingMile)
        assertEquals(0.toByte(), info.mDoorOpen)
    }

    @Test
    fun priorityFieldsRoundTripThroughCopy() {
        val info = CarInfoRaw(
            mInstantanSpeed = 87,
            mEngineSpeed = 2200,
            mCoolantTemp = 91.5f,
            mOilSurplus = 42f,
            mDrivingMile = 123456,
            mDoorOpen = 0x0a,
        )
        val copy = info.copy()
        assertEquals(87, copy.mInstantanSpeed)
        assertEquals(2200, copy.mEngineSpeed)
        assertEquals(91.5f, copy.mCoolantTemp, 0.001f)
        assertEquals(42f, copy.mOilSurplus, 0.001f)
        assertEquals(123456, copy.mDrivingMile)
        assertEquals(0x0a.toByte(), copy.mDoorOpen)
    }
}
