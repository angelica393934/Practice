package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.domain.model.Menu
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface GetMenuUseCase {
    suspend operator fun invoke(): Menu
}

class GetMenuUseCaseImpl @Inject constructor(
    private val repository: DashboardRepository
) : GetMenuUseCase {
    override suspend fun invoke(): Menu = repository.getMenu()
}
