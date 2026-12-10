package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.data.model.request.NewsDetailRequest
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface GetNewsDetailUseCase {
    suspend operator fun invoke(request: NewsDetailRequest): Result<Unit>
}

class GetNewsDetailUseCaseImpl @Inject constructor(
    private val dashboardRepository: DashboardRepository
) : GetNewsDetailUseCase {
    override suspend operator fun invoke(request: NewsDetailRequest): Result<Unit> {
        return dashboardRepository.getNewsDetail(request)
    }
}
