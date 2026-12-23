package com.bsb.newmobile.transfer.presentation.recipient

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.transfer.domain.model.RecipientInquiry
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.model.TransferRecipient
import com.bsb.newmobile.transfer.domain.usecase.GetSavedRecipientsUseCase
import com.bsb.newmobile.transfer.domain.usecase.InquireRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.SaveTempRecipientUseCase
import com.bsb.newmobile.transfer.util.constants.TransferConstants
import com.bsb.newmobile.transfer.util.constants.isTransferError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class InputRecipientViewModel @Inject constructor(
    private val inquireRecipientUseCase: InquireRecipientUseCase,
    private val saveTempRecipientUseCase: SaveTempRecipientUseCase,
    private val getSavedRecipientsUseCase: GetSavedRecipientsUseCase,
) : BaseMviViewModel<InputRecipientIntent, InputRecipientEvent, InputRecipientState, InputRecipientEffect>(InputRecipientState()) {

    override fun onIntent(intent: InputRecipientIntent) {
        when (intent) {
            is InputRecipientIntent.SelectBank -> selectBank(intent.bank)
            is InputRecipientIntent.SelectBankByCode -> {
                val existing = state.value.selectedBank?.takeIf { it.bankCode == intent.bankCode }
                val isSameBank = existing?.isSameBank == true ||
                        intent.bankCode == TransferConstants.BSB_BANK_CODE ||
                        intent.bankCode.equals("BSB", ignoreCase = true)
                val bankName = intent.bankName ?: existing?.bankName
                ?: if (isSameBank) TransferConstants.BSB_BANK_NAME else intent.bankCode
                selectBank(
                    (existing ?: Bank(bankCode = intent.bankCode, bankName = bankName)).copy(
                        bankName = bankName,
                        isSameBank = isSameBank,
                    )
                )
            }
            is InputRecipientIntent.UpdateAccountNumber -> sendEvent(InputRecipientEvent.AccountNumberUpdated(intent.accountNumber))
            InputRecipientIntent.OpenChooseBank -> sendEvent(InputRecipientEvent.ChooseBankVisibilityChanged(true))
            InputRecipientIntent.DismissChooseBank -> sendEvent(InputRecipientEvent.ChooseBankVisibilityChanged(false))
            InputRecipientIntent.CheckAccount -> checkAccount()
            is InputRecipientIntent.ToggleSaveRecipient -> sendEvent(InputRecipientEvent.SaveRecipientToggled(intent.isChecked))
            is InputRecipientIntent.UpdateAliasName -> sendEvent(InputRecipientEvent.AliasNameUpdated(intent.aliasName))
            InputRecipientIntent.DismissBottomSheet -> sendEvent(InputRecipientEvent.BottomSheetVisibilityChanged(false))
            InputRecipientIntent.ConfirmRecipient -> confirmRecipient()
            InputRecipientIntent.ClickBack -> sendEffect(InputRecipientEffect.NavigateBack)
            InputRecipientIntent.DismissTransferErrorBottomSheet -> sendEvent(
                InputRecipientEvent.TransferErrorDismissed
            )
            InputRecipientIntent.DismissGeneralError -> sendEvent(
                InputRecipientEvent.GeneralErrorChanged(
                    null
                )
            )
        }
    }

    override fun reduce(currentState: InputRecipientState, event: InputRecipientEvent): InputRecipientState =
        when (event) {
            is InputRecipientEvent.BankSelected -> {
                val isBsb = event.bank.isSameBank ||
                        event.bank.bankCode == TransferConstants.BSB_BANK_CODE ||
                        event.bank.bankCode.equals("BSB", ignoreCase = true)
                val updatedAccountNumber = if (isBsb && currentState.accountNumber.length > InputRecipientState.ACCOUNT_NUMBER_MAX_LENGTH) {
                    currentState.accountNumber.take(InputRecipientState.ACCOUNT_NUMBER_MAX_LENGTH)
                } else {
                    currentState.accountNumber
                }
                val updatedState = currentState.copy(
                    selectedBank = event.bank,
                    accountNumber = updatedAccountNumber,
                    isChooseBankVisible = false,
                    errorMessage = null,
                )
                if (currentState.selectedBank?.bankCode != event.bank.bankCode) {
                    updatedState.copy(
                        inquiryResult = null,
                        isBottomSheetVisible = false,
                        isSaveRecipientChecked = false,
                        aliasName = "",
                        savedAlias = null,
                        aliasErrorMessage = null,
                        transferErrorBottomSheetMessage = null,
                        generalError = null,
                    )
                } else {
                    updatedState
                }
            }
            is InputRecipientEvent.AccountNumberUpdated -> {
                val isBsb = currentState.selectedBank?.let { bank ->
                    bank.isSameBank || bank.bankCode == TransferConstants.BSB_BANK_CODE || bank.bankCode.equals("BSB", ignoreCase = true)
                } == true
                val digits = event.accountNumber.filter { it.isDigit() }
                val accountNumber = if (isBsb) digits.take(InputRecipientState.ACCOUNT_NUMBER_MAX_LENGTH) else digits
                currentState.copy(
                    accountNumber = accountNumber,
                    errorMessage = null,
                )
            }
            is InputRecipientEvent.ChooseBankVisibilityChanged -> currentState.copy(
                isChooseBankVisible = event.isVisible
            )
            InputRecipientEvent.InquiryLoading -> currentState.copy(
                isLoading = true,
                errorMessage = null,
            )
            is InputRecipientEvent.InquirySuccess -> currentState.copy(
                isLoading = false,
                inquiryResult = event.inquiry,
                isBottomSheetVisible = true,
                isSaveRecipientChecked = if (event.inquiry.isSaved) false else currentState.isSaveRecipientChecked,
                aliasName = event.savedAlias ?: event.inquiry.name,
                savedAlias = event.savedAlias,
                errorMessage = null,
            )
            is InputRecipientEvent.InquiryFailed -> currentState.copy(
                isLoading = false,
                errorMessage = event.message,
            )
            is InputRecipientEvent.TransferErrorShown -> currentState.copy(
                isLoading = false,
                transferErrorBottomSheetMessage = event.message,
                errorMessage = null,
            )
            InputRecipientEvent.TransferErrorDismissed -> currentState.copy(
                transferErrorBottomSheetMessage = null,
            )
            is InputRecipientEvent.SaveRecipientToggled -> currentState.copy(
                isSaveRecipientChecked = event.isChecked,
                aliasErrorMessage = null,
                aliasName = if (event.isChecked && currentState.aliasName.isBlank()) {
                    currentState.inquiryResult?.name.orEmpty()
                } else {
                    currentState.aliasName
                }
            )
            is InputRecipientEvent.AliasNameUpdated -> currentState.copy(
                aliasName = event.aliasName,
                aliasErrorMessage = null,
            )
            is InputRecipientEvent.AliasErrorChanged -> currentState.copy(
                isLoading = false,
                aliasErrorMessage = event.message,
            )
            is InputRecipientEvent.BottomSheetVisibilityChanged -> currentState.copy(
                isBottomSheetVisible = event.isVisible,
                aliasErrorMessage = if (!event.isVisible) null else currentState.aliasErrorMessage,
            )
            is InputRecipientEvent.GeneralErrorChanged -> currentState.copy(generalError = event.error)
        }

    private fun selectBank(bank: Bank) {
        sendEvent(InputRecipientEvent.BankSelected(bank))
    }

    private fun checkAccount() {
        val currentState = state.value
        val bank = currentState.selectedBank
        if (bank == null) {
            sendEffect(InputRecipientEffect.ShowToast("Pilih bank tujuan terlebih dahulu"))
            return
        }
        val accountNumber = currentState.accountNumber.trim()
        if (accountNumber.isEmpty()) {
            sendEffect(InputRecipientEffect.ShowToast("Masukkan nomor rekening tujuan"))
            return
        }

        sendEvent(InputRecipientEvent.InquiryLoading)
        viewModelScope.launch {
            try {
                val inquiry = inquireRecipientUseCase(
                    bankCode = bank.bankCode,
                    accountNumber = accountNumber,
                )
                val savedAlias = if (inquiry.isSaved) findSavedAlias(inquiry) else null
                sendEvent(InputRecipientEvent.InquirySuccess(inquiry, savedAlias))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val errorCode = (e as? ApiException)?.code
                if (errorCode.isTransferError) {
                    val errorMsg = e.message ?: "Transfer tidak dapat diproses"
                    sendEvent(InputRecipientEvent.TransferErrorShown(errorMsg))
                } else {
                    val errorMsg = e.message ?: "Gagal memverifikasi rekening penerima"
                    sendEvent(InputRecipientEvent.InquiryFailed(errorMsg))
                    showGeneralError(e, retry = InputRecipientIntent.CheckAccount)
                }
            }
        }
    }

    private suspend fun findSavedAlias(inquiry: RecipientInquiry): String? =
        try {
            getSavedRecipientsUseCase(query = inquiry.accountNumber)
                .firstOrNull { it.isSameAccountAs(inquiry) }
                ?.alias
                ?.takeIf { it.isNotBlank() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }

    private fun TransferRecipient.isSameAccountAs(inquiry: RecipientInquiry): Boolean =
        accountNumber == inquiry.accountNumber && bankCode == inquiry.bankCode

    private fun confirmRecipient() {
        val currentState = state.value
        val inquiry = currentState.inquiryResult ?: return

        sendEvent(InputRecipientEvent.InquiryLoading)
        viewModelScope.launch {
            try {
                val trimmedAlias = currentState.aliasName.trim()
                if (currentState.isSaveRecipientChecked && trimmedAlias.isNotEmpty()) {
                    val beneficiaries = getSavedRecipientsUseCase(query = trimmedAlias)
                    val isDuplicate = beneficiaries
                        .filterNot { it.isSameAccountAs(inquiry) }
                        .any {
                            it.alias.equals(trimmedAlias, ignoreCase = true) ||
                                    it.name.equals(trimmedAlias, ignoreCase = true)
                        }

                    if (isDuplicate) {
                        sendEvent(
                            InputRecipientEvent.AliasErrorChanged(
                                "Nama alias sudah digunakan, coba lagi menggunakan nama yang lain."
                            )
                        )
                        return@launch
                    }
                }
                val aliasToSave = trimmedAlias.takeIf {
                    currentState.isSaveRecipientChecked && it.isNotEmpty() && it != currentState.savedAlias
                }

                saveTempRecipientUseCase(
                    TempRecipient(
                        inquiryId = inquiry.inquiryId,
                        name = inquiry.name,
                        bankCode = inquiry.bankCode,
                        bankName = inquiry.bankName,
                        accountNumber = inquiry.accountNumber,
                        aliasName = if (currentState.isSaveRecipientChecked) {
                            currentState.aliasName.ifBlank { inquiry.name }
                        } else {
                            null
                        },
                    )
                )
                sendEvent(InputRecipientEvent.InquiryFailed(""))
                sendEvent(InputRecipientEvent.BottomSheetVisibilityChanged(false))
                sendEffect(InputRecipientEffect.NavigateToTransferDetail(aliasToSave))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val errorMsg = e.message ?: "Gagal menyimpan penerima"
                sendEvent(InputRecipientEvent.InquiryFailed(errorMsg))
                showGeneralError(e, retry = InputRecipientIntent.ConfirmRecipient)
            }
        }
    }

    private fun showGeneralError(throwable: Throwable, retry: InputRecipientIntent) {
        throwable.toGeneralError(retry)
            ?.let { sendEvent(InputRecipientEvent.GeneralErrorChanged(it)) }
    }
}
