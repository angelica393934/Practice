package com.bsb.newmobile.transfer.presentation.detail

import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferQuote

enum class TransferExecutionType {
    IMMEDIATE,
    SCHEDULED,
}

data class TransferDetailState(
    val recipient: TempRecipient? = null,
    val alias: String? = null,
    val amount: String = "",
    val executionType: TransferExecutionType = TransferExecutionType.IMMEDIATE,
    val note: String = "",
    val sourceAccount: TransferAccountParty = TransferAccountParty(),
    val sourceAccounts: List<UserAccount> = emptyList(),
    val selectedSourceAccount: UserAccount? = null,
    val isSourceAccountsLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSourceAccountBottomSheetVisible: Boolean = false,
    val isLoadingQuote: Boolean = false,
    val isExecutingTransfer: Boolean = false,
    val quote: TransferQuote? = null,
    val isConfirmationSheetVisible: Boolean = false,
    val errorMessage: String? = null,
    val isAmountEmptyError: Boolean = false,
    val quoteErrorMessage: String? = null,
    val isSameAccountError: Boolean = false,
    val generalError: GeneralError<TransferDetailIntent>? = null,
) {
    val amountLong: Long
        get() = amount.filter { it.isDigit() }.toLongOrNull() ?: 0L

    val isSourceAccountSameAsDestination: Boolean
        get() {
            val destAcc = recipient?.accountNumber?.filter { it.isLetterOrDigit() }.orEmpty()
            val sourceAcc = selectedSourceAccount?.accountNumber?.filter { it.isLetterOrDigit() }.orEmpty()
            return destAcc.isNotEmpty() && sourceAcc.isNotEmpty() && destAcc.equals(sourceAcc, ignoreCase = true)
        }

    val isTransferValid: Boolean
        get() = amountLong in 10_000L..50_000_000L
            && executionType == TransferExecutionType.IMMEDIATE
            && !isSourceAccountSameAsDestination
}

sealed interface TransferDetailIntent {
    data object Refresh : TransferDetailIntent
    data object LoadRecipient : TransferDetailIntent
    data object LoadSourceAccounts : TransferDetailIntent
    data class UpdateAmount(val amount: String) : TransferDetailIntent
    data class SelectExecutionType(val type: TransferExecutionType) : TransferDetailIntent
    data class UpdateNote(val note: String) : TransferDetailIntent
    data object RequestQuote : TransferDetailIntent
    data object DismissConfirmationSheet : TransferDetailIntent
    data object ExecuteTransfer : TransferDetailIntent
    data object ClickBack : TransferDetailIntent
    data object ClickChangeRecipient : TransferDetailIntent
    data object ClickChangeSourceAccount : TransferDetailIntent
    data object DismissSourceAccountBottomSheet : TransferDetailIntent
    data class SelectSourceAccount(val account: UserAccount) : TransferDetailIntent
    data object DismissGeneralError : TransferDetailIntent
}

sealed interface TransferDetailEvent {
    data object RefreshStarted : TransferDetailEvent
    data class RecipientLoaded(val recipient: TempRecipient?) : TransferDetailEvent
    data class SetAlias(val alias: String?) : TransferDetailEvent
    data class AmountUpdated(val amount: String) : TransferDetailEvent
    data object AmountEmptyError : TransferDetailEvent
    data object SourceAccountSameError : TransferDetailEvent
    data class ExecutionTypeSelected(val type: TransferExecutionType) : TransferDetailEvent
    data class NoteUpdated(val note: String) : TransferDetailEvent
    data object SourceAccountsLoading : TransferDetailEvent
    data class SourceAccountsLoaded(val accounts: List<UserAccount>) : TransferDetailEvent
    data class SourceAccountsFailed(val message: String) : TransferDetailEvent
    data class SourceAccountBottomSheetVisibilityChanged(val isVisible: Boolean) : TransferDetailEvent
    data class SourceAccountSelected(val account: UserAccount) : TransferDetailEvent
    data object QuoteLoading : TransferDetailEvent
    data class QuoteSuccess(val quote: TransferQuote) : TransferDetailEvent
    data class QuoteFailed(val message: String) : TransferDetailEvent
    data class ConfirmationSheetVisibilityChanged(val isVisible: Boolean) : TransferDetailEvent
    data object TransferExecutionLoading : TransferDetailEvent
    data object TransferExecutionSuccess : TransferDetailEvent
    data class TransferExecutionFailed(val message: String) : TransferDetailEvent
    data class GeneralErrorChanged(val error: GeneralError<TransferDetailIntent>?) :
        TransferDetailEvent
}

sealed interface TransferDetailEffect {
    data object NavigateBack : TransferDetailEffect
    data class NavigateToInputRecipient(
        val amount: String,
        val note: String,
        val sourceAccountNumber: String? = null,
    ) : TransferDetailEffect
    data class NavigateToMpin(val quoteId: String, val alias: String? = null) : TransferDetailEffect
    data class NavigateToAck(val reference: String) : TransferDetailEffect
    data class ShowToast(val message: String) : TransferDetailEffect
}
