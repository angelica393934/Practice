package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.shared.domain.model.TransferQuote
import com.bsb.newmobile.shared.domain.usecase.GetTransferQuoteUseCase
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

class GetTransferQuoteUseCaseImpl @Inject constructor(
    private val repository: TransferRepository,
) : GetTransferQuoteUseCase {

    override suspend fun invoke(
        transferType: String,
        sourceAccountNumber: String,
        inquiryId: String?,
        destinationAccountNumber: String?,
        amount: String,
        note: String,
    ): TransferQuote {
        return repository.quoteTransfer(
            transferType = transferType,
            sourceAccountNumber = sourceAccountNumber,
            inquiryId = inquiryId,
            destinationAccountNumber = destinationAccountNumber,
            amount = amount,
            note = note,
        )
    }
}
