package com.bsb.newmobile.authorization.presentation.phonenumber

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.authorization.domain.usecase.RequestActivationOtpUseCase
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.state.ScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActivationInputPhoneNumberViewModel @Inject constructor(
    private val requestActivationOtpUseCase: RequestActivationOtpUseCase
) : BaseMviViewModel<
    ActivationInputPhoneNumberIntent,
    ActivationInputPhoneNumberEvent,
    ActivationInputPhoneNumberState,
    ActivationInputPhoneNumberEffect
    >(ActivationInputPhoneNumberState()) {

    override fun onIntent(intent: ActivationInputPhoneNumberIntent) {
        when (intent) {
            is ActivationInputPhoneNumberIntent.OnPhoneNumberChange -> {
                val digits = intent.phoneNumber
                    .filter { it.isDigit() }
                    .take(ActivationInputPhoneNumberState.PHONE_NUMBER_MAX_LENGTH)

                sendEvent(ActivationInputPhoneNumberEvent.PhoneNumberChanged(digits))
            }
            ActivationInputPhoneNumberIntent.OnContinueClick -> requestOtp()
            ActivationInputPhoneNumberIntent.OnBackClick -> {
                sendEffect(ActivationInputPhoneNumberEffect.NavigateBack)
            }
        }
    }

    override fun reduce(
        currentState: ActivationInputPhoneNumberState,
        event: ActivationInputPhoneNumberEvent
    ): ActivationInputPhoneNumberState =
        when (event) {
            is ActivationInputPhoneNumberEvent.PhoneNumberChanged -> currentState.copy(
                phoneNumber = event.phoneNumber,
                // Error message disappears ONLY when user completely clears the phone number
                validationError = if (event.phoneNumber.isEmpty()) null else currentState.validationError,
                // Editing the number clears the previous API error
                requestOtpState = if (currentState.isError) ScreenState.default() else currentState.requestOtpState
            )

            is ActivationInputPhoneNumberEvent.ValidationError -> currentState.copy(
                validationError = event.message
            )

            ActivationInputPhoneNumberEvent.Loading -> currentState.copy(
                requestOtpState = ScreenState.loading()
            )

            is ActivationInputPhoneNumberEvent.OtpRequested -> currentState.copy(
                requestOtpState = ScreenState.success(event.otpData)
            )

            is ActivationInputPhoneNumberEvent.Error -> currentState.copy(
                requestOtpState = ScreenState.error(event.throwable, event.throwable.message.orEmpty())
            )
        }

    private fun requestOtp() {
        val currentState = state.value
        val phoneNumber = currentState.phoneNumber

        if (phoneNumber.isNotEmpty() && !phoneNumber.startsWith("0") && !phoneNumber.startsWith("62")) {
            sendEvent(ActivationInputPhoneNumberEvent.ValidationError("Nomor handphone tidak sesuai"))
            return
        }

        if (!currentState.isContinueEnabled || currentState.isError) return

        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(ActivationInputPhoneNumberEvent.Loading) },
                onError = { throwable -> sendEvent(ActivationInputPhoneNumberEvent.Error(throwable)) },
                onSuccess = { otpData ->
                    sendEvent(ActivationInputPhoneNumberEvent.OtpRequested(otpData))
                    sendEffect(ActivationInputPhoneNumberEffect.NavigateToOtp(phoneNumber, otpData))
                }
            ) {
                requestActivationOtpUseCase(phoneNumber)
            }
        }
    }
}
