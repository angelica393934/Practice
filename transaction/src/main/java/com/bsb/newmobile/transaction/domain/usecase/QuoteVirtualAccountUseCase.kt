package com.bsb.newmobile.transaction.domain.usecase

import com.bsb.newmobile.transaction.domain.model.VirtualAccountQuote
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

interface QuoteVirtualAccountUseCase {
    /** [saveAlias] tidak null berarti "Simpan Tujuan Pembayaran" diaktifkan. */
    suspend operator fun invoke(
        inquiryId: String,
        sourceAccountNumber: String,
        billAmount: Long,
        adminFee: Long,
        totalAmount: Long,
        saveAlias: String?,
    ): VirtualAccountQuote
}

class QuoteVirtualAccountUseCaseImpl @Inject constructor(
    private val repository: TransactionRepository,
) : QuoteVirtualAccountUseCase {

    override suspend fun invoke(
        inquiryId: String,
        sourceAccountNumber: String,
        billAmount: Long,
        adminFee: Long,
        totalAmount: Long,
        saveAlias: String?,
    ): VirtualAccountQuote = repository.quoteVirtualAccount(
        inquiryId, sourceAccountNumber, billAmount, adminFee, totalAmount, saveAlias,
    )
}