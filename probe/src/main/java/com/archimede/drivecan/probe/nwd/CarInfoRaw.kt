package com.archimede.drivecan.probe.nwd

import android.os.Parcel
import android.os.Parcelable

/**
 * Mirror of the remote com.nwd.can.sdk.data.CarInfo Parcelable, field-for-field,
 * reconstructed by disassembling CarInfo.<init>(Parcel) / writeToParcel in
 * CanAllInOne.apk (com.nwd.can.setting, v.26.04.09A_3.0[3000]). Field order and
 * types below are read directly off the verified bytecode -- nothing here is
 * invented. This class lives in our own package: only the two wire-protocol
 * interfaces (ICanRemote4OuterFeature / ICanRemoteModelCallback) must keep the
 * original com.nwd.can.sdk.outer.adil package+name, because that string is the
 * Binder interface descriptor the remote service enforces; this data class does
 * not need to, and deliberately does not, reuse OEM package/class identity.
 */
data class CarInfoRaw(
    val mDrivingMile: Int = 0,
    val mDrivingMile1: Int = 0,
    val mDrivingMile2: Int = 0,
    val mDrivingMile3: Int = 0,
    val mCanDriverMileage: Int = 0,
    val mCanDriverMileage2: Int = 0,
    val mCanDriverMileage3: Int = 0,
    val mElecPow1: Float = 0f,
    val mElecPow2: Float = 0f,
    val mElecPow3: Float = 0f,
    val mElecCanDriver1: Int = 0,
    val mElecCanDriver2: Int = 0,
    val mElecCanDriver3: Int = 0,
    val mTRIPAMile: Float = 0f,
    val mTRIPBMile: Float = 0f,
    val mInstantanSpeed: Int = 0,
    val mEquallySpeed: Int = 0,
    val mEquallySpeed2: Int = 0,
    val mEquallySpeed3: Int = 0,
    val mSpeedUnit: Byte = 0,
    val mDriverTime1: Int = 0,
    val mDriverTime2: Int = 0,
    val mDriverTime3: Int = 0,
    val mEngineSpeed: Int = 0,
    val mCoolantTemp: Float = 0f,
    val mInstantanOil: Float = 0f,
    val mAverageOil: Float = 0f,
    val mAverageOil2: Float = 0f,
    val mAverageOil3: Float = 0f,
    val mOilConsumptionUnit: Byte = 0,
    val mOilSurplus: Float = 0f,
    val mOilLowWarning: Byte = 0,
    val mBatteryVoltage: Float = 0f,
    val mElectric: Float = 0f,
    val mBatteryVoltageStatus: Byte = 0,
    val mBatteryCapacity: Int = 0,
    val mSafetyBelt: Byte = 0,
    val mFrontRightSafetyBelt: Byte = 0,
    val mHandbrake: Byte = 0,
    val mCleaningLiquid: Byte = 0,
    val mFrontLeftDoorLock: Int = 0,
    val mFrontRightDoorLock: Int = 0,
    val mBackLeftDoorLock: Int = 0,
    val mBackRightDoorLock: Int = 0,
    val mBackDoorLock: Int = 0,
    val mHighbeam: Byte = 0,
    val mDippedheadlight: Byte = 0,
    val mBeforeFogLamps: Byte = 0,
    val mAfterFogLamps: Byte = 0,
    val mRightTurnSignal: Byte = 0,
    val mLeftTurnSignal: Byte = 0,
    val mHazardWarningSignal: Byte = 0,
    val mBigLamps: Byte = 0,
    val mSmallLamps: Byte = 0,
    val mLampWidthLight: Byte = 0,
    val mBackLight: Byte = 0,
    val mBrakeLight: Byte = 0,
    val mCautionLight: Byte = 0,
    val mComfurtableUnit: Byte = 0,
    val mComfurtableValue: Int = 0,
    val mComfurtableMax: Byte = 0,
    val mCurrentMachineOil: Byte = 0,
    val mMileageUnit: Byte = 0,
    val mMachineOilCheckSign: Byte = 0,
    val mMachineOilCheckDay: Int = 0,
    val mMachineOilCheckDaySign: Byte = 0,
    val mMachineOilCheckMile: Int = 0,
    val mMachineOilCheckMileSign: Byte = 0,
    val mTireCheckSign: Byte = 0,
    val mTireCheckDay: Int = 0,
    val mTireCheckDaySign: Byte = 0,
    val mTireCheckMile: Int = 0,
    val mTireCheckMileSign: Byte = 0,
    val mCarCheckSign: Byte = 0,
    val mCarCheckMonth: Byte = 0,
    val mCarCheckDay: Int = 0,
    val mCarCheckDaySign: Byte = 0,
    val mCarCheckMile: Int = 0,
    val mCarCheckMileSign: Byte = 0,
    val mTempUnit: Byte = 0,
    val mstrOuttemp: String? = null,
    val mstrWaterTemp: String? = null,
    val mCarInPm: Int = 0,
    val mCarOutPm: Int = 0,
    val mRainWipwerLevel: Byte = 0,
    val mAccStatus: Byte = 0,
    val mWaterTemp: Float = 0f,
    val mTyrePulseData: Float = 0f,
    val mTyrePulseData_LeftFront: Float = 0f,
    val mTyrePulseData_RightFront: Float = 0f,
    val mTyrePulseData_LeftBack: Float = 0f,
    val mTyrePulseData_RightBack: Float = 0f,
    val mCarKeyStatus: Byte = 0,
    val mRoadStatus: Byte = 0,
    val mTireStatus: Byte = 0,
    val mDoorOpen: Byte = 0,
    val mCheckEngine: Byte = 0,
    val mTransmission: Byte = 0,
    val mAirBag: Byte = 0,
    val mAirBag2: Byte = 0,
    val mCoolantTempStatus: Byte = 0,
    val mEpsStatus: Byte = 0,
    val mEspStatus: Byte = 0,
    val mParkingIndicator: Byte = 0,
    val mGear: Byte = 0,
    val mPowerLimitIndicator: Byte = 0,
    val mReadyIndicator: Byte = 0,
    val mChargingCableIndicator: Byte = 0,
    val mChargingIndicator: Byte = 0,
    val mABSIndicator: Byte = 0,
    val mDriveMode: Byte = 0,
    val mDrivingMode: Byte = 0,
    val mInstrumentTheme: Byte = 0,
    val mChargingVoltage: Float = 0f,
    val mChargingCurrent: Float = 0f,
    val mChargingPower: Int = 0,
    val mSingleMileage: Int = 0,
    val mEnergyRecoveryPower: Int = 0,
    val mRemainingChargingTimeH: Int = 0,
    val mRemainingChargingTimeM: Int = 0,
    val mBatteryFailure: Byte = 0,
    val mBatteryCoolantTemp: Byte = 0,
    val mABSFailure: Byte = 0,
    val mBUV: Byte = 0,
    val mGeneralFault: Byte = 0,
    val mVCUFailure: Byte = 0,
    val mDriveSystemCoolantTemp: Byte = 0,
    val mOPCAlarm: Byte = 0,
    val mPowerChargingIndicator: Byte = 0,
    val mHandbrakeFailure: Byte = 0,
    val mSystemFailure: Byte = 0,
    val mCruiseControl1: Byte = 0,
    val mCruiseControl2: Byte = 0,
    val mMaintenanceLight: Byte = 0,
    val mLED_BLight: Byte = 0,
    val mWaveLight: Byte = 0,
    val mSystemWarning: Byte = 0,
    val mBrakeWarning: Byte = 0,
    val mBatteryTemp: Float = 0f,
    val mBatteryTempStr: String? = null,
    val mRecoveryLevelStr: String? = null,
    val mRecoveryLevel: Byte = 0,
) : Parcelable {

    override fun writeToParcel(p: Parcel, flags: Int) {
        p.writeInt(mDrivingMile)
        p.writeInt(mDrivingMile1)
        p.writeInt(mDrivingMile2)
        p.writeInt(mDrivingMile3)
        p.writeInt(mCanDriverMileage)
        p.writeInt(mCanDriverMileage2)
        p.writeInt(mCanDriverMileage3)
        p.writeFloat(mElecPow1)
        p.writeFloat(mElecPow2)
        p.writeFloat(mElecPow3)
        p.writeInt(mElecCanDriver1)
        p.writeInt(mElecCanDriver2)
        p.writeInt(mElecCanDriver3)
        p.writeFloat(mTRIPAMile)
        p.writeFloat(mTRIPBMile)
        p.writeInt(mInstantanSpeed)
        p.writeInt(mEquallySpeed)
        p.writeInt(mEquallySpeed2)
        p.writeInt(mEquallySpeed3)
        p.writeByte(mSpeedUnit)
        p.writeInt(mDriverTime1)
        p.writeInt(mDriverTime2)
        p.writeInt(mDriverTime3)
        p.writeInt(mEngineSpeed)
        p.writeFloat(mCoolantTemp)
        p.writeFloat(mInstantanOil)
        p.writeFloat(mAverageOil)
        p.writeFloat(mAverageOil2)
        p.writeFloat(mAverageOil3)
        p.writeByte(mOilConsumptionUnit)
        p.writeFloat(mOilSurplus)
        p.writeByte(mOilLowWarning)
        p.writeFloat(mBatteryVoltage)
        p.writeFloat(mElectric)
        p.writeByte(mBatteryVoltageStatus)
        p.writeInt(mBatteryCapacity)
        p.writeByte(mSafetyBelt)
        p.writeByte(mFrontRightSafetyBelt)
        p.writeByte(mHandbrake)
        p.writeByte(mCleaningLiquid)
        p.writeInt(mFrontLeftDoorLock)
        p.writeInt(mFrontRightDoorLock)
        p.writeInt(mBackLeftDoorLock)
        p.writeInt(mBackRightDoorLock)
        p.writeInt(mBackDoorLock)
        p.writeByte(mHighbeam)
        p.writeByte(mDippedheadlight)
        p.writeByte(mBeforeFogLamps)
        p.writeByte(mAfterFogLamps)
        p.writeByte(mRightTurnSignal)
        p.writeByte(mLeftTurnSignal)
        p.writeByte(mHazardWarningSignal)
        p.writeByte(mBigLamps)
        p.writeByte(mSmallLamps)
        p.writeByte(mLampWidthLight)
        p.writeByte(mBackLight)
        p.writeByte(mBrakeLight)
        p.writeByte(mCautionLight)
        p.writeByte(mComfurtableUnit)
        p.writeInt(mComfurtableValue)
        p.writeByte(mComfurtableMax)
        p.writeByte(mCurrentMachineOil)
        p.writeByte(mMileageUnit)
        p.writeByte(mMachineOilCheckSign)
        p.writeInt(mMachineOilCheckDay)
        p.writeByte(mMachineOilCheckDaySign)
        p.writeInt(mMachineOilCheckMile)
        p.writeByte(mMachineOilCheckMileSign)
        p.writeByte(mTireCheckSign)
        p.writeInt(mTireCheckDay)
        p.writeByte(mTireCheckDaySign)
        p.writeInt(mTireCheckMile)
        p.writeByte(mTireCheckMileSign)
        p.writeByte(mCarCheckSign)
        p.writeByte(mCarCheckMonth)
        p.writeInt(mCarCheckDay)
        p.writeByte(mCarCheckDaySign)
        p.writeInt(mCarCheckMile)
        p.writeByte(mCarCheckMileSign)
        p.writeByte(mTempUnit)
        p.writeString(mstrOuttemp)
        p.writeString(mstrWaterTemp)
        p.writeInt(mCarInPm)
        p.writeInt(mCarOutPm)
        p.writeByte(mRainWipwerLevel)
        p.writeByte(mAccStatus)
        p.writeFloat(mWaterTemp)
        p.writeFloat(mTyrePulseData)
        p.writeFloat(mTyrePulseData_LeftFront)
        p.writeFloat(mTyrePulseData_RightFront)
        p.writeFloat(mTyrePulseData_LeftBack)
        p.writeFloat(mTyrePulseData_RightBack)
        p.writeByte(mCarKeyStatus)
        p.writeByte(mRoadStatus)
        p.writeByte(mTireStatus)
        p.writeByte(mDoorOpen)
        p.writeByte(mCheckEngine)
        p.writeByte(mTransmission)
        p.writeByte(mAirBag)
        p.writeByte(mAirBag2)
        p.writeByte(mCoolantTempStatus)
        p.writeByte(mEpsStatus)
        p.writeByte(mEspStatus)
        p.writeByte(mParkingIndicator)
        p.writeByte(mGear)
        p.writeByte(mPowerLimitIndicator)
        p.writeByte(mReadyIndicator)
        p.writeByte(mChargingCableIndicator)
        p.writeByte(mChargingIndicator)
        p.writeByte(mABSIndicator)
        p.writeByte(mDriveMode)
        p.writeByte(mDrivingMode)
        p.writeByte(mInstrumentTheme)
        p.writeFloat(mChargingVoltage)
        p.writeFloat(mChargingCurrent)
        p.writeInt(mChargingPower)
        p.writeInt(mSingleMileage)
        p.writeInt(mEnergyRecoveryPower)
        p.writeInt(mRemainingChargingTimeH)
        p.writeInt(mRemainingChargingTimeM)
        p.writeByte(mBatteryFailure)
        p.writeByte(mBatteryCoolantTemp)
        p.writeByte(mABSFailure)
        p.writeByte(mBUV)
        p.writeByte(mGeneralFault)
        p.writeByte(mVCUFailure)
        p.writeByte(mDriveSystemCoolantTemp)
        p.writeByte(mOPCAlarm)
        p.writeByte(mPowerChargingIndicator)
        p.writeByte(mHandbrakeFailure)
        p.writeByte(mSystemFailure)
        p.writeByte(mCruiseControl1)
        p.writeByte(mCruiseControl2)
        p.writeByte(mMaintenanceLight)
        p.writeByte(mLED_BLight)
        p.writeByte(mWaveLight)
        p.writeByte(mSystemWarning)
        p.writeByte(mBrakeWarning)
        p.writeFloat(mBatteryTemp)
        p.writeString(mBatteryTempStr)
        p.writeString(mRecoveryLevelStr)
        p.writeByte(mRecoveryLevel)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<CarInfoRaw> {
        override fun createFromParcel(p: Parcel): CarInfoRaw {
            // Read order MUST exactly match the verified field order above;
            // this is the same order as CarInfo.<init>(Parcel) in the OEM APK.
            val mDrivingMile = p.readInt()
            val mDrivingMile1 = p.readInt()
            val mDrivingMile2 = p.readInt()
            val mDrivingMile3 = p.readInt()
            val mCanDriverMileage = p.readInt()
            val mCanDriverMileage2 = p.readInt()
            val mCanDriverMileage3 = p.readInt()
            val mElecPow1 = p.readFloat()
            val mElecPow2 = p.readFloat()
            val mElecPow3 = p.readFloat()
            val mElecCanDriver1 = p.readInt()
            val mElecCanDriver2 = p.readInt()
            val mElecCanDriver3 = p.readInt()
            val mTRIPAMile = p.readFloat()
            val mTRIPBMile = p.readFloat()
            val mInstantanSpeed = p.readInt()
            val mEquallySpeed = p.readInt()
            val mEquallySpeed2 = p.readInt()
            val mEquallySpeed3 = p.readInt()
            val mSpeedUnit = p.readByte()
            val mDriverTime1 = p.readInt()
            val mDriverTime2 = p.readInt()
            val mDriverTime3 = p.readInt()
            val mEngineSpeed = p.readInt()
            val mCoolantTemp = p.readFloat()
            val mInstantanOil = p.readFloat()
            val mAverageOil = p.readFloat()
            val mAverageOil2 = p.readFloat()
            val mAverageOil3 = p.readFloat()
            val mOilConsumptionUnit = p.readByte()
            val mOilSurplus = p.readFloat()
            val mOilLowWarning = p.readByte()
            val mBatteryVoltage = p.readFloat()
            val mElectric = p.readFloat()
            val mBatteryVoltageStatus = p.readByte()
            val mBatteryCapacity = p.readInt()
            val mSafetyBelt = p.readByte()
            val mFrontRightSafetyBelt = p.readByte()
            val mHandbrake = p.readByte()
            val mCleaningLiquid = p.readByte()
            val mFrontLeftDoorLock = p.readInt()
            val mFrontRightDoorLock = p.readInt()
            val mBackLeftDoorLock = p.readInt()
            val mBackRightDoorLock = p.readInt()
            val mBackDoorLock = p.readInt()
            val mHighbeam = p.readByte()
            val mDippedheadlight = p.readByte()
            val mBeforeFogLamps = p.readByte()
            val mAfterFogLamps = p.readByte()
            val mRightTurnSignal = p.readByte()
            val mLeftTurnSignal = p.readByte()
            val mHazardWarningSignal = p.readByte()
            val mBigLamps = p.readByte()
            val mSmallLamps = p.readByte()
            val mLampWidthLight = p.readByte()
            val mBackLight = p.readByte()
            val mBrakeLight = p.readByte()
            val mCautionLight = p.readByte()
            val mComfurtableUnit = p.readByte()
            val mComfurtableValue = p.readInt()
            val mComfurtableMax = p.readByte()
            val mCurrentMachineOil = p.readByte()
            val mMileageUnit = p.readByte()
            val mMachineOilCheckSign = p.readByte()
            val mMachineOilCheckDay = p.readInt()
            val mMachineOilCheckDaySign = p.readByte()
            val mMachineOilCheckMile = p.readInt()
            val mMachineOilCheckMileSign = p.readByte()
            val mTireCheckSign = p.readByte()
            val mTireCheckDay = p.readInt()
            val mTireCheckDaySign = p.readByte()
            val mTireCheckMile = p.readInt()
            val mTireCheckMileSign = p.readByte()
            val mCarCheckSign = p.readByte()
            val mCarCheckMonth = p.readByte()
            val mCarCheckDay = p.readInt()
            val mCarCheckDaySign = p.readByte()
            val mCarCheckMile = p.readInt()
            val mCarCheckMileSign = p.readByte()
            val mTempUnit = p.readByte()
            val mstrOuttemp = p.readString()
            val mstrWaterTemp = p.readString()
            val mCarInPm = p.readInt()
            val mCarOutPm = p.readInt()
            val mRainWipwerLevel = p.readByte()
            val mAccStatus = p.readByte()
            val mWaterTemp = p.readFloat()
            val mTyrePulseData = p.readFloat()
            val mTyrePulseData_LeftFront = p.readFloat()
            val mTyrePulseData_RightFront = p.readFloat()
            val mTyrePulseData_LeftBack = p.readFloat()
            val mTyrePulseData_RightBack = p.readFloat()
            val mCarKeyStatus = p.readByte()
            val mRoadStatus = p.readByte()
            val mTireStatus = p.readByte()
            val mDoorOpen = p.readByte()
            val mCheckEngine = p.readByte()
            val mTransmission = p.readByte()
            val mAirBag = p.readByte()
            val mAirBag2 = p.readByte()
            val mCoolantTempStatus = p.readByte()
            val mEpsStatus = p.readByte()
            val mEspStatus = p.readByte()
            val mParkingIndicator = p.readByte()
            val mGear = p.readByte()
            val mPowerLimitIndicator = p.readByte()
            val mReadyIndicator = p.readByte()
            val mChargingCableIndicator = p.readByte()
            val mChargingIndicator = p.readByte()
            val mABSIndicator = p.readByte()
            val mDriveMode = p.readByte()
            val mDrivingMode = p.readByte()
            val mInstrumentTheme = p.readByte()
            val mChargingVoltage = p.readFloat()
            val mChargingCurrent = p.readFloat()
            val mChargingPower = p.readInt()
            val mSingleMileage = p.readInt()
            val mEnergyRecoveryPower = p.readInt()
            val mRemainingChargingTimeH = p.readInt()
            val mRemainingChargingTimeM = p.readInt()
            val mBatteryFailure = p.readByte()
            val mBatteryCoolantTemp = p.readByte()
            val mABSFailure = p.readByte()
            val mBUV = p.readByte()
            val mGeneralFault = p.readByte()
            val mVCUFailure = p.readByte()
            val mDriveSystemCoolantTemp = p.readByte()
            val mOPCAlarm = p.readByte()
            val mPowerChargingIndicator = p.readByte()
            val mHandbrakeFailure = p.readByte()
            val mSystemFailure = p.readByte()
            val mCruiseControl1 = p.readByte()
            val mCruiseControl2 = p.readByte()
            val mMaintenanceLight = p.readByte()
            val mLED_BLight = p.readByte()
            val mWaveLight = p.readByte()
            val mSystemWarning = p.readByte()
            val mBrakeWarning = p.readByte()
            val mBatteryTemp = p.readFloat()
            val mBatteryTempStr = p.readString()
            val mRecoveryLevelStr = p.readString()
            val mRecoveryLevel = p.readByte()
            return CarInfoRaw(
                mDrivingMile = mDrivingMile,
                mDrivingMile1 = mDrivingMile1,
                mDrivingMile2 = mDrivingMile2,
                mDrivingMile3 = mDrivingMile3,
                mCanDriverMileage = mCanDriverMileage,
                mCanDriverMileage2 = mCanDriverMileage2,
                mCanDriverMileage3 = mCanDriverMileage3,
                mElecPow1 = mElecPow1,
                mElecPow2 = mElecPow2,
                mElecPow3 = mElecPow3,
                mElecCanDriver1 = mElecCanDriver1,
                mElecCanDriver2 = mElecCanDriver2,
                mElecCanDriver3 = mElecCanDriver3,
                mTRIPAMile = mTRIPAMile,
                mTRIPBMile = mTRIPBMile,
                mInstantanSpeed = mInstantanSpeed,
                mEquallySpeed = mEquallySpeed,
                mEquallySpeed2 = mEquallySpeed2,
                mEquallySpeed3 = mEquallySpeed3,
                mSpeedUnit = mSpeedUnit,
                mDriverTime1 = mDriverTime1,
                mDriverTime2 = mDriverTime2,
                mDriverTime3 = mDriverTime3,
                mEngineSpeed = mEngineSpeed,
                mCoolantTemp = mCoolantTemp,
                mInstantanOil = mInstantanOil,
                mAverageOil = mAverageOil,
                mAverageOil2 = mAverageOil2,
                mAverageOil3 = mAverageOil3,
                mOilConsumptionUnit = mOilConsumptionUnit,
                mOilSurplus = mOilSurplus,
                mOilLowWarning = mOilLowWarning,
                mBatteryVoltage = mBatteryVoltage,
                mElectric = mElectric,
                mBatteryVoltageStatus = mBatteryVoltageStatus,
                mBatteryCapacity = mBatteryCapacity,
                mSafetyBelt = mSafetyBelt,
                mFrontRightSafetyBelt = mFrontRightSafetyBelt,
                mHandbrake = mHandbrake,
                mCleaningLiquid = mCleaningLiquid,
                mFrontLeftDoorLock = mFrontLeftDoorLock,
                mFrontRightDoorLock = mFrontRightDoorLock,
                mBackLeftDoorLock = mBackLeftDoorLock,
                mBackRightDoorLock = mBackRightDoorLock,
                mBackDoorLock = mBackDoorLock,
                mHighbeam = mHighbeam,
                mDippedheadlight = mDippedheadlight,
                mBeforeFogLamps = mBeforeFogLamps,
                mAfterFogLamps = mAfterFogLamps,
                mRightTurnSignal = mRightTurnSignal,
                mLeftTurnSignal = mLeftTurnSignal,
                mHazardWarningSignal = mHazardWarningSignal,
                mBigLamps = mBigLamps,
                mSmallLamps = mSmallLamps,
                mLampWidthLight = mLampWidthLight,
                mBackLight = mBackLight,
                mBrakeLight = mBrakeLight,
                mCautionLight = mCautionLight,
                mComfurtableUnit = mComfurtableUnit,
                mComfurtableValue = mComfurtableValue,
                mComfurtableMax = mComfurtableMax,
                mCurrentMachineOil = mCurrentMachineOil,
                mMileageUnit = mMileageUnit,
                mMachineOilCheckSign = mMachineOilCheckSign,
                mMachineOilCheckDay = mMachineOilCheckDay,
                mMachineOilCheckDaySign = mMachineOilCheckDaySign,
                mMachineOilCheckMile = mMachineOilCheckMile,
                mMachineOilCheckMileSign = mMachineOilCheckMileSign,
                mTireCheckSign = mTireCheckSign,
                mTireCheckDay = mTireCheckDay,
                mTireCheckDaySign = mTireCheckDaySign,
                mTireCheckMile = mTireCheckMile,
                mTireCheckMileSign = mTireCheckMileSign,
                mCarCheckSign = mCarCheckSign,
                mCarCheckMonth = mCarCheckMonth,
                mCarCheckDay = mCarCheckDay,
                mCarCheckDaySign = mCarCheckDaySign,
                mCarCheckMile = mCarCheckMile,
                mCarCheckMileSign = mCarCheckMileSign,
                mTempUnit = mTempUnit,
                mstrOuttemp = mstrOuttemp,
                mstrWaterTemp = mstrWaterTemp,
                mCarInPm = mCarInPm,
                mCarOutPm = mCarOutPm,
                mRainWipwerLevel = mRainWipwerLevel,
                mAccStatus = mAccStatus,
                mWaterTemp = mWaterTemp,
                mTyrePulseData = mTyrePulseData,
                mTyrePulseData_LeftFront = mTyrePulseData_LeftFront,
                mTyrePulseData_RightFront = mTyrePulseData_RightFront,
                mTyrePulseData_LeftBack = mTyrePulseData_LeftBack,
                mTyrePulseData_RightBack = mTyrePulseData_RightBack,
                mCarKeyStatus = mCarKeyStatus,
                mRoadStatus = mRoadStatus,
                mTireStatus = mTireStatus,
                mDoorOpen = mDoorOpen,
                mCheckEngine = mCheckEngine,
                mTransmission = mTransmission,
                mAirBag = mAirBag,
                mAirBag2 = mAirBag2,
                mCoolantTempStatus = mCoolantTempStatus,
                mEpsStatus = mEpsStatus,
                mEspStatus = mEspStatus,
                mParkingIndicator = mParkingIndicator,
                mGear = mGear,
                mPowerLimitIndicator = mPowerLimitIndicator,
                mReadyIndicator = mReadyIndicator,
                mChargingCableIndicator = mChargingCableIndicator,
                mChargingIndicator = mChargingIndicator,
                mABSIndicator = mABSIndicator,
                mDriveMode = mDriveMode,
                mDrivingMode = mDrivingMode,
                mInstrumentTheme = mInstrumentTheme,
                mChargingVoltage = mChargingVoltage,
                mChargingCurrent = mChargingCurrent,
                mChargingPower = mChargingPower,
                mSingleMileage = mSingleMileage,
                mEnergyRecoveryPower = mEnergyRecoveryPower,
                mRemainingChargingTimeH = mRemainingChargingTimeH,
                mRemainingChargingTimeM = mRemainingChargingTimeM,
                mBatteryFailure = mBatteryFailure,
                mBatteryCoolantTemp = mBatteryCoolantTemp,
                mABSFailure = mABSFailure,
                mBUV = mBUV,
                mGeneralFault = mGeneralFault,
                mVCUFailure = mVCUFailure,
                mDriveSystemCoolantTemp = mDriveSystemCoolantTemp,
                mOPCAlarm = mOPCAlarm,
                mPowerChargingIndicator = mPowerChargingIndicator,
                mHandbrakeFailure = mHandbrakeFailure,
                mSystemFailure = mSystemFailure,
                mCruiseControl1 = mCruiseControl1,
                mCruiseControl2 = mCruiseControl2,
                mMaintenanceLight = mMaintenanceLight,
                mLED_BLight = mLED_BLight,
                mWaveLight = mWaveLight,
                mSystemWarning = mSystemWarning,
                mBrakeWarning = mBrakeWarning,
                mBatteryTemp = mBatteryTemp,
                mBatteryTempStr = mBatteryTempStr,
                mRecoveryLevelStr = mRecoveryLevelStr,
                mRecoveryLevel = mRecoveryLevel,
            )
        }

        override fun newArray(size: Int): Array<CarInfoRaw?> = arrayOfNulls(size)
    }
}
