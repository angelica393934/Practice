package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.data.model.request.ResetCredentialsRequest
import com.bsb.newmobile.authorization.domain.repository.AuthorizationRepository
import javax.inject.Inject

interface ResetCredentialsUseCase {
    suspend operator fun invoke(request: ResetCredentialsRequest): Result<Unit>
}

class ResetCredentialsUseCaseImpl @Inject constructor(
    private val authorizationRepository: AuthorizationRepository
) : ResetCredentialsUseCase {
    override suspend operator fun invoke(request: ResetCredentialsRequest): Result<Unit> {
        return authorizationRepository.resetCredentials(request)
    }
}
