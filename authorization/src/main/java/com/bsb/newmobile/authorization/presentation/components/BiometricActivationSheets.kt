package com.bsb.newmobile.authorization.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.authorization.R
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheetButtonOrientation
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarHost
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.R as CoreUiR

/** [onContinueClick] also handles dismissal, returning the user to the biometric prompt. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiometricCancelActivationBottomSheet(
    onContinueClick: () -> Unit,
    onExitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BsbBottomSheet(
        primaryButtonText = stringResource(CoreUiR.string.action_stay_exit),
        onPrimaryClick = onExitClick,
        secondaryButtonText = stringResource(CoreUiR.string.action_cancel_logout),
        onSecondaryClick = onContinueClick,
        buttonOrientation = BsbBottomSheetButtonOrientation.HORIZONTAL,
        onDismissRequest = onContinueClick,
        modifier = modifier,
    ) {
        BiometricSheetContent(
            illustrationRes = Bsb.Illustration.ExitApp,
            title = stringResource(R.string.title_biometric_cancel_activation),
            description = stringResource(R.string.message_biometric_cancel_activation),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiometricNotSupportedBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BsbBottomSheet(
        primaryButtonText = stringResource(R.string.action_biometric_not_supported_understood),
        onPrimaryClick = onDismissRequest,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        BiometricSheetContent(
            illustrationRes = Bsb.Illustration.BiometricNotSupported,
            title = stringResource(R.string.title_biometric_not_supported),
            description = stringResource(R.string.message_biometric_not_supported),
        )
    }
}

@Composable
fun BiometricActivationErrorSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    BsbSnackbarHost(
        hostState = hostState,
        modifier = modifier,
        variant = BsbSnackbarVariant.ERROR,
    )
}

@Composable
fun biometricActivationFailedMessage(): String =
    stringResource(R.string.message_biometric_activation_failed)

@Composable
private fun ColumnScope.BiometricSheetContent(
    illustrationRes: Int,
    title: String,
    description: String,
) {
    Image(
        painter = painterResource(illustrationRes),
        contentDescription = null,
        modifier = Modifier
            .size(width = 249.dp, height = 166.dp)
            .align(Alignment.CenterHorizontally),
    )

    Spacer(modifier = Modifier.height(Dimension.SIZE_16))

    Text(
        text = title,
        style = Bsb.Font.BodyXL.Bold,
        color = Bsb.Color.Text.Neutral950,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

    Text(
        text = description,
        style = Bsb.Font.BodyS.Regular,
        color = Bsb.Color.Text.Neutral400,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}
