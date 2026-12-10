package com.bsb.newmobile.transfer.presentation.otp.strategy

import com.bsb.newmobile.coreui.R as coreUiR
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.navigation.utils.enums.OtpPurpose
import com.bsb.newmobile.shared.domain.strategy.OtpFailureResult
import com.bsb.newmobile.shared.domain.strategy.OtpNavEffect
import com.bsb.newmobile.shared.domain.strategy.OtpParam
import com.bsb.newmobile.shared.domain.strategy.OtpScreenConfig
import com.bsb.newmobile.shared.domain.strategy.OtpScreenLayout
import com.bsb.newmobile.shared.domain.strategy.OtpSession
import com.bsb.newmobile.shared.domain.strategy.OtpSheet
import com.bsb.newmobile.shared.domain.strategy.OtpSheetAction
import com.bsb.newmobile.shared.domain.strategy.OtpStrategy
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.usecase.ResendTransferOtpUseCase
import com.bsb.newmobile.transfer.domain.usecase.VerifyTransferOtpUseCase
import javax.inject.Inject

/** OTP shown between the transfer confirmation sheet and MPIN once the configurable limit is reached */
class TransferOtpStrategy @Inject constructor(
    private val verifyTransferOtpUseCase: VerifyTransferOtpUseCase,
    private val resendTransferOtpUseCase: ResendTransferOtpUseCase
) : OtpStrategy {

    override val purposes: Set<OtpPurpose> = setOf(OtpPurpose.TRANSFER)

    override val config: OtpScreenConfig = OtpScreenConfig(
        topBarTitleRes = R.string.title_transfer_otp,
        instructionRes = R.string.message_transfer_otp_instruction,
        highlightPhone = false,
        invalidMessageRes = R.string.error_transfer_otp_invalid,
        expiredMessageRes = R.string.error_transfer_otp_expired,
        // TODO(transfer-otp): no design copy yet for a failed resend, the activation copy is reused
        sendFailedMessageRes = coreUiR.string.otp_send_failed,
        // TODO(transfer-otp-api): switch to true if the API error messages should replace the design copy
        preferApiErrorMessage = false,
    )

    override suspend fun onVerify(otp: String, param: OtpParam): Any {
        verifyTransferOtpUseCase(quoteId = param.quoteId, otpRef = param.otpRef, otp = otp)
        return Unit
    }

    override suspend fun onResend(param: OtpParam): OtpSession =
        resendTransferOtpUseCase(quoteId = param.quoteId, otpRef = param.otpRef)

    // TODO(transfer-otp-api): pass the verify result (e.g. an OTP token) to the MPIN step if the
    //  transfer API needs it
    override fun onSuccess(result: Any, param: OtpParam): OtpNavEffect =
        OtpNavEffect.NavigateToMpin(
            purpose = MpinPurpose.TRANSFER,
            quoteId = param.quoteId,
            alias = param.alias
        )

    override fun onFailed(throwable: Throwable, param: OtpParam): OtpFailureResult =
        when (val limit = throwable.toAttemptLimit()) {
            is TransferOtpAttemptLimit.Cooldown -> OtpFailureResult.ShowSheet(
                sheet = OtpSheet(
                    titleRes = R.string.title_transfer_otp_attempt_limit,
                    messageRes = R.string.message_transfer_otp_attempt_limit,
                    messageArgs = listOf(limit.failedAttempts, limit.cooldownSeconds.toMinutesRoundedUp()),
                    confirmLabelRes = R.string.action_ok,
                    action = OtpSheetAction.DISMISS
                ),
                resendCooldownSeconds = limit.cooldownSeconds
            )

            is TransferOtpAttemptLimit.Blocked -> OtpFailureResult.ShowSheet(
                sheet = OtpSheet(
                    titleRes = R.string.title_transfer_otp_attempt_limit,
                    messageRes = R.string.message_transfer_otp_blocked,
                    messageArgs = listOf(limit.failedAttempts, limit.blockedHours),
                    confirmLabelRes = R.string.action_back_to_home,
                    action = OtpSheetAction.NAVIGATE_HOME
                )
            )

            null -> OtpFailureResult.Default
        }

    /**
     * TODO(transfer-otp-api): error codes are not defined yet. Map the "too many wrong OTP" errors
     *  here (design: 3 wrong -> wait 5 minutes, 9 wrong -> Transfer Online blocked for 24 hours).
     *  The cooldown must come from the response, not from a hardcoded value.
     */
    @Suppress("FunctionOnlyReturningConstant")
    private fun Throwable.toAttemptLimit(): TransferOtpAttemptLimit? = null

    private fun Int.toMinutesRoundedUp(): Int = (this + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE

    private sealed interface TransferOtpAttemptLimit {
        val failedAttempts: Int

        data class Cooldown(override val failedAttempts: Int, val cooldownSeconds: Int) : TransferOtpAttemptLimit
        data class Blocked(override val failedAttempts: Int, val blockedHours: Int) : TransferOtpAttemptLimit
    }

    private companion object {
        const val SECONDS_PER_MINUTE = 60
    }
}
