package com.bsb.newmobile.transaction.presentation.virtualaccount.payment

import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.transaction.domain.model.VirtualAccountQuote
import com.bsb.newmobile.transaction.navigation.VirtualAccountPaymentDetailDestination

enum class VirtualAccountBillingType(val code: String, val isAmountEditable: Boolean) {
    CLOSED("C", false),
    PARTIAL("I", true),
    MINIMUM("M", true),
    MAXIMUM("L", true),
    OPEN("O", true),
    OPEN_MINIMUM("N", true),
    OPEN_MAXIMUM("X", true);

    companion object {
        // TODO(va-inquiry-api): kode yang tidak dikenal dianggap OPEN (nominal bisa diisi)
        fun from(code: String?): VirtualAccountBillingType =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: OPEN
    }
}

sealed interface VirtualAccountAmountError {
    data object Required : VirtualAccountAmountError
    data class BelowMinimum(val minAmount: Long) : VirtualAccountAmountError
    data class AboveMaximum(val maxAmount: Long) : VirtualAccountAmountError
}

data class VirtualAccountPaymentDetailState(
    val isInitialized: Boolean = false,
    val destination: VirtualAccountPaymentDetailDestination? = null,
    val amount: String = "",
    val isAmountEmptyError: Boolean = false,
    val sourceAccounts: List<UserAccount> = emptyList(),
    val selectedSourceAccount: UserAccount? = null,
    val isSourceAccountsLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSourceAccountSheetVisible: Boolean = false,
    val isQuoteLoading: Boolean = false,
    val quote: VirtualAccountQuote? = null,
    val isConfirmationSheetVisible: Boolean = false,
    val generalError: GeneralError<VirtualAccountPaymentDetailIntent>? = null,
) {
    val billingType: VirtualAccountBillingType
        get() = VirtualAccountBillingType.from(destination?.billingType)

    val isFixedAmount: Boolean
        get() = !billingType.isAmountEditable

    val additionalNote: String?
        get() = destination?.additionalNote?.takeIf { it.isNotBlank() }

    val adminFee: Long
        get() = destination?.adminFee ?: 0L

    val amountLong: Long
        get() = if (isFixedAmount) {
            destination?.billAmount ?: 0L
        } else {
            amount.filter { it.isDigit() }.toLongOrNull() ?: 0L
        }

    val totalAmount: Long
        get() = amountLong + adminFee

    /** Only for a typed amount. A null minimum counts as 0, a null maximum means no limit. */
    val amountError: VirtualAccountAmountError?
        get() {
            if (isFixedAmount) return null
            val min = destination?.minAmount?.takeIf { it > 0L }
            // TODO(va-inquiry-api): tipe I (Partial) memakai billAmount sebagai sisa tagihan kalau maxAmount kosong
            val max = destination?.maxAmount?.takeIf { it > 0L }
                ?: destination?.billAmount?.takeIf {
                    billingType == VirtualAccountBillingType.PARTIAL && it > 0L
                }
            return when {
                amountLong <= 0L ->
                    VirtualAccountAmountError.Required.takeIf { amount.isNotEmpty() || isAmountEmptyError }

                min != null && amountLong < min -> VirtualAccountAmountError.BelowMinimum(min)
                max != null && amountLong > max -> VirtualAccountAmountError.AboveMaximum(max)
                else -> null
            }
        }

    val isBalanceInsufficient: Boolean
        get() {
            val balance = selectedSourceAccount?.balance?.toLong() ?: return false
            return amountLong > 0L && totalAmount > balance
        }

    val isCheckEnabled: Boolean
        get() = isInitialized && !isBalanceInsufficient && !isSourceAccountsLoading && !isQuoteLoading
}

sealed interface VirtualAccountPaymentDetailIntent {
    data class Initialize(val destination: VirtualAccountPaymentDetailDestination) : VirtualAccountPaymentDetailIntent
    data object Refresh : VirtualAccountPaymentDetailIntent
    data object LoadSourceAccounts : VirtualAccountPaymentDetailIntent
    data class UpdateAmount(val amount: String) : VirtualAccountPaymentDetailIntent
    data object ClickChangeSourceAccount : VirtualAccountPaymentDetailIntent
    data object DismissSourceAccountSheet : VirtualAccountPaymentDetailIntent
    data class SelectSourceAccount(val account: UserAccount) : VirtualAccountPaymentDetailIntent
    data object CheckPayment : VirtualAccountPaymentDetailIntent
    data object DismissConfirmationSheet : VirtualAccountPaymentDetailIntent
    data object ConfirmPayment : VirtualAccountPaymentDetailIntent
    data object ClickBack : VirtualAccountPaymentDetailIntent
    data object DismissGeneralError : VirtualAccountPaymentDetailIntent
}

sealed interface VirtualAccountPaymentDetailEvent {
    data class Initialized(val destination: VirtualAccountPaymentDetailDestination) : VirtualAccountPaymentDetailEvent
    data object RefreshStarted : VirtualAccountPaymentDetailEvent
    data class AmountUpdated(val amount: String) : VirtualAccountPaymentDetailEvent
    data object AmountEmptyError : VirtualAccountPaymentDetailEvent
    data object SourceAccountsLoading : VirtualAccountPaymentDetailEvent
    data class SourceAccountsLoaded(val accounts: List<UserAccount>) : VirtualAccountPaymentDetailEvent
    data object SourceAccountsFailed : VirtualAccountPaymentDetailEvent
    data class SourceAccountSheetVisibilityChanged(val isVisible: Boolean) : VirtualAccountPaymentDetailEvent
    data class SourceAccountSelected(val account: UserAccount) : VirtualAccountPaymentDetailEvent
    data object QuoteLoading : VirtualAccountPaymentDetailEvent
    data class QuoteSuccess(val quote: VirtualAccountQuote) : VirtualAccountPaymentDetailEvent
    data object QuoteFailed : VirtualAccountPaymentDetailEvent
    data class ConfirmationSheetVisibilityChanged(val isVisible: Boolean) : VirtualAccountPaymentDetailEvent
    data class GeneralErrorChanged(val error: GeneralError<VirtualAccountPaymentDetailIntent>?) :
        VirtualAccountPaymentDetailEvent
}

sealed interface VirtualAccountPaymentDetailEffect {
    data object NavigateBack : VirtualAccountPaymentDetailEffect

    data class NavigateToPaymentConfirmation(
        val quoteId: String,
        val idempotencyKey: String,
    ) : VirtualAccountPaymentDetailEffect
}