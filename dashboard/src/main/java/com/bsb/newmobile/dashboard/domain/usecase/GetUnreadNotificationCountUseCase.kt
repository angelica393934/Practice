package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface GetUnreadNotificationCountUseCase {
    /** A null [category] means every category. */
    suspend operator fun invoke(category: NotificationCategory? = null): Result<Int>
}

class GetUnreadNotificationCountUseCaseImpl @Inject constructor(
    private val dashboardRepository: DashboardRepository
) : GetUnreadNotificationCountUseCase {
    override suspend operator fun invoke(category: NotificationCategory?): Result<Int> =
        dashboardRepository.getUnreadNotificationCount(category)
}
