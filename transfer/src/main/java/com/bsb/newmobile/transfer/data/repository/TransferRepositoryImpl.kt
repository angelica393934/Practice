package com.bsb.newmobile.transfer.data.repository

import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.extensions.suspendRunCatching
import com.bsb.newmobile.corenetwork.model.AuthErrorCode
import com.bsb.newmobile.shared.domain.strategy.OtpSession
import com.bsb.newmobile.transfer.data.local.TempRecipientData
import com.bsb.newmobile.transfer.data.local.TransferLocalDataSource
import com.bsb.newmobile.transfer.data.mapper.toBankDomain
import com.bsb.newmobile.transfer.domain.model.TransferService
import com.bsb.newmobile.transfer.util.constants.TransferConstants
import com.bsb.newmobile.transfer.data.mapper.toTransferServicesDomain
import com.bsb.newmobile.transfer.data.mapper.toDomain
import com.bsb.newmobile.transfer.data.mapper.toRecentRecipientEntity
import com.bsb.newmobile.transfer.data.mapper.toRecentRecipientsDomain
import com.bsb.newmobile.transfer.data.mapper.toSavedDomain
import com.bsb.newmobile.transfer.data.model.request.DeleteBeneficiariesRequest
import com.bsb.newmobile.transfer.data.model.request.ExecuteTransferRequest
import com.bsb.newmobile.transfer.data.model.request.RecipientInquiryRequest
import com.bsb.newmobile.transfer.data.model.request.TransferQuoteRequest
import com.bsb.newmobile.transfer.data.model.request.TransferServicesRequest
import com.bsb.newmobile.transfer.data.model.request.UpdateRecipientAliasRequest
import com.bsb.newmobile.transfer.data.remote.TransferRemoteDataSource
import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.transfer.domain.model.RecipientInquiry
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.model.TransferQuote
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.model.TransferRecipient
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds

class TransferRepositoryImpl @Inject constructor(
    override val remoteDataSource: TransferRemoteDataSource,
    override val localDataSource: TransferLocalDataSource,
) : TransferRepository {

    override suspend fun getRecentRecipients(): List<TransferRecipient> {
        return localDataSource.getRecentRecipients(RECENT_RECIPIENTS_LIMIT)
            .toRecentRecipientsDomain()
    }

    override suspend fun saveRecentRecipient(recipient: TempRecipient) {
        localDataSource.saveRecentRecipient(
            entity = recipient.toRecentRecipientEntity(lastTransferAt = Clock.System.now()),
            keep = RECENT_RECIPIENTS_LIMIT,
        )
    }

    override suspend fun getSavedRecipients(query: String?): List<TransferRecipient> {
        val response = remoteDataSource.getBeneficiaries(query)
        val data = response.result
        return data?.items.toSavedDomain()
    }

    override suspend fun updateSavedRecipientAlias(recipientId: String, newAlias: String): Boolean {
        val request = UpdateRecipientAliasRequest(id = recipientId, alias = newAlias)
        val response = remoteDataSource.updateBeneficiaryAlias(recipientId, request)
        return response.success == true
    }

    override suspend fun deleteSavedRecipients(recipientIds: List<String>): Boolean {
        val request = DeleteBeneficiariesRequest(ids = recipientIds)
        val response = remoteDataSource.deleteBeneficiaries(request)
        return response.success == true
    }

    override suspend fun inquireRecipient(bankCode: String, accountNumber: String): RecipientInquiry {
        val request = RecipientInquiryRequest(bankCode = bankCode, accountNumber = accountNumber)
        val response = remoteDataSource.inquireRecipient(request)
        val data = response.result ?: throw IllegalStateException("Recipient inquiry data is null")
        return data.toDomain()
    }

    override suspend fun getBanks(): List<Bank> {
        val response = remoteDataSource.getBanks()
        val data = response.result
        return data.toBankDomain()
    }

    override suspend fun getTransferServices(
        transferType: String,
        bankCode: String,
    ): Result<List<TransferService>> = suspendRunCatching {
        // TODO(transfer-services): remove the mock once the API returns interbank services (today it only returns INHOUSE)
        if (!TransferConstants.isSameBank(transferType)) {
            return@suspendRunCatching MockTransferServices.interbank
        }
        remoteDataSource.getTransferServices(TransferServicesRequest(transferType, bankCode))
            .result
            .toTransferServicesDomain()
    }.onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }

    override suspend fun quoteTransfer(
        transferType: String,
        sourceAccountNumber: String,
        inquiryId: String?,
        destinationAccountNumber: String?,
        amount: String,
        note: String,
    ): TransferQuote {
        val isOwnAccount = transferType.equals("OWN_ACCOUNT", ignoreCase = true)
        val request = TransferQuoteRequest(
            transferType = transferType,
            sourceAccountNumber = sourceAccountNumber,
            inquiryId = if (isOwnAccount) null else inquiryId,
            destinationAccountNumber = if (isOwnAccount) destinationAccountNumber else null,
            amount = amount,
            note = note.ifEmpty { null },
        )
        val response = remoteDataSource.quoteTransfer(request)
        val data = response.result ?: throw IllegalStateException("Transfer quote data is null")
        return data.toDomain()
    }

    override suspend fun executeTransfer(
        quoteId: String,
        mpin: String,
        idempotencyKey: String,
        alias: String?,
    ): TransferReceipt {
        val request = ExecuteTransferRequest(
            quoteId = quoteId,
            mpin = mpin,
            alias = alias,
        )
        val response = remoteDataSource.executeTransfer(idempotencyKey, request)
        val data = response.result ?: throw IllegalStateException("Execute transfer data is null")
        return data.toDomain()
    }

    override suspend fun getTransferStatus(reference: String): TransferReceipt {
        val response = remoteDataSource.getTransferStatus(reference)
        val data = response.result ?: throw IllegalStateException("Transfer receipt data is null")
        return data.toDomain()
    }

    override suspend fun saveTempRecipient(recipient: TempRecipient) {
        localDataSource.saveTempRecipient(
            TempRecipientData(
                inquiryId = recipient.inquiryId,
                name = recipient.name,
                bankCode = recipient.bankCode,
                bankName = recipient.bankName,
                accountNumber = recipient.accountNumber,
                aliasName = recipient.aliasName,
            )
        )
    }

    override suspend fun getTempRecipient(): TempRecipient? {
        val data = localDataSource.getTempRecipient() ?: return null
        return TempRecipient(
            inquiryId = data.inquiryId,
            name = data.name,
            bankCode = data.bankCode,
            bankName = data.bankName,
            accountNumber = data.accountNumber,
            aliasName = data.aliasName,
        )
    }

    override suspend fun clearTempRecipient() {
        localDataSource.clearTempRecipient()
    }

    // TODO(transfer-otp-api): dummy mock until the API contract is ready. Replace with a call to
    //  remoteDataSource + a mapper, like executeTransfer above.
    override suspend fun requestTransferOtp(quoteId: String): OtpSession {
        delay(MOCK_OTP_DELAY_MS)
        return mockOtpSession(otpRef = "$MOCK_OTP_REF_PREFIX$quoteId")
    }

    // TODO(transfer-otp-api): dummy mock until the API contract is ready. Any OTP other than
    //  MOCK_VALID_OTP fails as INVALID_OTP so the wrong OTP state can be checked.
    override suspend fun verifyTransferOtp(quoteId: String, otpRef: String, otp: String) {
        delay(MOCK_OTP_DELAY_MS)
        if (otp != MOCK_VALID_OTP) {
            throw ApiException(
                httpStatusCode = 400,
                code = AuthErrorCode.INVALID_OTP.code,
                message = AuthErrorCode.INVALID_OTP.defaultMessage
            )
        }
    }

    // TODO(transfer-otp-api): dummy mock until the API contract is ready
    override suspend fun resendTransferOtp(quoteId: String, otpRef: String): OtpSession {
        delay(MOCK_OTP_DELAY_MS)
        return mockOtpSession(otpRef = "$MOCK_OTP_REF_PREFIX$quoteId-${Clock.System.now().toEpochMilliseconds()}")
    }

    private fun mockOtpSession(otpRef: String) = OtpSession(
        otpRef = otpRef,
        maskedPhone = MOCK_MASKED_PHONE,
        expiresIn = MOCK_OTP_EXPIRES_IN_SECONDS,
        resendIn = MOCK_OTP_RESEND_IN_SECONDS
    )

    private companion object {
        const val RECENT_RECIPIENTS_LIMIT = 10

        // TODO(transfer-otp-api): remove with the dummy mock above
        val MOCK_OTP_DELAY_MS = 500L.milliseconds
        const val MOCK_OTP_REF_PREFIX = "mock-transfer-otp-"
        const val MOCK_VALID_OTP = "123456"
        const val MOCK_MASKED_PHONE = "•••• 2331"
        const val MOCK_OTP_EXPIRES_IN_SECONDS = 180
        const val MOCK_OTP_RESEND_IN_SECONDS = 170
    }
}
