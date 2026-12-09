package com.bsb.newmobile.authorization.presentation.otp

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.authorization.domain.usecase.ResendOtpUseCase
import com.bsb.newmobile.authorization.domain.usecase.VerifyActivationOtpUseCase
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.extensions.isConnectionLost
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.corenetwork.model.AuthErrorCode
import com.bsb.newmobile.corenetwork.model.authErrorCode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class ActivationOtpViewModel @Inject constructor(
    private val verifyActivationOtpUseCase: VerifyActivationOtpUseCase,
    private val resendOtpUseCase: ResendOtpUseCase
) : BaseMviViewModel<ActivationOtpIntent, ActivationOtpEvent, ActivationOtpState, ActivationOtpEffect>(
    ActivationOtpState()
) {

    private var timerJob: Job? = null

    override fun onIntent(intent: ActivationOtpIntent) {
        when (intent) {
            is ActivationOtpIntent.Init -> init(intent)
            is ActivationOtpIntent.OnOtpChange -> handleOtpChange(intent.otp)
            ActivationOtpIntent.OnResendClick -> resendOtp()
            ActivationOtpIntent.OnBackClick -> sendEffect(ActivationOtpEffect.NavigateBack)
        }
    }

    override fun reduce(currentState: ActivationOtpState, event: ActivationOtpEvent): ActivationOtpState =
        when (event) {
            is ActivationOtpEvent.Initialized -> currentState.copy(
                phoneNumber = event.phoneNumber,
                otpRef = event.otpRef,
                maskedPhone = event.maskedPhone,
                expirySecondsRemaining = event.expiresIn.coerceAtLeast(0),
                resendSecondsRemaining = event.resendIn.coerceAtLeast(0)
            )

            is ActivationOtpEvent.OtpChanged -> currentState.copy(
                otp = event.otp,
                feedback = currentState.feedback.takeUnless { it.isClearedOnInput() },
                errorMessage = null,
                verifyState = if (currentState.verifyState is ScreenState.Error) {
                    ScreenState.default()
                } else {
                    currentState.verifyState
                }
            )

            ActivationOtpEvent.Tick -> currentState.copy(
                expirySecondsRemaining = (currentState.expirySecondsRemaining - 1).coerceAtLeast(0),
                resendSecondsRemaining = (currentState.resendSecondsRemaining - 1).coerceAtLeast(0)
            )

            ActivationOtpEvent.Expired -> currentState.copy(
                feedback = OtpFeedbackState.EXPIRED,
                errorMessage = null
            )

            ActivationOtpEvent.Verifying -> currentState.copy(
                verifyState = ScreenState.loading(),
                feedback = null,
                errorMessage = null
            )

            is ActivationOtpEvent.Verified -> currentState.copy(
                verifyState = ScreenState.success(event.data),
                feedback = OtpFeedbackState.VERIFIED
            )

            is ActivationOtpEvent.VerifyFailed -> currentState.copy(
                verifyState = ScreenState.error(event.throwable, event.throwable.message.orEmpty()),
                feedback = if (event.throwable.isConnectionLost()) currentState.feedback else event.feedback,
                errorMessage = event.throwable.message
            )

            ActivationOtpEvent.Resending -> currentState.copy(
                resendState = ScreenState.loading()
            )

            is ActivationOtpEvent.Resent -> currentState.copy(
                otpRef = event.otpData.otpRef.ifEmpty { currentState.otpRef },
                maskedPhone = event.otpData.maskedPhone.ifEmpty { currentState.maskedPhone },
                otp = "",
                expirySecondsRemaining = event.otpData.expiresIn.coerceAtLeast(0),
                resendSecondsRemaining = event.otpData.resendIn.coerceAtLeast(0),
                resendState = ScreenState.success(event.otpData),
                verifyState = ScreenState.default(),
                feedback = OtpFeedbackState.SENT,
                errorMessage = null
            )

            is ActivationOtpEvent.ResendFailed -> currentState.copy(
                resendState = ScreenState.error(event.throwable, event.throwable.message.orEmpty()),
                feedback = if (event.throwable.isConnectionLost()) currentState.feedback else OtpFeedbackState.SEND_FAILED,
                errorMessage = event.throwable.message
            )
        }

    private fun init(intent: ActivationOtpIntent.Init) {
        if (state.value.isInitialized) return

        sendEvent(
            ActivationOtpEvent.Initialized(
                phoneNumber = intent.phoneNumber,
                otpRef = intent.otpRef,
                maskedPhone = intent.maskedPhone,
                expiresIn = intent.expiresIn,
                resendIn = intent.resendIn
            )
        )
        startTimer()
    }

    private fun handleOtpChange(otp: String) {
        val currentState = state.value
        if (!currentState.isInputEnabled) return

        val sanitizedOtp = otp.filter { it.isDigit() }.take(currentState.otpLength)
        sendEvent(ActivationOtpEvent.OtpChanged(sanitizedOtp))

        if (sanitizedOtp.length == currentState.otpLength) {
            if (currentState.expirySecondsRemaining == 0) {
                sendEvent(ActivationOtpEvent.Expired)
            } else {
                verifyOtp(currentState.otpRef, sanitizedOtp)
            }
        }
    }

    private fun verifyOtp(otpRef: String, otp: String) {
        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(ActivationOtpEvent.Verifying) },
                onError = { throwable ->
                    sendEvent(ActivationOtpEvent.VerifyFailed(throwable, throwable.toOtpFeedback()))
                },
                onSuccess = { data ->
                    timerJob?.cancel()
                    sendEvent(ActivationOtpEvent.Verified(data))
                    sendEffect(ActivationOtpEffect.NavigateToCreatePassword(data.userId))
                }
            ) {
                verifyActivationOtpUseCase(otpRef, otp)
            }
        }
    }

    private fun resendOtp() {
        val currentState = state.value
        if (!currentState.isResendEnabled) return

        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(ActivationOtpEvent.Resending) },
                onError = { throwable -> sendEvent(ActivationOtpEvent.ResendFailed(throwable)) },
                onSuccess = { otpData ->
                    sendEvent(ActivationOtpEvent.Resent(otpData))
                    startTimer()
                    sendEffect(ActivationOtpEffect.RequestOtpFocus)
                }
            ) {
                resendOtpUseCase(currentState.otpRef)
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (state.value.expirySecondsRemaining > 0 || state.value.resendSecondsRemaining > 0) {
                delay(1.seconds)
                val wasExpiring = state.value.expirySecondsRemaining > 0
                sendEvent(ActivationOtpEvent.Tick)
                if (wasExpiring && state.value.expirySecondsRemaining == 0) {
                    sendEvent(ActivationOtpEvent.Expired)
                }
            }
        }
    }

    private fun Throwable.toOtpFeedback(): OtpFeedbackState =
        when ((this as? ApiException)?.authErrorCode) {
            AuthErrorCode.INVALID_OTP -> OtpFeedbackState.INVALID
            AuthErrorCode.EXPIRED_OTP -> OtpFeedbackState.EXPIRED
            else -> OtpFeedbackState.ERROR
        }

    private fun OtpFeedbackState?.isClearedOnInput(): Boolean =
        this == OtpFeedbackState.INVALID ||
            this == OtpFeedbackState.VERIFIED ||
            this == OtpFeedbackState.ERROR
}
