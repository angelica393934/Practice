package com.bsb.newmobile.transfer.presentation

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.model.TransferRecipient
import com.bsb.newmobile.transfer.domain.usecase.DeleteSavedRecipientsUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetRecentRecipientsUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetSavedRecipientsUseCase
import com.bsb.newmobile.transfer.domain.usecase.InquireRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.SaveTempRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.UpdateSavedRecipientAliasUseCase
import com.bsb.newmobile.transfer.util.constants.isTransferError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class TransferViewModel @Inject constructor(
    private val getRecentRecipientsUseCase: GetRecentRecipientsUseCase,
    private val getSavedRecipientsUseCase: GetSavedRecipientsUseCase,
    private val updateSavedRecipientAliasUseCase: UpdateSavedRecipientAliasUseCase,
    private val deleteSavedRecipientsUseCase: DeleteSavedRecipientsUseCase,
    private val inquireRecipientUseCase: InquireRecipientUseCase,
    private val saveTempRecipientUseCase: SaveTempRecipientUseCase,
) : BaseMviViewModel<TransferIntent, TransferEvent, TransferState, TransferEffect>(TransferState()) {

    init {
        loadRecentRecipients()
        loadSavedRecipients()
    }

    override fun onIntent(intent: TransferIntent) {
        when (intent) {
            TransferIntent.LoadRecentRecipients -> loadRecentRecipients()
            TransferIntent.LoadSavedRecipients -> loadSavedRecipients()
            is TransferIntent.SelectTab -> sendEvent(TransferEvent.TabSelected(intent.tab))
            is TransferIntent.SelectRecipient -> selectRecipient(intent.recipient)
            is TransferIntent.UpdateSearchQuery -> sendEvent(TransferEvent.SearchQueryUpdated(intent.query))
            TransferIntent.ClickTransferNow -> sendEffect(TransferEffect.NavigateToNewTransfer)
            TransferIntent.ClickScheduledTransfer -> {
                if (state.value.activeScheduleCount > 0) {
                    sendEffect(TransferEffect.NavigateToScheduledTransferList)
                } else {
                    // TODO coming soon
                    sendEvent(TransferEvent.ComingSoonSheetVisibilityChanged(true))
                }
            }
            TransferIntent.ClickBack -> sendEffect(TransferEffect.NavigateBack)
            TransferIntent.ClickClearSavedList -> {
                sendEvent(TransferEvent.SavedRecipientsLoaded(emptyList()))
            }
            is TransferIntent.ClickEditRecipient -> sendEvent(TransferEvent.EditRecipientClicked(intent.recipient))
            TransferIntent.DismissEditBottomSheet -> sendEvent(TransferEvent.EditBottomSheetDismissed)
            is TransferIntent.UpdateAliasInput -> sendEvent(TransferEvent.AliasInputUpdated(intent.alias))
            is TransferIntent.SaveRecipientAlias -> saveAlias(intent.recipientId, intent.newAlias)
            TransferIntent.ClickToggleDeleteMode -> sendEvent(TransferEvent.DeleteModeToggled)
            is TransferIntent.ToggleSelectRecipientForDelete -> sendEvent(TransferEvent.RecipientSelectToggled(intent.recipientKey))
            TransferIntent.ClickDeleteSelectedRecipients -> {
                if (state.value.selectedDeleteRecipientKeys.isNotEmpty()) {
                    sendEvent(TransferEvent.DeleteConfirmBottomSheetShown)
                }
            }
            TransferIntent.DismissDeleteConfirmBottomSheet -> sendEvent(TransferEvent.DeleteConfirmBottomSheetDismissed)
            TransferIntent.ConfirmDeleteSelectedRecipients -> deleteSelectedRecipients()
            TransferIntent.DismissTransferErrorBottomSheet -> sendEvent(TransferEvent.TransferErrorDismissed)
            TransferIntent.DismissGeneralError -> sendEvent(TransferEvent.GeneralErrorChanged(null))
            TransferIntent.DismissComingSoonSheet -> sendEvent(TransferEvent.ComingSoonSheetVisibilityChanged(false))
        }
    }

    override fun reduce(currentState: TransferState, event: TransferEvent): TransferState =
        when (event) {
            TransferEvent.LoadingRecent -> currentState.loadingRecent()
            TransferEvent.LoadingSaved -> currentState.loadingSaved()
            is TransferEvent.RecentRecipientsLoaded -> currentState.successRecent(event.items)
            is TransferEvent.SavedRecipientsLoaded -> currentState.successSaved(event.items)
            is TransferEvent.ErrorRecent -> currentState.errorRecent(event.throwable)
            is TransferEvent.ErrorSaved -> currentState.errorSaved(event.throwable)
            is TransferEvent.TabSelected -> currentState.copy(selectedTab = event.tab)
            is TransferEvent.RecipientSelected -> currentState.copy(selectedRecipient = event.recipient)
            is TransferEvent.SearchQueryUpdated -> currentState.copy(searchQuery = event.query)
            is TransferEvent.EditRecipientClicked -> currentState.copy(
                isEditBottomSheetVisible = true,
                editingRecipient = event.recipient,
                aliasInput = event.recipient.alias,
                aliasErrorMessage = null,
            )
            TransferEvent.EditBottomSheetDismissed -> currentState.copy(
                isEditBottomSheetVisible = false,
                editingRecipient = null,
                aliasInput = "",
                aliasErrorMessage = null,
            )
            is TransferEvent.AliasInputUpdated -> currentState.copy(
                aliasInput = event.alias,
                aliasErrorMessage = null,
            )
            is TransferEvent.AliasErrorChanged -> currentState.copy(
                isUpdatingAlias = false,
                aliasErrorMessage = event.message,
            )
            TransferEvent.UpdatingAliasLoading -> currentState.copy(
                isUpdatingAlias = true,
                aliasErrorMessage = null,
            )
            is TransferEvent.AliasUpdatedSuccess -> {
                val currentSavedList = (currentState.savedRecipientsState as? ScreenState.Success)?.data.orEmpty()
                val updatedList = currentSavedList.map { item ->
                    if (item.id == event.recipientId || (item.accountNumber == currentState.editingRecipient?.accountNumber && item.bankCode == currentState.editingRecipient.bankCode)) {
                        item.copy(
                            alias = event.newAlias,
                            nameInitials = TransferRecipient.extractInitials(event.newAlias.ifBlank { item.name })
                        )
                    } else {
                        item
                    }
                }
                currentState.copy(
                    isUpdatingAlias = false,
                    isEditBottomSheetVisible = false,
                    editingRecipient = null,
                    aliasInput = "",
                    aliasErrorMessage = null,
                    savedRecipientsState = ScreenState.success(updatedList)
                )
            }
            is TransferEvent.AliasUpdatedFailed -> currentState.copy(isUpdatingAlias = false)
            TransferEvent.SelectingRecipientLoading -> currentState.copy(isSelectingRecipient = true)
            TransferEvent.SelectingRecipientFinished -> currentState.copy(isSelectingRecipient = false)
            is TransferEvent.TransferErrorShown -> currentState.copy(
                transferErrorBottomSheetMessage = event.message
            )
            TransferEvent.TransferErrorDismissed -> currentState.copy(
                transferErrorBottomSheetMessage = null
            )
            TransferEvent.DeleteModeToggled -> currentState.copy(
                isDeleteMode = !currentState.isDeleteMode,
                selectedDeleteRecipientKeys = emptySet()
            )
            is TransferEvent.RecipientSelectToggled -> {
                val currentSelected = currentState.selectedDeleteRecipientKeys.toMutableSet()
                if (currentSelected.contains(event.recipientKey)) {
                    currentSelected.remove(event.recipientKey)
                } else {
                    currentSelected.add(event.recipientKey)
                }
                currentState.copy(selectedDeleteRecipientKeys = currentSelected)
            }
            TransferEvent.DeleteConfirmBottomSheetShown -> currentState.copy(isDeleteConfirmBottomSheetVisible = true)
            TransferEvent.DeleteConfirmBottomSheetDismissed -> currentState.copy(isDeleteConfirmBottomSheetVisible = false)
            TransferEvent.DeletingRecipientsLoading -> currentState.copy(isDeletingRecipients = true)
            is TransferEvent.DeleteRecipientsSuccess -> {
                val currentSavedList = (currentState.savedRecipientsState as? ScreenState.Success)?.data.orEmpty()
                val remainingList = currentSavedList.filterNot { item ->
                    val key = item.id.ifEmpty { item.accountNumber + item.bankCode }
                    event.deletedKeys.contains(key)
                }
                currentState.copy(
                    isDeletingRecipients = false,
                    isDeleteConfirmBottomSheetVisible = false,
                    isDeleteMode = false,
                    selectedDeleteRecipientKeys = emptySet(),
                    savedRecipientsState = ScreenState.success(remainingList)
                )
            }
            is TransferEvent.DeleteRecipientsFailed -> currentState.copy(isDeletingRecipients = false)
            is TransferEvent.GeneralErrorChanged -> currentState.copy(generalError = event.error)
            is TransferEvent.ComingSoonSheetVisibilityChanged -> currentState.copy(
                isComingSoonSheetVisible = event.isVisible
            )
        }

    private fun loadRecentRecipients() {
        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(TransferEvent.LoadingRecent) },
                // The recent tab shows the failure with its own retry
                onError = { throwable -> sendEvent(TransferEvent.ErrorRecent(throwable)) },
                onSuccess = { items ->
                    sendEvent(TransferEvent.RecentRecipientsLoaded(items))
                    skipIfNoRecipients()
                }
            ) {
                getRecentRecipientsUseCase()
            }
        }
    }

    private fun loadSavedRecipients() {
        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(TransferEvent.LoadingSaved) },
                onError = { throwable ->
                    sendEvent(TransferEvent.ErrorSaved(throwable))
                },
                onSuccess = { items ->
                    sendEvent(TransferEvent.SavedRecipientsLoaded(items))
                    skipIfNoRecipients()
                }
            ) {
                getSavedRecipientsUseCase()
            }
        }
    }

    private fun skipIfNoRecipients() {
        val recent = (state.value.recipientsState as? ScreenState.Success)?.data ?: return
        val saved = (state.value.savedRecipientsState as? ScreenState.Success)?.data ?: return
        if (recent.isEmpty() && saved.isEmpty()) {
            sendEffect(TransferEffect.SkipToNewTransfer)
        }
    }

    private fun saveAlias(recipientId: String, newAlias: String) {
        val currentState = state.value
        val recipient = currentState.editingRecipient
        val trimmedAlias = newAlias.trim()

        sendEvent(TransferEvent.UpdatingAliasLoading)
        viewModelScope.launch {
            try {
                if (trimmedAlias.isNotEmpty()) {
                    val beneficiaries = getSavedRecipientsUseCase(query = trimmedAlias)
                    val isDuplicate = beneficiaries
                        .filterNot {
                            it.id == recipientId ||
                                    (recipient != null && it.accountNumber == recipient.accountNumber && it.bankCode == recipient.bankCode)
                        }
                        .any {
                            it.alias.equals(trimmedAlias, ignoreCase = true) ||
                                    it.name.equals(trimmedAlias, ignoreCase = true)
                        }

                    if (isDuplicate) {
                        sendEvent(
                            TransferEvent.AliasErrorChanged(
                                "Nama alias sudah digunakan, coba lagi menggunakan nama yang lain."
                            )
                        )
                        return@launch
                    }
                }

                updateSavedRecipientAliasUseCase(recipientId, newAlias)
                sendEvent(TransferEvent.AliasUpdatedSuccess(recipientId, newAlias))
                sendEffect(TransferEffect.ShowSnackbar("Nama rekening berhasil diubah"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                sendEvent(TransferEvent.AliasUpdatedFailed(e))
                showGeneralError(
                    e,
                    retry = TransferIntent.SaveRecipientAlias(recipientId, newAlias)
                )
            }
        }
    }

    private fun deleteSelectedRecipients() {
        val selectedKeys = state.value.selectedDeleteRecipientKeys
        if (selectedKeys.isEmpty()) return

        sendEvent(TransferEvent.DeletingRecipientsLoading)
        viewModelScope.launch {
            try {
                deleteSavedRecipientsUseCase(selectedKeys.toList())
                sendEvent(TransferEvent.DeleteRecipientsSuccess(selectedKeys))
                sendEffect(TransferEffect.ShowSnackbar("Rekening Berhasil di Hapus"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                sendEvent(TransferEvent.DeleteRecipientsFailed(e))
                showGeneralError(e, retry = TransferIntent.ConfirmDeleteSelectedRecipients)
            }
        }
    }

    private fun selectRecipient(recipient: TransferRecipient) {
        viewModelScope.launch {
            startMviSuspend(
                onLoading = {
                    sendEvent(TransferEvent.SelectingRecipientLoading)
                },
                onError = { throwable ->
                    sendEvent(TransferEvent.SelectingRecipientFinished)
                    val errorCode = (throwable as? ApiException)?.code
                    if (errorCode.isTransferError) {
                        val message = throwable.message ?: "Transfer tidak dapat diproses"
                        sendEvent(TransferEvent.TransferErrorShown(message))
                    } else {
                        showGeneralError(
                            throwable,
                            retry = TransferIntent.SelectRecipient(recipient)
                        )
                    }
                },
                onSuccess = {
                    sendEvent(TransferEvent.SelectingRecipientFinished)
                    sendEvent(TransferEvent.RecipientSelected(recipient))
                    sendEffect(TransferEffect.NavigateToTransferDetail(recipient))
                }
            ) {
                val inquiry = inquireRecipientUseCase(
                    bankCode = recipient.bankCode,
                    accountNumber = recipient.accountNumber
                )
                saveTempRecipientUseCase(
                    TempRecipient(
                        inquiryId = inquiry.inquiryId,
                        name = inquiry.name,
                        bankCode = inquiry.bankCode,
                        bankName = inquiry.bankName,
                        accountNumber = inquiry.accountNumber,
                        aliasName = recipient.alias.ifEmpty { null }
                    )
                )
                inquiry
            }
        }
    }

    private fun showGeneralError(throwable: Throwable, retry: TransferIntent) {
        throwable.toGeneralError(retry)?.let { sendEvent(TransferEvent.GeneralErrorChanged(it)) }
    }
}
