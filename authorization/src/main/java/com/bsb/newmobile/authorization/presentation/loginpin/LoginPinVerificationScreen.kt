package com.bsb.newmobile.authorization.presentation.loginpin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.authorization.R
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.pin.BsbPinDotsIndicator
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.keypad.BsbNumericKeypad
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun LoginPinVerificationScreen(
    state: LoginPinVerificationState,
    onIntent: (LoginPinVerificationIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = Bsb.Color.baseColor

    BsbLoadingDialog(isVisible = state.isLoginLoading)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(Dimension.SIZE_80))

        Text(
            text = stringResource(R.string.title_login_pin_verification),
            style = Bsb.Font.heading3,
            color = colors.gray950,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = Dimension.SIZE_32)
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_32))

        BsbPinDotsIndicator(
            pinLength = LoginPinVerificationViewModel.PIN_LENGTH,
            currentLength = state.pinLength,
            isError = state.isError
        )

        if (state.isError) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_24))

            Text(
                text = state.errorMessage
                    ?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.error_pin_mismatch),
                style = Bsb.Font.text6.copy(fontWeight = FontWeight.Bold),
                color = colors.red500,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimension.SIZE_32)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        BsbNumericKeypad(
            onNumberClick = { onIntent(LoginPinVerificationIntent.OnNumberClick(it)) },
            onDeleteClick = { onIntent(LoginPinVerificationIntent.OnDeleteClick) },
            isEnabled = !state.isSuccess,
            showTopShadow = false,
            bottomStartContent = if (state.isBiometricActive) {
                {
                    IconButton(
                        onClick = { onIntent(LoginPinVerificationIntent.OnBiometricClick) },
                        enabled = !state.isSuccess
                    ) {
                        Icon(
                            painter = painterResource(id = Bsb.Icon.sys.biometric),
                            contentDescription = null,
                            tint = colors.primary2,
                            modifier = Modifier.size(Dimension.SIZE_32)
                        )
                    }
                }
            } else {
                null
            }
        )

        Text(
            text = stringResource(R.string.action_login_with_password),
            style = Bsb.Font.button2,
            color = colors.primary2,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .safeClickable(role = Role.Button) {
                    onIntent(LoginPinVerificationIntent.OnLoginWithPasswordClick)
                }
                .padding(Dimension.SIZE_8)
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_32))
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun LoginPinVerificationScreenPreview() {
    LoginPinVerificationScreen(
        state = LoginPinVerificationState(currentPin = "123", isBiometricActive = true),
        onIntent = {}
    )
}
