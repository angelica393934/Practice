package com.bsb.newmobile.dashboard.domain.usecase

import androidx.paging.PagingData
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface GetMessagesUseCase {
    operator fun invoke(
        filter: String? = null,
        pageSize: Int = 20,
    ): Flow<PagingData<NotificationItem>>
}

class GetMessagesUseCaseImpl @Inject constructor(
    private val repository: DashboardRepository,
) : GetMessagesUseCase {
    override operator fun invoke(
        filter: String?,
        pageSize: Int,
    ): Flow<PagingData<NotificationItem>> = repository.getNotifications(
        filter = filter,
        pageSize = pageSize,
    )
}

