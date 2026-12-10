package com.bsb.newmobile.security.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

/**
 * Covers the app content with the brand screen whenever the activity is not resumed
 * (minimized, app switcher, split screen focus loss), so the content is hidden during the
 * minimize animation and on launchers that ignore the recents flags.
 */
@Composable
fun PrivacyOverlay(modifier: Modifier = Modifier) {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    if (!lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
        PrivacyOverlayContent(modifier)
    }
}

@Composable
private fun PrivacyOverlayContent(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            // Swallow touches so nothing underneath reacts while hidden
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = Bsb.Icon.sys.bsbLogo),
            contentDescription = null,
            modifier = Modifier.width(Dimension.SIZE_200),
        )
    }
}

@Preview
@Composable
private fun PrivacyOverlayPreview() {
    PrivacyOverlayContent()
}
