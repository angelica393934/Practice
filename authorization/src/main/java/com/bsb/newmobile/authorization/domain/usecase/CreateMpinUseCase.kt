package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.domain.model.MpinData
import com.bsb.newmobile.authorization.domain.repository.AuthorizationRepository
import javax.inject.Inject

interface CreateMpinUseCase {
    suspend operator fun invoke(mpin: String): MpinData
}

class CreateMpinUseCaseImpl @Inject constructor(
    private val repository: AuthorizationRepository
) : CreateMpinUseCase {
    override suspend fun invoke(mpin: String): MpinData =
        repository.createMpin(mpin)
}
