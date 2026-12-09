package com.bsb.newmobile.coreui.molecule.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme

/**
 * Blocking loading dialog: a white circle with a circular progress indicator
 * on top of a dimmed background. Cannot be dismissed by back press or outside click.
 *
 * @param isVisible Whether the dialog is shown.
 */
@Composable
fun BsbLoadingDialog(isVisible: Boolean = true) {
    if (!isVisible) return

    Dialog(
        onDismissRequest = { /* Block dismiss while loading */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        BsbLoadingContent()
    }
}

@Composable
private fun BsbLoadingContent() {
    Box(
        modifier = Modifier
            .size(68.dp)
            .background(Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(42.dp),
            color = Bsb.Color.baseColor.primary2,
            trackColor = Bsb.Color.baseColor.primary8,
            strokeWidth = 7.dp,
            strokeCap = StrokeCap.Round,
        )
    }
}

@Preview
@Composable
private fun BsbLoadingContentPreview() {
    BsbTheme {
        BsbLoadingContent()
    }
}
