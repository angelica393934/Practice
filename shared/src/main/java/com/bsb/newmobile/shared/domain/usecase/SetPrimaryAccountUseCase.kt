package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.SetPrimaryAccountResult

interface SetPrimaryAccountUseCase {
    suspend operator fun invoke(accountNumber: String): Result<SetPrimaryAccountResult>
}

