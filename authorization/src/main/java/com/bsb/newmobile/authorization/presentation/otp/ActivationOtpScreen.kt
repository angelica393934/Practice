package com.bsb.newmobile.authorization.presentation.otp

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.authorization.R as AuthorizationR

@Composable
fun ActivationOtpScreen(
    state: ActivationOtpState,
    onIntent: (ActivationOtpIntent) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val colors = Bsb.Color.baseColor
    val keyboardController = LocalSoftwareKeyboardController.current

    val displayedPhoneNumber = remember(state.maskedPhone, state.phoneNumber) {
        state.maskedPhone.ifEmpty { state.phoneNumber.maskPhoneNumber() }
    }
    val instruction = stringResource(R.string.otp_description, displayedPhoneNumber)
    val highlightedInstruction = remember(instruction, displayedPhoneNumber, colors.primary2) {
        buildAnnotatedString {
            val matchStart = instruction.indexOf(displayedPhoneNumber)
            if (matchStart < 0 || displayedPhoneNumber.isEmpty()) {
                append(instruction)
            } else {
                append(instruction.substring(0, matchStart))
                withStyle(SpanStyle(color = colors.primary2, fontWeight = FontWeight.Bold)) {
                    append(displayedPhoneNumber)
                }
                append(instruction.substring(matchStart + displayedPhoneNumber.length))
            }
        }
    }

    CommonUtils.TransparentStatusBarEffect()
    BsbLoadingDialog(isVisible = state.isVerifying || state.isResending)

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    // Error copy comes from the API; local strings are only a fallback
    val apiErrorMessage = state.errorMessage?.takeIf { it.isNotBlank() }
    val errorMessage = when (state.feedback) {
        OtpFeedbackState.EXPIRED -> apiErrorMessage ?: stringResource(R.string.otp_expired)
        OtpFeedbackState.INVALID -> apiErrorMessage ?: stringResource(R.string.otp_invalid)
        OtpFeedbackState.SEND_FAILED -> apiErrorMessage ?: stringResource(R.string.otp_send_failed)
        OtpFeedbackState.ERROR -> apiErrorMessage
            ?: stringResource(AuthorizationR.string.error_general)

        OtpFeedbackState.SENT, OtpFeedbackState.VERIFIED, null -> null
    }
    val isOtpError = when (state.feedback) {
        OtpFeedbackState.INVALID, OtpFeedbackState.ERROR -> true
        OtpFeedbackState.EXPIRED -> state.otp.length == state.otpLength
        else -> false
    }
    val seconds = state.resendSecondsRemaining

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_login_otp),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(ActivationOtpIntent.OnBackClick) },
            )
        },
        containerColor = Color.White,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimension.SIZE_24),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_20))

            Image(
                painter = painterResource(id = Bsb.Icon.sys.otpMessage),
                contentDescription = null,
                modifier = Modifier.size(Dimension.SIZE_100),
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_20))

            Text(
                text = highlightedInstruction,
                modifier = Modifier.fillMaxWidth(),
                style = Bsb.Font.text5.copy(
                    fontSize = TextSize.SIZE_14,
                    fontWeight = FontWeight.W400
                ),
                color = colors.gray950,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_36))

            BsbOtpInputField(
                value = state.otp,
                onValueChange = { onIntent(ActivationOtpIntent.OnOtpChange(it)) },
                digitCount = state.otpLength,
                enabled = state.isInputEnabled,
                isError = isOtpError,
                focusRequester = focusRequester,
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(Dimension.SIZE_8))

                Text(
                    text = errorMessage,
                    modifier = Modifier.fillMaxWidth(),
                    style = Bsb.Font.caption3,
                    color = colors.red500,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(Dimension.SIZE_36))

            Text(
                text = "%02d:%02d".format(seconds / 60, seconds % 60),
                // Keep the timer's space so the layout doesn't shift once it hits zero
                modifier = Modifier.alpha(if (seconds > 0) 1f else 0f),
                style = Bsb.Font.text6,
                color = colors.primary2,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_40))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.otp_not_received),
                    style = Bsb.Font.text4,
                    color = colors.gray950,
                )

                Text(
                    text = stringResource(R.string.otp_resend),
                    modifier = Modifier
                        .padding(start = Dimension.SIZE_6)
                        .safeClickable(enabled = state.isResendEnabled) {
                            onIntent(ActivationOtpIntent.OnResendClick)
                        },
                    style = Bsb.Font.button2.copy(fontWeight = FontWeight.Bold, fontSize = TextSize.SIZE_14),
                    color = if (state.isResendEnabled) colors.primary2 else colors.gray100,
                )
            }

            Spacer(modifier = Modifier.height(Dimension.SIZE_24))
        }
    }
}

private fun String.maskPhoneNumber(): String {
    val digits = filter { it in '0'..'9' }
    return if (digits.length > 8) {
        "${digits.take(4)} **** ${digits.takeLast(4)}"
    } else {
        this
    }
}

@Composable
private fun previewState(
    expirySecondsRemaining: Int = 180,
    resendSecondsRemaining: Int = 60,
    feedback: OtpFeedbackState? = null,
) = ActivationOtpState(
    phoneNumber = stringResource(AuthorizationR.string.sample_phone_number),
    expirySecondsRemaining = expirySecondsRemaining,
    resendSecondsRemaining = resendSecondsRemaining,
    feedback = feedback,
)

@Preview(showBackground = true, widthDp = 393, heightDp = 720)
@Composable
private fun ActivationOtpScreenPreview() {
    BsbTheme {
        ActivationOtpScreen(
            state = previewState().copy(otp = "12"),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 720)
@Composable
private fun ActivationOtpSentPreview() {
    BsbTheme {
        ActivationOtpScreen(
            state = previewState(feedback = OtpFeedbackState.SENT),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 720)
@Composable
private fun ActivationOtpExpiredPreview() {
    BsbTheme {
        ActivationOtpScreen(
            state = previewState(
                expirySecondsRemaining = 0,
                resendSecondsRemaining = 0,
                feedback = OtpFeedbackState.EXPIRED,
            ),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 720)
@Composable
private fun ActivationOtpInvalidPreview() {
    BsbTheme {
        ActivationOtpScreen(
            state = previewState(feedback = OtpFeedbackState.INVALID),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 720)
@Composable
private fun ActivationOtpSendFailedPreview() {
    BsbTheme {
        ActivationOtpScreen(
            state = previewState(
                expirySecondsRemaining = 0,
                resendSecondsRemaining = 0,
                feedback = OtpFeedbackState.SEND_FAILED,
            ),
            onIntent = {},
        )
    }
}
