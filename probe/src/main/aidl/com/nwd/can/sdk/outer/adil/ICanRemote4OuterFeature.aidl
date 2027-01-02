// Wire-protocol mirror, NOT a copy of OEM source code. See
// ICanRemoteModelCallback.aidl for why the package/interface name is kept
// identical to the real com.nwd.can.setting service, and
// /docs/NWD_CAN_BINDER_CONTRACT.md for the disassembly that produced this
// file.
//
// Method order below is the verified transaction order (1..26), read
// straight off ICanRemote4OuterFeature$Stub.onTransact / $Stub$Proxy in the
// OEM APK. Declaring methods 1-26 in this exact order reproduces the same
// AIDL-assigned transaction codes (FIRST_CALL_TRANSACTION + N in declaration
// order) the real server expects, without needing the literal integers.
// Methods 27-34 (getDataType, getProtocalStartOffset, generateNullProtocal,
// doCheckSumAndWriteData2Uart4CanBox, add/removeCallBack4Outerface,
// initSdkCfg, sendCanData) are deliberately NOT declared: this probe is
// read-only and never calls them, and since they come strictly after
// everything we use, omitting them changes nothing for the calls we do
// make. sendAmpData/getAmpState (3-4) and every other add/removeXCallBack
// stay declared, unused, purely to hold their transaction-code slot.
package com.nwd.can.sdk.outer.adil;

import com.nwd.can.sdk.outer.adil.ICanRemoteModelCallback;
import com.archimede.drivecan.probe.nwd.AmpStateRaw;

interface ICanRemote4OuterFeature {
    void removeTpmsInfoCallBack(ICanRemoteModelCallback cb);       // 1
    void addTpmsInfoCallBack(ICanRemoteModelCallback cb);          // 2  (unused)
    void sendAmpData(in AmpStateRaw state);                       // 3  (write, unused)
    AmpStateRaw getAmpState();                                    // 4  (unused)
    void removeAmpStateCallBack(ICanRemoteModelCallback cb);      // 5  (unused)
    void addAmpStateCallBack(ICanRemoteModelCallback cb);         // 6  (unused)
    void removeCanCarInfoCallBack(ICanRemoteModelCallback cb);    // 7  (unused)
    void addCanCarInfoCallBack(ICanRemoteModelCallback cb);       // 8  (unused)
    void removeCanSettingCallBack(ICanRemoteModelCallback cb);    // 9  (unused)
    void addCanSettingCallBack(ICanRemoteModelCallback cb);       // 10 (unused)
    void removeCanDataCallBack(ICanRemoteModelCallback cb);       // 11
    void addCanDataCallBack(ICanRemoteModelCallback cb);          // 12 (used)
    void removeCameraCallBack(ICanRemoteModelCallback cb);        // 13 (unused)
    void addCameraCallBack(ICanRemoteModelCallback cb);           // 14 (unused)
    void removeCanVolumeCallBack(ICanRemoteModelCallback cb);     // 15 (unused)
    void addCanVolumeCallBack(ICanRemoteModelCallback cb);        // 16 (unused)
    void removeCarInfoCallBack(ICanRemoteModelCallback cb);       // 17
    void addCarInfoCallBack(ICanRemoteModelCallback cb);          // 18 (used)
    void removeRadarCallBack(ICanRemoteModelCallback cb);         // 19 (unused)
    void addRadarCallBack(ICanRemoteModelCallback cb);            // 20 (unused)
    void removeSWCAngleCallBack(ICanRemoteModelCallback cb);      // 21 (unused)
    void addSWCAngleCallBack(ICanRemoteModelCallback cb);         // 22 (unused)
    void removeDoorCallBack(ICanRemoteModelCallback cb);          // 23
    void addDoorCallBack(ICanRemoteModelCallback cb);             // 24 (used)
    void removeAirCallBack(ICanRemoteModelCallback cb);           // 25 (unused)
    void addAirCallBack(ICanRemoteModelCallback cb);              // 26 (unused)
}
