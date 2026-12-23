package com.bsb.newmobile.dashboard.presentation.message

sealed interface MessageIntent {
    data object LoadMessages : MessageIntent
    data class Reload(val signal: Int) : MessageIntent
    data class SelectCategory(val category: MessageCategory) : MessageIntent
    data object OpenFilterBottomSheet : MessageIntent
    data object DismissFilterBottomSheet : MessageIntent
    data object OpenDatePickerBottomSheet : MessageIntent
    data object DismissDatePickerBottomSheet : MessageIntent
    data class UpdateDraftFilter(val filterState: MessageFilterState) : MessageIntent
    data object ApplyFilter : MessageIntent
    data class SelectDateRange(val startDate: String, val endDate: String) : MessageIntent
    data object ResetFilter : MessageIntent
    data class ClickMessage(val item: MessageItem) : MessageIntent
}

sealed interface MessageEvent {
    data class CategorySelected(val category: MessageCategory) : MessageEvent
    data class MessagesLoaded(val messageGroups: List<MessageDateGroup>) : MessageEvent
    data class FilterBottomSheetVisibilityChanged(val isVisible: Boolean) : MessageEvent
    data class DatePickerBottomSheetVisibilityChanged(val isVisible: Boolean) : MessageEvent
    data class DraftFilterChanged(val filterState: MessageFilterState) : MessageEvent
    data class FilterApplied(val filterState: MessageFilterState) : MessageEvent
    data class ReloadRequested(val signal: Int) : MessageEvent
    data class TransferUnreadCountLoaded(val count: Int) : MessageEvent
    data class MessageOpened(val id: String) : MessageEvent
}

data class MessageState(
    val selectedCategory: MessageCategory = MessageCategory.TRANSFER,
    val allMessageGroups: List<MessageDateGroup> = emptyList(),
    val messageGroups: List<MessageDateGroup> = emptyList(),
    val activeFilter: MessageFilterState = MessageFilterState.DEFAULT,
    val draftFilter: MessageFilterState = MessageFilterState.DEFAULT,
    val isFilterBottomSheetVisible: Boolean = false,
    val isDatePickerBottomSheetVisible: Boolean = false,
    val reloadSignal: Int = 0,
    val transferUnreadCount: Int = 0,
    val openedMessageIds: Set<String> = emptySet(),
) {
    val isEmpty: Boolean get() = allMessageGroups.isEmpty()
    val isFilterResultEmpty: Boolean get() = messageGroups.isEmpty()
}

sealed interface MessageEffect {
    data class NavigateToDetail(val item: MessageItem) : MessageEffect
}