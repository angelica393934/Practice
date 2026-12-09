package com.bsb.newmobile.shared.domain.usecase

interface CreateLoginPinUseCase {
    suspend operator fun invoke(pin: String)
}

interface VerifyLoginPinUseCase {
    suspend operator fun invoke(pin: String)
}
