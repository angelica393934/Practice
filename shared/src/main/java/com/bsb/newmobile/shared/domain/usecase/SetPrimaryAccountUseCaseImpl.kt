package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.SetPrimaryAccountResult
import com.bsb.newmobile.shared.domain.repository.AccountRepository
import javax.inject.Inject

class SetPrimaryAccountUseCaseImpl @Inject constructor(
    private val repository: AccountRepository,
) : SetPrimaryAccountUseCase {

    override suspend operator fun invoke(accountNumber: String): Result<SetPrimaryAccountResult> =
        repository.setPrimaryAccount(accountNumber)
}
