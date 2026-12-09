package com.bsb.newmobile.membership.presentation.common

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput

/** Invokes [onLongClick] on long press without a ripple; no-op when [onLongClick] is null. */
internal fun Modifier.onLongClick(onLongClick: (() -> Unit)?): Modifier =
    if (onLongClick == null) {
        this
    } else {
        composed {
            val currentOnLongClick by rememberUpdatedState(onLongClick)
            pointerInput(Unit) { detectTapGestures(onLongPress = { currentOnLongClick() }) }
        }
    }
