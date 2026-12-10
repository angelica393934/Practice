package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import javax.inject.Inject

interface GetAccountDetailUseCase {
    suspend operator fun invoke(accountNumber: String): Result<UserAccount>
}

class GetAccountDetailUseCaseImpl @Inject constructor(
    private val accountRepository: SharedRepository
) : GetAccountDetailUseCase {
    override suspend operator fun invoke(accountNumber: String): Result<UserAccount> {
        return accountRepository.getAccountDetail(accountNumber)
    }
}
