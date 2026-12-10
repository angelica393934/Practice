package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.repository.SharedRepository
import javax.inject.Inject

interface GetAccountStatementsUseCase {
    suspend operator fun invoke(accountNumber: String, period: String): Result<Unit>
}

class GetAccountStatementsUseCaseImpl @Inject constructor(
    private val accountRepository: SharedRepository
) : GetAccountStatementsUseCase {
    override suspend operator fun invoke(accountNumber: String, period: String): Result<Unit> {
        return accountRepository.getAccountStatements(accountNumber, period)
    }
}
