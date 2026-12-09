package com.bsb.newmobile.accountsummary.presentation.transactionhistory

import com.bsb.newmobile.accountsummary.domain.model.TransactionFilterState
import com.bsb.newmobile.accountsummary.domain.model.TransactionHistoryItem
import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.shared.domain.model.UserAccount

// Primary account owned by the host screen, so History does not hit the account API itself
data class TransactionHistoryAccountSource(
    val account: UserAccount?,
    val isLoading: Boolean = false,
    val isError: Boolean = false,
)

sealed interface TransactionHistoryIntent {
    data object LoadData : TransactionHistoryIntent
    data object LoadAccounts : TransactionHistoryIntent
    data object RefreshAccount : TransactionHistoryIntent
    data object InvalidateAccountList : TransactionHistoryIntent
    data class Reload(val signal: Int) : TransactionHistoryIntent
    data class SyncPrimaryAccount(val source: TransactionHistoryAccountSource) :
        TransactionHistoryIntent
    data object ToggleBalanceVisibility : TransactionHistoryIntent
    data class CopyAccountNumber(val accountNumber: String = "") : TransactionHistoryIntent
    data object TransferFunds : TransactionHistoryIntent
    data object ViewOtherAccounts : TransactionHistoryIntent
    data object DismissAccountsBottomSheet : TransactionHistoryIntent
    data class SelectPrimaryAccount(val accountNumber: String) : TransactionHistoryIntent
    data object OpenFilterBottomSheet : TransactionHistoryIntent
    data object DismissFilterBottomSheet : TransactionHistoryIntent
    data object OpenDatePickerBottomSheet : TransactionHistoryIntent
    data object DismissDatePickerBottomSheet : TransactionHistoryIntent
    data class ApplyFilter(val filterState: TransactionFilterState) : TransactionHistoryIntent
    data class SelectDateRange(val startDate: String, val endDate: String) : TransactionHistoryIntent
    data object ResetFilter : TransactionHistoryIntent
    data class ClickTransaction(val item: TransactionHistoryItem) : TransactionHistoryIntent
    data object OpenMoveBalanceAccountSelection : TransactionHistoryIntent
    data object DismissMoveBalanceAccountSelection : TransactionHistoryIntent
    data class SelectMoveBalanceAccount(val accountNumber: String) : TransactionHistoryIntent
    data object DismissMoveBalanceAmountSheet : TransactionHistoryIntent
    data class SubmitMoveBalanceTransfer(val amount: String) : TransactionHistoryIntent
    data object DismissGeneralError : TransactionHistoryIntent
}

sealed interface TransactionHistoryEvent {
    data class BalanceVisibilityToggled(val isVisible: Boolean) : TransactionHistoryEvent
    data class FilterBottomSheetVisibilityChanged(val isVisible: Boolean) : TransactionHistoryEvent
    data class DatePickerBottomSheetVisibilityChanged(val isVisible: Boolean) : TransactionHistoryEvent
    data class FilterApplied(val filterState: TransactionFilterState) : TransactionHistoryEvent
    data class ReloadRequested(val signal: Int) : TransactionHistoryEvent
    data object AccountsLoading : TransactionHistoryEvent
    data class PrimaryAccountSynced(val source: TransactionHistoryAccountSource) :
        TransactionHistoryEvent

    data object AccountListLoading : TransactionHistoryEvent
    data class AccountListLoaded(val accounts: List<UserAccount>) : TransactionHistoryEvent
    data object AccountListFailed : TransactionHistoryEvent
    data class AccountsError(val message: String) : TransactionHistoryEvent
    data class AccountsBottomSheetVisibilityChanged(val isVisible: Boolean) : TransactionHistoryEvent
    data class PrimaryAccountChanged(val selectedAccountNumber: String) : TransactionHistoryEvent
    data class MoveBalanceAccountSheetVisibilityChanged(val isVisible: Boolean) : TransactionHistoryEvent
    data class MoveBalanceAmountSheetVisibilityChanged(
        val isVisible: Boolean,
        val selectedAccount: UserAccount? = null,
    ) : TransactionHistoryEvent
    data class MoveBalanceLoadingChanged(val isLoading: Boolean) : TransactionHistoryEvent
    data class GeneralErrorChanged(val error: GeneralError<TransactionHistoryIntent>?) :
        TransactionHistoryEvent
}

data class TransactionHistoryState(
    val contentState: ScreenState<Unit> = ScreenState.default(),
    val accounts: List<UserAccount> = emptyList(),
    val isAccountsLoading: Boolean = false,
    val isAccountListLoading: Boolean = false,
    val isAccountsError: Boolean = false,
    val accountsErrorMessage: String = "",
    val selectedAccount: UserAccount? = null,
    val accountNumber: String = "",
    val balance: String = "Rp -",
    val accountType: String = "Tabungan",
    val isBalanceVisible: Boolean = false,
    val isFilterBottomSheetVisible: Boolean = false,
    val isDatePickerBottomSheetVisible: Boolean = false,
    val isAccountsBottomSheetVisible: Boolean = false,
    val isMoveBalanceAccountSheetVisible: Boolean = false,
    val isMoveBalanceAmountSheetVisible: Boolean = false,
    val moveBalanceSelectedAccount: UserAccount? = null,
    val isMoveBalanceLoading: Boolean = false,
    val activeFilter: TransactionFilterState = TransactionFilterState.DEFAULT,
    val reloadSignal: Int = 0,
    val generalError: GeneralError<TransactionHistoryIntent>? = null,
) {
    // The full list is only fetched on demand, the primary account stands in until it arrives
    val displayedAccounts: List<UserAccount>
        get() = accounts.ifEmpty { listOfNotNull(selectedAccount) }
}

sealed interface TransactionHistoryEffect {
    data class ShowSnackBar(val message: String) : TransactionHistoryEffect
    data object NavigateToTransfer : TransactionHistoryEffect
    data class NavigateToTransferMpin(val quoteId: String) : TransactionHistoryEffect
    data object NavigateToOtherAccounts : TransactionHistoryEffect
    data class NavigateToDetail(val item: TransactionHistoryItem) : TransactionHistoryEffect
    data class PrimaryAccountChanged(val account: UserAccount) : TransactionHistoryEffect
}
