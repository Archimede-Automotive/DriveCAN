package com.archimede.drivecan.probe.nwd;

// Opaque placeholder. We do not register addTpmsInfoCallBack (TPMS is not one of
// the project's priority data points), so the real com.nwd.can.sdk.data.TPMSInfo
// payload is never decoded or even delivered to this type at runtime. It exists
// only so the ICanRemoteModelCallback interface (which we must declare in full,
// see ICanRemoteModelCallback.aidl) type-checks and compiles.
parcelable TPMSInfoRaw;
