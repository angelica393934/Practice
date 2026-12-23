package com.bsb.newmobile.transaction.presentation.virtualaccount.input

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.button.BsbChangeButton
import com.bsb.newmobile.coreui.atom.input.BsbVirtualAccountInputField
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.BsbErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountServiceLogo

@Composable
fun VirtualAccountInputRoute(
    service: VirtualAccountInputService,
    initialSubscriberNumber: String,
    onNavigateBack: () -> Unit,
    onChangeService: (String) -> Unit,
    onNavigateToPaymentConfirmation: (VirtualAccountInquiry, String?) -> Unit,
    savedRecipientId: String? = null,
    viewModel: VirtualAccountInputViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnChangeService by rememberUpdatedState(onChangeService)
    val currentOnConfirm by rememberUpdatedState(onNavigateToPaymentConfirmation)

    LaunchedEffect(service, initialSubscriberNumber, savedRecipientId) {
        viewModel.onIntent(
            VirtualAccountInputIntent.Initialize(
                service = service,
                subscriberNumber = initialSubscriberNumber,
                savedRecipientId = savedRecipientId,
            )
        )
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                VirtualAccountInputEffect.NavigateBack -> currentOnNavigateBack()
                is VirtualAccountInputEffect.NavigateToChangeService ->
                    currentOnChangeService(effect.subscriberNumber)
                is VirtualAccountInputEffect.NavigateToPaymentConfirmation ->
                    currentOnConfirm(effect.inquiry, effect.alias)
            }
        }
    }
    VirtualAccountInputScreen(
        state = state,
        onIntent = viewModel::onIntent,
        autoFocusInput = initialSubscriberNumber.isEmpty(),
    )
}

@Composable
fun VirtualAccountInputScreen(
    state: VirtualAccountInputState,
    onIntent: (VirtualAccountInputIntent) -> Unit,
    modifier: Modifier = Modifier,
    autoFocusInput: Boolean = true,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    CommonUtils.TransparentStatusBarEffect()

    BsbLoadingDialog(isVisible = state.isLoading)

    LaunchedEffect(Unit) {
        if (autoFocusInput) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_va_input),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(VirtualAccountInputIntent.ClickBack) },
            )
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimension.SIZE_12)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.08f))
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .navigationBarsPadding()
                        .padding(
                            top = Dimension.SIZE_16,
                            start = Dimension.SIZE_24,
                            bottom = Dimension.SIZE_16,
                            end = Dimension.SIZE_24,
                        )
                ) {
                    BsbButton(
                        text = stringResource(R.string.action_va_continue),
                        variant = BsbButtonVariant.PRIMARY,
                        containerBrush = Bsb.Color.GradientButton.Primary,
                        enabled = state.isFormValid && !state.isLoading,
                        onClick = { onIntent(VirtualAccountInputIntent.CheckVa) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimension.SIZE_50),
                    )
                }
            }
        },
        containerColor = Color.White,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_20)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimension.SIZE_20),
                color = Color.White,
                border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimension.SIZE_16)
                ) {
                    Text(
                        text = stringResource(R.string.label_va_payment),
                        style = Bsb.Font.BodyS.Bold,
                        color = Bsb.Color.Text.Neutral950,
                    )

                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        VirtualAccountServiceLogo(
                            logoUrl = state.service.logoUrl,
                            categoryIconUrl = state.service.categoryIconUrl,
                            contentDescription = state.service.serviceName,
                            size = Dimension.SIZE_40,
                        )
                        Spacer(modifier = Modifier.width(Dimension.SIZE_12))
                        Text(
                            text = state.service.serviceName,
                            style = Bsb.Font.BodyS.Medium,
                            color = Bsb.Color.Text.Neutral950,
                            modifier = Modifier.weight(1f),
                        )
                        BsbChangeButton(
                            onClick = { onIntent(VirtualAccountInputIntent.ClickChangeService) },
                        )
                    }

                    Spacer(modifier = Modifier.height(Dimension.SIZE_16))
                    HorizontalDivider(color = Bsb.Color.Border.Light100, thickness = Dimension.SIZE_1)
                    Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                    Text(
                        text = stringResource(R.string.label_va_virtual_account),
                        style = Bsb.Font.BodyS.Bold,
                        color = Bsb.Color.Text.Neutral950,
                    )

                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                    BsbVirtualAccountInputField(
                        value = state.subscriberNumber,
                        onValueChange = { onIntent(VirtualAccountInputIntent.UpdateSubscriberNumber(it)) },
                        prefix = state.service.prefixCode,
                        placeholder = stringResource(R.string.hint_va_input),
                        focusRequester = focusRequester,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onIntent(VirtualAccountInputIntent.CheckVa) }),
                        isDoubleBorder = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(Dimension.SIZE_4))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(modifier = Modifier.width(Dimension.SIZE_4))
                            Icon(
                                painter = painterResource(id = Bsb.Icon.sys.info),
                                contentDescription = null,
                                tint = Bsb.Color.Icons.Info500,
                                modifier = Modifier.size(Dimension.SIZE_14),
                            )
                            Spacer(modifier = Modifier.width(Dimension.SIZE_4))
                            Text(
                                text = stringResource(R.string.hint_va_input_rest, state.service.prefixCode),
                                style = Bsb.Font.BodyXS.Medium,
                                color = Bsb.Color.Text.Neutral800,
                                )
                    }
                }
            }
        }
    }

    val inquiry = state.inquiry
    if (state.isDetailSheetVisible && inquiry != null) {
        VirtualAccountPaymentDetailBottomSheet(
            inquiry = inquiry,
            logoUrl = state.service.logoUrl,
            categoryIconUrl = state.service.categoryIconUrl,
            isSaveChecked = state.isSaveChecked,
            aliasName = state.aliasName,
            onToggleSave = { onIntent(VirtualAccountInputIntent.ToggleSave(it)) },
            onAliasChange = { onIntent(VirtualAccountInputIntent.UpdateAliasName(it)) },
            onConfirm = { onIntent(VirtualAccountInputIntent.ConfirmPayment) },
            onDismiss = { onIntent(VirtualAccountInputIntent.DismissDetailSheet) },
        )
    }

    state.inquiryError?.let { error ->
        BsbErrorBottomSheet(
            title = stringResource(error.titleRes),
            description = stringResource(error.descriptionRes),
            illustrationRes = Bsb.Illustration.TransferError,
            primaryButtonText = stringResource(error.buttonRes),
            onPrimaryClick = {
                onIntent(
                    if (error.isRetryable) VirtualAccountInputIntent.RetryCheckVa
                    else VirtualAccountInputIntent.DismissInquiryError
                )
            },
            onDismissRequest = { onIntent(VirtualAccountInputIntent.DismissInquiryError) },
        )
    }
}

@Preview(name = "Nomor VA - kosong", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountInputEmptyPreview() {
    VirtualAccountInputScreen(
        state = VirtualAccountInputState(
            isInitialized = true,
            service = VirtualAccountInputService(
                serviceCode = "VA_PAJAK_BELITUNG",
                serviceName = "Pajak Daerah Belitung",
                prefixCode = "90532",
                subscriberNumberMinLength = 10,
                subscriberNumberMaxLength = 10,
            ),
        ),
        onIntent = {},
    )
}

@Preview(name = "Nomor VA - terisi", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountInputFilledPreview() {
    VirtualAccountInputScreen(
        state = VirtualAccountInputState(
            isInitialized = true,
            service = VirtualAccountInputService(
                serviceCode = "VA_PAJAK_BELITUNG",
                serviceName = "Pajak Daerah Belitung",
                prefixCode = "90532",
                subscriberNumberMinLength = 10,
                subscriberNumberMaxLength = 10,
            ),
            subscriberNumber = "8000123456",
        ),
        onIntent = {},
    )
}
