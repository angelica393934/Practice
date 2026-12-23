package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface MarkMessageAsReadUseCase {
    suspend operator fun invoke(id: String): Result<Unit>
}

class MarkMessageAsReadUseCaseImpl @Inject constructor(
    private val repository: DashboardRepository,
) : MarkMessageAsReadUseCase {
    override suspend operator fun invoke(id: String): Result<Unit> = repository.markMessageAsRead(id)
}
