package com.bsb.newmobile.authorization.presentation.otp

import androidx.compose.foundation.Image
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.layout
import com.bsb.newmobile.shared.domain.strategy.OtpScreenLayout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ColumnScope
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
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.BsbErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.shared.domain.strategy.OtpFeedbackState
import com.bsb.newmobile.shared.domain.strategy.OtpScreenConfig
import com.bsb.newmobile.authorization.R as AuthorizationR

@Composable
fun OtpScreen(
    state: OtpState,
    onIntent: (OtpIntent) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    val displayedPhoneNumber = remember(state.maskedPhone, state.phoneNumber) {
        state.maskedPhone.ifEmpty { state.phoneNumber.maskPhoneNumber() }
    }
    val config = state.config
    val instruction = config?.let { stringResource(it.instructionRes, displayedPhoneNumber) }.orEmpty()
    val highlightColor = Bsb.Color.Text.Brand500
    val highlightPhone = config?.highlightPhone ?: false
    val highlightedInstruction = remember(instruction, displayedPhoneNumber, highlightPhone, highlightColor) {
        buildAnnotatedString {
            val matchStart = instruction.indexOf(displayedPhoneNumber)
            if (!highlightPhone || matchStart < 0 || displayedPhoneNumber.isEmpty()) {
                append(instruction)
            } else {
                append(instruction.substring(0, matchStart))
                withStyle(SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold)) {
                    append(displayedPhoneNumber)
                }
                append(instruction.substring(matchStart + displayedPhoneNumber.length))
            }
        }
    }

    state.sheet?.let { sheet ->
        val confirm = { onIntent(OtpIntent.OnSheetConfirm) }
        BsbErrorBottomSheet(
            title = stringResource(sheet.titleRes),
            description = stringResource(sheet.messageRes, *sheet.messageArgs.toTypedArray()),
            illustrationRes = Bsb.Illustration.TransferError,
            primaryButtonText = stringResource(sheet.confirmLabelRes),
            onPrimaryClick = confirm,
            onDismissRequest = confirm,
            showDragHandle = true,
        )
    }

    CommonUtils.TransparentStatusBarEffect()
    BsbLoadingDialog(isVisible = state.isVerifying || state.isResending)

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    // When the strategy prefers it, error copy comes from the API and local strings are only a fallback
    val apiErrorMessage = state.errorMessage?.takeIf { it.isNotBlank() }
    val preferredApiMessage = apiErrorMessage.takeIf { config?.preferApiErrorMessage ?: true }
    val errorMessage = when (state.feedback) {
        OtpFeedbackState.EXPIRED -> preferredApiMessage
            ?: stringResource(config?.expiredMessageRes ?: R.string.otp_expired)
        OtpFeedbackState.INVALID -> preferredApiMessage
            ?: stringResource(config?.invalidMessageRes ?: R.string.otp_invalid)
        OtpFeedbackState.SEND_FAILED -> preferredApiMessage
            ?: stringResource(config?.sendFailedMessageRes ?: R.string.otp_send_failed)
        OtpFeedbackState.ERROR -> apiErrorMessage
            ?: stringResource(AuthorizationR.string.error_general)

        OtpFeedbackState.SENT, OtpFeedbackState.VERIFIED, null -> null
    }
    val isOtpError = when (state.feedback) {
        OtpFeedbackState.INVALID, OtpFeedbackState.ERROR -> true
        OtpFeedbackState.EXPIRED -> state.otp.length == state.otpLength
        else -> false
    }
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        topBar = {
            BsbTopBar(
                title = config?.let { stringResource(it.topBarTitleRes) }.orEmpty(),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(OtpIntent.OnBackClick) },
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
            if (config?.layout == OtpScreenLayout.STANDARD) {
                StandardOtpContent(
                    state = state,
                    onIntent = onIntent,
                    instruction = highlightedInstruction,
                    errorMessage = errorMessage,
                    isOtpError = isOtpError,
                    focusRequester = focusRequester,
                )
            } else {
                LegacyOtpContent(
                    state = state,
                    onIntent = onIntent,
                    instruction = highlightedInstruction,
                    errorMessage = errorMessage,
                    isOtpError = isOtpError,
                    focusRequester = focusRequester,
                )
            }
        }
    }
}

// Original activation layout, kept as is until the activation redesign is confirmed
@Composable
private fun ColumnScope.LegacyOtpContent(
    state: OtpState,
    onIntent: (OtpIntent) -> Unit,
    instruction: AnnotatedString,
    errorMessage: String?,
    isOtpError: Boolean,
    focusRequester: FocusRequester,
) {
    val seconds = state.resendSecondsRemaining

    Spacer(modifier = Modifier.height(Dimension.SIZE_20))

    Image(
        painter = painterResource(id = Bsb.Icon.sys.otpMessage),
        contentDescription = null,
        modifier = Modifier.size(Dimension.SIZE_100),
    )

    Spacer(modifier = Modifier.height(Dimension.SIZE_20))

    Text(
        text = instruction,
        modifier = Modifier.fillMaxWidth(),
        style = Bsb.Font.BodyS.Medium.copy(
            fontSize = TextSize.SIZE_14,
            fontWeight = FontWeight.W400
        ),
        color = Bsb.Color.Text.Neutral950,
        textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(Dimension.SIZE_36))

    BsbOtpInputField(
        value = state.otp,
        onValueChange = { onIntent(OtpIntent.OnOtpChange(it)) },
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
            style = Bsb.Font.BodyXS.Bold,
            color = Bsb.Color.Text.Danger500,
            textAlign = TextAlign.Center,
        )
    }

    Spacer(modifier = Modifier.height(Dimension.SIZE_36))

    Text(
        text = "%02d:%02d".format(seconds / 60, seconds % 60),
        // Keep the timer's space so the layout doesn't shift once it hits zero
        modifier = Modifier.alpha(if (seconds > 0) 1f else 0f),
        style = Bsb.Font.BodyS.Bold,
        color = Bsb.Color.Text.Brand500,
    )

    Spacer(modifier = Modifier.height(Dimension.SIZE_40))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.otp_not_received),
            style = Bsb.Font.BodyS.Regular,
            color = Bsb.Color.Text.Neutral950,
        )

        Text(
            text = stringResource(R.string.otp_resend),
            modifier = Modifier
                .padding(start = Dimension.SIZE_6)
                .safeClickable(enabled = state.isResendEnabled) {
                    onIntent(OtpIntent.OnResendClick)
                },
            style = Bsb.Font.BodyS.Bold,
            color = if (state.isResendEnabled) Bsb.Color.Text.Brand500 else Bsb.Color.Primitive.Neutral100,
        )
    }

    Spacer(modifier = Modifier.height(Dimension.SIZE_24))
}

// Newer OTP design (transfer and future flows)
private val OTP_FIELD_OVERFLOW = 5.5.dp

@Composable
private fun ColumnScope.StandardOtpContent(
    state: OtpState,
    onIntent: (OtpIntent) -> Unit,
    instruction: AnnotatedString,
    errorMessage: String?,
    isOtpError: Boolean,
    focusRequester: FocusRequester,
) {
    val seconds = state.resendSecondsRemaining

    Spacer(modifier = Modifier.height(Dimension.SIZE_24))

    Image(
        painter = painterResource(id = Bsb.Illustration.OtpMailbox),
        contentDescription = null,
        modifier = Modifier
            .width(Dimension.SIZE_210)
            .height(Dimension.SIZE_140),
        contentScale = ContentScale.Fit,
    )

    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

    Text(
        text = instruction,
        modifier = Modifier.fillMaxWidth(),
        style = Bsb.Font.BodyS.Regular,
        color = Bsb.Color.Text.Neutral950,
        textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(Dimension.SIZE_24))

    BsbOtpInputField(
        value = state.otp,
        onValueChange = { onIntent(OtpIntent.OnOtpChange(it)) },
        digitCount = state.otpLength,
        enabled = state.isInputEnabled,
        isError = isOtpError,
        focusRequester = focusRequester,
        style = BsbOtpInputFieldStyle.Standard,
        // The design lets the boxes run slightly past the 24dp content padding
        modifier = Modifier.layout { measurable, constraints ->
            val overflow = OTP_FIELD_OVERFLOW.roundToPx()
            val width = constraints.maxWidth + overflow * 2
            val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
            layout(constraints.maxWidth, placeable.height) {
                placeable.place(-overflow, 0)
            }
        },
    )

    if (errorMessage != null) {
        Spacer(modifier = Modifier.height(Dimension.SIZE_6))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = Bsb.Icon.sys.errorFilled),
                contentDescription = null,
                tint = Bsb.Color.Icons.Danger500,
                modifier = Modifier.size(Dimension.SIZE_14),
            )

            Spacer(modifier = Modifier.width(Dimension.SIZE_4))

            Text(
                text = errorMessage,
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Danger500,
                textAlign = TextAlign.Center,
            )
        }

    }

    Spacer(modifier = Modifier.height(Dimension.SIZE_16))

    // The countdown sits where the resend action is and turns into it once it reaches zero
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.otp_not_received),
            style = Bsb.Font.BodyS.Regular,
            color = Bsb.Color.Text.Neutral950,
        )

        if (seconds > 0) {
            Text(
                text = "%02d:%02d".format(seconds / 60, seconds % 60),
                modifier = Modifier.padding(start = Dimension.SIZE_6),
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Brand500,
            )
        } else {
            Text(
                text = stringResource(R.string.otp_resend),
                modifier = Modifier
                    .padding(start = Dimension.SIZE_6)
                    .safeClickable(enabled = state.isResendEnabled) {
                        onIntent(OtpIntent.OnResendClick)
                    },
                style = Bsb.Font.BodyS.Bold,
                color = if (state.isResendEnabled) Bsb.Color.Text.Brand500 else Bsb.Color.Primitive.Neutral100,
            )
        }
    }

    Spacer(modifier = Modifier.height(Dimension.SIZE_24))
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
) = OtpState(
    config = OtpScreenConfig(
        topBarTitleRes = R.string.title_login_otp,
        instructionRes = R.string.otp_description,
        highlightPhone = true,
        invalidMessageRes = R.string.otp_invalid,
        expiredMessageRes = R.string.otp_expired,
        sendFailedMessageRes = R.string.otp_send_failed,
        preferApiErrorMessage = true,
    ),
    phoneNumber = stringResource(AuthorizationR.string.sample_phone_number),
    expirySecondsRemaining = expirySecondsRemaining,
    resendSecondsRemaining = resendSecondsRemaining,
    feedback = feedback,
)

@Preview(showBackground = true, widthDp = 393, heightDp = 720)
@Composable
private fun OtpScreenPreview() {
    BsbTheme {
        OtpScreen(
            state = previewState().copy(otp = "12"),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 720)
@Composable
private fun OtpSentPreview() {
    BsbTheme {
        OtpScreen(
            state = previewState(feedback = OtpFeedbackState.SENT),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 720)
@Composable
private fun OtpExpiredPreview() {
    BsbTheme {
        OtpScreen(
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
private fun OtpInvalidPreview() {
    BsbTheme {
        OtpScreen(
            state = previewState(feedback = OtpFeedbackState.INVALID),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 720)
@Composable
private fun OtpSendFailedPreview() {
    BsbTheme {
        OtpScreen(
            state = previewState(
                expirySecondsRemaining = 0,
                resendSecondsRemaining = 0,
                feedback = OtpFeedbackState.SEND_FAILED,
            ),
            onIntent = {},
        )
    }
}

@Composable
private fun standardPreviewState(
    resendSecondsRemaining: Int = 170,
    feedback: OtpFeedbackState? = null,
) = previewState(resendSecondsRemaining = resendSecondsRemaining, feedback = feedback).let { state ->
    state.copy(
        config = state.config?.copy(highlightPhone = false, layout = OtpScreenLayout.STANDARD),
        maskedPhone = "•••• 2331",
    )
}

@Preview(showBackground = true, widthDp = 393, heightDp = 720)
@Composable
private fun OtpStandardPreview() {
    BsbTheme {
        OtpScreen(
            state = standardPreviewState(),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 720)
@Composable
private fun OtpStandardInvalidPreview() {
    BsbTheme {
        OtpScreen(
            state = standardPreviewState(resendSecondsRemaining = 0, feedback = OtpFeedbackState.INVALID)
                .copy(otp = "666666"),
            onIntent = {},
        )
    }
}
