package com.bsb.newmobile.authorization.presentation.loginpin

enum class LoginPinStep {
    CREATE,
    CONFIRM
}

sealed interface LoginPinIntent {
    data class OnNumberClick(val number: String) : LoginPinIntent
    data object OnDeleteClick : LoginPinIntent
    data object OnBackClick : LoginPinIntent
    data object ClearError : LoginPinIntent
    data object OnCancelCreatePinConfirm : LoginPinIntent
    data object OnCancelCreatePinDismiss : LoginPinIntent
}

sealed interface LoginPinEvent {
    data class UpdatePin(val pin: String) : LoginPinEvent
    data class AdvanceToConfirm(val createdPin: String) : LoginPinEvent
    data object ReturnToCreate : LoginPinEvent
    data object PinMismatch : LoginPinEvent
    data class SetError(val isError: Boolean, val errorMessage: String? = null) : LoginPinEvent
    data class SubmitFailed(val message: String) : LoginPinEvent
    data object ClearError : LoginPinEvent
    data object SetSuccess : LoginPinEvent
    data class SubmittingChanged(val isSubmitting: Boolean) : LoginPinEvent
    data class SetCancelCreatePinSheetVisible(val isVisible: Boolean) : LoginPinEvent
}

data class LoginPinState(
    val step: LoginPinStep = LoginPinStep.CREATE,
    val currentPin: String = "",
    val createdPin: String = "",
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val isSubmitting: Boolean = false,
    val isCancelCreatePinSheetVisible: Boolean = false
) {
    val pinLength: Int get() = currentPin.length
    val isKeypadEnabled: Boolean get() = !isSuccess && !isSubmitting
}

sealed interface LoginPinEffect {
    data class ShowSnackbar(val message: String) : LoginPinEffect
    data object OnLoginPinCreated : LoginPinEffect
    data object NavigateBack : LoginPinEffect
}
