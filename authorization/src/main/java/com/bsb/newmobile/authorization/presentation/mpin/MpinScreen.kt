package com.bsb.newmobile.authorization.presentation.mpin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.authorization.R
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.coreui.R as coreUiR
import com.bsb.newmobile.coreui.atom.pin.BsbPinDotsIndicator
import com.bsb.newmobile.coreui.molecule.banner.BsbAlertBanner
import com.bsb.newmobile.coreui.molecule.bottomsheet.confirmation.CancelActivationBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.keypad.BsbNumericKeypad
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.shared.domain.strategy.MpinStep

@Composable
fun MpinScreen(
    state: MpinState,
    onIntent: (MpinIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState? = null
) {
    CommonUtils.TransparentStatusBarEffect(darkIcons = true)

    BsbLoadingDialog(isVisible = state.isSubmitting)

    BackHandler { onIntent(MpinIntent.OnBackClick) }

    if (state.isCancelActivationSheetVisible) {
        CancelActivationBottomSheet(
            onDismissRequest = { onIntent(MpinIntent.OnCancelActivationDismiss) },
            onConfirmClick = { onIntent(MpinIntent.OnCancelActivationConfirm) },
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
            if (!state.showTopBackgroundHeader) {
                BsbTopBar(
                    title = state.topBarTitleRes.takeIf { it != 0 }?.let { stringResource(it) }.orEmpty(),
                    variant = BsbTopBarVariant.BRANDED,
                    onBackClick = { onIntent(MpinIntent.OnBackClick) }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (state.showTopBackgroundHeader) {
                Image(
                    painter = painterResource(id = Bsb.Background.Onboarding),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    contentScale = ContentScale.FillWidth
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (state.showTopBackgroundHeader) androidx.compose.foundation.layout.PaddingValues(0.dp) else innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (state.showTopBackgroundHeader) {
                    BsbTopBar(
                        title = state.topBarTitleRes.takeIf { it != 0 }?.let { stringResource(it) }.orEmpty(),
                        variant = BsbTopBarVariant.LARGE_TITLE,
                        onBackClick = { onIntent(MpinIntent.OnBackClick) }
                    )
                    Spacer(modifier = Modifier.height(Dimension.SIZE_80))
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = Dimension.SIZE_24),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(Dimension.SIZE_32))

                        state.titleTextRes?.takeIf { it != 0 }?.let { titleRes ->
                            Text(
                                text = stringResource(titleRes),
                                style = Bsb.Font.BodyM.Bold,
                                color = Bsb.Color.Text.Neutral950,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = Dimension.SIZE_8)
                            )
                            Spacer(modifier = Modifier.height(Dimension.SIZE_32))
                        }
                    }
                }

                // 6-digit PIN Dots Indicator
                BsbPinDotsIndicator(
                    pinLength = 6,
                    currentLength = state.pinLength,
                    isError = state.isError,
                    activeColor = Bsb.Color.BG.Brand500
                )

                if (state.isError) {
                    Spacer(modifier = Modifier.height(if (state.showTopBackgroundHeader) Dimension.SIZE_16 else Dimension.SIZE_24))

                    val errorText = state.errorMessage?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.error_pin_mismatch)

                    Text(
                        text = errorText,
                        style = Bsb.Font.BodyXS.Bold,
                        color = Bsb.Color.Text.Danger500,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Warning / Privacy Alert Banner
                if (state.isBannerVisible) {
                    val bannerMsg = state.bannerMessageRes?.takeIf { it != 0 }?.let { stringResource(it) }
                    if (bannerMsg != null) {
                        val bannerTitle = state.bannerTitleRes?.takeIf { it != 0 }?.let { stringResource(it) }
                        BsbAlertBanner(
                            title = bannerTitle,
                            message = bannerMsg,
                            onDismiss = { onIntent(MpinIntent.OnDismissBanner) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimension.SIZE_24)
                        )

                        Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                    }
                }

                // Numeric Keypad
                BsbNumericKeypad(
                    onNumberClick = { onIntent(MpinIntent.OnNumberClick(it)) },
                    onDeleteClick = { onIntent(MpinIntent.OnDeleteClick) },
                    isEnabled = state.isKeypadEnabled,
                    modifier = if (state.showTopBackgroundHeader) Modifier.padding(bottom = innerPadding.calculateBottomPadding()) else Modifier
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CreateMpinScreenCreateStepPreview() {
    MpinScreen(
        state = MpinState(
            purpose = MpinPurpose.CREATE_MPIN,
            step = MpinStep.CREATE,
            currentPin = "123",
            topBarTitleRes = R.string.title_topbar_create_mpin,
            titleTextRes = R.string.title_create_mpin,
            bannerMessageRes = R.string.message_tip_create_mpin,
            isTwoStep = true
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CreateMpinScreenConfirmStepPreview() {
    MpinScreen(
        state = MpinState(
            purpose = MpinPurpose.CREATE_MPIN,
            step = MpinStep.CONFIRM,
            createdPin = "123456",
            currentPin = "",
            topBarTitleRes = R.string.title_topbar_confirm_mpin,
            titleTextRes = R.string.title_confirm_mpin,
            bannerTitleRes = coreUiR.string.title_tip_privacy,
            bannerMessageRes = coreUiR.string.message_tip_privacy,
            isTwoStep = true
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun TransferMpinScreenPreview() {
    MpinScreen(
        state = MpinState(
            purpose = MpinPurpose.TRANSFER,
            step = MpinStep.SINGLE,
            currentPin = "135",
            topBarTitleRes = R.string.title_topbar_create_mpin,
            bannerTitleRes = coreUiR.string.title_tip_privacy,
            bannerMessageRes = coreUiR.string.message_tip_privacy,
            showTopBackgroundHeader = true,
            isTwoStep = false
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun TransferMpinScreenLoadingPreview() {
    MpinScreen(
        state = MpinState(
            purpose = MpinPurpose.TRANSFER,
            step = MpinStep.SINGLE,
            currentPin = "123456",
            mpinState = ScreenState.loading(),
            topBarTitleRes = coreUiR.string.title_enter_mpin,
            bannerTitleRes = coreUiR.string.title_tip_privacy,
            bannerMessageRes = coreUiR.string.message_tip_privacy,
            showTopBackgroundHeader = true,
            isTwoStep = false
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun VirtualAccountMpinScreenPreview() {
    MpinScreen(
        state = MpinState(
            purpose = MpinPurpose.VIRTUAL_ACCOUNT,
            step = MpinStep.SINGLE,
            currentPin = "",
            topBarTitleRes = coreUiR.string.title_enter_mpin,
            bannerTitleRes = coreUiR.string.title_tip_privacy,
            bannerMessageRes = coreUiR.string.message_tip_privacy,
            showTopBackgroundHeader = true,
            isTwoStep = false
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun VirtualAccountMpinScreenErrorPreview() {
    MpinScreen(
        state = MpinState(
            purpose = MpinPurpose.VIRTUAL_ACCOUNT,
            step = MpinStep.SINGLE,
            currentPin = "123456",
            isError = true,
            errorMessage = "M-PIN yang Anda masukkan salah",
            topBarTitleRes = coreUiR.string.title_enter_mpin,
            bannerTitleRes = coreUiR.string.title_tip_privacy,
            bannerMessageRes = coreUiR.string.message_tip_privacy,
            showTopBackgroundHeader = true,
            isTwoStep = false
        ),
        onIntent = {}
    )
}
