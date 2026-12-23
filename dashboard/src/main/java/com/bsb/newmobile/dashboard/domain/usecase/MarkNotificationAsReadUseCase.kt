package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface MarkNotificationAsReadUseCase {
    suspend operator fun invoke(id: String): Result<Unit>
}

class MarkNotificationAsReadUseCaseImpl @Inject constructor(
    private val repository: DashboardRepository,
) : MarkNotificationAsReadUseCase {
    override suspend operator fun invoke(id: String): Result<Unit> = repository.markNotificationAsRead(id)
}
