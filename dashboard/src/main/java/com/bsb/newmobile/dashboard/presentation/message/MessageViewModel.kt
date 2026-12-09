package com.bsb.newmobile.dashboard.presentation.message

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.insertSeparators
import androidx.paging.map
import com.bsb.newmobile.accountsummary.domain.model.formatIndonesianDate
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.dashboard.domain.usecase.GetMessagesUseCase
import com.bsb.newmobile.shared.domain.usecase.GetTransactionHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MessageViewModel @Inject constructor(
    private val getMessagesUseCase: GetMessagesUseCase,
    private val getTransactionHistoryUseCase: GetTransactionHistoryUseCase,
) : BaseMviViewModel<MessageIntent, MessageEvent, MessageState, MessageEffect>(MessageState()) {

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages: Flow<PagingData<MessageUiItem>> = combine(
        state.map { it.selectedCategory }.distinctUntilChanged(),
        state.map { it.activeFilter }.distinctUntilChanged(),
        state.map { it.reloadSignal }.distinctUntilChanged(),
    ) { category, activeFilter, _ ->
        category to activeFilter
    }.flatMapLatest { (category, activeFilter) ->
        if (category == MessageCategory.TRANSFER) {
            getTransactionHistoryUseCase(
                startDate = activeFilter.startDate,
                endDate = activeFilter.endDate,
                status = null,
            ).map { pagingData ->
                pagingData
                    .map { it.toMessageItem() }
                    .filter { item -> item.matchesFilter(activeFilter) }
                    .map { MessageUiItem.Row(it) }
                    .insertSeparators { before, after ->
                        when {
                            after == null -> null
                            before == null || before.item.dateGroupKey != after.item.dateGroupKey -> {
                                MessageUiItem.Header(after.item.formattedDateHeader)
                            }
                            else -> null
                        }
                    }
            }
        } else {
            getMessagesUseCase(filter = "SYSTEM")
                .map { pagingData ->
                    pagingData
                        .map { it.toUiModel() }
                        .filter { item -> item.matchesFilter(activeFilter) }
                        .map { MessageUiItem.Row(it) }
                        .insertSeparators { before, after ->
                            when {
                                after == null -> null
                                before == null || before.item.dateGroupKey != after.item.dateGroupKey -> {
                                    MessageUiItem.Header(after.item.formattedDateHeader)
                                }
                                else -> null
                            }
                        }
                }
        }
    }.cachedIn(viewModelScope)

    override fun onIntent(intent: MessageIntent) {
        when (intent) {
            MessageIntent.LoadMessages -> Unit
            is MessageIntent.Reload -> sendEvent(MessageEvent.ReloadRequested(intent.signal))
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
            is MessageIntent.ClickMessage -> {
                sendEffect(MessageEffect.NavigateToDetail(intent.item))
            }
        }
    }

    override fun reduce(currentState: MessageState, event: MessageEvent): MessageState =
        when (event) {
            is MessageEvent.CategorySelected -> currentState.copy(selectedCategory = event.category)
            is MessageEvent.ReloadRequested -> currentState.copy(reloadSignal = event.signal)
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
    )
}
