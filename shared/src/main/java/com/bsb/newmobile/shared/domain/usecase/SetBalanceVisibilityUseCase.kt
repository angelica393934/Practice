package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.repository.AccountRepository
import javax.inject.Inject

interface SetBalanceVisibilityUseCase {
    operator fun invoke(isVisible: Boolean)
}

class SetBalanceVisibilityUseCaseImpl @Inject constructor(
    private val accountRepository: AccountRepository,
) : SetBalanceVisibilityUseCase {
    override fun invoke(isVisible: Boolean) = accountRepository.setBalanceVisible(isVisible)
}
