package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

interface GetBanksUseCase {
    suspend operator fun invoke(): List<Bank>
}

class GetBanksUseCaseImpl @Inject constructor(
    private val repository: TransferRepository,
) : GetBanksUseCase {

    override suspend fun invoke(): List<Bank> {
        return repository.getBanks()
    }
}
