package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.domain.model.BiometricData
import com.bsb.newmobile.authorization.domain.repository.AuthorizationRepository
import javax.inject.Inject

interface EnableBiometricUseCase {
    suspend operator fun invoke(
        publicKey: String,
        keyAlgorithm: String,
        biometricType: String
    ): BiometricData
}

class EnableBiometricUseCaseImpl @Inject constructor(
    private val repository: AuthorizationRepository
) : EnableBiometricUseCase {
    override suspend fun invoke(
        publicKey: String,
        keyAlgorithm: String,
        biometricType: String
    ): BiometricData = repository.enableBiometric(publicKey, keyAlgorithm, biometricType)
}
