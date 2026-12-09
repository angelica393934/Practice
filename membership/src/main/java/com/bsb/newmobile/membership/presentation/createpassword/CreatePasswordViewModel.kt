package com.bsb.newmobile.membership.presentation.createpassword

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.membership.domain.usecase.CreateCredentialsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreatePasswordViewModel @Inject constructor(
    private val createCredentialsUseCase: CreateCredentialsUseCase
) : BaseMviViewModel<CreatePasswordIntent, CreatePasswordEvent, CreatePasswordState, CreatePasswordEffect>(
    CreatePasswordState()
) {

    override fun onIntent(intent: CreatePasswordIntent) {
        when (intent) {
            is CreatePasswordIntent.Init -> sendEvent(CreatePasswordEvent.Initialized(intent.userId))
            is CreatePasswordIntent.OnPasswordChange -> {
                sendEvent(CreatePasswordEvent.PasswordChanged(intent.password))
            }
            is CreatePasswordIntent.OnConfirmPasswordChange -> {
                sendEvent(CreatePasswordEvent.ConfirmPasswordChanged(intent.confirmPassword))
            }
            is CreatePasswordIntent.OnRulesValidityChange -> {
                sendEvent(CreatePasswordEvent.RulesValidityChanged(intent.isValid))
            }
            CreatePasswordIntent.OnContinueClick -> createCredentials()
            CreatePasswordIntent.OnBackClick -> handleBackClick()
            CreatePasswordIntent.OnCancelActivationConfirm -> {
                sendEvent(CreatePasswordEvent.SetCancelActivationSheetVisible(false))
                sendEffect(CreatePasswordEffect.NavigateToInputPhoneNumber)
            }

            CreatePasswordIntent.OnCancelActivationDismiss -> {
                sendEvent(CreatePasswordEvent.SetCancelActivationSheetVisible(false))
            }
        }
    }

    override fun reduce(currentState: CreatePasswordState, event: CreatePasswordEvent): CreatePasswordState =
        when (event) {
            is CreatePasswordEvent.Initialized -> currentState.copy(userId = event.userId)
            // Clearing the password resets the form back to its pristine, error-free look
            is CreatePasswordEvent.PasswordChanged -> currentState.copy(
                password = event.password,
                isSubmitAttempted = currentState.isSubmitAttempted && event.password.isNotEmpty()
            )
            is CreatePasswordEvent.ConfirmPasswordChanged -> currentState.copy(
                confirmPassword = event.confirmPassword
            )
            is CreatePasswordEvent.RulesValidityChanged -> currentState.copy(isRulesValid = event.isValid)
            CreatePasswordEvent.SubmitAttempted -> currentState.copy(isSubmitAttempted = true)
            is CreatePasswordEvent.SetCancelActivationSheetVisible -> currentState.copy(
                isCancelActivationSheetVisible = event.isVisible
            )
            CreatePasswordEvent.Loading -> currentState.copy(
                createCredentialsState = ScreenState.loading()
            )
            is CreatePasswordEvent.CredentialsCreated -> currentState.copy(
                createCredentialsState = ScreenState.success(event.data)
            )
            is CreatePasswordEvent.Error -> currentState.copy(
                createCredentialsState = ScreenState.error(event.throwable, event.throwable.message.orEmpty())
            )
        }

    private fun handleBackClick() {
        if (state.value.isLoading) return
        sendEvent(CreatePasswordEvent.SetCancelActivationSheetVisible(true))
    }

    private fun createCredentials() {
        val currentState = state.value
        if (!currentState.isContinueEnabled) return
        if (!currentState.isFormValid) {
            sendEvent(CreatePasswordEvent.SubmitAttempted)
            return
        }

        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(CreatePasswordEvent.Loading) },
                onError = { throwable ->
                    sendEvent(CreatePasswordEvent.Error(throwable))
                    sendEffect(CreatePasswordEffect.ShowSnackbar(throwable.message.orEmpty()))
                },
                onSuccess = { data ->
                    sendEvent(CreatePasswordEvent.CredentialsCreated(data))
                    sendEffect(CreatePasswordEffect.NavigateToCreateMpin)
                }
            ) {
                createCredentialsUseCase(currentState.userId, currentState.password)
            }
        }
    }
}
