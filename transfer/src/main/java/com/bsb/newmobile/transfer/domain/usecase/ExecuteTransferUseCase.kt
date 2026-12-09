package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

interface ExecuteTransferUseCase {
    suspend operator fun invoke(
        quoteId: String,
        mpin: String,
        alias: String? = null
    ): TransferReceipt
}

class ExecuteTransferUseCaseImpl @Inject constructor(
    private val repository: TransferRepository,
) : ExecuteTransferUseCase {

    override suspend fun invoke(quoteId: String, mpin: String, alias: String?): TransferReceipt {
        return repository.executeTransfer(
            quoteId = quoteId,
            mpin = mpin,
            idempotencyKey = quoteId,
            alias = alias,
        )
    }
}
