package com.bsb.newmobile.coreui.interaction

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/** Called when the user touches a surface marked with [trackUserInteraction]. */
val LocalOnUserInteraction = staticCompositionLocalOf<() -> Unit> { {} }

/**
 * Reports touches on content in its own window (dialogs, bottom sheets, menus), which never reach
 * Activity.onUserInteraction. Only observes, so the content still receives every touch.
 */
@Composable
fun Modifier.trackUserInteraction(): Modifier {
    val onUserInteraction by rememberUpdatedState(LocalOnUserInteraction.current)
    return pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            onUserInteraction()
        }
    }
}
