package com.bsb.newmobile.membership.presentation.login

import com.bsb.newmobile.authorization.domain.model.BiometricLoginProof
import com.bsb.newmobile.authorization.storage.RememberedUser
import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.membership.domain.model.LoginData

sealed interface LoginIntent {
    data class OnUserIdChange(val userId: String) : LoginIntent
    data class OnPasswordChange(val password: String) : LoginIntent
    data class OnRememberUserIdChange(val isChecked: Boolean) : LoginIntent
    data object OnClearRememberedUser : LoginIntent
    data object OnLoginClick : LoginIntent
    data class OnBiometricAuthSuccess(val proof: BiometricLoginProof) : LoginIntent
    data object OnDevResetClick : LoginIntent
    data object DismissGeneralError : LoginIntent
}

sealed interface LoginEvent {
    data class UserIdChanged(val userId: String) : LoginEvent
    data class PasswordChanged(val password: String) : LoginEvent
    data class RememberUserIdChanged(val isChecked: Boolean) : LoginEvent
    data object Loading : LoginEvent
    data class LoggedIn(val data: LoginData) : LoginEvent
    data class Error(val throwable: Throwable) : LoginEvent
    data object BiometricLoginFailed : LoginEvent
    data class EmptyFieldsFound(val isUserIdEmpty: Boolean, val isPasswordEmpty: Boolean) :
        LoginEvent
    data class BiometricActiveChanged(val isActive: Boolean) : LoginEvent
    data class LoginPinActiveChanged(val isActive: Boolean) : LoginEvent
    data class RememberedUserChanged(val user: RememberedUser?) : LoginEvent
    data object RememberedUserCleared : LoginEvent
    data class GeneralErrorChanged(val error: GeneralError<Unit>?) : LoginEvent
}

data class LoginState(
    val userId: String = "",
    val password: String = "",
    val rememberUserId: Boolean = false,
    val rememberedUser: RememberedUser? = null,
    val isBiometricActive: Boolean = false,
    val isLoginPinActive: Boolean = false,
    val isUserIdEmptyError: Boolean = false,
    val isPasswordEmptyError: Boolean = false,
    val loginState: ScreenState<LoginData> = ScreenState.default(),
    // Its retry asks for the fingerprint again, since a login proof cannot be reused
    val generalError: GeneralError<Unit>? = null,
) {
    val isLoading: Boolean get() = loginState is ScreenState.Loading
    val isLoginEnabled: Boolean get() = !isLoading

    // Any login failure is shown as one generic message so the user cannot tell which field was wrong
    val isCredentialError: Boolean get() = loginState is ScreenState.Error
}

sealed interface LoginEffect {
    data object NavigateToHome : LoginEffect
    data object NavigateToSplash : LoginEffect
}
