# Contratto Binder/AIDL verificato — com.nwd.can.setting / CanService

Ricostruito per disassemblaggio diretto di `CanAllInOne.apk` (package
`com.nwd.can.setting`, versione reale `v.26.04.09A_3.0[3000]` / versionCode
`26040930`, pulled via `adb pull` dall'autoradio OSSURET QS8 NWD G5 su
Ford Fiesta 2010), usando un disassemblatore Dalvik scritto per l'occasione
(nessuno strumento esterno disponibile offline). Nessun metodo, transaction
code, offset o unità di misura qui sotto è stato inventato: ogni riga è una
lettura diretta del bytecode `classes.dex`/`classes2.dex`.

## Meccanismo di autorizzazione reale

`CanService.onBind(Intent)` ignora completamente l'Intent ricevuto e
restituisce sempre la stessa istanza singleton ottenuta da
`AbsFeatureFactory.getAbsFeature()` (nessuna condizione su chi si collega).
L'implementazione è `CanRemote4AppFeature extends AbsFeature`. Nessun metodo
`add*CallBack`/`remove*CallBack` controlla firma, UID o pacchetto del
chiamante: fanno solo `RemoteCallbackList.register()`/`unregister()`.

L'UNICO controllo di autorizzazione nel codice è in
`initSdkCfg(String appName, String appKey, byte type, String ?)`, che
confronta due coppie fisse (`"nwdapp"`/un digest MD5, `"nwdthirdapp"`/un
altro digest MD5) e imposta un flag `initSucess`. Quel flag è letto **solo**
da `distribution([B)` (il percorso di invio comandi verso il bus CAN —
scrittura). Non serve per la sola lettura, e questo probe non lo chiama mai.

## Interfaccia esportata: `com.nwd.can.sdk.outer.adil.ICanRemote4OuterFeature`

Descriptor Binder esatto (stringa usata da `Parcel.enforceInterface`):
`"com.nwd.can.sdk.outer.adil.ICanRemote4OuterFeature"`.

Ordine dei metodi = transaction code (`IBinder.FIRST_CALL_TRANSACTION + N`
in ordine di dichiarazione), verificato leggendo il `packed-switch` di
`ICanRemote4OuterFeature$Stub->onTransact` e i metodi di
`ICanRemote4OuterFeature$Stub$Proxy`:

```
1  removeTpmsInfoCallBack(ICanRemoteModelCallback)
2  addTpmsInfoCallBack(ICanRemoteModelCallback)
3  sendAmpData(AmpState)                              [scrittura]
4  getAmpState() -> AmpState
5  removeAmpStateCallBack(ICanRemoteModelCallback)
6  addAmpStateCallBack(ICanRemoteModelCallback)
7  removeCanCarInfoCallBack(ICanRemoteModelCallback)
8  addCanCarInfoCallBack(ICanRemoteModelCallback)
9  removeCanSettingCallBack(ICanRemoteModelCallback)
10 addCanSettingCallBack(ICanRemoteModelCallback)
11 removeCanDataCallBack(ICanRemoteModelCallback)
12 addCanDataCallBack(ICanRemoteModelCallback)          <- usato dal probe
13 removeCameraCallBack(ICanRemoteModelCallback)
14 addCameraCallBack(ICanRemoteModelCallback)
15 removeCanVolumeCallBack(ICanRemoteModelCallback)
16 addCanVolumeCallBack(ICanRemoteModelCallback)
17 removeCarInfoCallBack(ICanRemoteModelCallback)       <- usato dal probe
18 addCarInfoCallBack(ICanRemoteModelCallback)           <- usato dal probe (velocità/RPM/refrigerante/carburante/porte)
19 removeRadarCallBack(ICanRemoteModelCallback)
20 addRadarCallBack(ICanRemoteModelCallback)
21 removeSWCAngleCallBack(ICanRemoteModelCallback)
22 addSWCAngleCallBack(ICanRemoteModelCallback)
23 removeDoorCallBack(ICanRemoteModelCallback)          <- usato dal probe
24 addDoorCallBack(ICanRemoteModelCallback)              <- usato dal probe
25 removeAirCallBack(ICanRemoteModelCallback)
26 addAirCallBack(ICanRemoteModelCallback)
27 getDataType([B) -> byte                              [non dichiarato nel probe]
28 getProtocalStartOffset() -> int                      [non dichiarato nel probe]
29 generateNullProtocal(byte, byte) -> byte[]            [non dichiarato nel probe]
30 doCheckSumAndWriteData2Uart4CanBox([B)                [scrittura, non dichiarato nel probe]
31 removeCallBack4Outerface(ICanRemote4OuterCallback)    [non dichiarato nel probe]
32 addCallBack4Outerface(ICanRemote4OuterCallback)       [non dichiarato nel probe]
33 initSdkCfg(String, String, byte, String)              [gate di scrittura, MAI chiamato]
34 sendCanData([B)                                       [scrittura, MAI chiamato]
```

`probe/.../ICanRemote4OuterFeature.aidl` dichiara solo le posizioni 1-26
(nello stesso ordine) per far assegnare al compilatore AIDL gli stessi
transaction code della posizione 27+ non ci servono e troncarle non
sposta nulla perché vengono dopo tutto ciò che usiamo.

## Callback: `com.nwd.can.sdk.outer.adil.ICanRemoteModelCallback`

Interfaccia che il client implementa e passa a `addCarInfoCallBack`/
`addDoorCallBack`/`addCanDataCallBack`. Transazioni verificate via
`onTransact`:

```
1 onDistributeTpmsInfo(TPMSInfo)
2 onDistributeAmpState(AmpState)
3 onDistributeCarInfo(CarInfo)
4 onDistributeCanData(byte[])
```

**Non esiste `onDistributeDoorInfo`.** Anche registrandosi con
`addDoorCallBack`, non c'è un callback dedicato alle porte sul canale
pubblico verificato: il dato porte, se arriva, arriva dentro
`CarInfo.mDoorOpen` (vedi sotto) oppure come bytestream grezzo via
`onDistributeCanData`. Per questo il probe registra **entrambi**
`addCarInfoCallBack` e `addDoorCallBack` (oltre ad `addCanDataCallBack`)
con lo stesso callback condiviso, e lascia al collaudo fisico stabilire
empiricamente quale registrazione produce cosa — nessuna assunzione
codificata su questo punto.

## `CarInfo` — layout Parcelable completo e verificato

Ordine esatto letto da `CarInfo.<init>(Parcel)` e confermato identico in
`CarInfo.writeToParcel(Parcel, int)` (142 campi, tutti i tipi primitivi
Dalvik nativi — nessuna assunzione di padding/allineamento necessaria
perché `Parcel` marshalla in sequenza senza padding implicito):

| Campo | Tipo |
|---|---|
| mDrivingMile | int |
| mDrivingMile1 | int |
| mDrivingMile2 | int |
| mDrivingMile3 | int |
| mCanDriverMileage | int |
| mCanDriverMileage2 | int |
| mCanDriverMileage3 | int |
| mElecPow1 | float |
| mElecPow2 | float |
| mElecPow3 | float |
| mElecCanDriver1 | int |
| mElecCanDriver2 | int |
| mElecCanDriver3 | int |
| mTRIPAMile | float |
| mTRIPBMile | float |
| mInstantanSpeed | int |
| mEquallySpeed | int |
| mEquallySpeed2 | int |
| mEquallySpeed3 | int |
| mSpeedUnit | byte |
| mDriverTime1 | int |
| mDriverTime2 | int |
| mDriverTime3 | int |
| mEngineSpeed | int |
| mCoolantTemp | float |
| mInstantanOil | float |
| mAverageOil | float |
| mAverageOil2 | float |
| mAverageOil3 | float |
| mOilConsumptionUnit | byte |
| mOilSurplus | float |
| mOilLowWarning | byte |
| mBatteryVoltage | float |
| mElectric | float |
| mBatteryVoltageStatus | byte |
| mBatteryCapacity | int |
| mSafetyBelt | byte |
| mFrontRightSafetyBelt | byte |
| mHandbrake | byte |
| mCleaningLiquid | byte |
| mFrontLeftDoorLock | int |
| mFrontRightDoorLock | int |
| mBackLeftDoorLock | int |
| mBackRightDoorLock | int |
| mBackDoorLock | int |
| mHighbeam | byte |
| mDippedheadlight | byte |
| mBeforeFogLamps | byte |
| mAfterFogLamps | byte |
| mRightTurnSignal | byte |
| mLeftTurnSignal | byte |
| mHazardWarningSignal | byte |
| mBigLamps | byte |
| mSmallLamps | byte |
| mLampWidthLight | byte |
| mBackLight | byte |
| mBrakeLight | byte |
| mCautionLight | byte |
| mComfurtableUnit | byte |
| mComfurtableValue | int |
| mComfurtableMax | byte |
| mCurrentMachineOil | byte |
| mMileageUnit | byte |
| mMachineOilCheckSign | byte |
| mMachineOilCheckDay | int |
| mMachineOilCheckDaySign | byte |
| mMachineOilCheckMile | int |
| mMachineOilCheckMileSign | byte |
| mTireCheckSign | byte |
| mTireCheckDay | int |
| mTireCheckDaySign | byte |
| mTireCheckMile | int |
| mTireCheckMileSign | byte |
| mCarCheckSign | byte |
| mCarCheckMonth | byte |
| mCarCheckDay | int |
| mCarCheckDaySign | byte |
| mCarCheckMile | int |
| mCarCheckMileSign | byte |
| mTempUnit | byte |
| mstrOuttemp | String |
| mstrWaterTemp | String |
| mCarInPm | int |
| mCarOutPm | int |
| mRainWipwerLevel | byte |
| mAccStatus | byte |
| mWaterTemp | float |
| mTyrePulseData | float |
| mTyrePulseData_LeftFront | float |
| mTyrePulseData_RightFront | float |
| mTyrePulseData_LeftBack | float |
| mTyrePulseData_RightBack | float |
| mCarKeyStatus | byte |
| mRoadStatus | byte |
| mTireStatus | byte |
| mDoorOpen | byte |
| mCheckEngine | byte |
| mTransmission | byte |
| mAirBag | byte |
| mAirBag2 | byte |
| mCoolantTempStatus | byte |
| mEpsStatus | byte |
| mEspStatus | byte |
| mParkingIndicator | byte |
| mGear | byte |
| mPowerLimitIndicator | byte |
| mReadyIndicator | byte |
| mChargingCableIndicator | byte |
| mChargingIndicator | byte |
| mABSIndicator | byte |
| mDriveMode | byte |
| mDrivingMode | byte |
| mInstrumentTheme | byte |
| mChargingVoltage | float |
| mChargingCurrent | float |
| mChargingPower | int |
| mSingleMileage | int |
| mEnergyRecoveryPower | int |
| mRemainingChargingTimeH | int |
| mRemainingChargingTimeM | int |
| mBatteryFailure | byte |
| mBatteryCoolantTemp | byte |
| mABSFailure | byte |
| mBUV | byte |
| mGeneralFault | byte |
| mVCUFailure | byte |
| mDriveSystemCoolantTemp | byte |
| mOPCAlarm | byte |
| mPowerChargingIndicator | byte |
| mHandbrakeFailure | byte |
| mSystemFailure | byte |
| mCruiseControl1 | byte |
| mCruiseControl2 | byte |
| mMaintenanceLight | byte |
| mLED_BLight | byte |
| mWaveLight | byte |
| mSystemWarning | byte |
| mBrakeWarning | byte |
| mBatteryTemp | float |
| mBatteryTempStr | String |
| mRecoveryLevelStr | String |
| mRecoveryLevel | byte |

Campi rilevanti per gli obiettivi prioritari del progetto (nessuna unità
di misura confermata finché non osservata su hardware):

- **RPM**: `mEngineSpeed` (int)
- **Temperatura refrigerante**: `mCoolantTemp` (float, subito dopo mEngineSpeed)
- **Carburante residuo**: `mOilSurplus` (float — nomenclatura SDK cinese-inglese:
  "oil" qui significa carburante, coerente con `mInstantanOil`/`mAverageOil*`
  come consumi istantaneo/medio, non olio motore)
- **Velocità**: `mInstantanSpeed` (istantanea), `mEquallySpeed`/`2`/`3` (medie)
- **Odometro**: candidati `mDrivingMile`/`1`/`2`/`3` e `mCanDriverMileage`/`2`/`3`
  — più varianti non ancora disambiguate, da confrontare con il contachilometri
  reale
- **Porte**: `mDoorOpen` (byte, possibile bitmask) — mapping bit NON confermato;
  `mFrontLeftDoorLock`/`mFrontRightDoorLock`/`mBackLeftDoorLock`/
  `mBackRightDoorLock`/`mBackDoorLock` sono stato di **blocco** (lock), non di
  apertura, e sono int non byte
- Nessun campo cofano (`mHoodOpen` o simile) in `CarInfo`: se disponibile,
  arriva solo via frame raw CAN (`onDistributeCanData`), coerente con il
  bitmap 0x2E a 3 byte già osservato nel checkpoint NWD-G5 di DriveHub.

## Cosa implementa DriveCAN Probe (`:probe`, applicationId
`com.archimede.drivecan.probe`)

- Bind esplicito a `com.nwd.can.setting`/`com.nwd.can.service.CanService`
  con l'action pubblica `com.nwd.can.service.impl.carcase.ACTION_CAN_SERVICE`.
- Registra `addCarInfoCallBack`, `addDoorCallBack`, `addCanDataCallBack` con
  un unico callback condiviso (`ICanRemoteModelCallback.Stub`).
- Decodifica `CarInfo` per intero (142 campi, vedi tabella sopra) e logga i
  campi prioritari; logga i byte grezzi esadecimali di ogni `onDistributeCanData`;
  conta eventi per canale ed errori.
- **Non chiama mai** `initSdkCfg`, `sendCanData`, `sendAmpData`,
  `doCheckSumAndWriteData2Uart4CanBox` (unici percorsi di scrittura/credenziale
  trovati nel servizio).
- Firma indipendente dall'OEM (stessa identità di firma di DriveCAN, diversa
  da `com.nwd.can.setting`), `applicationId` distinto, installabile in
  parallelo a DriveCAN senza toccarne IPC v2, fallback OEM o provider NWD
  (tutti rimangono esattamente come in 0.2.9).
