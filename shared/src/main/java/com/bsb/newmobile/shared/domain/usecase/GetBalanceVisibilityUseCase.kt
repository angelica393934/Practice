package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.repository.AccountRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

interface GetBalanceVisibilityUseCase {
    operator fun invoke(): StateFlow<Boolean>
}

class GetBalanceVisibilityUseCaseImpl @Inject constructor(
    private val accountRepository: AccountRepository,
) : GetBalanceVisibilityUseCase {
    override fun invoke(): StateFlow<Boolean> = accountRepository.isBalanceVisible
}
