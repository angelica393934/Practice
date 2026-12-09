package com.bsb.newmobile.membership.domain.usecase

import com.bsb.newmobile.membership.domain.model.SetLoginPinData
import com.bsb.newmobile.membership.domain.repository.MembershipRepository
import javax.inject.Inject

interface SetLoginPinUseCase {
    suspend operator fun invoke(pin: String): SetLoginPinData
}

class SetLoginPinUseCaseImpl @Inject constructor(
    private val repository: MembershipRepository
) : SetLoginPinUseCase {
    override suspend fun invoke(pin: String): SetLoginPinData =
        repository.setLoginPin(pin)
}
