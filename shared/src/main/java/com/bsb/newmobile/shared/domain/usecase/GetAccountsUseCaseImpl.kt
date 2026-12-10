package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import javax.inject.Inject

class GetAccountsUseCaseImpl @Inject constructor(
    private val repository: SharedRepository,
) : GetAccountsUseCase {

    override suspend operator fun invoke(): Result<List<UserAccount>> {
        return repository.getAccounts()
    }
}
