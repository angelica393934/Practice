package com.bsb.newmobile.dashboard.domain.usecase

import androidx.paging.PagingData
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import kotlinx.coroutines.flow.Flow
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface GetNotificationsUseCase {
    operator fun invoke(category: NotificationCategory): Flow<PagingData<NotificationItem>>
}

class GetNotificationsUseCaseImpl @Inject constructor(
    private val repository: DashboardRepository,
) : GetNotificationsUseCase {
    override operator fun invoke(category: NotificationCategory): Flow<PagingData<NotificationItem>> = repository.getNotificationsByCategory(category)
}
