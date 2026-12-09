package com.bsb.newmobile.transfer.presentation.recipient.bank

import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.transfer.util.constants.TransferConstants

data class ChooseBankState(
    val banks: List<Bank> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val selectedBank: Bank? = null,
    val generalError: GeneralError<ChooseBankIntent>? = null,
) {
    val sameBanks: List<Bank>
        get() = banks.filter { it.isSameBank || it.bankCode.equals("BSB", ignoreCase = true) || it.bankCode == TransferConstants.BSB_BANK_CODE }
            .filter { searchQuery.isBlank() || it.bankName.contains(searchQuery, ignoreCase = true) || it.bankCode.contains(searchQuery, ignoreCase = true) }

    val otherBanks: List<Bank>
        get() = if (!IS_OTHER_BANKS_ENABLED) emptyList() else banks.filter {
            !it.isSameBank && !it.bankCode.equals(
                "BSB",
                ignoreCase = true
            ) && it.bankCode != TransferConstants.BSB_BANK_CODE
        }
            .filter { searchQuery.isBlank() || it.bankName.contains(searchQuery, ignoreCase = true) || it.bankCode.contains(searchQuery, ignoreCase = true) }

    companion object {
        // Transfer to other banks is not supported yet, only Bank Sumselbabel is selectable.
        const val IS_OTHER_BANKS_ENABLED = false
    }
}

sealed interface ChooseBankIntent {
    data object LoadBanks : ChooseBankIntent
    data class UpdateSearchQuery(val query: String) : ChooseBankIntent
    data class SelectBank(val bank: Bank) : ChooseBankIntent
    data object ClickBack : ChooseBankIntent
    data object DismissGeneralError : ChooseBankIntent
}

sealed interface ChooseBankEvent {
    data object Loading : ChooseBankEvent
    data class BanksLoaded(val banks: List<Bank>) : ChooseBankEvent
    data class SearchQueryUpdated(val query: String) : ChooseBankEvent
    data class BankSelected(val bank: Bank) : ChooseBankEvent
    data class GeneralErrorChanged(val error: GeneralError<ChooseBankIntent>?) : ChooseBankEvent
}

sealed interface ChooseBankEffect {
    data class BankSelected(val bank: Bank) : ChooseBankEffect
    data object NavigateBack : ChooseBankEffect
}

