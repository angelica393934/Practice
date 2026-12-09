package com.bsb.newmobile.authorization.presentation.phonenumber

import com.bsb.newmobile.authorization.domain.model.OtpData
import com.bsb.newmobile.core.state.ScreenState

sealed interface ActivationInputPhoneNumberIntent {
    data class OnPhoneNumberChange(val phoneNumber: String) : ActivationInputPhoneNumberIntent
    data object OnContinueClick : ActivationInputPhoneNumberIntent
    data object OnBackClick : ActivationInputPhoneNumberIntent
}

sealed interface ActivationInputPhoneNumberEvent {
    data class PhoneNumberChanged(val phoneNumber: String) : ActivationInputPhoneNumberEvent
    data class ValidationError(val message: String) : ActivationInputPhoneNumberEvent
    data object Loading : ActivationInputPhoneNumberEvent
    data class OtpRequested(val otpData: OtpData) : ActivationInputPhoneNumberEvent
    data class Error(val throwable: Throwable) : ActivationInputPhoneNumberEvent
}

data class ActivationInputPhoneNumberState(
    val phoneNumber: String = "",
    val validationError: String? = null,
    val requestOtpState: ScreenState<OtpData> = ScreenState.default()
) {
    val isLoading: Boolean get() = requestOtpState is ScreenState.Loading
    val isError: Boolean get() = validationError != null || requestOtpState is ScreenState.Error

    /** Error message returned by validation or API, shown below the phone number input. */
    val errorMessage: String? get() = validationError ?: (requestOtpState as? ScreenState.Error)?.message

    val isValidPrefix: Boolean
        get() = phoneNumber.isEmpty() || phoneNumber.startsWith("0") || phoneNumber.startsWith("62")

    val isContinueEnabled: Boolean
        get() = phoneNumber.length in PHONE_NUMBER_MIN_LENGTH..PHONE_NUMBER_MAX_LENGTH && !isLoading

    companion object {
        const val PHONE_NUMBER_MIN_LENGTH = 9
        const val PHONE_NUMBER_MAX_LENGTH = 13
    }
}

sealed interface ActivationInputPhoneNumberEffect {
    data class NavigateToOtp(val phoneNumber: String, val otpData: OtpData) : ActivationInputPhoneNumberEffect
    data object NavigateBack : ActivationInputPhoneNumberEffect
}
