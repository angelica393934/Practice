package com.bsb.newmobile.authorization.presentation.loginpin

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.shared.domain.usecase.CreateLoginPinUseCase
import com.bsb.newmobile.authorization.storage.LoginPinStorage
import com.bsb.newmobile.authorization.util.WEAK_PIN_ERROR_MESSAGE
import com.bsb.newmobile.authorization.util.isWeakPin
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.corenetwork.model.AuthErrorCode
import com.bsb.newmobile.corenetwork.model.authErrorCode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginPinViewModel @Inject constructor(
    private val loginPinStorage: LoginPinStorage,
    private val createLoginPinUseCase: CreateLoginPinUseCase
) :
    BaseMviViewModel<LoginPinIntent, LoginPinEvent, LoginPinState, LoginPinEffect>(LoginPinState()) {

    override fun onIntent(intent: LoginPinIntent) {
        when (intent) {
            is LoginPinIntent.OnNumberClick -> handleNumberClick(intent.number)
            LoginPinIntent.OnDeleteClick -> handleDeleteClick()
            LoginPinIntent.OnBackClick -> handleBackClick()
            LoginPinIntent.ClearError -> sendEvent(LoginPinEvent.ClearError)
            LoginPinIntent.OnCancelCreatePinConfirm -> {
                sendEvent(LoginPinEvent.SetCancelCreatePinSheetVisible(false))
                sendEffect(LoginPinEffect.NavigateBack)
            }

            LoginPinIntent.OnCancelCreatePinDismiss -> {
                sendEvent(LoginPinEvent.SetCancelCreatePinSheetVisible(false))
            }
        }
    }

    override fun reduce(currentState: LoginPinState, event: LoginPinEvent): LoginPinState =
        when (event) {
            is LoginPinEvent.UpdatePin -> currentState.copy(
                currentPin = event.pin,
                isError = false,
                errorMessage = null
            )

            is LoginPinEvent.AdvanceToConfirm -> currentState.copy(
                step = LoginPinStep.CONFIRM,
                currentPin = "",
                createdPin = event.createdPin,
                isError = false,
                errorMessage = null
            )

            LoginPinEvent.ReturnToCreate -> currentState.copy(
                step = LoginPinStep.CREATE,
                currentPin = "",
                createdPin = "",
                isError = false,
                errorMessage = null
            )

            LoginPinEvent.PinMismatch -> currentState.copy(
                isError = true,
                errorMessage = null
            )

            is LoginPinEvent.SetError -> currentState.copy(
                isError = event.isError,
                errorMessage = event.errorMessage
            )

            is LoginPinEvent.SubmitFailed -> currentState.copy(
                step = LoginPinStep.CREATE,
                currentPin = "",
                createdPin = "",
                isError = true,
                errorMessage = event.message,
                isSubmitting = false
            )

            LoginPinEvent.ClearError -> currentState.copy(
                isError = false,
                errorMessage = null
            )

            LoginPinEvent.SetSuccess -> currentState.copy(
                isSuccess = true,
                isError = false,
                errorMessage = null
            )

            is LoginPinEvent.SubmittingChanged -> currentState.copy(
                isSubmitting = event.isSubmitting,
                isError = false,
                errorMessage = null
            )

            is LoginPinEvent.SetCancelCreatePinSheetVisible -> currentState.copy(
                isCancelCreatePinSheetVisible = event.isVisible
            )
        }

    private fun handleNumberClick(number: String) {
        val currentState = state.value
        if (!currentState.isKeypadEnabled) return

        val basePin = if (currentState.isError) "" else currentState.currentPin
        if (basePin.length >= PIN_LENGTH) return

        val newPin = basePin + number
        sendEvent(LoginPinEvent.UpdatePin(newPin))

        if (newPin.length == PIN_LENGTH) {
            when (currentState.step) {
                LoginPinStep.CREATE -> {
                    if (isWeakPin(newPin)) {
                        sendEvent(
                            LoginPinEvent.SetError(
                                isError = true,
                                errorMessage = WEAK_PIN_ERROR_MESSAGE
                            )
                        )
                    } else {
                        viewModelScope.launch {
                            delay(200)
                            sendEvent(LoginPinEvent.AdvanceToConfirm(createdPin = newPin))
                        }
                    }
                }

                LoginPinStep.CONFIRM -> {
                    if (newPin == currentState.createdPin) {
                        submitLoginPin(newPin)
                    } else {
                        sendEvent(LoginPinEvent.PinMismatch)
                    }
                }
            }
        }
    }

    private fun submitLoginPin(pin: String) {
        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(LoginPinEvent.SubmittingChanged(true)) },
                onError = { throwable ->
                    val isWeakPinError = (throwable as? ApiException)?.authErrorCode == AuthErrorCode.WEAK_PIN_PATTERN ||
                            (throwable as? ApiException)?.code == "E_PIN_3" ||
                            throwable.message?.contains("lemah", ignoreCase = true) == true
                    val message = if (isWeakPinError) {
                        WEAK_PIN_ERROR_MESSAGE
                    } else {
                        throwable.message.orEmpty()
                    }
                    sendEvent(LoginPinEvent.SubmittingChanged(false))
                    sendEvent(LoginPinEvent.SubmitFailed(message))
                },
                onSuccess = {
                    sendEvent(LoginPinEvent.SubmittingChanged(false))
                    sendEvent(LoginPinEvent.SetSuccess)
                    sendEffect(LoginPinEffect.OnLoginPinCreated)
                }
            ) {
                createLoginPinUseCase(pin)
                loginPinStorage.setLoginPinActive(true)
            }
        }
    }

    private fun handleDeleteClick() {
        val currentState = state.value
        if (!currentState.isKeypadEnabled || currentState.currentPin.isEmpty()) return
        val newPin = if (currentState.isError) "" else currentState.currentPin.dropLast(1)
        sendEvent(LoginPinEvent.UpdatePin(newPin))
    }

    private fun handleBackClick() {
        if (state.value.isSubmitting) return

        if (state.value.step == LoginPinStep.CONFIRM) {
            sendEvent(LoginPinEvent.ReturnToCreate)
        } else {
            sendEvent(LoginPinEvent.SetCancelCreatePinSheetVisible(true))
        }
    }

    companion object {
        const val PIN_LENGTH = 6
    }
}
