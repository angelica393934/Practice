package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.AnonymousSessionData
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import javax.inject.Inject

interface GenerateAnonymousTokenUseCase {
    suspend operator fun invoke(waitForConnection: Boolean = true): AnonymousSessionData
}

class GenerateAnonymousTokenUseCaseImpl @Inject constructor(
    private val sharedRepository: SharedRepository
) : GenerateAnonymousTokenUseCase {
    override suspend fun invoke(waitForConnection: Boolean): AnonymousSessionData {
        return sharedRepository.generateAnonymousToken(waitForConnection)
    }
}
