package com.bsb.newmobile.membership.domain.usecase

import com.bsb.newmobile.membership.domain.model.LoginData
import com.bsb.newmobile.membership.domain.repository.MembershipRepository
import javax.inject.Inject

interface LoginWithPinUseCase {
    suspend operator fun invoke(pin: String): LoginData
}

class LoginWithPinUseCaseImpl @Inject constructor(
    private val repository: MembershipRepository
) : LoginWithPinUseCase {
    override suspend fun invoke(pin: String): LoginData =
        repository.loginWithPin(pin)
}
