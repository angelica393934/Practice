package com.bsb.newmobile.dashboard.domain.model

data class NotificationUnreadSummary(
    val transaction: Int = 0,
    val promo: Int = 0,
    val info: Int = 0,
) {
    fun countFor(category: NotificationCategory): Int = when (category) {
        NotificationCategory.TRANSACTION -> transaction
        NotificationCategory.PROMO -> promo
        NotificationCategory.INFO -> info
    }

    fun withCount(category: NotificationCategory, count: Int): NotificationUnreadSummary = when (category) {
        NotificationCategory.TRANSACTION -> copy(transaction = count)
        NotificationCategory.PROMO -> copy(promo = count)
        NotificationCategory.INFO -> copy(info = count)
    }
}
