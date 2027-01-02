// Wire-protocol mirror, NOT a copy of OEM source code.
//
// Package and interface name are kept identical to the real
// com.nwd.can.setting service (CanAllInOne.apk, v.26.04.09A_3.0[3000]) on
// purpose: the AIDL compiler derives the Binder interface descriptor from
// package+name ("com.nwd.can.sdk.outer.adil.ICanRemoteModelCallback"), and
// the real CanService calls Parcel.enforceInterface(DESCRIPTOR) against
// whatever token our callback Binder presents. Without this exact package
// and name the descriptor would not match and every transaction would be
// rejected by the remote side. No OEM implementation code, credential or
// identity is reused -- this file only restates the shape of the public
// wire protocol, reconstructed from disassembly (see
// /docs/NWD_CAN_BINDER_CONTRACT.md for the full verification trail).
//
// Method order below is the verified transaction order (1..4), read
// straight off ICanRemoteModelCallback$Stub.onTransact in the OEM APK.
// TPMSInfoRaw / AmpStateRaw are opaque local stand-ins: we never register
// for those two, so the real server never invokes those two transactions
// against us, and the fields are not decoded.
package com.nwd.can.sdk.outer.adil;

import com.archimede.drivecan.probe.nwd.TPMSInfoRaw;
import com.archimede.drivecan.probe.nwd.AmpStateRaw;
import com.archimede.drivecan.probe.nwd.CarInfoRaw;

interface ICanRemoteModelCallback {
    void onDistributeTpmsInfo(in TPMSInfoRaw info);
    void onDistributeAmpState(in AmpStateRaw state);
    void onDistributeCarInfo(in CarInfoRaw info);
    void onDistributeCanData(in byte[] data);
}
