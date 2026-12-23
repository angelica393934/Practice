package com.bsb.newmobile.transaction.presentation.virtualaccount.payment

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.shared.domain.usecase.GetAccountsUseCase
import com.bsb.newmobile.transaction.domain.usecase.QuoteVirtualAccountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VirtualAccountPaymentDetailViewModel @Inject constructor(
    private val getAccountsUseCase: GetAccountsUseCase,
    private val quoteVirtualAccountUseCase: QuoteVirtualAccountUseCase,
) : BaseMviViewModel<
        VirtualAccountPaymentDetailIntent,
        VirtualAccountPaymentDetailEvent,
        VirtualAccountPaymentDetailState,
        VirtualAccountPaymentDetailEffect,
        >(VirtualAccountPaymentDetailState()) {

    private var loadAccountsJob: Job? = null

    init {
        loadSourceAccounts()
    }

    override fun onIntent(intent: VirtualAccountPaymentDetailIntent) {
        when (intent) {
            VirtualAccountPaymentDetailIntent.DismissConfirmationSheet ->
                sendEvent(VirtualAccountPaymentDetailEvent.ConfirmationSheetVisibilityChanged(false))

            VirtualAccountPaymentDetailIntent.ConfirmPayment -> confirmPayment()

            is VirtualAccountPaymentDetailIntent.Initialize -> {
                if (!state.value.isInitialized) {
                    sendEvent(VirtualAccountPaymentDetailEvent.Initialized(intent.destination))
                }
            }

            VirtualAccountPaymentDetailIntent.Refresh -> {
                if (state.value.isRefreshing) return
                sendEvent(VirtualAccountPaymentDetailEvent.RefreshStarted)
                loadSourceAccounts()
            }

            VirtualAccountPaymentDetailIntent.LoadSourceAccounts -> loadSourceAccounts()
            is VirtualAccountPaymentDetailIntent.UpdateAmount -> {
                // A fixed amount comes from the bill and can't be edited
                if (!state.value.isFixedAmount) {
                    sendEvent(VirtualAccountPaymentDetailEvent.AmountUpdated(intent.amount))
                }
            }

            VirtualAccountPaymentDetailIntent.ClickChangeSourceAccount -> {
                if (state.value.sourceAccounts.isEmpty()) loadSourceAccounts()
                sendEvent(VirtualAccountPaymentDetailEvent.SourceAccountSheetVisibilityChanged(true))
            }

            VirtualAccountPaymentDetailIntent.DismissSourceAccountSheet ->
                sendEvent(VirtualAccountPaymentDetailEvent.SourceAccountSheetVisibilityChanged(false))

            is VirtualAccountPaymentDetailIntent.SelectSourceAccount ->
                sendEvent(VirtualAccountPaymentDetailEvent.SourceAccountSelected(intent.account))

            VirtualAccountPaymentDetailIntent.CheckPayment -> checkPayment()
            VirtualAccountPaymentDetailIntent.ClickBack ->
                sendEffect(VirtualAccountPaymentDetailEffect.NavigateBack)

            VirtualAccountPaymentDetailIntent.DismissGeneralError ->
                sendEvent(VirtualAccountPaymentDetailEvent.GeneralErrorChanged(null))
        }
    }

    override fun reduce(
        currentState: VirtualAccountPaymentDetailState,
        event: VirtualAccountPaymentDetailEvent,
    ): VirtualAccountPaymentDetailState = when (event) {
        is VirtualAccountPaymentDetailEvent.Initialized -> currentState.copy(
            isInitialized = true,
            destination = event.destination,
        )

        VirtualAccountPaymentDetailEvent.QuoteLoading -> currentState.copy(isQuoteLoading = true)
        is VirtualAccountPaymentDetailEvent.QuoteSuccess -> currentState.copy(
            isQuoteLoading = false,
            quote = event.quote,
            isConfirmationSheetVisible = true,
        )

        VirtualAccountPaymentDetailEvent.QuoteFailed -> currentState.copy(isQuoteLoading = false)
        is VirtualAccountPaymentDetailEvent.ConfirmationSheetVisibilityChanged ->
            currentState.copy(isConfirmationSheetVisible = event.isVisible)

        VirtualAccountPaymentDetailEvent.RefreshStarted -> currentState.copy(isRefreshing = true)
        is VirtualAccountPaymentDetailEvent.AmountUpdated -> currentState.copy(
            amount = event.amount.filter { it.isDigit() },
            isAmountEmptyError = false,
        )

        VirtualAccountPaymentDetailEvent.AmountEmptyError -> currentState.copy(isAmountEmptyError = true)
        VirtualAccountPaymentDetailEvent.SourceAccountsLoading -> currentState.copy(isSourceAccountsLoading = true)
        is VirtualAccountPaymentDetailEvent.SourceAccountsLoaded -> {
            // A refresh keeps the chosen account so only its balance updates
            val kept = event.accounts.firstOrNull {
                it.accountNumber == currentState.selectedSourceAccount?.accountNumber && it.isTransferable
            }
            val selected = kept
                ?: event.accounts.firstOrNull { it.isPrimary && it.isTransferable }
                ?: event.accounts.firstOrNull { it.isTransferable }
                ?: event.accounts.firstOrNull { it.isPrimary }
                ?: event.accounts.firstOrNull()
            currentState.copy(
                isSourceAccountsLoading = false,
                isRefreshing = false,
                sourceAccounts = event.accounts,
                selectedSourceAccount = selected,
            )
        }

        VirtualAccountPaymentDetailEvent.SourceAccountsFailed -> currentState.copy(
            isSourceAccountsLoading = false,
            isRefreshing = false,
        )

        is VirtualAccountPaymentDetailEvent.SourceAccountSheetVisibilityChanged ->
            currentState.copy(isSourceAccountSheetVisible = event.isVisible)

        is VirtualAccountPaymentDetailEvent.SourceAccountSelected -> currentState.copy(
            selectedSourceAccount = event.account,
            isSourceAccountSheetVisible = false,
        )

        is VirtualAccountPaymentDetailEvent.GeneralErrorChanged -> currentState.copy(generalError = event.error)
    }

    private fun loadSourceAccounts() {
        if (loadAccountsJob?.isActive == true) return
        sendEvent(VirtualAccountPaymentDetailEvent.SourceAccountsLoading)
        loadAccountsJob = viewModelScope.launch {
            startMviSuspend(
                onError = { throwable ->
                    sendEvent(VirtualAccountPaymentDetailEvent.SourceAccountsFailed)
                    throwable.toGeneralError(retry = VirtualAccountPaymentDetailIntent.LoadSourceAccounts)
                        ?.let { sendEvent(VirtualAccountPaymentDetailEvent.GeneralErrorChanged(it)) }
                },
                onSuccess = { accounts ->
                    sendEvent(VirtualAccountPaymentDetailEvent.SourceAccountsLoaded(accounts))
                },
            ) {
                getAccountsUseCase().getOrThrow()
            }
        }
    }

    private fun checkPayment() {
        val current = state.value
        val destination = current.destination ?: return
        if (current.isSourceAccountsLoading) return

        // An untouched or zero typed amount shows the "lebih dari Rp0" message
        if (!current.isFixedAmount && current.amountLong <= 0L) {
            sendEvent(VirtualAccountPaymentDetailEvent.AmountEmptyError)
            return
        }
        if (current.amountError != null) return

        val account = current.selectedSourceAccount
        if (account == null) {
            loadSourceAccounts()
            return
        }
        if (current.isBalanceInsufficient || current.isQuoteLoading) return

        sendEvent(VirtualAccountPaymentDetailEvent.QuoteLoading)
        viewModelScope.launch {
            startMviSuspend(
                onError = { throwable ->
                    sendEvent(VirtualAccountPaymentDetailEvent.QuoteFailed)
                    // TODO(va-quote-api): petakan kode error bisnis backend (tagihan kedaluwarsa, dll) jika ada
                    throwable.toGeneralError(retry = VirtualAccountPaymentDetailIntent.CheckPayment)
                        ?.let { sendEvent(VirtualAccountPaymentDetailEvent.GeneralErrorChanged(it)) }
                },
                onSuccess = { quote -> sendEvent(VirtualAccountPaymentDetailEvent.QuoteSuccess(quote)) },
            ) {
                quoteVirtualAccountUseCase(
                    inquiryId = destination.inquiryId,
                    sourceAccountNumber = account.accountNumber,
                    billAmount = current.amountLong,
                    adminFee = current.adminFee,
                    totalAmount = current.totalAmount,
                    // alias hanya ada jika "Simpan Tujuan Pembayaran" diaktifkan
                    saveAlias = destination.alias,
                )
            }
        }
    }

    private fun confirmPayment() {
        val quote = state.value.quote ?: return
        sendEvent(VirtualAccountPaymentDetailEvent.ConfirmationSheetVisibilityChanged(false))
        sendEffect(
            VirtualAccountPaymentDetailEffect.NavigateToPaymentConfirmation(
                quoteId = quote.quoteId,
                idempotencyKey = quote.idempotencyKey,
            )
        )
    }
}