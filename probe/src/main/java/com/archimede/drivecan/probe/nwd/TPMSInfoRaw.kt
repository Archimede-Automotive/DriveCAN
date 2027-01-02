package com.archimede.drivecan.probe.nwd

import android.os.Parcel
import android.os.Parcelable

/**
 * Opaque stand-in for the remote com.nwd.can.sdk.data.TPMSInfo. This probe never
 * calls addTpmsInfoCallBack, so the real server never sends us this type; the
 * class exists only so ICanRemoteModelCallback.aidl type-checks. Its field count
 * is deliberately not reconstructed (TPMS is not one of this project's target
 * data points), so it must never be read from a live Parcel.
 */
class TPMSInfoRaw() : Parcelable {
    constructor(p: Parcel) : this()

    override fun writeToParcel(p: Parcel, flags: Int) { /* never sent by this probe */ }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<TPMSInfoRaw> {
        override fun createFromParcel(p: Parcel): TPMSInfoRaw = TPMSInfoRaw(p)
        override fun newArray(size: Int): Array<TPMSInfoRaw?> = arrayOfNulls(size)
    }
}
