package com.bsb.newmobile.authorization.presentation.otp

import com.bsb.newmobile.authorization.domain.model.OtpData
import com.bsb.newmobile.authorization.domain.model.VerifyOtpData
import com.bsb.newmobile.core.state.ScreenState

enum class OtpFeedbackState {
    SENT,
    EXPIRED,
    INVALID,
    SEND_FAILED,
    VERIFIED,
    ERROR,
}

sealed interface ActivationOtpIntent {
    data class Init(
        val phoneNumber: String,
        val otpRef: String,
        val maskedPhone: String,
        val expiresIn: Int,
        val resendIn: Int
    ) : ActivationOtpIntent

    data class OnOtpChange(val otp: String) : ActivationOtpIntent
    data object OnResendClick : ActivationOtpIntent
    data object OnBackClick : ActivationOtpIntent
}

sealed interface ActivationOtpEvent {
    data class Initialized(
        val phoneNumber: String,
        val otpRef: String,
        val maskedPhone: String,
        val expiresIn: Int,
        val resendIn: Int
    ) : ActivationOtpEvent

    data class OtpChanged(val otp: String) : ActivationOtpEvent
    data object Tick : ActivationOtpEvent
    data object Expired : ActivationOtpEvent
    data object Verifying : ActivationOtpEvent
    data class Verified(val data: VerifyOtpData) : ActivationOtpEvent
    data class VerifyFailed(val throwable: Throwable, val feedback: OtpFeedbackState) : ActivationOtpEvent
    data object Resending : ActivationOtpEvent
    data class Resent(val otpData: OtpData) : ActivationOtpEvent
    data class ResendFailed(val throwable: Throwable) : ActivationOtpEvent
}

data class ActivationOtpState(
    val phoneNumber: String = "",
    val maskedPhone: String = "",
    val otpRef: String = "",
    val otp: String = "",
    val otpLength: Int = OTP_LENGTH,
    val expirySecondsRemaining: Int = 0,
    val resendSecondsRemaining: Int = 0,
    val feedback: OtpFeedbackState? = null,
    val errorMessage: String? = null,
    val verifyState: ScreenState<VerifyOtpData> = ScreenState.default(),
    val resendState: ScreenState<OtpData> = ScreenState.default()
) {
    val isInitialized: Boolean get() = otpRef.isNotEmpty()
    val isVerifying: Boolean get() = verifyState is ScreenState.Loading
    val isResending: Boolean get() = resendState is ScreenState.Loading
    val isInputEnabled: Boolean get() = !isVerifying && verifyState !is ScreenState.Success
    val isResendEnabled: Boolean
        get() = resendSecondsRemaining == 0 && !isResending && !isVerifying &&
            verifyState !is ScreenState.Success

    companion object {
        const val OTP_LENGTH = 6
    }
}

sealed interface ActivationOtpEffect {
    data class NavigateToCreatePassword(val userId: String) : ActivationOtpEffect
    data object RequestOtpFocus : ActivationOtpEffect
    data object NavigateBack : ActivationOtpEffect
}
