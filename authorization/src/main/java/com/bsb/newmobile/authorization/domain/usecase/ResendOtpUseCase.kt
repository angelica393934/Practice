package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.domain.model.OtpData
import com.bsb.newmobile.authorization.domain.repository.AuthorizationRepository
import javax.inject.Inject

interface ResendOtpUseCase {
    suspend operator fun invoke(otpRef: String): OtpData
}

class ResendOtpUseCaseImpl @Inject constructor(
    private val repository: AuthorizationRepository
) : ResendOtpUseCase {
    override suspend fun invoke(otpRef: String): OtpData =
        repository.resendOtp(otpRef)
}
