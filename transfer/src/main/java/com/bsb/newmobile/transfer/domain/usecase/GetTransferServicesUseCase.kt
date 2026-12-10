package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.TransferService
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

interface GetTransferServicesUseCase {
    suspend operator fun invoke(transferType: String, bankCode: String): Result<List<TransferService>>
}

class GetTransferServicesUseCaseImpl @Inject constructor(
    private val transferRepository: TransferRepository
) : GetTransferServicesUseCase {
    override suspend operator fun invoke(transferType: String, bankCode: String): Result<List<TransferService>> {
        return transferRepository.getTransferServices(transferType, bankCode)
    }
}
