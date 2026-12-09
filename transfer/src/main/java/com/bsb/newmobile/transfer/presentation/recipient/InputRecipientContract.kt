package com.bsb.newmobile.transfer.presentation.recipient

import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.transfer.domain.model.RecipientInquiry
import com.bsb.newmobile.transfer.util.constants.TransferConstants

data class InputRecipientState(
    val selectedBank: Bank? = Bank(bankCode = TransferConstants.BSB_BANK_CODE, bankName = TransferConstants.BSB_BANK_NAME, isSameBank = true),
    val accountNumber: String = "",
    val isLoading: Boolean = false,
    val inquiryResult: RecipientInquiry? = null,
    val isBottomSheetVisible: Boolean = false,
    val isSaveRecipientChecked: Boolean = false,
    val aliasName: String = "",
    val savedAlias: String? = null,
    val aliasErrorMessage: String? = null,
    val isChooseBankVisible: Boolean = false,
    val transferErrorBottomSheetMessage: String? = null,
    val errorMessage: String? = null,
    val generalError: GeneralError<InputRecipientIntent>? = null,
) {
    val isFormValid: Boolean
        get() = selectedBank != null && accountNumber.trim().isNotEmpty()

    companion object {
        const val ACCOUNT_NUMBER_MAX_LENGTH = 11
    }
}

sealed interface InputRecipientIntent {
    data class SelectBank(val bank: Bank) : InputRecipientIntent
    data class SelectBankByCode(val bankCode: String, val bankName: String? = null) : InputRecipientIntent
    data class UpdateAccountNumber(val accountNumber: String) : InputRecipientIntent
    data object OpenChooseBank : InputRecipientIntent
    data object DismissChooseBank : InputRecipientIntent
    data object CheckAccount : InputRecipientIntent
    data class ToggleSaveRecipient(val isChecked: Boolean) : InputRecipientIntent
    data class UpdateAliasName(val aliasName: String) : InputRecipientIntent
    data object DismissBottomSheet : InputRecipientIntent
    data object ConfirmRecipient : InputRecipientIntent
    data object ClickBack : InputRecipientIntent
    data object DismissTransferErrorBottomSheet : InputRecipientIntent
    data object DismissGeneralError : InputRecipientIntent
}

sealed interface InputRecipientEvent {
    data class BankSelected(val bank: Bank) : InputRecipientEvent
    data class AccountNumberUpdated(val accountNumber: String) : InputRecipientEvent
    data class ChooseBankVisibilityChanged(val isVisible: Boolean) : InputRecipientEvent
    data object InquiryLoading : InputRecipientEvent
    data class InquirySuccess(
        val inquiry: RecipientInquiry,
        val savedAlias: String? = null,
    ) : InputRecipientEvent
    data class InquiryFailed(val message: String) : InputRecipientEvent
    data class TransferErrorShown(val message: String) : InputRecipientEvent
    data object TransferErrorDismissed : InputRecipientEvent
    data class SaveRecipientToggled(val isChecked: Boolean) : InputRecipientEvent
    data class AliasNameUpdated(val aliasName: String) : InputRecipientEvent
    data class AliasErrorChanged(val message: String?) : InputRecipientEvent
    data class BottomSheetVisibilityChanged(val isVisible: Boolean) : InputRecipientEvent
    data class GeneralErrorChanged(val error: GeneralError<InputRecipientIntent>?) :
        InputRecipientEvent
}

sealed interface InputRecipientEffect {
    data object NavigateBack : InputRecipientEffect
    data class NavigateToTransferDetail(val alias: String? = null) : InputRecipientEffect
    data class ShowToast(val message: String) : InputRecipientEffect
}

