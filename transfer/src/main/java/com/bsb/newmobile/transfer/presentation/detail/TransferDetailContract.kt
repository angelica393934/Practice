package com.bsb.newmobile.transfer.presentation.detail

import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.strategy.OtpSession
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferQuote
import com.bsb.newmobile.transfer.presentation.detail.model.TransferServiceOption
import com.bsb.newmobile.transfer.util.constants.TransferConstants

enum class TransferExecutionType {
    IMMEDIATE,
    SCHEDULED,
}

enum class ScheduledFrequency {
    ONCE,
    MONTHLY,
}

data class ScheduledDate(
    val frequency: ScheduledFrequency = ScheduledFrequency.ONCE,
    val dayOfMonth: Int = 1,
    val dateText: String = "",
    val startMonthText: String? = null,
    val endMonthText: String? = null,
    val rangeText: String = "",
)

data class TransferConfirmation(
    val quote: TransferQuote,
    val transferService: TransferServiceOption? = null,
) {
    val serviceLabel: String
        get() = transferService?.name ?: quote.serviceLabel

    val fee: Long
        get() = transferService?.fee ?: quote.fee

    val total: Long
        get() = if (transferService != null) quote.amount + fee else quote.total

    val matchesQuote: Boolean
        get() = transferService == null ||
            (quote.serviceLabel.trim().equals(serviceLabel, ignoreCase = true) &&
                quote.fee == fee && quote.total == total)
}

data class TransferDetailState(
    val recipient: TempRecipient? = null,
    val alias: String? = null,
    /** false = same bank (default), true = interbank. Interbank shows the transfer service card. */
    val isInterbank: Boolean = false,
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
    val confirmation: TransferConfirmation? = null,
    val isConfirmationSheetVisible: Boolean = false,
    val errorMessage: String? = null,
    val isAmountEmptyError: Boolean = false,
    val quoteErrorMessage: String? = null,
    val isSameAccountError: Boolean = false,
    val generalError: GeneralError<TransferDetailIntent>? = null,
    val isScheduledTransfer: Boolean = false,
    val isScheduleEnabled: Boolean = false,
    val scheduledDate: ScheduledDate? = null,
    val hasScheduleError: Boolean = false,
    val isScheduleBottomSheetVisible: Boolean = false,
    val isComingSoonSheetVisible: Boolean = false,
    val transferServices: List<TransferServiceOption> = emptyList(),
    val selectedTransferServiceCode: String? = null,
    val isTransferServiceSheetVisible: Boolean = false,
) {
    val selectedTransferService: TransferServiceOption?
        get() = transferServices.firstOrNull { it.code == selectedTransferServiceCode }

    /** Fee of the selected service (INHOUSE is free); 0 until services are loaded. */
    val transferFee: Long
        get() = selectedTransferService?.fee ?: 0L

    val amountLong: Long
        get() = amount.filter { it.isDigit() }.toLongOrNull() ?: 0L

    val isSourceAccountSameAsDestination: Boolean
        get() {
            if (!TransferConstants.isSameBank(recipient?.bankCode)) return false

            val destAcc = recipient?.accountNumber?.filter { it.isLetterOrDigit() }.orEmpty()
            val sourceAcc = selectedSourceAccount?.accountNumber?.filter { it.isLetterOrDigit() }.orEmpty()
            return destAcc.isNotEmpty() && sourceAcc.isNotEmpty() && destAcc.equals(sourceAcc, ignoreCase = true)
        }

    /** Minimum from the selected service, or the default when services are not loaded. */
    val minTransferAmount: Long
        get() = selectedTransferService?.minAmount?.takeIf { it > 0L } ?: DEFAULT_MIN_TRANSFER_AMOUNT

    /** The lower of the per-transaction max and what the daily limit still allows. */
    val maxTransferAmount: Long
        get() = selectedTransferService
            ?.let { listOf(it.maxAmount, it.availableMaxAmount) }
            ?.filter { it > 0L }
            ?.minOrNull()
            ?: DEFAULT_MAX_TRANSFER_AMOUNT

    val isTransferValid: Boolean
        get() = amountLong in minTransferAmount..maxTransferAmount
            && executionType == TransferExecutionType.IMMEDIATE
            && (!isScheduledTransfer || !isScheduleEnabled || scheduledDate != null)
            && (!isInterbank || selectedTransferService != null)
            && !isSourceAccountSameAsDestination
}

const val DEFAULT_MIN_TRANSFER_AMOUNT = 10_000L
const val DEFAULT_MAX_TRANSFER_AMOUNT = 50_000_000L

sealed interface TransferDetailIntent {
    data object Refresh : TransferDetailIntent
    data object LoadRecipient : TransferDetailIntent
    data object LoadSourceAccounts : TransferDetailIntent
    data object LoadTransferServices : TransferDetailIntent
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
    data object ClickScheduledTransfer : TransferDetailIntent
    data object DismissComingSoonSheet : TransferDetailIntent
    data object ClickChangeTransferService : TransferDetailIntent
    data class SelectTransferService(val option: TransferServiceOption) : TransferDetailIntent
    data object DismissTransferServiceSheet : TransferDetailIntent
    data class ToggleScheduleTransfer(val isEnabled: Boolean) : TransferDetailIntent
    data object OpenScheduleBottomSheet : TransferDetailIntent
    data object DismissScheduleBottomSheet : TransferDetailIntent
    data class SelectScheduledDate(val scheduledDate: ScheduledDate) : TransferDetailIntent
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
    data class QuoteSuccess(val confirmation: TransferConfirmation) : TransferDetailEvent
    data class QuoteFailed(val message: String) : TransferDetailEvent
    data class ConfirmationSheetVisibilityChanged(val isVisible: Boolean) : TransferDetailEvent
    data object TransferExecutionLoading : TransferDetailEvent
    data object TransferExecutionSuccess : TransferDetailEvent
    data class TransferExecutionFailed(val message: String) : TransferDetailEvent
    data class GeneralErrorChanged(val error: GeneralError<TransferDetailIntent>?) :
        TransferDetailEvent
    data class InterbankSet(val isInterbank: Boolean) : TransferDetailEvent
    data class ComingSoonSheetVisibilityChanged(val isVisible: Boolean) : TransferDetailEvent
    data class TransferServicesLoaded(val services: List<TransferServiceOption>) : TransferDetailEvent
    data class TransferServiceSheetVisibilityChanged(val isVisible: Boolean) : TransferDetailEvent
    data class TransferServiceSelected(val code: String) : TransferDetailEvent
    data class ScheduledTransferModeSet(val isScheduled: Boolean) : TransferDetailEvent
    data class ScheduleTransferToggled(val isEnabled: Boolean) : TransferDetailEvent
    data class ScheduleBottomSheetVisibilityChanged(val isVisible: Boolean) : TransferDetailEvent
    data class ScheduledDateSelected(val scheduledDate: ScheduledDate) : TransferDetailEvent
    data object ScheduleValidationError : TransferDetailEvent
}

sealed interface TransferDetailEffect {
    data object NavigateBack : TransferDetailEffect
    data class NavigateToInputRecipient(
        val amount: String,
        val note: String,
        val sourceAccountNumber: String? = null,
    ) : TransferDetailEffect
    data class NavigateToMpin(val quoteId: String, val alias: String? = null) : TransferDetailEffect
    data class NavigateToOtp(
        val session: OtpSession,
        val quoteId: String,
        val alias: String? = null
    ) : TransferDetailEffect
    data class NavigateToAck(val reference: String) : TransferDetailEffect
    data class ShowToast(val message: String) : TransferDetailEffect
}
