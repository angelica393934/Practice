package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.domain.model.BiometricData
import com.bsb.newmobile.authorization.domain.repository.AuthorizationRepository
import javax.inject.Inject

interface DisableBiometricUseCase {
    suspend operator fun invoke(): BiometricData
}

class DisableBiometricUseCaseImpl @Inject constructor(
    private val repository: AuthorizationRepository
) : DisableBiometricUseCase {
    override suspend fun invoke(): BiometricData =
        repository.disableBiometric()
}
