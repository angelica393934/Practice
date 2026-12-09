package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.repository.SharedRepository
import timber.log.Timber
import javax.inject.Inject

interface LogoutUseCase {
    suspend operator fun invoke()
}

class LogoutUseCaseImpl @Inject constructor(
    private val sharedRepository: SharedRepository,
    private val generateAnonymousTokenUseCase: GenerateAnonymousTokenUseCase,
) : LogoutUseCase {
    override suspend fun invoke() {
        try {
            sharedRepository.logout()
        } finally {
            try {
                generateAnonymousTokenUseCase(waitForConnection = false)
            } catch (e: Exception) {
                Timber.e(e, "Failed to re-generate anonymous token after logout")
            }
        }
    }
}
