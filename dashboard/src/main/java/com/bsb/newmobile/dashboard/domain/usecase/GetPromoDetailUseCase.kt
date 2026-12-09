package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.domain.model.Promo
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface GetPromoDetailUseCase {
    suspend operator fun invoke(id: String): Promo?
}

class GetPromoDetailUseCaseImpl @Inject constructor(
    private val repository: DashboardRepository,
) : GetPromoDetailUseCase {
    override suspend fun invoke(id: String): Promo? = repository.getPromoDetail(id)
}
