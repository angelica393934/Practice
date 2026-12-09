package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.RecipientInquiry
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

interface InquireRecipientUseCase {
    suspend operator fun invoke(bankCode: String, accountNumber: String): RecipientInquiry
}

class InquireRecipientUseCaseImpl @Inject constructor(
    private val repository: TransferRepository,
) : InquireRecipientUseCase {

    override suspend fun invoke(bankCode: String, accountNumber: String): RecipientInquiry {
        return repository.inquireRecipient(bankCode, accountNumber)
    }

//    override suspend fun invoke(bankCode: String, accountNumber: String): RecipientInquiry {
//        delay(300)
//        return RecipientInquiry(
//            inquiryId = "inq_01JB76WWGSXCA6JANCTXV3XHYY",
//            name = "Muhammad Yahya",
//            initials = "MY",
//            bankCode = bankCode.ifEmpty { "BSB" },
//            bankName = if (bankCode.isEmpty() || bankCode.equals("BSB", ignoreCase = true)) {
//                "Bank Sumselbabel"
//            } else {
//                bankCode
//            },
//            accountNumber = accountNumber.ifEmpty { "1988877771" },
//            expiresIn = 300,
//        )
//    }
}
