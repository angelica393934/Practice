package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface MarkAllNotificationsAsReadUseCase {
    suspend operator fun invoke(category: NotificationCategory): Result<Unit>
}

class MarkAllNotificationsAsReadUseCaseImpl @Inject constructor(
    private val repository: DashboardRepository,
) : MarkAllNotificationsAsReadUseCase {
    override suspend operator fun invoke(category: NotificationCategory): Result<Unit> = repository.markAllNotificationsAsRead(category)
}
