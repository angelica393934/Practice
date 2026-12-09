package com.bsb.newmobile.authorization.presentation.loginpin

import com.bsb.newmobile.authorization.domain.model.BiometricLoginProof

sealed interface LoginPinVerificationIntent {
    data class OnNumberClick(val number: String) : LoginPinVerificationIntent
    data object OnDeleteClick : LoginPinVerificationIntent
    data object OnBiometricClick : LoginPinVerificationIntent
    data class OnBiometricAuthSuccess(val proof: BiometricLoginProof) : LoginPinVerificationIntent
    data object OnLoginWithPasswordClick : LoginPinVerificationIntent
}

sealed interface LoginPinVerificationEvent {
    data class UpdatePin(val pin: String) : LoginPinVerificationEvent
    data object SetSuccess : LoginPinVerificationEvent
    data class BiometricActiveChanged(val isActive: Boolean) : LoginPinVerificationEvent
    data class LoginLoadingChanged(val isLoading: Boolean) : LoginPinVerificationEvent
    data class SetError(val isError: Boolean, val errorMessage: String? = null) :
        LoginPinVerificationEvent
}

data class LoginPinVerificationState(
    val currentPin: String = "",
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val isBiometricActive: Boolean = false,
    val isLoginLoading: Boolean = false
) {
    val pinLength: Int get() = currentPin.length
}

sealed interface LoginPinVerificationEffect {
    data object NavigateToHome : LoginPinVerificationEffect
    data object NavigateToLoginWithPassword : LoginPinVerificationEffect
    data object NavigateToLogin : LoginPinVerificationEffect
    data object ShowBiometricPrompt : LoginPinVerificationEffect
}
