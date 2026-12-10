package com.bsb.newmobile.transaction.presentation.virtualaccount.recent

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountRecentTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VirtualAccountRecentTransactionsViewModel @Inject constructor(
    private val getVirtualAccountRecentTransactionsUseCase: GetVirtualAccountRecentTransactionsUseCase,
) : BaseMviViewModel<
        VirtualAccountRecentTransactionsIntent,
        VirtualAccountRecentTransactionsEvent,
        VirtualAccountRecentTransactionsState,
        VirtualAccountRecentTransactionsEffect,
        >(VirtualAccountRecentTransactionsState()) {

    private var loadJob: Job? = null

    init {
        onIntent(VirtualAccountRecentTransactionsIntent.LoadTransactions)
    }

    override fun onIntent(intent: VirtualAccountRecentTransactionsIntent) {
        when (intent) {
            VirtualAccountRecentTransactionsIntent.LoadTransactions -> loadTransactions()
            VirtualAccountRecentTransactionsIntent.ClickBack ->
                sendEffect(VirtualAccountRecentTransactionsEffect.NavigateBack)

            VirtualAccountRecentTransactionsIntent.ClickNewPayment ->
                sendEffect(VirtualAccountRecentTransactionsEffect.NavigateToNewPayment)

            is VirtualAccountRecentTransactionsIntent.ClickTransaction ->
                sendEffect(VirtualAccountRecentTransactionsEffect.NavigateToPayAgain(intent.transaction))
        }
    }

    override fun reduce(
        currentState: VirtualAccountRecentTransactionsState,
        event: VirtualAccountRecentTransactionsEvent,
    ): VirtualAccountRecentTransactionsState = when (event) {
        VirtualAccountRecentTransactionsEvent.Loading ->
            currentState.copy(isLoading = true, isError = false)

        is VirtualAccountRecentTransactionsEvent.TransactionsLoaded ->
            currentState.copy(isLoading = false, isError = false, transactions = event.transactions)

        VirtualAccountRecentTransactionsEvent.LoadFailed ->
            currentState.copy(isLoading = false, isError = true, transactions = emptyList())
    }

    private fun loadTransactions() {
        // A retry tapped while a load is running would only race the first one
        if (loadJob?.isActive == true) return
        sendEvent(VirtualAccountRecentTransactionsEvent.Loading)
        loadJob = viewModelScope.launch {
            startMviSuspend(
                onError = { sendEvent(VirtualAccountRecentTransactionsEvent.LoadFailed) },
            ) {
                val transactions = getVirtualAccountRecentTransactionsUseCase()
                sendEvent(VirtualAccountRecentTransactionsEvent.TransactionsLoaded(transactions))
            }
        }
    }
}
