package com.bsb.newmobile.membership.domain.usecase

import com.bsb.newmobile.membership.domain.model.LoginData
import com.bsb.newmobile.membership.domain.repository.MembershipRepository
import javax.inject.Inject

interface LoginWithBiometricUseCase {
    suspend operator fun invoke(timestamp: String, nonce: String, signature: String): LoginData
}

class LoginWithBiometricUseCaseImpl @Inject constructor(
    private val repository: MembershipRepository
) : LoginWithBiometricUseCase {
    override suspend fun invoke(timestamp: String, nonce: String, signature: String): LoginData =
        repository.loginWithBiometric(timestamp, nonce, signature)
}
