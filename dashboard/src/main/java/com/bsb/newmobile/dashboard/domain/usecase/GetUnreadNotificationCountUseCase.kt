package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface GetUnreadNotificationCountUseCase {
    suspend operator fun invoke(): Result<Unit>
}

class GetUnreadNotificationCountUseCaseImpl @Inject constructor(
    private val dashboardRepository: DashboardRepository
) : GetUnreadNotificationCountUseCase {
    override suspend operator fun invoke(): Result<Unit> {
        return dashboardRepository.getUnreadNotificationCount()
    }
}
