package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.BiometricLoginProof

interface LoginWithBiometricProofUseCase {
    suspend operator fun invoke(proof: BiometricLoginProof)
}
