package com.bsb.newmobile.authorization.presentation.loginpin

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.shared.domain.model.BiometricLoginProof
import com.bsb.newmobile.shared.domain.usecase.LoginWithBiometricProofUseCase
import com.bsb.newmobile.shared.domain.usecase.VerifyLoginPinUseCase
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.corenetwork.model.isLoginSecurityNotActivated
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginPinVerificationViewModel @Inject constructor(
    private val biometricStorage: BiometricStorage,
    private val loginWithBiometricProofUseCase: LoginWithBiometricProofUseCase,
    private val verifyLoginPinUseCase: VerifyLoginPinUseCase
) :
    BaseMviViewModel<
        LoginPinVerificationIntent,
        LoginPinVerificationEvent,
        LoginPinVerificationState,
        LoginPinVerificationEffect
        >(LoginPinVerificationState()) {

    init {
        observeBiometricStatus()
    }

    override fun onIntent(intent: LoginPinVerificationIntent) {
        when (intent) {
            is LoginPinVerificationIntent.OnNumberClick -> handleNumberClick(intent.number)
            LoginPinVerificationIntent.OnDeleteClick -> handleDeleteClick()
            LoginPinVerificationIntent.OnBiometricClick -> handleBiometricClick()
            is LoginPinVerificationIntent.OnBiometricAuthSuccess -> loginWithBiometric(intent.proof)
            LoginPinVerificationIntent.OnLoginWithPasswordClick -> {
                sendEffect(LoginPinVerificationEffect.NavigateToLoginWithPassword)
            }
        }
    }

    override fun reduce(
        currentState: LoginPinVerificationState,
        event: LoginPinVerificationEvent
    ): LoginPinVerificationState =
        when (event) {
            is LoginPinVerificationEvent.UpdatePin -> currentState.copy(
                currentPin = event.pin,
                isError = false,
                errorMessage = null
            )

            LoginPinVerificationEvent.SetSuccess -> currentState.copy(
                isSuccess = true,
                isError = false,
                errorMessage = null
            )

            is LoginPinVerificationEvent.BiometricActiveChanged -> currentState.copy(
                isBiometricActive = event.isActive
            )

            is LoginPinVerificationEvent.LoginLoadingChanged -> currentState.copy(
                isLoginLoading = event.isLoading
            )

            is LoginPinVerificationEvent.SetError -> currentState.copy(
                isError = event.isError,
                errorMessage = event.errorMessage
            )
        }

    private fun observeBiometricStatus() {
        viewModelScope.launch {
            biometricStorage.isBiometricActive.collect { active ->
                sendEvent(LoginPinVerificationEvent.BiometricActiveChanged(active))
            }
        }
    }

    private fun handleNumberClick(number: String) {
        val currentState = state.value
        if (currentState.isSuccess || currentState.isLoginLoading) return

        val basePin = if (currentState.isError) "" else currentState.currentPin
        if (basePin.length >= PIN_LENGTH) return

        val newPin = basePin + number
        sendEvent(LoginPinVerificationEvent.UpdatePin(newPin))

        if (newPin.length == PIN_LENGTH) loginWithPin(newPin)
    }

    private fun handleDeleteClick() {
        val currentState = state.value
        if (currentState.isSuccess || currentState.isLoginLoading || currentState.currentPin.isEmpty()) return
        val newPin = if (currentState.isError) "" else currentState.currentPin.dropLast(1)
        sendEvent(LoginPinVerificationEvent.UpdatePin(newPin))
    }

    private fun handleBiometricClick() {
        val currentState = state.value
        if (currentState.isSuccess || currentState.isLoginLoading || !currentState.isBiometricActive) return
        sendEffect(LoginPinVerificationEffect.ShowBiometricPrompt)
    }

    private fun loginWithPin(pin: String) {
        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(LoginPinVerificationEvent.LoginLoadingChanged(true)) },
                onError = { throwable ->
                    sendEvent(LoginPinVerificationEvent.LoginLoadingChanged(false))
                    if (throwable.isLoginSecurityNotActivated) {
                        sendEvent(LoginPinVerificationEvent.UpdatePin(""))
                        sendEffect(LoginPinVerificationEffect.NavigateToLogin)
                    } else {
                        val message = throwable.message.orEmpty()
                        sendEvent(LoginPinVerificationEvent.SetError(true, message))
                    }
                },
                onSuccess = {
                    sendEvent(LoginPinVerificationEvent.LoginLoadingChanged(false))
                    onLoginSuccess()
                }
            ) {
                verifyLoginPinUseCase(pin)
            }
        }
    }

    private fun loginWithBiometric(proof: BiometricLoginProof) {
        val currentState = state.value
        if (currentState.isSuccess || currentState.isLoginLoading) return

        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(LoginPinVerificationEvent.LoginLoadingChanged(true)) },
                onError = { throwable ->
                    sendEvent(LoginPinVerificationEvent.LoginLoadingChanged(false))
                    if (throwable.isLoginSecurityNotActivated) {
                        sendEffect(LoginPinVerificationEffect.NavigateToLogin)
                    } else {
                        val message = throwable.message.orEmpty()
                        sendEvent(LoginPinVerificationEvent.SetError(true, message))
                    }
                },
                onSuccess = {
                    sendEvent(LoginPinVerificationEvent.LoginLoadingChanged(false))
                    onLoginSuccess()
                }
            ) {
                loginWithBiometricProofUseCase(proof)
            }
        }
    }

    private fun onLoginSuccess() {
        sendEvent(LoginPinVerificationEvent.SetSuccess)
        sendEffect(LoginPinVerificationEffect.NavigateToHome)
    }

    companion object {
        const val PIN_LENGTH = 6
    }
}
