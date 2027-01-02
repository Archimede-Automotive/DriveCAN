package com.archimede.drivecan.probe.nwd;

// Opaque placeholder, same rationale as TPMSInfoRaw.aidl: AmpState is only
// referenced because sendAmpData/getAmpState sit between positions 3-6 of the
// verified transaction table and must stay declared, in order, to keep every
// later transaction code (addCarInfoCallBack=18, addDoorCallBack=24, ...)
// aligned with the real CanService. This probe never calls sendAmpData,
// getAmpState or addAmpStateCallBack.
parcelable AmpStateRaw;
