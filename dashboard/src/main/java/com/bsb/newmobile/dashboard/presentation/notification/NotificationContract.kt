package com.bsb.newmobile.dashboard.presentation.notification

import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.model.NotificationUnreadSummary

sealed interface NotificationIntent {
    data class SelectTab(val tab: NotificationTab) : NotificationIntent
    data class ClickNotification(val item: NotificationRowUi) : NotificationIntent
    data object MarkAllAsRead : NotificationIntent
    data object Back : NotificationIntent
}

sealed interface NotificationEvent {
    data class TabSelected(val tab: NotificationTab) : NotificationEvent
    data class UnreadSummaryLoaded(val summary: NotificationUnreadSummary) : NotificationEvent
    data class NotificationRead(val id: String, val category: NotificationCategory) : NotificationEvent
    data object MarkingAllAsRead : NotificationEvent
    data class AllMarkedAsRead(val category: NotificationCategory) : NotificationEvent
    data object MarkAllAsReadFailed : NotificationEvent
}

data class NotificationState(
    val selectedTab: NotificationTab = NotificationTab.TRANSAKSI,
    val unreadSummary: NotificationUnreadSummary = NotificationUnreadSummary(),
    // Local overlay only, nothing is synced to other screens
    val readIds: Set<String> = emptySet(),
    val readAllCategories: Set<NotificationCategory> = emptySet(),
    val isMarkingAllAsRead: Boolean = false,
)

sealed interface NotificationEffect {
    data object NavigateBack : NotificationEffect
    data class NavigateToTransferAck(val reference: String) : NotificationEffect
    data object ShowMarkAllFailed : NotificationEffect
}
