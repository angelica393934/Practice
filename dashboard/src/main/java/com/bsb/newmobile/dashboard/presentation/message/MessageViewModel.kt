package com.bsb.newmobile.dashboard.presentation.message

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import com.bsb.newmobile.accountsummary.domain.model.formatIndonesianDate
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.dashboard.domain.usecase.GetMessageUnreadCountUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetMessagesUseCase
import com.bsb.newmobile.dashboard.domain.usecase.MarkMessageAsReadUseCase
import com.bsb.newmobile.dashboard.presentation.common.insertDateHeaders
import com.bsb.newmobile.shared.domain.usecase.GetTransactionHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MessageViewModel @Inject constructor(
    private val getMessagesUseCase: GetMessagesUseCase,
    private val getTransactionHistoryUseCase: GetTransactionHistoryUseCase,
    private val getMessageUnreadCountUseCase: GetMessageUnreadCountUseCase,
    private val markMessageAsReadUseCase: MarkMessageAsReadUseCase,
) : BaseMviViewModel<MessageIntent, MessageEvent, MessageState, MessageEffect>(MessageState()) {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val pagedMessages: Flow<PagingData<MessageUiItem>> = combine(
        state.map { it.selectedCategory }.distinctUntilChanged(),
        state.map { it.activeFilter }.distinctUntilChanged(),
        state.map { it.reloadSignal }.distinctUntilChanged(),
    ) { category, activeFilter, _ ->
        category to activeFilter
    }.flatMapLatest { (category, activeFilter) ->
        val source = if (category == MessageCategory.TRANSFER) {
            getTransactionHistoryUseCase(
                startDate = activeFilter.startDate,
                endDate = activeFilter.endDate,
                status = null,
            ).map { pagingData -> pagingData.map { it.toMessageItem() } }
        } else {
            getMessagesUseCase(filter = "SYSTEM")
                .map { pagingData -> pagingData.map { it.toUiModel() } }
        }
        source.map { pagingData ->
            pagingData
                .filter { item -> item.matchesFilter(activeFilter) }
                .map { MessageUiItem.Row(it) }
                .insertDateHeaders<MessageUiItem, MessageUiItem.Row>(
                    dateKey = { it.item.dateGroupKey },
                    header = { row, _ -> MessageUiItem.Header(row.item.formattedDateHeader) },
                )
        }
    }.cachedIn(viewModelScope)

    // The read overlay sits after cachedIn so opening a message never re-fetches
    val messages: Flow<PagingData<MessageUiItem>> = combine(
        pagedMessages,
        state.map { it.openedMessageIds }.distinctUntilChanged(),
    ) { pagingData, openedIds ->
        pagingData.map { uiItem ->
            if (uiItem is MessageUiItem.Row && uiItem.item.id in openedIds) {
                MessageUiItem.Row(uiItem.item.copy(isRead = true))
            } else {
                uiItem
            }
        }
    }

    init {
        loadUnreadCount()
    }

    private fun loadUnreadCount() {
        viewModelScope.launch {
            // A failure keeps the last badge value
            getMessageUnreadCountUseCase().onSuccess {
                sendEvent(MessageEvent.TransferUnreadCountLoaded(it))
            }
        }
    }

    private fun openMessage(item: MessageItem) {
        if (!item.isRead && item.id !in state.value.openedMessageIds) {
            sendEvent(MessageEvent.MessageOpened(item.id))
            // TODO(unconfirmed): a failed mark-read call doesn't revert the row (U6)
            viewModelScope.launch { markMessageAsReadUseCase(item.id) }
        }
        sendEffect(MessageEffect.NavigateToDetail(item))
    }

    override fun onIntent(intent: MessageIntent) {
        when (intent) {
            MessageIntent.LoadMessages -> Unit
            is MessageIntent.Reload -> {
                if (intent.signal == state.value.reloadSignal) return
                sendEvent(MessageEvent.ReloadRequested(intent.signal))
                loadUnreadCount()
            }
            is MessageIntent.SelectCategory -> {
                if (intent.category == state.value.selectedCategory) return
                sendEvent(MessageEvent.CategorySelected(intent.category))
            }
            MessageIntent.OpenFilterBottomSheet -> {
                sendEvent(MessageEvent.DraftFilterChanged(state.value.activeFilter))
                sendEvent(MessageEvent.FilterBottomSheetVisibilityChanged(true))
            }
            MessageIntent.DismissFilterBottomSheet -> {
                sendEvent(MessageEvent.FilterBottomSheetVisibilityChanged(false))
            }
            MessageIntent.OpenDatePickerBottomSheet -> {
                if (!state.value.isFilterBottomSheetVisible) {
                    sendEvent(MessageEvent.DraftFilterChanged(state.value.activeFilter))
                }
                sendEvent(MessageEvent.FilterBottomSheetVisibilityChanged(false))
                sendEvent(MessageEvent.DatePickerBottomSheetVisibilityChanged(true))
            }
            MessageIntent.DismissDatePickerBottomSheet -> {
                sendEvent(MessageEvent.DatePickerBottomSheetVisibilityChanged(false))
            }
            is MessageIntent.UpdateDraftFilter -> {
                sendEvent(MessageEvent.DraftFilterChanged(intent.filterState))
            }
            MessageIntent.ApplyFilter -> {
                sendEvent(MessageEvent.FilterApplied(state.value.draftFilter))
                sendEvent(MessageEvent.FilterBottomSheetVisibilityChanged(false))
            }
            is MessageIntent.SelectDateRange -> {
                val draft = state.value.draftFilter
                val isSameRange = draft.startDate == intent.startDate && draft.endDate == intent.endDate
                val updatedDraft = draft.copy(
                    startDate = intent.startDate,
                    endDate = intent.endDate,
                    quickDateOption = if (isSameRange) draft.quickDateOption else null,
                )
                sendEvent(MessageEvent.DraftFilterChanged(updatedDraft))
                sendEvent(MessageEvent.DatePickerBottomSheetVisibilityChanged(false))
                sendEvent(MessageEvent.FilterBottomSheetVisibilityChanged(true))
            }
            MessageIntent.ResetFilter -> {
                sendEvent(MessageEvent.FilterApplied(MessageFilterState.DEFAULT))
            }
            is MessageIntent.ClickMessage -> openMessage(intent.item)
        }
    }

    override fun reduce(currentState: MessageState, event: MessageEvent): MessageState =
        when (event) {
            is MessageEvent.CategorySelected -> currentState.copy(selectedCategory = event.category)
            // Fresh server data wins over the local read overlay
            is MessageEvent.ReloadRequested -> currentState.copy(
                reloadSignal = event.signal,
                openedMessageIds = emptySet(),
            )
            is MessageEvent.TransferUnreadCountLoaded -> currentState.copy(
                transferUnreadCount = event.count
            )
            is MessageEvent.MessageOpened -> currentState.copy(
                openedMessageIds = currentState.openedMessageIds + event.id,
                transferUnreadCount = (currentState.transferUnreadCount - 1).coerceAtLeast(0),
            )
            is MessageEvent.MessagesLoaded -> currentState.copy(
                allMessageGroups = event.messageGroups,
                messageGroups = event.messageGroups.applyFilter(currentState.activeFilter),
            )
            is MessageEvent.FilterBottomSheetVisibilityChanged -> currentState.copy(
                isFilterBottomSheetVisible = event.isVisible
            )
            is MessageEvent.DatePickerBottomSheetVisibilityChanged -> currentState.copy(
                isDatePickerBottomSheetVisible = event.isVisible
            )
            is MessageEvent.DraftFilterChanged -> currentState.copy(draftFilter = event.filterState)
            is MessageEvent.FilterApplied -> currentState.copy(
                activeFilter = event.filterState,
                draftFilter = event.filterState,
                messageGroups = currentState.allMessageGroups.applyFilter(event.filterState),
            )
        }
}

internal object MessageSampleData {
    private val itemCountPerDay = listOf(4, 2, 5, 3, 6, 2, 4, 3)
    private val statuses = MessageStatus.entries

    val transferMessages by lazy { transferMessages(LocalDate.now()) }

    fun transferMessages(anchorDate: LocalDate) = itemCountPerDay.mapIndexed { dayIndex, itemCount ->
        val date = anchorDate.minusDays(dayIndex.toLong())
        MessageDateGroup(
            date = date,
            dateLabel = formatIndonesianDate(date.toString()),
            items = List(itemCount) { index ->
                transferItem(
                    id = "$date-$index",
                    status = statuses[(dayIndex + index) % statuses.size]
                )
            }
        )
    }

    private fun transferItem(id: String, status: MessageStatus) = MessageItem(
        id = id,
        title = "Transfer Sesama Bank Sumsel Babel",
        sourceAccount = "19309005640",
        destinationAccount = "20309005624",
        amount = 123_456_789L,
        isDebit = true,
        status = status,
        isRead = true,
    )
}
