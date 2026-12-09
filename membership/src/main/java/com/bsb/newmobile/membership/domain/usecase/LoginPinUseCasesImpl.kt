package com.bsb.newmobile.membership.domain.usecase

import com.bsb.newmobile.shared.domain.usecase.CreateLoginPinUseCase
import com.bsb.newmobile.shared.domain.usecase.VerifyLoginPinUseCase
import javax.inject.Inject

class CreateLoginPinUseCaseImpl @Inject constructor(
    private val setLoginPinUseCase: SetLoginPinUseCase
) : CreateLoginPinUseCase {

    private companion object {
        const val CREATE_FAILED_MESSAGE = "Gagal membuat PIN akses"
    }

    override suspend fun invoke(pin: String) {
        val result = setLoginPinUseCase(pin)
        if (!result.loginPinEnabled) throw IllegalStateException(CREATE_FAILED_MESSAGE)
    }
}

class VerifyLoginPinUseCaseImpl @Inject constructor(
    private val loginWithPinUseCase: LoginWithPinUseCase
) : VerifyLoginPinUseCase {
    override suspend fun invoke(pin: String) {
        loginWithPinUseCase(pin)
    }
}
