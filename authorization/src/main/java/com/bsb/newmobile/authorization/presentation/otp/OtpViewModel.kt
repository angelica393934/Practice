package com.bsb.newmobile.authorization.presentation.otp

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.extensions.isConnectionLost
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.corenetwork.model.AuthErrorCode
import com.bsb.newmobile.corenetwork.model.authErrorCode
import com.bsb.newmobile.navigation.utils.enums.OtpPurpose
import com.bsb.newmobile.shared.domain.strategy.OtpFailureResult
import com.bsb.newmobile.shared.domain.strategy.OtpFeedbackState
import com.bsb.newmobile.shared.domain.strategy.OtpNavEffect
import com.bsb.newmobile.shared.domain.strategy.OtpSheetAction
import com.bsb.newmobile.shared.domain.strategy.OtpStrategy
import com.bsb.newmobile.shared.domain.strategy.OtpStrategyProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class OtpViewModel @Inject constructor(
    private val strategyProvider: OtpStrategyProvider
) : BaseMviViewModel<OtpIntent, OtpEvent, OtpState, OtpEffect>(OtpState()) {

    private var timerJob: Job? = null
    private var strategy: OtpStrategy? = null

    private val activeStrategy: OtpStrategy
        get() {
            val current = strategy
            if (current != null) return current
            val purpose = state.value.purpose
            check(purpose != OtpPurpose.UNSPECIFIED) {
                "OtpStrategy has not been initialized. Ensure OtpIntent.Init is called with a valid OtpPurpose."
            }
            return strategyProvider.getStrategy(purpose).also { strategy = it }
        }

    override fun onIntent(intent: OtpIntent) {
        when (intent) {
            is OtpIntent.Init -> init(intent)
            is OtpIntent.OnOtpChange -> handleOtpChange(intent.otp)
            OtpIntent.OnResendClick -> resendOtp()
            OtpIntent.OnBackClick -> handleBackClick()
            OtpIntent.OnSheetConfirm -> handleSheetConfirm()
        }
    }

    override fun reduce(currentState: OtpState, event: OtpEvent): OtpState =
        when (event) {
            is OtpEvent.Initialized -> currentState.copy(
                purpose = event.purpose,
                config = event.config,
                phoneNumber = event.phoneNumber,
                otpRef = event.otpRef,
                maskedPhone = event.maskedPhone,
                quoteId = event.quoteId,
                alias = event.alias,
                expirySecondsRemaining = event.expiresIn.coerceAtLeast(0),
                resendSecondsRemaining = event.resendIn.coerceAtLeast(0)
            )

            is OtpEvent.OtpChanged -> currentState.copy(
                otp = event.otp,
                feedback = currentState.feedback.takeUnless { it.isClearedOnInput() },
                errorMessage = null,
                verifyState = if (currentState.verifyState is ScreenState.Error) {
                    ScreenState.default()
                } else {
                    currentState.verifyState
                }
            )

            OtpEvent.Tick -> currentState.copy(
                expirySecondsRemaining = (currentState.expirySecondsRemaining - 1).coerceAtLeast(0),
                resendSecondsRemaining = (currentState.resendSecondsRemaining - 1).coerceAtLeast(0)
            )

            OtpEvent.Expired -> currentState.copy(
                feedback = OtpFeedbackState.EXPIRED,
                errorMessage = null
            )

            OtpEvent.Verifying -> currentState.copy(
                verifyState = ScreenState.loading(),
                feedback = null,
                errorMessage = null
            )

            is OtpEvent.Verified -> currentState.copy(
                verifyState = ScreenState.success(event.data),
                feedback = OtpFeedbackState.VERIFIED
            )

            is OtpEvent.VerifyFailed -> currentState.copy(
                verifyState = ScreenState.error(event.throwable, event.throwable.message.orEmpty()),
                feedback = if (event.throwable.isConnectionLost()) currentState.feedback else event.feedback,
                errorMessage = event.throwable.message
            )

            is OtpEvent.VerifyFailedWithSheet -> currentState.copy(
                verifyState = ScreenState.error(event.throwable, event.throwable.message.orEmpty()),
                otp = "",
                feedback = null,
                errorMessage = null,
                sheet = event.sheet,
                resendSecondsRemaining = event.resendCooldownSeconds?.coerceAtLeast(0)
                    ?: currentState.resendSecondsRemaining
            )

            OtpEvent.SheetDismissed -> currentState.copy(sheet = null)

            OtpEvent.Resending -> currentState.copy(
                resendState = ScreenState.loading()
            )

            is OtpEvent.Resent -> currentState.copy(
                otpRef = event.session.otpRef.ifEmpty { currentState.otpRef },
                maskedPhone = event.session.maskedPhone.ifEmpty { currentState.maskedPhone },
                otp = "",
                expirySecondsRemaining = event.session.expiresIn.coerceAtLeast(0),
                resendSecondsRemaining = event.session.resendIn.coerceAtLeast(0),
                resendState = ScreenState.success(event.session),
                verifyState = ScreenState.default(),
                feedback = OtpFeedbackState.SENT,
                errorMessage = null
            )

            is OtpEvent.ResendFailed -> currentState.copy(
                resendState = ScreenState.error(event.throwable, event.throwable.message.orEmpty()),
                feedback = if (event.throwable.isConnectionLost()) currentState.feedback else OtpFeedbackState.SEND_FAILED,
                errorMessage = event.throwable.message
            )
        }

    private fun init(intent: OtpIntent.Init) {
        if (state.value.isInitialized) return
        require(intent.purpose != OtpPurpose.UNSPECIFIED) {
            "OtpPurpose must be specified during initialization"
        }

        val resolvedStrategy = strategyProvider.getStrategy(intent.purpose)
        strategy = resolvedStrategy

        sendEvent(
            OtpEvent.Initialized(
                purpose = intent.purpose,
                config = resolvedStrategy.config,
                phoneNumber = intent.phoneNumber,
                otpRef = intent.otpRef,
                maskedPhone = intent.maskedPhone,
                expiresIn = intent.expiresIn,
                resendIn = intent.resendIn,
                quoteId = intent.quoteId,
                alias = intent.alias
            )
        )
        startTimer()
    }

    private fun handleOtpChange(otp: String) {
        val currentState = state.value
        if (!currentState.isInitialized || !currentState.isInputEnabled) return

        val sanitizedOtp = otp.filter { it.isDigit() }.take(currentState.otpLength)
        sendEvent(OtpEvent.OtpChanged(sanitizedOtp))

        if (sanitizedOtp.length == currentState.otpLength) {
            if (currentState.expirySecondsRemaining == 0) {
                sendEvent(OtpEvent.Expired)
            } else {
                verifyOtp(sanitizedOtp)
            }
        }
    }

    private fun verifyOtp(otp: String) {
        val currentStrategy = activeStrategy
        val param = state.value.param

        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(OtpEvent.Verifying) },
                onError = { throwable ->
                    when (val result = currentStrategy.onFailed(throwable, param)) {
                        OtpFailureResult.Default -> sendEvent(
                            OtpEvent.VerifyFailed(throwable, throwable.toOtpFeedback())
                        )

                        is OtpFailureResult.ShowSheet -> {
                            sendEvent(
                                OtpEvent.VerifyFailedWithSheet(
                                    throwable = throwable,
                                    sheet = result.sheet,
                                    resendCooldownSeconds = result.resendCooldownSeconds
                                )
                            )
                            if (result.resendCooldownSeconds != null) startTimer()
                        }
                    }
                },
                onSuccess = { data ->
                    timerJob?.cancel()
                    sendEvent(OtpEvent.Verified(data))
                    sendEffect(currentStrategy.onSuccess(data, param))
                }
            ) {
                currentStrategy.onVerify(otp, param)
            }
        }
    }

    private fun resendOtp() {
        val currentState = state.value
        if (!currentState.isInitialized || !currentState.isResendEnabled) return

        val currentStrategy = activeStrategy
        val param = currentState.param

        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(OtpEvent.Resending) },
                onError = { throwable -> sendEvent(OtpEvent.ResendFailed(throwable)) },
                onSuccess = { session ->
                    sendEvent(OtpEvent.Resent(session))
                    startTimer()
                    sendEffect(OtpNavEffect.RequestOtpFocus)
                }
            ) {
                currentStrategy.onResend(param)
            }
        }
    }

    private fun handleBackClick() {
        val currentState = state.value
        if (!currentState.isInitialized) {
            sendEffect(OtpNavEffect.NavigateBack)
            return
        }
        sendEffect(activeStrategy.onBackPressed(currentState.param))
    }

    private fun handleSheetConfirm() {
        val sheet = state.value.sheet ?: return
        sendEvent(OtpEvent.SheetDismissed)
        when (sheet.action) {
            OtpSheetAction.DISMISS -> sendEffect(OtpNavEffect.RequestOtpFocus)
            OtpSheetAction.NAVIGATE_HOME -> sendEffect(OtpNavEffect.NavigateToHome)
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (state.value.expirySecondsRemaining > 0 || state.value.resendSecondsRemaining > 0) {
                delay(1.seconds)
                val wasExpiring = state.value.expirySecondsRemaining > 0
                sendEvent(OtpEvent.Tick)
                if (wasExpiring && state.value.expirySecondsRemaining == 0) {
                    sendEvent(OtpEvent.Expired)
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
