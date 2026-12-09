package com.bsb.newmobile.membership.domain.usecase

import com.bsb.newmobile.shared.domain.model.BiometricLoginProof
import com.bsb.newmobile.shared.domain.usecase.LoginWithBiometricProofUseCase
import javax.inject.Inject

class LoginWithBiometricProofUseCaseImpl @Inject constructor(
    private val loginWithBiometricUseCase: LoginWithBiometricUseCase
) : LoginWithBiometricProofUseCase {
    override suspend fun invoke(proof: BiometricLoginProof) {
        loginWithBiometricUseCase(proof.timestamp, proof.nonce, proof.signature)
    }
}
