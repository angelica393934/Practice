package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.shared.domain.model.TransferQuote
import com.bsb.newmobile.shared.domain.strategy.OtpSession
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

/** Decides if a transfer needs OTP between the confirmation sheet and MPIN */
interface IsTransferOtpRequiredUseCase {
    suspend operator fun invoke(quote: TransferQuote): Boolean
}

class IsTransferOtpRequiredUseCaseImpl @Inject constructor() : IsTransferOtpRequiredUseCase {
    override suspend fun invoke(quote: TransferQuote): Boolean {
        // TODO(transfer-otp): OTP is required once a configurable limit is reached. The source of
        //  that limit (quote response flag, remote config, profile limit, ...) is not defined yet.
        //  Until then OTP is never required, so the transfer flow stays confirmation -> MPIN.
        //  Return true here to try the OTP screen against the mocked repository.
        return true
    }
}

interface RequestTransferOtpUseCase {
    suspend operator fun invoke(quoteId: String): OtpSession
}

class RequestTransferOtpUseCaseImpl @Inject constructor(
    private val repository: TransferRepository
) : RequestTransferOtpUseCase {
    override suspend fun invoke(quoteId: String): OtpSession =
        repository.requestTransferOtp(quoteId)
}

// TODO(transfer-otp-api): return the verify result (e.g. a token for the MPIN step) if the API has one
interface VerifyTransferOtpUseCase {
    suspend operator fun invoke(quoteId: String, otpRef: String, otp: String)
}

class VerifyTransferOtpUseCaseImpl @Inject constructor(
    private val repository: TransferRepository
) : VerifyTransferOtpUseCase {
    override suspend fun invoke(quoteId: String, otpRef: String, otp: String) =
        repository.verifyTransferOtp(quoteId, otpRef, otp)
}

interface ResendTransferOtpUseCase {
    suspend operator fun invoke(quoteId: String, otpRef: String): OtpSession
}

class ResendTransferOtpUseCaseImpl @Inject constructor(
    private val repository: TransferRepository
) : ResendTransferOtpUseCase {
    override suspend fun invoke(quoteId: String, otpRef: String): OtpSession =
        repository.resendTransferOtp(quoteId, otpRef)
}
