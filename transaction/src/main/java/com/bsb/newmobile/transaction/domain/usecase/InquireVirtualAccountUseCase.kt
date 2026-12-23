package com.bsb.newmobile.transaction.domain.usecase

import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

interface InquireVirtualAccountUseCase {
    suspend operator fun invoke(
        serviceCode: String,
        prefixCode: String,
        subscriberNumber: String,
        savedRecipientId: String? = null,
    ): VirtualAccountInquiry
}

class InquireVirtualAccountUseCaseImpl @Inject constructor(
    private val repository: TransactionRepository,
) : InquireVirtualAccountUseCase {

    override suspend fun invoke(
        serviceCode: String,
        prefixCode: String,
        subscriberNumber: String,
        savedRecipientId: String?,
    ): VirtualAccountInquiry = repository.inquireVirtualAccount(
        serviceCode = serviceCode,
        prefixCode = prefixCode,
        subscriberNumber = subscriberNumber,
        savedRecipientId = savedRecipientId,
    )
}