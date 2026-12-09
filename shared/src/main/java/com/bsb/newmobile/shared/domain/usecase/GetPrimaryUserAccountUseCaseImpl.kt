package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.repository.AccountRepository
import javax.inject.Inject

class GetPrimaryUserAccountUseCaseImpl @Inject constructor(
    private val repository: AccountRepository,
) : GetPrimaryUserAccountUseCase {

    override suspend operator fun invoke(): Result<UserAccount> {
        return repository.getPrimaryAccount()
    }
}
