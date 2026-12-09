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
import com.bsb.newmobile.transfer.util.constants.TransferConstants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransferDetailViewModel @Inject constructor(
    private val getTempRecipientUseCase: GetTempRecipientUseCase,
    private val getTransferQuoteUseCase: GetTransferQuoteUseCase,
    private val getAccountsUseCase: GetAccountsUseCase,
) : BaseMviViewModel<TransferDetailIntent, TransferDetailEvent, TransferDetailState, TransferDetailEffect>(TransferDetailState()) {

    private var isDraftRestored = false
    private var draftSourceAccountNumber: String? = null

    init {
        onIntent(TransferDetailIntent.LoadRecipient)
        loadSourceAccounts()
    }

    fun initAlias(alias: String?) {
        if (state.value.alias != alias) {
            sendEvent(TransferDetailEvent.SetAlias(alias))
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
            is TransferDetailIntent.UpdateAmount -> {
                sendEvent(TransferDetailEvent.AmountUpdated(intent.amount))

                val amountLong = intent.amount.filter { it.isDigit() }.toLongOrNull() ?: 0L
                val balanceLong = state.value.selectedSourceAccount?.balance?.toLong() ?: 0L

                if (amountLong > balanceLong && amountLong <= 50_000_000L) {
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
                quote = event.quote,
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
        }

    private fun refresh() {
        if (state.value.isRefreshing) return

        sendEvent(TransferDetailEvent.RefreshStarted)
        loadRecipient()
        loadSourceAccounts()
    }

    private fun loadRecipient() {
        viewModelScope.launch {
            val recipient = getTempRecipientUseCase() ?: TempRecipient()
            sendEvent(TransferDetailEvent.RecipientLoaded(recipient))
        }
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
        val amountLong = currentState.amountLong
        val balanceLong = currentState.selectedSourceAccount?.balance?.toLong() ?: 0L

        var hasError = false

        if (currentState.isSourceAccountSameAsDestination) {
            sendEvent(TransferDetailEvent.SourceAccountSameError)
            hasError = true
        }

        if (currentState.amount.isBlank() || currentState.amount == "0") {
            sendEvent(TransferDetailEvent.AmountEmptyError)
            hasError = true
        } else if (amountLong < 10_000L) {
            sendEvent(TransferDetailEvent.QuoteFailed("Nilai minimal transfer adalah Rp 10.000"))
            hasError = true
        } else if (amountLong > 50_000_000L) {
            sendEvent(TransferDetailEvent.QuoteFailed("Nilai maksimal transfer adalah Rp 50.000.000"))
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
                val transferType = when {
                    isOwnAccount -> "OWN_ACCOUNT"
                    recipient.bankCode.equals(TransferConstants.BSB_BANK_CODE, ignoreCase = true) || recipient.bankCode.equals("BSB", ignoreCase = true) -> "BSB"
                    else -> recipient.bankCode
                }

                val quote = getTransferQuoteUseCase(
                    transferType = transferType,
                    sourceAccountNumber = currentState.sourceAccount.accountNumber,
                    inquiryId = if (isOwnAccount) null else recipient.inquiryId,
                    destinationAccountNumber = if (isOwnAccount) recipient.accountNumber else null,
                    amount = currentState.amount,
                    note = currentState.note,
                )
                sendEvent(TransferDetailEvent.QuoteSuccess(quote))
            }
        }
    }

    private fun executeTransfer() {
        val currentState = state.value
        val quote = currentState.quote ?: return

        sendEvent(TransferDetailEvent.ConfirmationSheetVisibilityChanged(false))
        sendEffect(TransferDetailEffect.NavigateToMpin(quote.quoteId, currentState.alias))
    }
}
