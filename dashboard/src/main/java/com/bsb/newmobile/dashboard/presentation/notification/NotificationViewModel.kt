package com.bsb.newmobile.dashboard.presentation.notification

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.usecase.GetNotificationUnreadSummaryUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetNotificationsUseCase
import com.bsb.newmobile.dashboard.domain.usecase.MarkAllNotificationsAsReadUseCase
import com.bsb.newmobile.dashboard.domain.usecase.MarkNotificationAsReadUseCase
import com.bsb.newmobile.dashboard.presentation.common.insertDateHeaders
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val getNotificationUnreadSummaryUseCase: GetNotificationUnreadSummaryUseCase,
    private val markNotificationAsReadUseCase: MarkNotificationAsReadUseCase,
    private val markAllNotificationsAsReadUseCase: MarkAllNotificationsAsReadUseCase,
) : BaseMviViewModel<NotificationIntent, NotificationEvent, NotificationState, NotificationEffect>(
    NotificationState()
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val pagedNotifications: Flow<PagingData<NotificationUiItem>> = state
        .map { it.selectedTab }
        .distinctUntilChanged()
        .flatMapLatest { tab ->
            getNotificationsUseCase(tab.category).map { pagingData ->
                pagingData
                    .map { NotificationUiItem.Row(it.toRowUi(tab.category)) }
                    .insertDateHeaders<NotificationUiItem, NotificationUiItem.Row>(
                        dateKey = { it.item.dateGroupKey },
                        header = { row, isFirst -> NotificationUiItem.Header(row.item.dateLabel, isFirst) },
                    )
            }
        }
        .cachedIn(viewModelScope)

    val notifications: Flow<PagingData<NotificationUiItem>> = combine(
        pagedNotifications,
        state.map { it.readIds to it.readAllCategories }.distinctUntilChanged(),
    ) { pagingData, (readIds, readAll) ->
        pagingData.map { uiItem ->
            if (uiItem is NotificationUiItem.Row &&
                (uiItem.item.id in readIds || uiItem.item.category in readAll)
            ) {
                NotificationUiItem.Row(uiItem.item.copy(isRead = true))
            } else {
                uiItem
            }
        }
    }

    init {
        viewModelScope.launch {
            sendEvent(NotificationEvent.UnreadSummaryLoaded(getNotificationUnreadSummaryUseCase()))
        }
    }

    override fun onIntent(intent: NotificationIntent) {
        when (intent) {
            is NotificationIntent.SelectTab -> sendEvent(NotificationEvent.TabSelected(intent.tab))
            is NotificationIntent.ClickNotification -> openNotification(intent.item)
            NotificationIntent.MarkAllAsRead -> markAllAsRead()
            NotificationIntent.Back -> sendEffect(NotificationEffect.NavigateBack)
        }
    }

    override fun reduce(currentState: NotificationState, event: NotificationEvent): NotificationState =
        when (event) {
            is NotificationEvent.TabSelected -> currentState.copy(selectedTab = event.tab)
            is NotificationEvent.UnreadSummaryLoaded -> currentState.copy(unreadSummary = event.summary)
            is NotificationEvent.NotificationRead -> currentState.copy(
                readIds = currentState.readIds + event.id,
                unreadSummary = currentState.unreadSummary.withCount(
                    event.category,
                    (currentState.unreadSummary.countFor(event.category) - 1).coerceAtLeast(0),
                ),
            )
            NotificationEvent.MarkingAllAsRead -> currentState.copy(isMarkingAllAsRead = true)
            is NotificationEvent.AllMarkedAsRead -> currentState.copy(
                isMarkingAllAsRead = false,
                readAllCategories = currentState.readAllCategories + event.category,
                unreadSummary = currentState.unreadSummary.withCount(event.category, 0),
            )
            NotificationEvent.MarkAllAsReadFailed -> currentState.copy(isMarkingAllAsRead = false)
        }

    private fun openNotification(item: NotificationRowUi) {
        val isUnread = !item.isRead && item.id !in state.value.readIds
        if (isUnread) {
            sendEvent(NotificationEvent.NotificationRead(item.id, item.category))
            // TODO(unconfirmed): a failed mark-read call doesn't revert the row (U6)
            viewModelScope.launch { markNotificationAsReadUseCase(item.id) }
        }
        item.detailTarget()?.let { sendEffect(it) }
    }

    private fun markAllAsRead() {
        if (state.value.isMarkingAllAsRead) return
        val category = state.value.selectedTab.category
        sendEvent(NotificationEvent.MarkingAllAsRead)
        viewModelScope.launch {
            markAllNotificationsAsReadUseCase(category)
                .onSuccess { sendEvent(NotificationEvent.AllMarkedAsRead(category)) }
                .onFailure {
                    sendEvent(NotificationEvent.MarkAllAsReadFailed)
                    sendEffect(NotificationEffect.ShowMarkAllFailed)
                }
        }
    }
}

// TODO(unconfirmed): detail screen per notification type; TransferAck by reference for now (U12).
//  Promo/Info rows are only marked read and don't navigate (U13)
internal fun NotificationRowUi.detailTarget(): NotificationEffect? =
    reference
        ?.takeIf { category == NotificationCategory.TRANSACTION && it.isNotBlank() }
        ?.let { NotificationEffect.NavigateToTransferAck(it) }
