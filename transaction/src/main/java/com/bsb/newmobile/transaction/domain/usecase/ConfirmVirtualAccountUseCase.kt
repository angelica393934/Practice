package com.bsb.newmobile.transaction.domain.usecase

import com.bsb.newmobile.transaction.domain.model.VirtualAccountConfirmReceipt
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

interface ConfirmVirtualAccountUseCase {
    suspend operator fun invoke(
        inquiryId: String,
        quoteId: String,
        mpin: String,
        saveRecipientAlias: String? = null,
    ): VirtualAccountConfirmReceipt
}

class ConfirmVirtualAccountUseCaseImpl @Inject constructor(
    private val repository: TransactionRepository,
) : ConfirmVirtualAccountUseCase {

    override suspend fun invoke(
        inquiryId: String,
        quoteId: String,
        mpin: String,
        saveRecipientAlias: String?,
    ): VirtualAccountConfirmReceipt {
        return repository.confirmVirtualAccount(
            inquiryId = inquiryId,
            quoteId = quoteId,
            mpin = mpin,
            idempotencyKey = quoteId,
            saveRecipientAlias = saveRecipientAlias,
        )
    }
}
