package com.bsb.newmobile.transfer.presentation.detail

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.core.extensions.toAlphaNumericDotSpaceOnly
import com.bsb.newmobile.shared.domain.usecase.GetAccountsUseCase
import com.bsb.newmobile.shared.domain.usecase.GetTransferQuoteUseCase
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.usecase.GetTempRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.IsTransferOtpRequiredUseCase
import com.bsb.newmobile.transfer.domain.usecase.RequestTransferOtpUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetTransferServicesUseCase
import com.bsb.newmobile.transfer.presentation.detail.model.toOption
import com.bsb.newmobile.transfer.util.CurrencyFormatter
import com.bsb.newmobile.transfer.util.constants.TransferConstants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransferDetailViewModel @Inject constructor(
    private val getTempRecipientUseCase: GetTempRecipientUseCase,
    private val getTransferQuoteUseCase: GetTransferQuoteUseCase,
    private val getAccountsUseCase: GetAccountsUseCase,
    private val isTransferOtpRequiredUseCase: IsTransferOtpRequiredUseCase,
    private val requestTransferOtpUseCase: RequestTransferOtpUseCase,
    private val getTransferServicesUseCase: GetTransferServicesUseCase,
) : BaseMviViewModel<TransferDetailIntent, TransferDetailEvent, TransferDetailState, TransferDetailEffect>(TransferDetailState()) {

    private var isDraftRestored = false
    private var draftSourceAccountNumber: String? = null
    private var transferServicesJob: Job? = null

    init {
        onIntent(TransferDetailIntent.LoadRecipient)
        loadSourceAccounts()
    }

    fun initAlias(alias: String?) {
        if (state.value.alias != alias) {
            sendEvent(TransferDetailEvent.SetAlias(alias))
        }
    }

    fun initInterbank(isInterbank: Boolean) {
        if (state.value.isInterbank != isInterbank) {
            sendEvent(TransferDetailEvent.InterbankSet(isInterbank))
        }
        if (isInterbank && state.value.transferServices.isEmpty()) {
            loadTransferServices()
        }
    }

    fun initScheduledTransferMode(isScheduled: Boolean) {
        if (state.value.isScheduledTransfer != isScheduled) {
            sendEvent(TransferDetailEvent.ScheduledTransferModeSet(isScheduled))
        }
    }

    fun restoreDraft(amount: String, note: String, sourceAccountNumber: String? = null) {
        if (isDraftRestored) return

        isDraftRestored = true
        draftSourceAccountNumber = sourceAccountNumber
        sendEvent(TransferDetailEvent.AmountUpdated(amount))
        sendEvent(TransferDetailEvent.NoteUpdated(note))

        if (!sourceAccountNumber.isNullOrBlank()) {
            val matchingAccount =
                state.value.sourceAccounts.firstOrNull { it.accountNumber == sourceAccountNumber }
            if (matchingAccount != null) {
                sendEvent(TransferDetailEvent.SourceAccountSelected(matchingAccount))
            } else {
                loadSourceAccounts()
            }
        }
    }

    override fun onIntent(intent: TransferDetailIntent) {
        when (intent) {
            TransferDetailIntent.Refresh -> refresh()
            TransferDetailIntent.LoadRecipient -> loadRecipient()
            TransferDetailIntent.LoadSourceAccounts -> loadSourceAccounts()
            TransferDetailIntent.LoadTransferServices -> loadTransferServices()
            is TransferDetailIntent.UpdateAmount -> {
                sendEvent(TransferDetailEvent.AmountUpdated(intent.amount))

                val amountLong = intent.amount.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val balanceLong = state.value.selectedSourceAccount?.balance?.toLong() ?: 0L

                if (amountLong > balanceLong && amountLong <= state.value.maxTransferAmount) {
                    sendEvent(TransferDetailEvent.QuoteFailed("Saldo pada Rekening Sumber Anda tidak mencukupi"))
                }
            }
            is TransferDetailIntent.SelectExecutionType -> sendEvent(TransferDetailEvent.ExecutionTypeSelected(intent.type))
            is TransferDetailIntent.UpdateNote -> {
                val filtered = intent.note
                    .replace("\r\n", " ")
                    .replace("\n", " ")
                    .toAlphaNumericDotSpaceOnly()
                    .take(35)
                sendEvent(TransferDetailEvent.NoteUpdated(filtered))
            }
            TransferDetailIntent.RequestQuote -> requestQuote()
            TransferDetailIntent.DismissConfirmationSheet -> sendEvent(TransferDetailEvent.ConfirmationSheetVisibilityChanged(false))
            TransferDetailIntent.ExecuteTransfer -> executeTransfer()
            TransferDetailIntent.ClickBack -> sendEffect(TransferDetailEffect.NavigateBack)
            TransferDetailIntent.ClickChangeRecipient -> sendEffect(
                TransferDetailEffect.NavigateToInputRecipient(
                    amount = state.value.amount,
                    note = state.value.note,
                    sourceAccountNumber = state.value.selectedSourceAccount?.accountNumber
                        ?: state.value.sourceAccount.accountNumber.takeIf { it.isNotBlank() },
                )
            )
            TransferDetailIntent.ClickChangeSourceAccount -> {
                if (state.value.sourceAccounts.isEmpty()) {
                    loadSourceAccounts()
                }
                sendEvent(TransferDetailEvent.SourceAccountBottomSheetVisibilityChanged(true))
            }
            TransferDetailIntent.DismissSourceAccountBottomSheet -> {
                sendEvent(TransferDetailEvent.SourceAccountBottomSheetVisibilityChanged(false))
            }
            is TransferDetailIntent.SelectSourceAccount -> {
                sendEvent(TransferDetailEvent.SourceAccountSelected(intent.account))
            }
            TransferDetailIntent.DismissGeneralError -> {
                sendEvent(TransferDetailEvent.GeneralErrorChanged(null))
            }
            // TODO(transfer-schedule): toggle scheduling once the feature is built
            TransferDetailIntent.ClickScheduledTransfer -> {
                sendEvent(TransferDetailEvent.ComingSoonSheetVisibilityChanged(true))
            }
            TransferDetailIntent.DismissComingSoonSheet -> {
                sendEvent(TransferDetailEvent.ComingSoonSheetVisibilityChanged(false))
            }
            TransferDetailIntent.ClickChangeTransferService -> {
                if (state.value.transferServices.isEmpty()) {
                    loadTransferServices()
                } else {
                    sendEvent(TransferDetailEvent.TransferServiceSheetVisibilityChanged(true))
                }
            }
            is TransferDetailIntent.SelectTransferService -> {
                if (intent.option.isSelectable) {
                    sendEvent(TransferDetailEvent.TransferServiceSelected(intent.option.code))
                }
            }
            TransferDetailIntent.DismissTransferServiceSheet -> {
                sendEvent(TransferDetailEvent.TransferServiceSheetVisibilityChanged(false))
            }
            is TransferDetailIntent.ToggleScheduleTransfer -> {
                sendEvent(TransferDetailEvent.ScheduleTransferToggled(intent.isEnabled))
            }
            TransferDetailIntent.OpenScheduleBottomSheet -> {
                sendEvent(TransferDetailEvent.ScheduleBottomSheetVisibilityChanged(true))
            }
            TransferDetailIntent.DismissScheduleBottomSheet -> {
                sendEvent(TransferDetailEvent.ScheduleBottomSheetVisibilityChanged(false))
            }
            is TransferDetailIntent.SelectScheduledDate -> {
                sendEvent(TransferDetailEvent.ScheduledDateSelected(intent.scheduledDate))
            }
        }
    }

    override fun reduce(currentState: TransferDetailState, event: TransferDetailEvent): TransferDetailState =
        when (event) {
            TransferDetailEvent.RefreshStarted -> currentState.copy(isRefreshing = true, isSameAccountError = false)
            is TransferDetailEvent.RecipientLoaded -> currentState.copy(recipient = event.recipient, isSameAccountError = false)
            is TransferDetailEvent.SetAlias -> currentState.copy(alias = event.alias)
            is TransferDetailEvent.AmountUpdated -> currentState.copy(
                amount = event.amount.filter { it.isDigit() },
                isAmountEmptyError = false,
                quoteErrorMessage = null,
            )

            TransferDetailEvent.AmountEmptyError -> currentState.copy(isAmountEmptyError = true)
            TransferDetailEvent.SourceAccountSameError -> currentState.copy(isSameAccountError = true)
            is TransferDetailEvent.ExecutionTypeSelected -> currentState.copy(executionType = event.type)
            is TransferDetailEvent.NoteUpdated -> currentState.copy(note = event.note)
            TransferDetailEvent.SourceAccountsLoading -> currentState.copy(isSourceAccountsLoading = true)
            is TransferDetailEvent.SourceAccountsLoaded -> {
                val targetAccount = if (!draftSourceAccountNumber.isNullOrBlank()) {
                    event.accounts.firstOrNull { it.accountNumber == draftSourceAccountNumber }
                } else null

                val defaultAccount = targetAccount
                    ?: event.accounts.firstOrNull { it.isPrimary && it.isTransferable }
                    ?: event.accounts.firstOrNull { it.isTransferable }
                    ?: event.accounts.firstOrNull { it.isPrimary }
                    ?: event.accounts.firstOrNull()
                val updatedSourceAccount = if (defaultAccount != null) {
                    TransferAccountParty(
                        accountNumber = defaultAccount.accountNumber,
                        productName = defaultAccount.productName,
                        ownerName = defaultAccount.ownerName,
                    )
                } else {
                    currentState.sourceAccount
                }
                currentState.copy(
                    isSourceAccountsLoading = false,
                    isRefreshing = false,
                    sourceAccounts = event.accounts,
                    selectedSourceAccount = defaultAccount,
                    sourceAccount = updatedSourceAccount,
                )
            }
            is TransferDetailEvent.SourceAccountsFailed -> currentState.copy(
                isSourceAccountsLoading = false,
                isRefreshing = false,
            )
            is TransferDetailEvent.SourceAccountBottomSheetVisibilityChanged -> currentState.copy(
                isSourceAccountBottomSheetVisible = event.isVisible
            )
            is TransferDetailEvent.SourceAccountSelected -> {
                val selected = event.account
                currentState.copy(
                    selectedSourceAccount = selected,
                    sourceAccount = TransferAccountParty(
                        accountNumber = selected.accountNumber,
                        productName = selected.productName,
                        ownerName = selected.ownerName,
                    ),
                    isSourceAccountBottomSheetVisible = false,
                    quoteErrorMessage = null,
                    isSameAccountError = false,
                )
            }

            TransferDetailEvent.QuoteLoading -> currentState.copy(
                isLoadingQuote = true,
                quoteErrorMessage = null
            )
            is TransferDetailEvent.QuoteSuccess -> currentState.copy(
                isLoadingQuote = false,
                confirmation = event.confirmation,
                isConfirmationSheetVisible = true,
                quoteErrorMessage = null,
            )
            is TransferDetailEvent.QuoteFailed -> currentState.copy(
                isLoadingQuote = false,
                quoteErrorMessage = event.message,
            )
            is TransferDetailEvent.ConfirmationSheetVisibilityChanged -> currentState.copy(
                isConfirmationSheetVisible = event.isVisible
            )
            TransferDetailEvent.TransferExecutionLoading -> currentState.copy(
                isExecutingTransfer = true,
                errorMessage = null,
            )
            TransferDetailEvent.TransferExecutionSuccess -> currentState.copy(
                isExecutingTransfer = false,
                isConfirmationSheetVisible = false,
            )
            is TransferDetailEvent.TransferExecutionFailed -> currentState.copy(
                isExecutingTransfer = false,
                errorMessage = event.message,
            )
            is TransferDetailEvent.GeneralErrorChanged -> currentState.copy(generalError = event.error)
            is TransferDetailEvent.InterbankSet -> currentState.copy(isInterbank = event.isInterbank)
            is TransferDetailEvent.ComingSoonSheetVisibilityChanged -> currentState.copy(
                isComingSoonSheetVisible = event.isVisible
            )
            is TransferDetailEvent.TransferServicesLoaded -> {
                val keepSelection = event.services.any {
                    it.code == currentState.selectedTransferServiceCode && it.isSelectable
                }
                currentState.copy(
                    transferServices = event.services,
                    selectedTransferServiceCode = if (keepSelection) {
                        currentState.selectedTransferServiceCode
                    } else {
                        event.services.firstOrNull { it.isSelectable }?.code
                    },
                )
            }
            is TransferDetailEvent.TransferServiceSheetVisibilityChanged -> currentState.copy(
                isTransferServiceSheetVisible = event.isVisible
            )
            is TransferDetailEvent.TransferServiceSelected -> currentState.copy(
                selectedTransferServiceCode = event.code,
                isTransferServiceSheetVisible = false,
                // Limits change with the service, so an old amount error may no longer apply
                quoteErrorMessage = null,
            )
            is TransferDetailEvent.ScheduledTransferModeSet -> currentState.copy(
                isScheduledTransfer = event.isScheduled,
                isScheduleEnabled = event.isScheduled,
                executionType = if (event.isScheduled) TransferExecutionType.SCHEDULED else TransferExecutionType.IMMEDIATE,
            )
            is TransferDetailEvent.ScheduleTransferToggled -> currentState.copy(
                isScheduleEnabled = event.isEnabled,
                hasScheduleError = false,
                executionType = if (event.isEnabled) TransferExecutionType.SCHEDULED else TransferExecutionType.IMMEDIATE,
            )
            is TransferDetailEvent.ScheduleBottomSheetVisibilityChanged -> currentState.copy(
                isScheduleBottomSheetVisible = event.isVisible
            )
            is TransferDetailEvent.ScheduledDateSelected -> currentState.copy(
                scheduledDate = event.scheduledDate,
                hasScheduleError = false,
                isScheduleBottomSheetVisible = false,
            )
            TransferDetailEvent.ScheduleValidationError -> currentState.copy(
                hasScheduleError = true
            )
        }

    private fun refresh() {
        if (state.value.isRefreshing) return

        sendEvent(TransferDetailEvent.RefreshStarted)
        loadRecipient(reloadTransferServices = true)
        loadSourceAccounts()
    }

    /**
     * Loads the services (and so the fee and amount limits) for the recipient's bank.
     * Needs the recipient's bank code, so it is skipped until the recipient is loaded;
     * [loadRecipient] calls it again once it is.
     */
    // TODO(transfer-services): send the selected service code with the quote once the quote API accepts it
    private fun loadTransferServices() {
        val currentState = state.value
        val recipient = currentState.recipient
        if (recipient == null || recipient.bankCode.isBlank()) return
        if (transferServicesJob?.isActive == true) return

        transferServicesJob = viewModelScope.launch {
            startMviSuspend(
                onError = { throwable ->
                    // Same-bank falls back to the default limits; interbank needs a service to continue
                    if (state.value.isInterbank) {
                        throwable.toGeneralError(retry = TransferDetailIntent.LoadTransferServices)?.let {
                            sendEvent(TransferDetailEvent.GeneralErrorChanged(it))
                        }
                    }
                },
                onSuccess = { services ->
                    sendEvent(TransferDetailEvent.TransferServicesLoaded(services.map { it.toOption() }))
                },
            ) {
                getTransferServicesUseCase(
                    transferType = recipient.toTransferType(),
                    bankCode = recipient.bankCode,
                ).getOrThrow()
            }
        }
    }

    private fun loadRecipient(reloadTransferServices: Boolean = false) {
        viewModelScope.launch {
            val recipient = getTempRecipientUseCase() ?: TempRecipient()
            sendEvent(TransferDetailEvent.RecipientLoaded(recipient))
            if (reloadTransferServices || state.value.transferServices.isEmpty()) {
                loadTransferServices()
            }
        }
    }

    /** 10000 -> "Rp 10.000" */
    private fun Long.toIdr(): String = "Rp ${CurrencyFormatter.formatNumber(this).replace(',', '.')}"

    private fun TempRecipient.toTransferType(): String = when {
        bankCode.equals("OWN_ACCOUNT", ignoreCase = true) -> "OWN_ACCOUNT"
        bankCode.equals(TransferConstants.BSB_BANK_CODE, ignoreCase = true) ||
            bankCode.equals("BSB", ignoreCase = true) -> "BSB"
        else -> "INTERBANK"
    }

    private fun loadSourceAccounts() {
        sendEvent(TransferDetailEvent.SourceAccountsLoading)
        viewModelScope.launch {
            startMviSuspend(
                onError = { throwable ->
                    val errorMsg = throwable.message ?: "Gagal memuat rekening sumber"
                    sendEvent(TransferDetailEvent.SourceAccountsFailed(errorMsg))
                    throwable.toGeneralError(retry = TransferDetailIntent.LoadSourceAccounts)?.let {
                        sendEvent(TransferDetailEvent.GeneralErrorChanged(it))
                    }
                },
                onSuccess = { accounts ->
                    sendEvent(TransferDetailEvent.SourceAccountsLoaded(accounts))
                },
            ) {
                getAccountsUseCase().getOrThrow()
            }
        }
    }

    private fun requestQuote() {
        val currentState = state.value
        val transferService = currentState.selectedTransferService.takeIf { currentState.isInterbank }
        if (currentState.isLoadingQuote || (currentState.isInterbank && transferService == null)) return

        val amountLong = currentState.amountLong
        val balanceLong = currentState.selectedSourceAccount?.balance?.toLong() ?: 0L

        var hasError = false

        if (currentState.isScheduledTransfer && currentState.isScheduleEnabled && currentState.scheduledDate == null) {
            sendEvent(TransferDetailEvent.ScheduleValidationError)
            hasError = true
        }

        if (currentState.isSourceAccountSameAsDestination) {
            sendEvent(TransferDetailEvent.SourceAccountSameError)
            hasError = true
        }

        if (currentState.amount.isBlank() || currentState.amount == "0") {
            sendEvent(TransferDetailEvent.AmountEmptyError)
            hasError = true
        } else if (amountLong < currentState.minTransferAmount) {
            sendEvent(TransferDetailEvent.QuoteFailed("Nilai minimal transfer adalah ${currentState.minTransferAmount.toIdr()}"))
            hasError = true
        } else if (amountLong > currentState.maxTransferAmount) {
            sendEvent(TransferDetailEvent.QuoteFailed("Nilai maksimal transfer adalah ${currentState.maxTransferAmount.toIdr()}"))
            hasError = true
        } else if (amountLong > balanceLong) {
            sendEvent(TransferDetailEvent.QuoteFailed("Saldo pada Rekening Sumber Anda tidak mencukupi"))
            hasError = true
        }

        if (hasError) return

        val recipient = currentState.recipient
        if (recipient == null) {
            sendEffect(TransferDetailEffect.ShowToast("Data penerima tidak ditemukan"))
            return
        }

        sendEvent(TransferDetailEvent.QuoteLoading)
        viewModelScope.launch {
            startMviSuspend(
                onError = { e ->
                    val errorMsg = e.message ?: "Gagal memproses kuotasi transfer"
                    sendEvent(TransferDetailEvent.QuoteFailed(errorMsg))
                },
            ) {
                val isOwnAccount = recipient.bankCode.equals("OWN_ACCOUNT", ignoreCase = true)
                val transferType = recipient.toTransferType()

                val quote = getTransferQuoteUseCase(
                    transferType = transferType,
                    sourceAccountNumber = currentState.sourceAccount.accountNumber,
                    inquiryId = if (isOwnAccount) null else recipient.inquiryId,
                    destinationAccountNumber = if (isOwnAccount) recipient.accountNumber else null,
                    amount = currentState.amount,
                    note = currentState.note,
                )
                sendEvent(TransferDetailEvent.QuoteSuccess(TransferConfirmation(quote, transferService)))
            }
        }
    }

    private fun executeTransfer() {
        val currentState = state.value
        val confirmation = currentState.confirmation ?: return
        if (!currentState.isConfirmationSheetVisible || currentState.isExecutingTransfer || !confirmation.matchesQuote) return
        val quote = confirmation.quote

        sendEvent(TransferDetailEvent.ConfirmationSheetVisibilityChanged(false))

        viewModelScope.launch {
            if (isTransferOtpRequiredUseCase(quote)) {
                requestTransferOtp(quote.quoteId, currentState.alias)
            } else {
                sendEffect(TransferDetailEffect.NavigateToMpin(quote.quoteId, currentState.alias))
            }
        }
    }

    // The OTP sits between the confirmation sheet and MPIN once the configurable limit is reached
    private suspend fun requestTransferOtp(quoteId: String, alias: String?) {
        startMviSuspend(
            onLoading = { sendEvent(TransferDetailEvent.TransferExecutionLoading) },
            onError = { e ->
                // TODO(transfer-otp-api): map request OTP errors once the contract is defined
                val errorMsg = e.message ?: "Gagal mengirim kode OTP"
                sendEvent(TransferDetailEvent.TransferExecutionFailed(errorMsg))
                sendEffect(TransferDetailEffect.ShowToast(errorMsg))
            },
            onSuccess = { session ->
                sendEvent(TransferDetailEvent.TransferExecutionSuccess)
                sendEffect(TransferDetailEffect.NavigateToOtp(session, quoteId, alias))
            }
        ) {
            requestTransferOtpUseCase(quoteId)
        }
    }
}
