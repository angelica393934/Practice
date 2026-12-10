package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.repository.SharedRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

interface GetBalanceVisibilityUseCase {
    operator fun invoke(): StateFlow<Boolean>
}

class GetBalanceVisibilityUseCaseImpl @Inject constructor(
    private val accountRepository: SharedRepository,
) : GetBalanceVisibilityUseCase {
    override fun invoke(): StateFlow<Boolean> = accountRepository.isBalanceVisible
}
