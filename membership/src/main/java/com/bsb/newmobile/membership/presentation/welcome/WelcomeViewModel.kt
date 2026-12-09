package com.bsb.newmobile.membership.presentation.welcome

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.authorization.domain.model.BiometricLoginProof
import com.bsb.newmobile.authorization.storage.ActivationStorage
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.storage.LoginSecurityStorageCleaner
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.corenetwork.model.isLoginSecurityNotActivated
import com.bsb.newmobile.membership.domain.usecase.LoginWithBiometricUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val activationStorage: ActivationStorage,
    private val biometricStorage: BiometricStorage,
    private val loginSecurityStorageCleaner: LoginSecurityStorageCleaner,
    private val loginWithBiometricUseCase: LoginWithBiometricUseCase
) : BaseMviViewModel<WelcomeIntent, WelcomeEvent, WelcomeState, WelcomeEffect>(WelcomeState()) {

    init {
        onIntent(WelcomeIntent.Init)
        observeActivationStatus()
        observeBiometricStatus()
    }

    override fun onIntent(intent: WelcomeIntent) {
        when (intent) {
            WelcomeIntent.Init -> markWelcomeReached()
            WelcomeIntent.OnStartClick -> {
                if (state.value.isActivated) {
                    sendEffect(WelcomeEffect.NavigateToLogin)
                } else {
                    sendEffect(WelcomeEffect.NavigateToActivation)
                }
            }

            is WelcomeIntent.OnBiometricAuthSuccess -> loginWithBiometric(intent.proof)
            WelcomeIntent.OnDevResetClick -> devReset()
            WelcomeIntent.DismissGeneralError -> sendEvent(WelcomeEvent.GeneralErrorChanged(null))
        }
    }

    override fun reduce(currentState: WelcomeState, event: WelcomeEvent): WelcomeState =
        when (event) {
            WelcomeEvent.WelcomeReached -> currentState.copy(isWelcomeReached = true)
            is WelcomeEvent.ActivatedChanged -> currentState.copy(isActivated = event.isActivated)
            is WelcomeEvent.BiometricActiveChanged -> currentState.copy(isBiometricActive = event.isActive)
            is WelcomeEvent.BiometricLoginLoadingChanged -> currentState.copy(
                isBiometricLoginLoading = event.isLoading
            )
            is WelcomeEvent.GeneralErrorChanged -> currentState.copy(generalError = event.error)
        }

    private fun markWelcomeReached() {
        viewModelScope.launch {
            // Onboarding is done once Welcome is reached, so next launches skip it and land here
            activationStorage.setWelcomeReached(true)
            sendEvent(WelcomeEvent.WelcomeReached)
        }
    }

    private fun observeActivationStatus() {
        viewModelScope.launch {
            activationStorage.isActivated.collect { activated ->
                sendEvent(WelcomeEvent.ActivatedChanged(activated))
            }
        }
    }

    private fun observeBiometricStatus() {
        viewModelScope.launch {
            biometricStorage.isBiometricActive.collect { active ->
                sendEvent(WelcomeEvent.BiometricActiveChanged(active))
            }
        }
    }

    private fun loginWithBiometric(proof: BiometricLoginProof) {
        if (state.value.isBiometricLoginLoading) return

        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(WelcomeEvent.BiometricLoginLoadingChanged(true)) },
                onError = { throwable ->
                    sendEvent(WelcomeEvent.BiometricLoginLoadingChanged(false))
                    if (throwable.isLoginSecurityNotActivated) {
                        // The server's message explains why the user lands on the password login
                        sendEffect(WelcomeEffect.ShowToast(throwable.message.orEmpty()))
                        sendEffect(WelcomeEffect.NavigateToLogin)
                    } else {
                        throwable.toGeneralError(retry = Unit)?.let {
                            sendEvent(WelcomeEvent.GeneralErrorChanged(it))
                        }
                    }
                },
                onSuccess = {
                    sendEvent(WelcomeEvent.BiometricLoginLoadingChanged(false))
                    sendEffect(WelcomeEffect.NavigateToHome)
                }
            ) {
                loginWithBiometricUseCase(proof.timestamp, proof.nonce, proof.signature)
            }
        }
    }

    private fun devReset() {
        viewModelScope.launch {
            loginSecurityStorageCleaner.clear()
            sendEffect(WelcomeEffect.NavigateToSplash)
        }
    }
}
