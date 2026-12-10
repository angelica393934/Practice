package com.bsb.newmobile.authorization.presentation.otp

import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.navigation.utils.enums.OtpPurpose
import com.bsb.newmobile.shared.domain.strategy.OtpFeedbackState
import com.bsb.newmobile.shared.domain.strategy.OtpNavEffect
import com.bsb.newmobile.shared.domain.strategy.OtpParam
import com.bsb.newmobile.shared.domain.strategy.OtpScreenConfig
import com.bsb.newmobile.shared.domain.strategy.OtpSession
import com.bsb.newmobile.shared.domain.strategy.OtpSheet

typealias OtpEffect = OtpNavEffect

sealed interface OtpIntent {
    data class Init(
        val purpose: OtpPurpose,
        val otpRef: String,
        val maskedPhone: String,
        val expiresIn: Int,
        val resendIn: Int,
        val phoneNumber: String = "",
        val quoteId: String = "",
        val alias: String? = null
    ) : OtpIntent

    data class OnOtpChange(val otp: String) : OtpIntent
    data object OnResendClick : OtpIntent
    data object OnBackClick : OtpIntent
    // Dismissing the sheet runs the same action as its button
    data object OnSheetConfirm : OtpIntent
}

sealed interface OtpEvent {
    data class Initialized(
        val purpose: OtpPurpose,
        val config: OtpScreenConfig,
        val phoneNumber: String,
        val otpRef: String,
        val maskedPhone: String,
        val expiresIn: Int,
        val resendIn: Int,
        val quoteId: String,
        val alias: String?
    ) : OtpEvent

    data class OtpChanged(val otp: String) : OtpEvent
    data object Tick : OtpEvent
    data object Expired : OtpEvent
    data object Verifying : OtpEvent
    data class Verified(val data: Any) : OtpEvent
    data class VerifyFailed(val throwable: Throwable, val feedback: OtpFeedbackState) : OtpEvent
    data class VerifyFailedWithSheet(
        val throwable: Throwable,
        val sheet: OtpSheet,
        val resendCooldownSeconds: Int?
    ) : OtpEvent
    data object SheetDismissed : OtpEvent
    data object Resending : OtpEvent
    data class Resent(val session: OtpSession) : OtpEvent
    data class ResendFailed(val throwable: Throwable) : OtpEvent
}

data class OtpState(
    val purpose: OtpPurpose = OtpPurpose.UNSPECIFIED,
    val config: OtpScreenConfig? = null,
    val phoneNumber: String = "",
    val maskedPhone: String = "",
    val otpRef: String = "",
    val quoteId: String = "",
    val alias: String? = null,
    val otp: String = "",
    val otpLength: Int = OTP_LENGTH,
    val expirySecondsRemaining: Int = 0,
    val resendSecondsRemaining: Int = 0,
    val feedback: OtpFeedbackState? = null,
    val errorMessage: String? = null,
    val sheet: OtpSheet? = null,
    val verifyState: ScreenState<Any> = ScreenState.default(),
    val resendState: ScreenState<OtpSession> = ScreenState.default()
) {
    val isInitialized: Boolean get() = otpRef.isNotEmpty()
    val isVerifying: Boolean get() = verifyState is ScreenState.Loading
    val isResending: Boolean get() = resendState is ScreenState.Loading
    val isInputEnabled: Boolean get() = !isVerifying && verifyState !is ScreenState.Success
    val isResendEnabled: Boolean
        get() = resendSecondsRemaining == 0 && !isResending && !isVerifying &&
            verifyState !is ScreenState.Success
    val param: OtpParam
        get() = OtpParam(otpRef = otpRef, phoneNumber = phoneNumber, quoteId = quoteId, alias = alias)

    companion object {
        const val OTP_LENGTH = 6
    }
}
