package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.repository.SharedRepository
import javax.inject.Inject

interface GetAccountStatementsPdfUseCase {
    suspend operator fun invoke(accountNumber: String, period: String): Result<Unit>
}

class GetAccountStatementsPdfUseCaseImpl @Inject constructor(
    private val accountRepository: SharedRepository
) : GetAccountStatementsPdfUseCase {
    override suspend operator fun invoke(accountNumber: String, period: String): Result<Unit> {
        return accountRepository.getAccountStatementsPdf(accountNumber, period)
    }
}
