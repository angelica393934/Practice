package com.bsb.newmobile.transaction.presentation.virtualaccount.payment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.coreui.BsbSavingInfoCardMask
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.input.BsbPriceInputField
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.pulltorefresh.BsbPullToRefreshBox
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.navigation.VirtualAccountPaymentDetailDestination
import com.bsb.newmobile.transaction.presentation.virtualaccount.payment.components.VirtualAccountAdminFeeRow
import com.bsb.newmobile.transaction.presentation.virtualaccount.payment.components.VirtualAccountDestinationCard
import com.bsb.newmobile.transaction.presentation.virtualaccount.payment.components.VirtualAccountErrorHint
import com.bsb.newmobile.transaction.presentation.virtualaccount.payment.components.VirtualAccountFixedAmount
import com.bsb.newmobile.transaction.presentation.virtualaccount.payment.components.VirtualAccountSourceAccountBottomSheet
import com.bsb.newmobile.transaction.presentation.virtualaccount.payment.components.toGroupedString

@Composable
fun VirtualAccountPaymentDetailRoute(
    destination: VirtualAccountPaymentDetailDestination,
    onNavigateBack: () -> Unit,
    onNavigateToPaymentConfirmation: (VirtualAccountPaymentDetailEffect.NavigateToPaymentConfirmation) -> Unit,
    viewModel: VirtualAccountPaymentDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnConfirm by rememberUpdatedState(onNavigateToPaymentConfirmation)

    LaunchedEffect(destination) {
        viewModel.onIntent(VirtualAccountPaymentDetailIntent.Initialize(destination))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                VirtualAccountPaymentDetailEffect.NavigateBack -> currentOnNavigateBack()
                is VirtualAccountPaymentDetailEffect.NavigateToPaymentConfirmation -> currentOnConfirm(effect)
            }
        }
    }

    VirtualAccountPaymentDetailScreen(
        state = state,
        onIntent = viewModel::onIntent,
    )

    state.generalError?.let { error ->
        GeneralErrorBottomSheet(
            error = error,
            onRetry = viewModel::onIntent,
            onDismissRequest = { viewModel.onIntent(VirtualAccountPaymentDetailIntent.DismissGeneralError) },
        )
    }
}

@Composable
fun VirtualAccountPaymentDetailScreen(
    state: VirtualAccountPaymentDetailState,
    onIntent: (VirtualAccountPaymentDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val imeBottomDp = with(density) { WindowInsets.ime.getBottom(density).toDp() }
    val reducedImePadding = (imeBottomDp - Dimension.SIZE_80).coerceAtLeast(0.dp)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    CommonUtils.TransparentStatusBarEffect()

    BsbLoadingDialog(isVisible = (state.isSourceAccountsLoading && !state.isRefreshing) || state.isQuoteLoading)

    val destination = state.destination

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_va_payment_detail),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(VirtualAccountPaymentDetailIntent.ClickBack) },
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
                        text = stringResource(R.string.action_va_check_payment),
                        variant = BsbButtonVariant.PRIMARY,
                        containerBrush = Bsb.Color.GradientButton.Primary,
                        enabled = state.isCheckEnabled,
                        onClick = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            onIntent(VirtualAccountPaymentDetailIntent.CheckPayment)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimension.SIZE_50),
                    )
                }
            }
        },
        containerColor = Color.White,
    ) { innerPadding ->
        BsbPullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onIntent(VirtualAccountPaymentDetailIntent.Refresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = reducedImePadding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_20)
            ) {
                if (destination != null) {
                    VirtualAccountDestinationCard(
                        logoUrl = destination.logoUrl,
                        categoryIconUrl = destination.categoryIconUrl,
                        serviceName = destination.serviceName,
                        customerName = destination.customerName,
                        fullVaNumber = destination.fullVaNumber,
                    )
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .dropShadow(
                            shape = RoundedCornerShape(Dimension.SIZE_16),
                            shadow = Shadow(
                                radius = 4.dp,
                                color = Bsb.Color.Border.Brand500,
                            ),
                        ),
                    shape = RoundedCornerShape(Dimension.SIZE_16),
                    color = Color.White,
                    border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Brand500),
                ) {
                    Column(modifier = Modifier.padding(Dimension.SIZE_16)) {
                        AmountSection(state = state, onIntent = onIntent)

                        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                        SourceAccountSection(state = state, onIntent = onIntent)

                        HorizontalDivider(
                            color = Bsb.Color.Border.Light100,
                            thickness = Dimension.SIZE_1,
                            modifier = Modifier.padding(vertical = Dimension.SIZE_16),
                        )

                        VirtualAccountAdminFeeRow(adminFee = state.adminFee)
                    }
                }
                state.additionalNote?.let { note ->
                    Spacer(modifier = Modifier.height(Dimension.SIZE_16))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Dimension.SIZE_10),
                        color = Color.White,
                        border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Info100),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = Dimension.SIZE_12, vertical = Dimension.SIZE_9),
                        ) {
                            Text(
                                text = note,
                                style = Bsb.Font.BodyXS.Regular,
                                color = Bsb.Color.Text.Neutral800,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(Dimension.SIZE_24))
            }
        }
    }

    if (state.isSourceAccountSheetVisible) {
        VirtualAccountSourceAccountBottomSheet(
            accounts = state.sourceAccounts,
            selectedAccount = state.selectedSourceAccount,
            isLoading = state.isSourceAccountsLoading,
            onSelectAccount = { onIntent(VirtualAccountPaymentDetailIntent.SelectSourceAccount(it)) },
            onDismissRequest = { onIntent(VirtualAccountPaymentDetailIntent.DismissSourceAccountSheet) },
        )
    }

    val quote = state.quote
    if (state.isConfirmationSheetVisible && quote != null && destination != null) {
        VirtualAccountPaymentConfirmationBottomSheet(
            destination = destination,
            quote = quote,
            sourceAccount = state.selectedSourceAccount,
            onConfirm = { onIntent(VirtualAccountPaymentDetailIntent.ConfirmPayment) },
            onDismiss = { onIntent(VirtualAccountPaymentDetailIntent.DismissConfirmationSheet) },
        )
    }
}

@Composable
private fun AmountSection(
    state: VirtualAccountPaymentDetailState,
    onIntent: (VirtualAccountPaymentDetailIntent) -> Unit,
) {
    if (state.isFixedAmount) {
        VirtualAccountFixedAmount(amount = state.amountLong)
        return
    }

    val errorMessage = when (val error = state.amountError) {
        null -> null
        VirtualAccountAmountError.Required -> stringResource(R.string.error_va_amount_required)
        is VirtualAccountAmountError.BelowMinimum ->
            stringResource(R.string.error_va_amount_below_minimum, error.minAmount.toGroupedString())

        is VirtualAccountAmountError.AboveMaximum ->
            stringResource(R.string.error_va_amount_above_maximum, error.maxAmount.toGroupedString())
    }

    BsbPriceInputField(
        value = state.amount,
        onValueChange = { onIntent(VirtualAccountPaymentDetailIntent.UpdateAmount(it)) },
        label = stringResource(R.string.label_va_amount),
        emphasizeLabel = true,
        // The rules (and their messages) come from the inquiry, so the state validates instead of the field
        validateMinimum = false,
        validateMaximum = false,
        isError = errorMessage != null,
        errorMessage = errorMessage,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun SourceAccountSection(
    state: VirtualAccountPaymentDetailState,
    onIntent: (VirtualAccountPaymentDetailIntent) -> Unit,
) {
    Text(
        text = stringResource(R.string.label_va_source_account),
        style = Bsb.Font.BodyS.Bold,
        color = Bsb.Color.Text.Neutral950,
    )

    Spacer(modifier = Modifier.height(Dimension.SIZE_8))

    val account = state.selectedSourceAccount
    val accountLabel = if (account == null || account.isPrimary) {
        stringResource(R.string.label_va_main_account)
    } else {
        account.productName.ifBlank { stringResource(R.string.label_va_main_account) }
    }

    BsbSavingInfoCardMask(
        accountLabel = accountLabel,
        balance = account?.formattedBalance.orEmpty(),
        buttonText = stringResource(R.string.action_change),
        accountNumber = account?.accountNumber.orEmpty(),
        onButtonClick = { onIntent(VirtualAccountPaymentDetailIntent.ClickChangeSourceAccount) },
        isError = state.isBalanceInsufficient,
    )

    if (state.isBalanceInsufficient) {
        Spacer(modifier = Modifier.height(Dimension.SIZE_8))
        VirtualAccountErrorHint(message = stringResource(R.string.error_va_insufficient_balance))
    }
}

private val previewDestination = VirtualAccountPaymentDetailDestination(
    inquiryId = "INQ-1",
    serviceCode = "VA_PAJAK_BELITUNG",
    serviceName = "Pajak Daerah Belitung",
    customerName = "Abdullah",
    fullVaNumber = "9053280000123456",
    billingType = "O",
    billAmount = 250_000,
    adminFee = 2_500,
)

private val previewAccount = UserAccount(
    accountNumber = "1988877771",
    ownerName = "Robet Davis Chaniago",
    accountType = "SAVINGS",
    productName = "Simpeda",
    balance = 1_000_000.0,
    formattedBalance = "Rp 1,000,000.00",
    isPrimary = true,
    isTransferable = true,
)

@Preview(name = "Nominal tetap", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountPaymentDetailFixedPreview() {
    VirtualAccountPaymentDetailScreen(
        state = VirtualAccountPaymentDetailState(
            isInitialized = true,
            destination = previewDestination,
            selectedSourceAccount = previewAccount,
        ),
        onIntent = {},
    )
}

@Preview(name = "Nominal belum valid", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountPaymentDetailInvalidAmountPreview() {
    VirtualAccountPaymentDetailScreen(
        state = VirtualAccountPaymentDetailState(
            isInitialized = true,
            destination = previewDestination.copy(billingType = "OPEN", billAmount = 0),
            amount = "0",
            selectedSourceAccount = previewAccount,
        ),
        onIntent = {},
    )
}

@Preview(name = "Saldo tidak cukup", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountPaymentDetailInsufficientPreview() {
    VirtualAccountPaymentDetailScreen(
        state = VirtualAccountPaymentDetailState(
            isInitialized = true,
            destination = previewDestination,
            selectedSourceAccount = previewAccount.copy(balance = 1_000.0, formattedBalance = "Rp 1,000.00"),
        ),
        onIntent = {},
    )
}