package com.bsb.newmobile.transfer.presentation.detail

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.CommonUtils.copyTextToClipboard
import com.bsb.newmobile.coreui.BsbSavingInfoCard
import com.bsb.newmobile.coreui.BsbSavingInfoCardMask
import com.bsb.newmobile.coreui.BsbSavingInfoCardVariant
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.button.BsbChangeButton
import com.bsb.newmobile.coreui.atom.image.BsbInitialAvatar
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.atom.input.BsbPriceInputField
import com.bsb.newmobile.coreui.atom.number.FormattedCurrencyText
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.soon.ComingSoonBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.pulltorefresh.BsbPullToRefreshBox
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.navigation.destination.TransferDraft
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.strategy.OtpSession
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.presentation.detail.component.ScheduleCardUi
import com.bsb.newmobile.transfer.presentation.detail.component.ScheduledTransferCard
import com.bsb.newmobile.transfer.presentation.detail.component.TransferServiceCard
import com.bsb.newmobile.transfer.presentation.detail.model.TransferServiceCatalog
import com.bsb.newmobile.transfer.presentation.detail.model.TransferServicePreviewData
import com.bsb.newmobile.transfer.util.constants.TransferConstants
import com.bsb.newmobile.coreui.R as CoreUiR

@Composable
fun TransferDetailScreenRoute(
    alias: String? = null,
    draft: TransferDraft? = null,
    isInterbank: Boolean = false,
    onNavigateBack: () -> Unit,
    onNavigateToInputRecipient: (TransferDraft) -> Unit,
    onNavigateToMpin: (String, String?) -> Unit,
    onNavigateToOtp: (OtpSession, String, String?) -> Unit,
    onNavigateToAck: (String) -> Unit = {},
    viewModel: TransferDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(alias) {
        viewModel.initAlias(alias)
    }

    LaunchedEffect(isInterbank) {
        viewModel.initInterbank(isInterbank)
    }

    LaunchedEffect(draft) {
        draft?.let { viewModel.restoreDraft(it.amount, it.note, it.sourceAccountNumber) }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is TransferDetailEffect.NavigateBack -> onNavigateBack()
                is TransferDetailEffect.NavigateToInputRecipient -> onNavigateToInputRecipient(
                    TransferDraft(
                        amount = effect.amount,
                        note = effect.note,
                        sourceAccountNumber = effect.sourceAccountNumber,
                    )
                )
                is TransferDetailEffect.NavigateToMpin -> onNavigateToMpin(
                    effect.quoteId,
                    effect.alias
                )
                is TransferDetailEffect.NavigateToOtp -> onNavigateToOtp(
                    effect.session,
                    effect.quoteId,
                    effect.alias
                )
                is TransferDetailEffect.NavigateToAck -> onNavigateToAck(effect.reference)
                is TransferDetailEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    TransferDetailScreen(
        state = state,
        onIntent = viewModel::onIntent,
    )

    state.generalError?.let { error ->
        GeneralErrorBottomSheet(
            error = error,
            onRetry = viewModel::onIntent,
            onDismissRequest = { viewModel.onIntent(TransferDetailIntent.DismissGeneralError) },
        )
    }

    if (state.isComingSoonSheetVisible) {
        ComingSoonBottomSheet(
            onDismissRequest = { viewModel.onIntent(TransferDetailIntent.DismissComingSoonSheet) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferDetailScreen(
    state: TransferDetailState,
    onIntent: (TransferDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val imeBottomDp = with(density) { WindowInsets.ime.getBottom(density).toDp() }
    val reducedImePadding = (imeBottomDp - Dimension.SIZE_80).coerceAtLeast(0.dp)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    CommonUtils.TransparentStatusBarEffect()

    BsbLoadingDialog(isVisible = state.isLoadingQuote || (state.isSourceAccountsLoading && !state.isRefreshing))

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BsbTopBar(
                title = stringResource(
                    if (state.isInterbank) R.string.title_transfer_interbank else R.string.title_transfer_same_bank
                ),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(TransferDetailIntent.ClickBack) },
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimension.SIZE_12)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.08f)
                                )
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
                            end = Dimension.SIZE_24
                        )
                ) {
                    BsbButton(
                        text = stringResource(R.string.action_check_transaction),
                        variant = BsbButtonVariant.PRIMARY,
                        containerBrush = Bsb.Color.GradientButton.Primary,
                        enabled = !state.isLoadingQuote &&
                            (!state.isInterbank || state.selectedTransferService != null),
                        onClick = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            onIntent(TransferDetailIntent.RequestQuote)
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
            onRefresh = { onIntent(TransferDetailIntent.Refresh) },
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
                // Card 1: Send to
                val recipient = state.recipient
                val recipientName = recipient?.name.orEmpty()
                val bankName = recipient?.bankName.orEmpty()
                val accountNumber = recipient?.accountNumber.orEmpty()

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Dimension.SIZE_16),
                    color = Color.White,
                    border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimension.SIZE_16)
                    ) {
                        Text(
                            text = stringResource(R.string.label_send_to),
                            style = Bsb.Font.BodyS.Bold,
                            color = Bsb.Color.Text.Neutral950,
                        )

                        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BsbInitialAvatar(
                                name = recipientName,
                                size = Dimension.SIZE_54,
                                backgroundColor = Bsb.Color.BG.Brand50,
                            )

                            Spacer(modifier = Modifier.width(Dimension.SIZE_12))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = recipientName,
                                    style = Bsb.Font.BodyS.Bold,
                                    color = Bsb.Color.Text.Neutral950,
                                )
                                Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                                Text(
                                    text = if (state.isInterbank) bankName else bankName.uppercase(),
                                    style = Bsb.Font.BodyXS.Medium,
                                    color = Bsb.Color.Text.Neutral400,
                                )
                                Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                                Text(
                                    text = accountNumber,
                                    style = Bsb.Font.BodyXS.Medium,
                                    color = Bsb.Color.Text.Neutral400,
                                )
                            }
                            BsbChangeButton(
                                onClick = { onIntent(TransferDetailIntent.ClickChangeRecipient) },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                // Card 2: Main Transfer Card with PRIMARY Border
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Dimension.SIZE_16),
                    color = Color.White,
                    border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Brand500),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimension.SIZE_16)
                    ) {
                        // Section: Nominal
                        BsbPriceInputField(
                            value = state.amount,
                            onValueChange = { onIntent(TransferDetailIntent.UpdateAmount(it)) },
                            label = stringResource(R.string.label_nominal),
                            emphasizeLabel = true,
                            minimumAmount = state.minTransferAmount,
                            maximumAmount = state.maxTransferAmount,
                            validateMinimum = true,
                            validateMaximum = true,
                            isError = state.isAmountEmptyError || state.quoteErrorMessage != null,
                            errorMessage = state.quoteErrorMessage
                                ?: stringResource(R.string.error_input_amount_required),
                            underlineColor = Bsb.Color.Border.Brand500,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                        // Section: Source Account
                        Text(
                            text = stringResource(R.string.label_source_account),
                            style = Bsb.Font.BodyS.Bold,
                            color = Bsb.Color.Text.Neutral950,
                        )

                        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                        val currentSourceAccount = state.selectedSourceAccount
                        val sourceAccountLabel = if (currentSourceAccount?.isPrimary == true) {
                            stringResource(R.string.label_main_account)
                        } else {
                            currentSourceAccount?.productName?.ifBlank { null }
                                ?: stringResource(R.string.label_main_account)
                        }
                        val sourceBalance = currentSourceAccount?.formattedBalance.orEmpty()
                        val sourceAccountNumber = currentSourceAccount?.accountNumber.orEmpty()

                        val isSameAccountError = state.isSameAccountError && state.isSourceAccountSameAsDestination

                        BsbSavingInfoCardMask(
                            accountLabel = sourceAccountLabel,
                            balance = sourceBalance,
                            accountNumber = sourceAccountNumber,
                            buttonText = stringResource(R.string.action_change),
                            onButtonClick = { onIntent(TransferDetailIntent.ClickChangeSourceAccount) },
                            isError = isSameAccountError,
                        )

                        if (isSameAccountError) {
                            Spacer(modifier = Modifier.height(Dimension.SIZE_8))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                            ) {
                                Icon(
                                    painter = painterResource(id = Bsb.Icon.sys.info),
                                    contentDescription = null,
                                    modifier = Modifier.size(Dimension.SIZE_16),
                                    tint = Bsb.Color.Icons.Danger500,
                                )
                                Text(
                                    text = stringResource(R.string.error_source_account_same_as_destination),
                                    style = Bsb.Font.BodyXS.Regular,
                                    color = Bsb.Color.Text.Danger500,
                                )
                            }
                        }

                        HorizontalDivider(
                            color = Bsb.Color.Border.Light100,
                            thickness = Dimension.SIZE_1,
                            modifier = Modifier.padding(vertical = Dimension.SIZE_16)
                        )

                        // Notes Container
                        BsbInputField(
                            value = state.note,
                            onValueChange = { onIntent(TransferDetailIntent.UpdateNote(it)) },
                            placeholder = stringResource(R.string.hint_add_notes),
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = Bsb.Icon.sys.document),
                                    contentDescription = null,
                                    tint = Bsb.Color.Icons.Neutral400,
                                    modifier = Modifier.size(Dimension.SIZE_20),
                                )
                            },
                            trailingIcon = {
                                Text(
                                    text = "${state.note.length}/35",
                                    style = Bsb.Font.BodyXS.Regular,
                                    color = Bsb.Color.Text.Neutral300,
                                )
                            },
                            shape = RoundedCornerShape(Dimension.SIZE_100),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                        // Transfer Fee Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.label_transfer_fee),
                                style = Bsb.Font.BodyS.Medium,
                                color = Bsb.Color.Text.Neutral950,
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            val transferFee = state.transferFee
                            if (transferFee > 0L) {
                                FormattedCurrencyText(
                                    amount = transferFee,
                                    isBold = true,
                                )
                            } else {
                                Text(
                                    text = if (state.isInterbank && state.selectedTransferService == null) {
                                        "—"
                                    } else {
                                        stringResource(R.string.label_free)
                                    },
                                    style = Bsb.Font.BodyS.Bold,
                                    color = Bsb.Color.Text.Neutral400,
                                )
                            }
                        }
                    }
                }

                // Card 3: Schedule Transfer Card (switch disabled until scheduling is built)
                if (TransferConstants.IS_SCHEDULED_TRANSFER_ENABLED) {
                    Spacer(modifier = Modifier.height(Dimension.SIZE_16))
                    ScheduledTransferCard(
                        ui = ScheduleCardUi.Off,
                        onSwitchClick = { onIntent(TransferDetailIntent.ClickScheduledTransfer) },
                    )
                }

                // Card 4: Transfer Service Card (interbank only)
                if (state.isInterbank) {
                    state.selectedTransferService?.let { service ->
                        Spacer(modifier = Modifier.height(Dimension.SIZE_16))
                        TransferServiceCard(
                            serviceName = service.name,
                            onChangeClick = { onIntent(TransferDetailIntent.ClickChangeTransferService) },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_24))
            }
        }

        // Source Account Bottom Sheet
        if (state.isSourceAccountBottomSheetVisible) {
            SourceAccountBottomSheet(
                accounts = state.sourceAccounts,
                selectedAccount = state.selectedSourceAccount,
                isLoading = state.isSourceAccountsLoading,
                onSelectAccount = { onIntent(TransferDetailIntent.SelectSourceAccount(it)) },
                onCopyAccountNumber = { accountNumber ->
                    val account =
                        state.sourceAccounts.firstOrNull { it.accountNumber == accountNumber }
                    val textToCopy = if (account != null && account.ownerName.isNotBlank()) {
                        "${account.accountNumber}\n${account.ownerName}"
                    } else {
                        accountNumber
                    }
                    context.copyTextToClipboard(textToCopy)
                },
                onDismissRequest = { onIntent(TransferDetailIntent.DismissSourceAccountBottomSheet) },
            )
        }

        // Transfer Service Bottom Sheet
        if (state.isTransferServiceSheetVisible) {
            TransferServiceBottomSheet(
                options = state.transferServices,
                selectedCode = state.selectedTransferServiceCode,
                onSelect = { onIntent(TransferDetailIntent.SelectTransferService(it)) },
                onDismissRequest = { onIntent(TransferDetailIntent.DismissTransferServiceSheet) },
            )
        }

        // Confirmation Bottom Sheet
        if (state.isConfirmationSheetVisible) {
            TransferConfirmationBottomSheet(
                confirmation = state.confirmation,
                isScheduledTransfer = state.isScheduledTransfer && state.isScheduleEnabled,
                scheduledDate = state.scheduledDate,
                isLoading = state.isExecutingTransfer,
                onConfirm = { onIntent(TransferDetailIntent.ExecuteTransfer) },
                onDismiss = { onIntent(TransferDetailIntent.DismissConfirmationSheet) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SourceAccountBottomSheet(
    accounts: List<UserAccount>,
    selectedAccount: UserAccount?,
    isLoading: Boolean,
    onSelectAccount: (UserAccount) -> Unit,
    onCopyAccountNumber: (String) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    BsbBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismissRequest,
        contentPadding = PaddingValues(
            start = Dimension.SIZE_24,
            end = Dimension.SIZE_24,
            bottom = Dimension.SIZE_32,
        ),
        modifier = modifier,
    ) {
        if (!isLoading && accounts.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
            ) {
                item {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(R.string.title_select_source_account),
                        textAlign = TextAlign.Start,
                        style = Bsb.Font.BodyM.Bold,
                        color = Bsb.Color.Text.Neutral950
                    )
                }
                items(
                    items = accounts,
                    key = { it.accountNumber },
                ) { account ->
                    val isSelected = account.accountNumber == selectedAccount?.accountNumber
                    val accountLabel = if (account.isPrimary) {
                        stringResource(R.string.label_main_account)
                    } else {
                        stringResource(CoreUiR.string.label_other_saving)
                    }

                    BsbSavingInfoCard(
                        accountNumber = account.accountNumber,
                        balance = account.formattedBalance,
                        variant = BsbSavingInfoCardVariant.SAVING,
                        accountType = account.productName,
                        accountLabel = accountLabel,
                        selected = isSelected,
                        isSelectable = account.isTransferable,
                        onCopyClick = { onCopyAccountNumber(account.accountNumber) },
                        onSelectAccountClick = { onSelectAccount(account) },
                        onCardClick = { onSelectAccount(account) },
                    )
                }
            }
        }
    }
}

@Preview(name = "Transfer Detail Screen", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun TransferDetailScreenPreview() {
    TransferDetailScreen(
        state = TransferDetailState(
            recipient = TempRecipient(
                inquiryId = "1",
                name = "Muhammad Yahya",
                bankName = "BANK SUMSELBABEL",
                accountNumber = "1988877771",
                bankCode = "BSB",
            )
        ),
        onIntent = {},
    )
}

@Preview(name = "Transfer Detail Screen - Interbank", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun TransferDetailScreenInterbankPreview() {
    TransferDetailScreen(
        state = TransferDetailState(
            recipient = TempRecipient(
                inquiryId = "1",
                name = "Muhammad Yahya",
                bankName = "Bank BCA",
                accountNumber = "7061234567",
                bankCode = "014",
            ),
            isInterbank = true,
            transferServices = TransferServicePreviewData.options,
            selectedTransferServiceCode = TransferServiceCatalog.CODE_ONLINE,
        ),
        onIntent = {},
    )
}

@Preview(name = "Transfer Detail Screen - Same Account Error", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun TransferDetailScreenSameAccountErrorPreview() {
    val sampleAccount = UserAccount(
        accountNumber = "1988877771",
        ownerName = "Muhammad Yahya",
        accountType = "SAVING",
        productName = "Tabungan KTP",
        balance = 1245000.0,
        formattedBalance = "Rp 1,245,000.00",
        isPrimary = true,
        isTransferable = true,
    )
    TransferDetailScreen(
        state = TransferDetailState(
            recipient = TempRecipient(
                inquiryId = "1",
                name = "Muhammad Yahya",
                bankName = "BANK SUMSELBABEL",
                accountNumber = "1988877771",
                bankCode = "BSB",
            ),
            selectedSourceAccount = sampleAccount,
            isSameAccountError = true,
        ),
        onIntent = {},
    )
}
