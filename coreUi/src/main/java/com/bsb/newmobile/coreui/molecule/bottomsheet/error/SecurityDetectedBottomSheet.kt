package com.bsb.newmobile.coreui.molecule.bottomsheet.error

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.atom.image.FlexibleImage
import com.bsb.newmobile.coreui.atom.image.model.ImageConfig
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

/**
 * Blocks the app when a security threat (root, emulator, tampering, ...) is detected.
 * It can't be dismissed, the only way out is [onCloseAppClick].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityDetectedBottomSheet(
    message: String,
    onCloseAppClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BsbBottomSheet(
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
            confirmValueChange = { it != SheetValue.Hidden },
        ),
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false),
        showDragHandle = false,
        showCloseButton = false,
        title = null,
        primaryButtonText = stringResource(R.string.security_detected_button),
        onPrimaryClick = onCloseAppClick,
        onDismissRequest = {},
        modifier = modifier,
    ) {
        Spacer(modifier = Modifier.height(Dimension.SIZE_40))
        FlexibleImage(
            modifier = Modifier.padding(horizontal = Dimension.SIZE_66),
            style = ImageConfig.Resource(id = Bsb.Illustration.AccessDenied, contentScale = ContentScale.FillWidth)
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        Text(
            text = stringResource(R.string.security_detected_title),
            style = Bsb.Font.BodyXL.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_4))

        Text(
            text = message,
            style = Bsb.Font.BodyS.Regular,
            color = Bsb.Color.Text.Neutral400,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_14))
    }
}

@Preview(showBackground = true)
@Composable
private fun SecurityDetectedBottomSheetPreview() {
    Surface {
        SecurityDetectedBottomSheet(
            message = stringResource(R.string.preview_security_detected_message),
            onCloseAppClick = {},
        )
    }
}
