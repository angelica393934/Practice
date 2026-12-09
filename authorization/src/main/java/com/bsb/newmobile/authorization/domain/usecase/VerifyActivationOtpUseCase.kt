package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.domain.model.VerifyOtpData
import com.bsb.newmobile.authorization.domain.repository.AuthorizationRepository
import javax.inject.Inject

interface VerifyActivationOtpUseCase {
    suspend operator fun invoke(otpRef: String, otp: String): VerifyOtpData
}

class VerifyActivationOtpUseCaseImpl @Inject constructor(
    private val repository: AuthorizationRepository
) : VerifyActivationOtpUseCase {
    override suspend fun invoke(otpRef: String, otp: String): VerifyOtpData =
        repository.verifyActivationOtp(otpRef, otp)
}
