package com.bsb.newmobile.transaction.presentation.virtualaccount.recent

import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransaction

data class VirtualAccountRecentTransactionsState(
    val transactions: List<VirtualAccountTransaction> = emptyList(),
    val isLoading: Boolean = true,
    val isError: Boolean = false,
) {
    val isEmptyState: Boolean
        get() = !isLoading && !isError && transactions.isEmpty()
}

sealed interface VirtualAccountRecentTransactionsIntent {
    data object LoadTransactions : VirtualAccountRecentTransactionsIntent
    data object ClickBack : VirtualAccountRecentTransactionsIntent
    data object ClickNewPayment : VirtualAccountRecentTransactionsIntent
    data class ClickTransaction(val transaction: VirtualAccountTransaction) :
        VirtualAccountRecentTransactionsIntent
}

sealed interface VirtualAccountRecentTransactionsEvent {
    data object Loading : VirtualAccountRecentTransactionsEvent
    data class TransactionsLoaded(val transactions: List<VirtualAccountTransaction>) :
        VirtualAccountRecentTransactionsEvent

    data object LoadFailed : VirtualAccountRecentTransactionsEvent
}

sealed interface VirtualAccountRecentTransactionsEffect {
    data object NavigateBack : VirtualAccountRecentTransactionsEffect
    data object NavigateToNewPayment : VirtualAccountRecentTransactionsEffect
    data class NavigateToPayAgain(val transaction: VirtualAccountTransaction) :
        VirtualAccountRecentTransactionsEffect
}
