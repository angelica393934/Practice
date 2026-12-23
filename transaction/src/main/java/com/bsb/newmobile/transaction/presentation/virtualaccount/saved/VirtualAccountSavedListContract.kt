package com.bsb.newmobile.transaction.presentation.virtualaccount.saved

import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem

data class VirtualAccountSavedListState(
    /** What the user typed, shown in the field right away. */
    val query: String = "",
    /** Debounced, trimmed copy of [query] the list is searched with. */
    val keyword: String = "",
    val editingItem: VirtualAccountSavedItem? = null,
    val editAliasInput: String = "",
    val isSavingEdit: Boolean = false,
    val editAliasError: String? = null,
    val deletingItem: VirtualAccountSavedItem? = null,
    val isDeletingSaved: Boolean = false,
    val generalError: GeneralError<VirtualAccountSavedListIntent>? = null,
) {
    val isEditSaveEnabled: Boolean
        get() {
            val item = editingItem ?: return false
            val trimmed = editAliasInput.trim()
            return trimmed.isNotEmpty() &&
                trimmed != item.alias.trim() &&
                !isSavingEdit
        }
}

sealed interface VirtualAccountSavedListIntent {
    data class QueryChanged(val query: String) : VirtualAccountSavedListIntent
    data object ClearQuery : VirtualAccountSavedListIntent
    data object SubmitSearch : VirtualAccountSavedListIntent
    data object ClickBack : VirtualAccountSavedListIntent
    data object ClickNewPayment : VirtualAccountSavedListIntent
    data class ClickItem(val item: VirtualAccountSavedItem) : VirtualAccountSavedListIntent
    data class ClickEdit(val item: VirtualAccountSavedItem) : VirtualAccountSavedListIntent
    data class UpdateEditAlias(val alias: String) : VirtualAccountSavedListIntent
    data object SaveEditAlias : VirtualAccountSavedListIntent
    data object DismissEditSheet : VirtualAccountSavedListIntent
    data object DismissGeneralError : VirtualAccountSavedListIntent
    data class ClickDelete(val item: VirtualAccountSavedItem) : VirtualAccountSavedListIntent
    data object ConfirmDeleteSaved : VirtualAccountSavedListIntent
    data object DismissDeleteSheet : VirtualAccountSavedListIntent
}

sealed interface VirtualAccountSavedListEvent {
    data class QueryUpdated(val query: String) : VirtualAccountSavedListEvent
    data class KeywordUpdated(val keyword: String) : VirtualAccountSavedListEvent
    data class EditSheetOpened(val item: VirtualAccountSavedItem) : VirtualAccountSavedListEvent
    data class EditAliasUpdated(val alias: String) : VirtualAccountSavedListEvent
    data object EditSaving : VirtualAccountSavedListEvent
    data object EditSucceeded : VirtualAccountSavedListEvent
    data class EditFailed(
        val generalError: GeneralError<VirtualAccountSavedListIntent>?,
    ) : VirtualAccountSavedListEvent

    data object EditSheetDismissed : VirtualAccountSavedListEvent
    data class DeleteSheetOpened(val item: VirtualAccountSavedItem) : VirtualAccountSavedListEvent
    data object DeleteLoading : VirtualAccountSavedListEvent
    data object DeleteSucceeded : VirtualAccountSavedListEvent
    data class DeleteFailed(
        val generalError: GeneralError<VirtualAccountSavedListIntent>?,
    ) : VirtualAccountSavedListEvent

    data object DeleteSheetDismissed : VirtualAccountSavedListEvent
    data object GeneralErrorDismissed : VirtualAccountSavedListEvent
}

sealed interface VirtualAccountSavedListEffect {
    data object NavigateBack : VirtualAccountSavedListEffect
    data object NavigateToNewPayment : VirtualAccountSavedListEffect
    data class NavigateToPay(val item: VirtualAccountSavedItem) : VirtualAccountSavedListEffect
    data object RefreshSavedList : VirtualAccountSavedListEffect
    data object ShowAliasUpdatedSnackbar : VirtualAccountSavedListEffect
    data object ShowSavedDeletedSnackbar : VirtualAccountSavedListEffect
}
