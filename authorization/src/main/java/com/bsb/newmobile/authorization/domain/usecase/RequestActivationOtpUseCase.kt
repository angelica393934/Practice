package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.domain.model.OtpData
import com.bsb.newmobile.authorization.domain.repository.AuthorizationRepository
import javax.inject.Inject

interface RequestActivationOtpUseCase {
    suspend operator fun invoke(phoneNumber: String): OtpData
}

class RequestActivationOtpUseCaseImpl @Inject constructor(
    private val repository: AuthorizationRepository
) : RequestActivationOtpUseCase {
    override suspend fun invoke(phoneNumber: String): OtpData =
        repository.requestActivationOtp(phoneNumber)
}
