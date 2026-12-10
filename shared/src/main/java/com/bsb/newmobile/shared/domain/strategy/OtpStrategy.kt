package com.bsb.newmobile.shared.domain.strategy

import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.navigation.utils.enums.OtpPurpose

enum class OtpFeedbackState {
    SENT,
    EXPIRED,
    INVALID,
    SEND_FAILED,
    VERIFIED,
    ERROR,
}

data class OtpSession(
    val otpRef: String,
    val maskedPhone: String,
    val expiresIn: Int,
    val resendIn: Int
)

data class OtpParam(
    val otpRef: String = "",
    val phoneNumber: String = "",
    val quoteId: String = "",
    val alias: String? = null
)

/**
 * LEGACY is the original activation layout (separate timer above the resend row).
 * STANDARD follows the newer OTP design: mailbox illustration, error with icon and the resend
 * countdown inline in the resend row. New OTP flows should use STANDARD.
 */
enum class OtpScreenLayout {
    LEGACY,
    STANDARD
}

/**
 * Copy shown by the shared OTP screen. The instruction must hold a `%1$s` for the phone number.
 * When [preferApiErrorMessage] is true the API error message wins over the local fallback copy.
 */
data class OtpScreenConfig(
    val topBarTitleRes: Int,
    val instructionRes: Int,
    val highlightPhone: Boolean,
    val invalidMessageRes: Int,
    val expiredMessageRes: Int,
    val sendFailedMessageRes: Int,
    val preferApiErrorMessage: Boolean,
    val layout: OtpScreenLayout = OtpScreenLayout.STANDARD
)

enum class OtpSheetAction {
    DISMISS,
    NAVIGATE_HOME
}

data class OtpSheet(
    val titleRes: Int,
    val messageRes: Int,
    val messageArgs: List<Any> = emptyList(),
    val confirmLabelRes: Int,
    val action: OtpSheetAction
)

sealed interface OtpNavEffect {
    data class NavigateToCreatePassword(val userId: String) : OtpNavEffect
    data class NavigateToMpin(
        val purpose: MpinPurpose,
        val quoteId: String,
        val alias: String?
    ) : OtpNavEffect
    data object NavigateToHome : OtpNavEffect
    data object RequestOtpFocus : OtpNavEffect
    data object NavigateBack : OtpNavEffect
}

sealed interface OtpFailureResult {
    /** Maps the error to INVALID / EXPIRED / ERROR feedback below the OTP field */
    data object Default : OtpFailureResult

    /** Shows a bottom sheet; a non-null cooldown restarts the resend countdown with that value */
    data class ShowSheet(
        val sheet: OtpSheet,
        val resendCooldownSeconds: Int? = null
    ) : OtpFailureResult
}

interface OtpStrategy {
    val purposes: Set<OtpPurpose>
    val config: OtpScreenConfig

    suspend fun onVerify(otp: String, param: OtpParam): Any

    suspend fun onResend(param: OtpParam): OtpSession

    fun onSuccess(result: Any, param: OtpParam): OtpNavEffect

    fun onFailed(throwable: Throwable, param: OtpParam): OtpFailureResult = OtpFailureResult.Default

    fun onBackPressed(param: OtpParam): OtpNavEffect = OtpNavEffect.NavigateBack
}
