package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.Profile
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import javax.inject.Inject

interface GetProfileUseCase {
    suspend operator fun invoke(): Profile
}

class GetProfileUseCaseImpl @Inject constructor(
    private val sharedRepository: SharedRepository
) : GetProfileUseCase {
    override suspend fun invoke(): Profile = sharedRepository.getProfile()
}
