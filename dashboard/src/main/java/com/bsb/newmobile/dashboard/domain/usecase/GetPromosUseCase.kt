package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.domain.model.Promo
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface GetPromosUseCase {
    suspend operator fun invoke(): List<Promo>
}

class GetPromosUseCaseImpl @Inject constructor(
    private val repository: DashboardRepository,
) : GetPromosUseCase {
    override suspend fun invoke(): List<Promo> = repository.getPromos()
}
