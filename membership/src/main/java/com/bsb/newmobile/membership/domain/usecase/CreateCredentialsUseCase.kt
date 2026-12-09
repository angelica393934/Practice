package com.bsb.newmobile.membership.domain.usecase

import com.bsb.newmobile.membership.domain.model.CreateCredentialsData
import com.bsb.newmobile.membership.domain.repository.MembershipRepository
import javax.inject.Inject

interface CreateCredentialsUseCase {
    suspend operator fun invoke(userId: String, password: String): CreateCredentialsData
}

class CreateCredentialsUseCaseImpl @Inject constructor(
    private val repository: MembershipRepository
) : CreateCredentialsUseCase {
    override suspend fun invoke(userId: String, password: String): CreateCredentialsData =
        repository.createCredentials(userId, password)
}
