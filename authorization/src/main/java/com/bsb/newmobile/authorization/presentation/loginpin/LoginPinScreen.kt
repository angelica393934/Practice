package com.bsb.newmobile.authorization.presentation.loginpin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.authorization.R
import com.bsb.newmobile.coreui.atom.pin.BsbPinDotsIndicator
import com.bsb.newmobile.coreui.molecule.bottomsheet.confirmation.CancelCreateLoginPinBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.keypad.BsbNumericKeypad
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun LoginPinScreen(
    state: LoginPinState,
    onIntent: (LoginPinIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState? = null
) {

    BsbLoadingDialog(isVisible = state.isSubmitting)

    BackHandler { onIntent(LoginPinIntent.OnBackClick) }

    if (state.isCancelCreatePinSheetVisible) {
        CancelCreateLoginPinBottomSheet(
            onDismissRequest = { onIntent(LoginPinIntent.OnCancelCreatePinDismiss) },
            onConfirmClick = { onIntent(LoginPinIntent.OnCancelCreatePinConfirm) },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White,
        snackbarHost = {
            if (snackbarHostState != null) {
                SnackbarHost(hostState = snackbarHostState)
            }
        },
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_enter_login_pin),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(LoginPinIntent.OnBackClick) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.padding(horizontal = Dimension.SIZE_24),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(Dimension.SIZE_32))

                val titleText = when (state.step) {
                    LoginPinStep.CREATE -> stringResource(R.string.title_create_login_pin)
                    LoginPinStep.CONFIRM -> stringResource(R.string.title_confirm_login_pin)
                }
                Text(
                    text = titleText,
                    style = Bsb.Font.BodyM.Bold,
                    color = Bsb.Color.Text.Neutral950,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = Dimension.SIZE_8)
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_32))

                BsbPinDotsIndicator(
                    pinLength = LoginPinViewModel.PIN_LENGTH,
                    currentLength = state.pinLength,
                    isError = state.isError
                )

                if (state.isError) {
                    Spacer(modifier = Modifier.height(Dimension.SIZE_24))

                    Text(
                        text = state.errorMessage
                            ?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.error_pin_mismatch),
                        style = Bsb.Font.BodyXS.Bold,
                        color = Bsb.Color.Text.Danger500,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(R.string.message_login_pin_usage),
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Neutral950,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimension.SIZE_24)
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_40))

            BsbNumericKeypad(
                onNumberClick = { onIntent(LoginPinIntent.OnNumberClick(it)) },
                onDeleteClick = { onIntent(LoginPinIntent.OnDeleteClick) },
                isEnabled = state.isKeypadEnabled
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun LoginPinScreenCreateStepPreview() {
    LoginPinScreen(
        state = LoginPinState(
            step = LoginPinStep.CREATE,
            currentPin = "123"
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun LoginPinScreenConfirmStepPreview() {
    LoginPinScreen(
        state = LoginPinState(
            step = LoginPinStep.CONFIRM,
            createdPin = "123456"
        ),
        onIntent = {}
    )
}
