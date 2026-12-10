package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.data.model.request.GetNewsListRequest
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface GetNewsListUseCase {
    suspend operator fun invoke(request: GetNewsListRequest = GetNewsListRequest()): Result<Unit>
}

class GetNewsListUseCaseImpl @Inject constructor(
    private val dashboardRepository: DashboardRepository
) : GetNewsListUseCase {
    override suspend operator fun invoke(request: GetNewsListRequest): Result<Unit> {
        return dashboardRepository.getNewsList(request)
    }
}
