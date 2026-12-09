package com.bsb.newmobile.membership.presentation.createpassword

import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.membership.domain.model.CreateCredentialsData

sealed interface CreatePasswordIntent {
    data class Init(val userId: String) : CreatePasswordIntent
    data class OnPasswordChange(val password: String) : CreatePasswordIntent
    data class OnConfirmPasswordChange(val confirmPassword: String) : CreatePasswordIntent
    data class OnRulesValidityChange(val isValid: Boolean) : CreatePasswordIntent
    data object OnContinueClick : CreatePasswordIntent
    data object OnBackClick : CreatePasswordIntent
    data object OnCancelActivationConfirm : CreatePasswordIntent
    data object OnCancelActivationDismiss : CreatePasswordIntent
}

sealed interface CreatePasswordEvent {
    data class Initialized(val userId: String) : CreatePasswordEvent
    data class PasswordChanged(val password: String) : CreatePasswordEvent
    data class ConfirmPasswordChanged(val confirmPassword: String) : CreatePasswordEvent
    data class RulesValidityChanged(val isValid: Boolean) : CreatePasswordEvent
    data object SubmitAttempted : CreatePasswordEvent
    data class SetCancelActivationSheetVisible(val isVisible: Boolean) : CreatePasswordEvent
    data object Loading : CreatePasswordEvent
    data class CredentialsCreated(val data: CreateCredentialsData) : CreatePasswordEvent
    data class Error(val throwable: Throwable) : CreatePasswordEvent
}

data class CreatePasswordState(
    val userId: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isRulesValid: Boolean = false,
    val isSubmitAttempted: Boolean = false,
    val isCancelActivationSheetVisible: Boolean = false,
    val createCredentialsState: ScreenState<CreateCredentialsData> = ScreenState.default()
) {
    val isLoading: Boolean get() = createCredentialsState is ScreenState.Loading
    val isConfirmPasswordMismatch: Boolean
        get() = confirmPassword.isNotEmpty() && confirmPassword != password

    // Field errors only appear after the user tries to continue
    val isPasswordError: Boolean get() = isSubmitAttempted && !isRulesValid
    val isConfirmPasswordError: Boolean
        get() = isSubmitAttempted && (confirmPassword.isEmpty() || isConfirmPasswordMismatch)
    val isFormValid: Boolean
        get() = userId.isNotBlank() && isRulesValid && password.isNotEmpty() && password == confirmPassword

    // Button stays tappable so an invalid submit can reveal the field errors
    val isContinueEnabled: Boolean get() = !isLoading
}

sealed interface CreatePasswordEffect {
    data object NavigateToCreateMpin : CreatePasswordEffect
    data class ShowSnackbar(val message: String) : CreatePasswordEffect
    data object NavigateToInputPhoneNumber : CreatePasswordEffect
}
