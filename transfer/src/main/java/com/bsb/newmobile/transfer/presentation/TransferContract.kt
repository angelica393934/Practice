package com.bsb.newmobile.transfer.presentation

import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.transfer.domain.model.TransferRecipient

enum class TransferTab {
    RECENT,
    SAVED
}

sealed interface TransferIntent {
    data object LoadRecentRecipients : TransferIntent
    data object LoadSavedRecipients : TransferIntent
    data class SelectTab(val tab: TransferTab) : TransferIntent
    data class SelectRecipient(val recipient: TransferRecipient) : TransferIntent
    data class UpdateSearchQuery(val query: String) : TransferIntent
    data object ClickTransferNow : TransferIntent
    data object ClickScheduledTransfer : TransferIntent
    data object ClickBack : TransferIntent
    data object ClickClearSavedList : TransferIntent
    data class ClickEditRecipient(val recipient: TransferRecipient) : TransferIntent
    data object DismissEditBottomSheet : TransferIntent
    data class UpdateAliasInput(val alias: String) : TransferIntent
    data class SaveRecipientAlias(val recipientId: String, val newAlias: String) : TransferIntent
    // Delete Mode Intents
    data object ClickToggleDeleteMode : TransferIntent
    data class ToggleSelectRecipientForDelete(val recipientKey: String) : TransferIntent
    data object ClickDeleteSelectedRecipients : TransferIntent
    data object DismissDeleteConfirmBottomSheet : TransferIntent
    data object ConfirmDeleteSelectedRecipients : TransferIntent
    data object DismissTransferErrorBottomSheet : TransferIntent
    data object DismissGeneralError : TransferIntent
    data object DismissComingSoonSheet : TransferIntent
}

sealed interface TransferEvent {
    data object LoadingRecent : TransferEvent
    data object LoadingSaved : TransferEvent
    data class RecentRecipientsLoaded(val items: List<TransferRecipient>) : TransferEvent
    data class SavedRecipientsLoaded(val items: List<TransferRecipient>) : TransferEvent
    data class ErrorRecent(val throwable: Throwable) : TransferEvent
    data class ErrorSaved(val throwable: Throwable) : TransferEvent
    data class TabSelected(val tab: TransferTab) : TransferEvent
    data class RecipientSelected(val recipient: TransferRecipient) : TransferEvent
    data class SearchQueryUpdated(val query: String) : TransferEvent
    data class EditRecipientClicked(val recipient: TransferRecipient) : TransferEvent
    data object EditBottomSheetDismissed : TransferEvent
    data class AliasInputUpdated(val alias: String) : TransferEvent
    data object UpdatingAliasLoading : TransferEvent
    data class AliasUpdatedSuccess(val recipientId: String, val newAlias: String) : TransferEvent
    data class AliasUpdatedFailed(val throwable: Throwable) : TransferEvent
    data class AliasErrorChanged(val message: String?) : TransferEvent
    data object SelectingRecipientLoading : TransferEvent
    data object SelectingRecipientFinished : TransferEvent
    data class TransferErrorShown(val message: String) : TransferEvent
    data object TransferErrorDismissed : TransferEvent
    // Delete Mode Events
    data object DeleteModeToggled : TransferEvent
    data class RecipientSelectToggled(val recipientKey: String) : TransferEvent
    data object DeleteConfirmBottomSheetShown : TransferEvent
    data object DeleteConfirmBottomSheetDismissed : TransferEvent
    data object DeletingRecipientsLoading : TransferEvent
    data class DeleteRecipientsSuccess(val deletedKeys: Set<String>) : TransferEvent
    data class DeleteRecipientsFailed(val throwable: Throwable) : TransferEvent
    data class GeneralErrorChanged(val error: GeneralError<TransferIntent>?) : TransferEvent
    data class ComingSoonSheetVisibilityChanged(val isVisible: Boolean) : TransferEvent
}

data class TransferState(
    val selectedTab: TransferTab = TransferTab.RECENT,
    val recipientsState: ScreenState<List<TransferRecipient>> = ScreenState.default(),
    val savedRecipientsState: ScreenState<List<TransferRecipient>> = ScreenState.default(),
    val searchQuery: String = "",
    val selectedRecipient: TransferRecipient? = null,
    val isSelectingRecipient: Boolean = false,
    val activeScheduleCount: Int = 0,
    val transferErrorBottomSheetMessage: String? = null,
    val isEditBottomSheetVisible: Boolean = false,
    val editingRecipient: TransferRecipient? = null,
    val aliasInput: String = "",
    val aliasErrorMessage: String? = null,
    val isUpdatingAlias: Boolean = false,
    // Delete Mode State
    val isDeleteMode: Boolean = false,
    val selectedDeleteRecipientKeys: Set<String> = emptySet(),
    val isDeleteConfirmBottomSheetVisible: Boolean = false,
    val isDeletingRecipients: Boolean = false,
    val generalError: GeneralError<TransferIntent>? = null,
    val isComingSoonSheetVisible: Boolean = false,
) {
    fun loadingRecent() = copy(recipientsState = ScreenState.loading())
    fun successRecent(data: List<TransferRecipient>) = copy(recipientsState = ScreenState.success(data))
    fun errorRecent(error: Throwable) = copy(recipientsState = ScreenState.error(error, error.message.orEmpty()))

    fun loadingSaved() = copy(savedRecipientsState = ScreenState.loading())
    fun successSaved(data: List<TransferRecipient>) = copy(savedRecipientsState = ScreenState.success(data))
    fun errorSaved(error: Throwable) = copy(savedRecipientsState = ScreenState.error(error, error.message.orEmpty()))
}

sealed interface TransferEffect {
    data class ShowSnackbar(val message: String) : TransferEffect
    data object NavigateBack : TransferEffect
    data class NavigateToTransferDetail(val recipient: TransferRecipient) : TransferEffect
    data object NavigateToNewTransfer : TransferEffect
    data object SkipToNewTransfer : TransferEffect
    data object NavigateToScheduledTransferIntro : TransferEffect
    data object NavigateToScheduledTransferList : TransferEffect
}
