package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.SetPrimaryAccountResult
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import javax.inject.Inject

class SetPrimaryAccountUseCaseImpl @Inject constructor(
    private val repository: SharedRepository,
) : SetPrimaryAccountUseCase {

    override suspend operator fun invoke(accountNumber: String): Result<SetPrimaryAccountResult> =
        repository.setPrimaryAccount(accountNumber)
}
