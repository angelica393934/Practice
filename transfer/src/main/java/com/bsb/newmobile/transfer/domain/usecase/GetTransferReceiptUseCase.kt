package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import com.bsb.newmobile.transfer.util.TransferAckStatus
import javax.inject.Inject

interface GetTransferReceiptUseCase {
    suspend operator fun invoke(reference: String): TransferReceipt
}

class GetTransferReceiptUseCaseImpl @Inject constructor(
    private val repository: TransferRepository,
) : GetTransferReceiptUseCase {

    override suspend fun invoke(reference: String): TransferReceipt {
        val receipt = repository.getTransferStatus(reference)
        // TODO: Replace with the failure reason from BE, map it in TransferMapper.
        return if (TransferAckStatus.from(receipt.status) == TransferAckStatus.FAILED) {
            receipt.copy(failureReason = HARDCODED_FAILURE_REASON)
        } else {
            receipt
        }
    }

    private companion object {
        const val HARDCODED_FAILURE_REASON =
            "Transaksi tidak dapat diproses demi keamanan rekening Anda. " +
                    "Hubungi Call Center untuk informasi lebih lanjut."
    }
}
