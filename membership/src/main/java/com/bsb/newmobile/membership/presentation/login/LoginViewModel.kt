package com.bsb.newmobile.membership.presentation.login

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.authorization.domain.model.BiometricLoginProof
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.storage.LoginPinStorage
import com.bsb.newmobile.authorization.storage.LoginSecurityStorageCleaner
import com.bsb.newmobile.authorization.storage.RememberedUser
import com.bsb.newmobile.authorization.storage.RememberedUserStorage
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.membership.domain.model.LoginData
import com.bsb.newmobile.membership.domain.usecase.LoginWithBiometricUseCase
import com.bsb.newmobile.membership.domain.usecase.LoginWithPasswordUseCase
import com.bsb.newmobile.shared.domain.usecase.SyncPushFcmTokenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginWithPasswordUseCase: LoginWithPasswordUseCase,
    private val loginWithBiometricUseCase: LoginWithBiometricUseCase,
    private val biometricStorage: BiometricStorage,
    private val loginPinStorage: LoginPinStorage,
    private val rememberedUserStorage: RememberedUserStorage,
    private val loginSecurityStorageCleaner: LoginSecurityStorageCleaner,
    private val syncPushFcmTokenUseCase: SyncPushFcmTokenUseCase? = null,
) : BaseMviViewModel<LoginIntent, LoginEvent, LoginState, LoginEffect>(LoginState()) {

    init {
        observeBiometricStatus()
        observeLoginPinStatus()
        observeRememberedUser()
    }

    override fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.OnUserIdChange -> sendEvent(LoginEvent.UserIdChanged(intent.userId))
            is LoginIntent.OnPasswordChange -> sendEvent(LoginEvent.PasswordChanged(intent.password))
            is LoginIntent.OnRememberUserIdChange -> {
                sendEvent(LoginEvent.RememberUserIdChanged(intent.isChecked))
            }
            LoginIntent.OnClearRememberedUser -> clearRememberedUser()
            LoginIntent.OnLoginClick -> login()
            is LoginIntent.OnBiometricAuthSuccess -> loginWithBiometric(intent.proof)
            LoginIntent.OnDevResetClick -> devReset()
            LoginIntent.DismissGeneralError -> sendEvent(LoginEvent.GeneralErrorChanged(null))
        }
    }

    override fun reduce(currentState: LoginState, event: LoginEvent): LoginState =
        when (event) {
            is LoginEvent.UserIdChanged -> currentState.copy(
                userId = event.userId,
                isUserIdEmptyError = false,
                loginState = currentState.clearedLoginError(),
            )

            is LoginEvent.PasswordChanged -> currentState.copy(
                password = event.password,
                isPasswordEmptyError = false,
                loginState = currentState.clearedLoginError(),
            )
            is LoginEvent.RememberUserIdChanged -> currentState.copy(rememberUserId = event.isChecked)
            LoginEvent.Loading -> currentState.copy(loginState = ScreenState.loading())
            is LoginEvent.LoggedIn -> currentState.copy(loginState = ScreenState.success(event.data))
            is LoginEvent.Error -> currentState.copy(
                loginState = ScreenState.error(event.throwable, event.throwable.message.orEmpty())
            )
            LoginEvent.BiometricLoginFailed -> currentState.copy(loginState = ScreenState.default())
            is LoginEvent.GeneralErrorChanged -> currentState.copy(generalError = event.error)
            is LoginEvent.EmptyFieldsFound -> currentState.copy(
                isUserIdEmptyError = event.isUserIdEmpty,
                isPasswordEmptyError = event.isPasswordEmpty,
                loginState = ScreenState.default(),
            )
            is LoginEvent.BiometricActiveChanged -> currentState.copy(isBiometricActive = event.isActive)
            is LoginEvent.LoginPinActiveChanged -> currentState.copy(isLoginPinActive = event.isActive)
            is LoginEvent.RememberedUserChanged -> currentState.withRememberedUser(event.user)
            LoginEvent.RememberedUserCleared -> currentState.copy(
                userId = "",
                password = "",
                rememberUserId = false,
                rememberedUser = null,
                isUserIdEmptyError = false,
                isPasswordEmptyError = false,
                loginState = currentState.clearedLoginError(),
            )
        }

    private fun observeBiometricStatus() {
        viewModelScope.launch {
            biometricStorage.isBiometricActive.collect { active ->
                sendEvent(LoginEvent.BiometricActiveChanged(active))
            }
        }
    }

    private fun observeLoginPinStatus() {
        viewModelScope.launch {
            loginPinStorage.isLoginPinActive.collect { active ->
                sendEvent(LoginEvent.LoginPinActiveChanged(active))
            }
        }
    }

    private fun observeRememberedUser() {
        viewModelScope.launch {
            rememberedUserStorage.rememberedUser
                .catch { error -> Timber.e(error, "Failed to read remembered user") }
                .collect { user -> sendEvent(LoginEvent.RememberedUserChanged(user)) }
        }
    }

    private fun clearRememberedUser() {
        sendEvent(LoginEvent.RememberedUserCleared)
        viewModelScope.launch {
            updateRememberedUser(null)
        }
    }

    // A storage failure must never fail the login itself
    private suspend fun updateRememberedUser(user: RememberedUser?) {
        try {
            if (user != null) rememberedUserStorage.save(user) else rememberedUserStorage.clear()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Failed to update remembered user")
        }
    }

    private fun login() {
        val currentState = state.value
        if (!currentState.isLoginEnabled) return

        val isUserIdEmpty = currentState.userId.isBlank()
        val isPasswordEmpty = currentState.password.isEmpty()
        if (isUserIdEmpty || isPasswordEmpty) {
            sendEvent(LoginEvent.EmptyFieldsFound(isUserIdEmpty, isPasswordEmpty))
            return
        }

        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(LoginEvent.Loading) },
                onError = { throwable -> sendEvent(LoginEvent.Error(throwable)) },
                onSuccess = { data ->
                    sendEvent(LoginEvent.LoggedIn(data))
                    sendEffect(LoginEffect.NavigateToHome)
                }
            ) {
                val userId = currentState.userId.trim()
                loginWithPasswordUseCase(userId, currentState.password).also { data ->
                    // Done here since onSuccess cannot suspend and navigation follows right after it
                    updateRememberedUser(
                        RememberedUser(userId, data.customer.name)
                            .takeIf { currentState.rememberUserId }
                    )
                    registerPushFcmToken()
                }
            }
        }
    }

    private fun loginWithBiometric(proof: BiometricLoginProof) {
        if (state.value.isLoading) return

        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(LoginEvent.Loading) },
                onError = { throwable ->
                    // Shown on the sheet since the inline error only describes wrong credentials
                    sendEvent(LoginEvent.BiometricLoginFailed)
                    throwable.toGeneralError(retry = Unit)?.let {
                        sendEvent(LoginEvent.GeneralErrorChanged(it))
                    }
                },
                onSuccess = { data ->
                    sendEvent(LoginEvent.LoggedIn(data))
                    sendEffect(LoginEffect.NavigateToHome)
                }
            ) {
                loginWithBiometricUseCase(proof.timestamp, proof.nonce, proof.signature).also {
                    registerPushFcmToken()
                }
            }
        }
    }

    private suspend fun registerPushFcmToken() {
        try {
            syncPushFcmTokenUseCase?.invoke()
        } catch (e: Exception) {
            Timber.w(e, "Failed to register push FCM token after login in LoginViewModel")
        }
    }

    private fun devReset() {
        viewModelScope.launch {
            loginSecurityStorageCleaner.clear()
            sendEffect(LoginEffect.NavigateToSplash)
        }
    }

    // No saved user only hides the card, so text the user is typing stays untouched
    private fun LoginState.withRememberedUser(user: RememberedUser?): LoginState =
        if (user == null) {
            copy(rememberedUser = null)
        } else {
            copy(
                userId = user.userId,
                rememberUserId = true,
                rememberedUser = user,
                isUserIdEmptyError = false,
            )
        }

    private fun LoginState.clearedLoginError(): ScreenState<LoginData> =
        if (isCredentialError) ScreenState.default() else loginState
}
