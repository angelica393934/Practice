package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

interface GetMessageUnreadCountUseCase {
    suspend operator fun invoke(): Result<Int>
}

class GetMessageUnreadCountUseCaseImpl @Inject constructor(
    private val repository: DashboardRepository,
) : GetMessageUnreadCountUseCase {
    override suspend operator fun invoke(): Result<Int> = repository.getMessageUnreadCount()
}
