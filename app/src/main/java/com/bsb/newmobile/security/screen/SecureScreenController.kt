package com.bsb.newmobile.security.screen

import android.os.Build
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import timber.log.Timber

/**
 * Owns FLAG_SECURE on the activity window.
 *
 * - The current screen's [SecureScreenPolicy] result turns FLAG_SECURE on or off.
 * - The recents thumbnail never shows app content: API 33+ turns off recents screenshots,
 *   older APIs keep FLAG_SECURE on while the activity is paused, which blanks the thumbnail
 *   for every window of the task, bottom sheets and dialogs included.
 *
 * Compose dialogs and bottom sheets inherit FLAG_SECURE from the activity window when they open.
 */
class SecureScreenController(private val activity: ComponentActivity) : DefaultLifecycleObserver {

    // Secure until the first screen is known, e.g. a back stack restored after process death
    private var isScreenSecure = true
    private var isPaused = true

    fun attach() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.setRecentsScreenshotEnabled(false)
        }
        activity.lifecycle.addObserver(this)
        apply()
    }

    fun setScreenSecure(secure: Boolean) {
        if (isScreenSecure == secure) return
        isScreenSecure = secure
        apply()
    }

    override fun onResume(owner: LifecycleOwner) {
        isPaused = false
        apply()
    }

    override fun onPause(owner: LifecycleOwner) {
        isPaused = true
        apply()
    }

    private fun apply() {
        val hideFromRecents = isPaused && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        val secure = isScreenSecure || hideFromRecents
        val window = activity.window
        val isSet = window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0
        if (secure == isSet) return
        Timber.tag("secure-screen").d("FLAG_SECURE=$secure")
        if (secure) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}
