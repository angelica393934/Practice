package com.bsb.newmobile.coreui.molecule.dialog

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.DialogProperties
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

/**
 * Non-dismissable dialog shown when the user's session has expired.
 * The only way out is [onReLoginClick], which should send the user back to the splash screen.
 */
@Composable
fun BsbSessionExpiredDialog(
    onReLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BsbDialog(
        onDismissRequest = {},
        modifier = modifier,
        title = stringResource(id = R.string.session_expired_title),
        message = stringResource(id = R.string.session_expired_desc),
        buttonText = stringResource(id = R.string.session_expired_button),
        onButtonClick = onReLoginClick,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun BsbSessionExpiredDialogPreview() {
    BsbTheme {
        Surface(modifier = Modifier.padding(Dimension.SIZE_16)) {
            BsbSessionExpiredDialog(onReLoginClick = {})
        }
    }
}
