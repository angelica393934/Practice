package com.bsb.newmobile.transaction.presentation.virtualaccount.saved

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem
import com.bsb.newmobile.transaction.domain.usecase.DeleteVirtualAccountSavedUseCase
import com.bsb.newmobile.transaction.domain.usecase.EditVirtualAccountSavedUseCase
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountSavedListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class VirtualAccountSavedListViewModel @Inject constructor(
    private val getVirtualAccountSavedListUseCase: GetVirtualAccountSavedListUseCase,
    private val editVirtualAccountSavedUseCase: EditVirtualAccountSavedUseCase,
    private val deleteVirtualAccountSavedUseCase: DeleteVirtualAccountSavedUseCase,
) : BaseMviViewModel<
    VirtualAccountSavedListIntent,
    VirtualAccountSavedListEvent,
    VirtualAccountSavedListState,
    VirtualAccountSavedListEffect,
    >(VirtualAccountSavedListState()) {

    private var debounceJob: Job? = null
    private var saveEditJob: Job? = null
    private var deleteJob: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val savedItems: Flow<PagingData<VirtualAccountSavedItem>> = state
        .map { it.keyword }
        .distinctUntilChanged()
        .flatMapLatest { keyword -> getVirtualAccountSavedListUseCase(keyword) }
        .cachedIn(viewModelScope)

    override fun onIntent(intent: VirtualAccountSavedListIntent) {
        when (intent) {
            is VirtualAccountSavedListIntent.QueryChanged -> updateQuery(intent.query)
            VirtualAccountSavedListIntent.ClearQuery -> updateQuery("")
            VirtualAccountSavedListIntent.SubmitSearch -> applyKeyword(state.value.query)

            VirtualAccountSavedListIntent.ClickBack ->
                sendEffect(VirtualAccountSavedListEffect.NavigateBack)

            VirtualAccountSavedListIntent.ClickNewPayment ->
                sendEffect(VirtualAccountSavedListEffect.NavigateToNewPayment)

            is VirtualAccountSavedListIntent.ClickItem ->
                sendEffect(VirtualAccountSavedListEffect.NavigateToPay(intent.item))

            is VirtualAccountSavedListIntent.ClickEdit ->
                sendEvent(VirtualAccountSavedListEvent.EditSheetOpened(intent.item))

            is VirtualAccountSavedListIntent.UpdateEditAlias ->
                sendEvent(VirtualAccountSavedListEvent.EditAliasUpdated(intent.alias))

            VirtualAccountSavedListIntent.SaveEditAlias -> saveEditAlias()

            VirtualAccountSavedListIntent.DismissEditSheet -> {
                if (!state.value.isSavingEdit) {
                    sendEvent(VirtualAccountSavedListEvent.EditSheetDismissed)
                }
            }

            VirtualAccountSavedListIntent.DismissGeneralError ->
                sendEvent(VirtualAccountSavedListEvent.GeneralErrorDismissed)

            is VirtualAccountSavedListIntent.ClickDelete ->
                sendEvent(VirtualAccountSavedListEvent.DeleteSheetOpened(intent.item))

            VirtualAccountSavedListIntent.ConfirmDeleteSaved -> confirmDeleteSaved()

            VirtualAccountSavedListIntent.DismissDeleteSheet -> {
                if (!state.value.isDeletingSaved) {
                    sendEvent(VirtualAccountSavedListEvent.DeleteSheetDismissed)
                }
            }
        }
    }

    override fun reduce(
        currentState: VirtualAccountSavedListState,
        event: VirtualAccountSavedListEvent,
    ): VirtualAccountSavedListState = when (event) {
        is VirtualAccountSavedListEvent.QueryUpdated ->
            currentState.copy(query = event.query)

        is VirtualAccountSavedListEvent.KeywordUpdated ->
            currentState.copy(keyword = event.keyword)

        is VirtualAccountSavedListEvent.EditSheetOpened ->
            currentState.copy(
                editingItem = event.item,
                editAliasInput = event.item.alias,
                isSavingEdit = false,
                editAliasError = null,
            )

        is VirtualAccountSavedListEvent.EditAliasUpdated ->
            currentState.copy(
                editAliasInput = event.alias,
                editAliasError = null,
            )

        VirtualAccountSavedListEvent.EditSaving ->
            currentState.copy(
                isSavingEdit = true,
                editAliasError = null,
                generalError = null,
            )

        VirtualAccountSavedListEvent.EditSucceeded ->
            currentState.copy(
                editingItem = null,
                editAliasInput = "",
                isSavingEdit = false,
                editAliasError = null,
            )

        is VirtualAccountSavedListEvent.EditFailed ->
            currentState.copy(
                isSavingEdit = false,
                generalError = event.generalError,
            )

        VirtualAccountSavedListEvent.EditSheetDismissed ->
            currentState.copy(
                editingItem = null,
                editAliasInput = "",
                isSavingEdit = false,
                editAliasError = null,
            )

        is VirtualAccountSavedListEvent.DeleteSheetOpened ->
            currentState.copy(
                deletingItem = event.item,
                isDeletingSaved = false,
            )

        VirtualAccountSavedListEvent.DeleteLoading ->
            currentState.copy(
                isDeletingSaved = true,
                generalError = null,
            )

        VirtualAccountSavedListEvent.DeleteSucceeded ->
            currentState.copy(
                deletingItem = null,
                isDeletingSaved = false,
            )

        is VirtualAccountSavedListEvent.DeleteFailed ->
            currentState.copy(
                isDeletingSaved = false,
                generalError = event.generalError,
            )

        VirtualAccountSavedListEvent.DeleteSheetDismissed ->
            currentState.copy(
                deletingItem = null,
                isDeletingSaved = false,
            )

        VirtualAccountSavedListEvent.GeneralErrorDismissed ->
            currentState.copy(generalError = null)
    }

    /** Shows the input at once and searches [SEARCH_DEBOUNCE] after the last keystroke; clearing applies at once. */
    private fun updateQuery(query: String) {
        sendEvent(VirtualAccountSavedListEvent.QueryUpdated(query))
        if (query.isBlank()) {
            applyKeyword(query)
            return
        }
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE)
            sendEvent(VirtualAccountSavedListEvent.KeywordUpdated(query.trim()))
        }
    }

    private fun applyKeyword(query: String) {
        debounceJob?.cancel()
        sendEvent(VirtualAccountSavedListEvent.KeywordUpdated(query.trim()))
    }

    private fun saveEditAlias() {
        val currentState = state.value
        val item = currentState.editingItem ?: return
        val trimmedAlias = currentState.editAliasInput.trim()
        if (saveEditJob?.isActive == true || !currentState.isEditSaveEnabled) return

        sendEvent(VirtualAccountSavedListEvent.EditSaving)
        saveEditJob = viewModelScope.launch {
            try {
                editVirtualAccountSavedUseCase(
                    savedRecipientId = item.savedRecipientId,
                    alias = trimmedAlias,
                )
                sendEvent(VirtualAccountSavedListEvent.EditSucceeded)
                sendEffect(VirtualAccountSavedListEffect.RefreshSavedList)
                sendEffect(VirtualAccountSavedListEffect.ShowAliasUpdatedSnackbar)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                sendEvent(
                    VirtualAccountSavedListEvent.EditFailed(
                        generalError = e.toGeneralError(
                            retry = VirtualAccountSavedListIntent.SaveEditAlias,
                        ),
                    )
                )
            }
        }
    }

    private fun confirmDeleteSaved() {
        val item = state.value.deletingItem ?: return
        if (deleteJob?.isActive == true || state.value.isDeletingSaved) return

        sendEvent(VirtualAccountSavedListEvent.DeleteLoading)
        deleteJob = viewModelScope.launch {
            try {
                deleteVirtualAccountSavedUseCase(savedRecipientId = item.savedRecipientId)
                sendEvent(VirtualAccountSavedListEvent.DeleteSucceeded)
                sendEffect(VirtualAccountSavedListEffect.RefreshSavedList)
                sendEffect(VirtualAccountSavedListEffect.ShowSavedDeletedSnackbar)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                sendEvent(
                    VirtualAccountSavedListEvent.DeleteFailed(
                        generalError = e.toGeneralError(
                            retry = VirtualAccountSavedListIntent.ConfirmDeleteSaved,
                        ),
                    )
                )
            }
        }
    }

    companion object {
        val SEARCH_DEBOUNCE = 500L.milliseconds
    }
}
