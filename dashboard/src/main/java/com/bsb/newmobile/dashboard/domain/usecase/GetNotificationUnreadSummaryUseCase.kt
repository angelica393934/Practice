package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.model.NotificationUnreadSummary
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

interface GetNotificationUnreadSummaryUseCase {
    suspend operator fun invoke(): NotificationUnreadSummary
}

class GetNotificationUnreadSummaryUseCaseImpl @Inject constructor(
    private val repository: DashboardRepository,
) : GetNotificationUnreadSummaryUseCase {
    // A failed category counts as 0 so it doesn't hide the other badges
    override suspend operator fun invoke(): NotificationUnreadSummary = coroutineScope {
        val (transaction, promo, info) = NotificationCategory.entries
            .map { category ->
                async { repository.getUnreadNotificationCount(category).getOrDefault(0) }
            }
            .map { it.await() }
        NotificationUnreadSummary(transaction = transaction, promo = promo, info = info)
    }
}
