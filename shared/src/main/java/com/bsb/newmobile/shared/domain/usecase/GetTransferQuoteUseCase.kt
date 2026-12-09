package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.TransferQuote

interface GetTransferQuoteUseCase {
    suspend operator fun invoke(
        transferType: String,
        sourceAccountNumber: String,
        inquiryId: String? = null,
        destinationAccountNumber: String? = null,
        amount: String,
        note: String,
    ): TransferQuote
}
