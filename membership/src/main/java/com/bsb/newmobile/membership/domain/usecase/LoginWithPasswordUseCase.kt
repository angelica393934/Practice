package com.bsb.newmobile.membership.domain.usecase

import com.bsb.newmobile.membership.domain.model.LoginData
import com.bsb.newmobile.membership.domain.repository.MembershipRepository
import javax.inject.Inject

interface LoginWithPasswordUseCase {
    suspend operator fun invoke(userId: String, password: String): LoginData
}

class LoginWithPasswordUseCaseImpl @Inject constructor(
    private val repository: MembershipRepository
) : LoginWithPasswordUseCase {
    override suspend fun invoke(userId: String, password: String): LoginData =
        repository.loginWithPassword(userId, password)
}
