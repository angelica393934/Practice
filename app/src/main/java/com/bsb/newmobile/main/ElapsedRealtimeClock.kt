package com.bsb.newmobile.main

import android.os.SystemClock
import javax.inject.Inject

/** Keeps counting while the device sleeps, unlike coroutine delays and wall-clock edits. */
class ElapsedRealtimeClock @Inject constructor() {
    fun now(): Long = SystemClock.elapsedRealtime()
}
