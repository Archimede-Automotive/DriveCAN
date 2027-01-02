package com.archimede.drivecan.probe.nwd

import android.os.Parcel
import android.os.Parcelable

/**
 * Opaque stand-in for the remote com.nwd.can.sdk.data.AmpState, same rationale
 * as TPMSInfoRaw.kt. This probe never calls sendAmpData, getAmpState or
 * addAmpStateCallBack, so no live Parcel of this type is ever produced or
 * consumed by this probe.
 */
class AmpStateRaw() : Parcelable {
    constructor(p: Parcel) : this()

    override fun writeToParcel(p: Parcel, flags: Int) { /* never sent by this probe */ }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<AmpStateRaw> {
        override fun createFromParcel(p: Parcel): AmpStateRaw = AmpStateRaw(p)
        override fun newArray(size: Int): Array<AmpStateRaw?> = arrayOfNulls(size)
    }
}
