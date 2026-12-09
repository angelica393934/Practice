package com.bsb.newmobile.coreui.atom.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Keeps [content] in a portrait layout regardless of the window shape.
 *
 * Phones are locked to portrait through the manifest, but since Android 16 (API 36)
 * orientation locks are ignored on large screens (smallest width >= 600dp), e.g. unfolded
 * foldables and tablets. When the window is wider than it is tall, the content is
 * letterboxed to the same window rotated, so the longer side stays vertical.
 */
@Composable
fun BsbPortraitContainer(
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    letterboxColor: Color = Color.Black,
    content: @Composable () -> Unit,
) {
    if (isEnabled) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(letterboxColor),
            contentAlignment = Alignment.Center,
        ) {
            // Single content call site so navigation/saveable state survives orientation changes
            val portraitWidth =
                if (maxWidth > maxHeight) maxHeight * (maxHeight / maxWidth) else maxWidth
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(portraitWidth),
            ) {
                content()
            }
        }
    } else {
        content()
    }
}
