package com.bsb.newmobile.transfer.domain.repository

import com.bsb.newmobile.core.base.BaseRepository
import com.bsb.newmobile.shared.domain.strategy.OtpSession
import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.transfer.domain.model.RecipientInquiry
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.model.TransferService
import com.bsb.newmobile.transfer.domain.model.TransferQuote
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.model.TransferRecipient

interface TransferRepository : BaseRepository {
    suspend fun getRecentRecipients(): List<TransferRecipient>

    suspend fun saveRecentRecipient(recipient: TempRecipient)

    suspend fun getSavedRecipients(query: String? = null): List<TransferRecipient>

    suspend fun updateSavedRecipientAlias(recipientId: String, newAlias: String): Boolean

    suspend fun deleteSavedRecipients(recipientIds: List<String>): Boolean

    suspend fun inquireRecipient(bankCode: String, accountNumber: String): RecipientInquiry

    suspend fun getBanks(): List<Bank>

    suspend fun getTransferServices(transferType: String, bankCode: String): Result<List<TransferService>>

    suspend fun quoteTransfer(
        transferType: String,
        sourceAccountNumber: String,
        inquiryId: String? = null,
        destinationAccountNumber: String? = null,
        amount: String,
        note: String
    ): TransferQuote

    suspend fun executeTransfer(
        quoteId: String,
        mpin: String,
        idempotencyKey: String,
        alias: String? = null
    ): TransferReceipt

    suspend fun getTransferStatus(reference: String): TransferReceipt

    suspend fun saveTempRecipient(recipient: TempRecipient)

    suspend fun getTempRecipient(): TempRecipient?

    suspend fun clearTempRecipient()

    suspend fun requestTransferOtp(quoteId: String): OtpSession

    suspend fun verifyTransferOtp(quoteId: String, otpRef: String, otp: String)

    suspend fun resendTransferOtp(quoteId: String, otpRef: String): OtpSession
}
