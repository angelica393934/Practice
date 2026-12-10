package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.data.model.request.NotificationDetailRequest
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface GetNotificationDetailUseCase {
    suspend operator fun invoke(request: NotificationDetailRequest): Result<Unit>
}

class GetNotificationDetailUseCaseImpl @Inject constructor(
    private val dashboardRepository: DashboardRepository
) : GetNotificationDetailUseCase {
    override suspend operator fun invoke(request: NotificationDetailRequest): Result<Unit> {
        return dashboardRepository.getNotificationDetail(request)
    }
}
