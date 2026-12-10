package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import javax.inject.Inject

class GetPrimaryUserAccountUseCaseImpl @Inject constructor(
    private val repository: SharedRepository,
) : GetPrimaryUserAccountUseCase {

    override suspend operator fun invoke(): Result<UserAccount> {
        return repository.getPrimaryAccount()
    }
}
