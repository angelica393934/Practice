package com.bsb.newmobile.authorization.presentation.mpin

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.authorization.util.WEAK_PIN_ERROR_MESSAGE
import com.bsb.newmobile.authorization.util.isWeakPin
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.shared.domain.strategy.MpinBackResult
import com.bsb.newmobile.shared.domain.strategy.MpinFailureResult
import com.bsb.newmobile.shared.domain.strategy.MpinNavEffect
import com.bsb.newmobile.shared.domain.strategy.MpinParam
import com.bsb.newmobile.shared.domain.strategy.MpinStep
import com.bsb.newmobile.shared.domain.strategy.MpinStrategy
import com.bsb.newmobile.shared.domain.strategy.MpinStrategyProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MpinViewModel @Inject constructor(
    private val strategyProvider: MpinStrategyProvider
) : BaseMviViewModel<MpinIntent, MpinEvent, MpinState, MpinEffect>(MpinState()) {

    private var strategy: MpinStrategy? = null

    fun initQuoteId(quoteId: String) {
        if (state.value.quoteId != quoteId) {
            sendEvent(MpinEvent.SetQuoteId(quoteId))
        }
    }

    fun initAlias(alias: String?) {
        if (state.value.alias != alias) {
            sendEvent(MpinEvent.SetAlias(alias))
        }
    }

    override fun onIntent(intent: MpinIntent) {
        when (intent) {
            is MpinIntent.Init -> initPurpose(
                intent.purpose,
                intent.quoteId,
                intent.alias,
                intent.inquiryId,
            )
            is MpinIntent.OnNumberClick -> handleNumberClick(intent.number)
            MpinIntent.OnDeleteClick -> handleDeleteClick()
            MpinIntent.OnBackClick -> handleBackClick()
            MpinIntent.OnDismissBanner -> sendEvent(MpinEvent.SetBannerVisible(state.value.step, false))
            MpinIntent.ClearError -> sendEvent(MpinEvent.ClearError)
            MpinIntent.OnCancelActivationConfirm -> {
                sendEvent(MpinEvent.SetCancelActivationSheetVisible(false))
                sendEffect(MpinNavEffect.NavigateToInputPhoneNumber)
            }
            MpinIntent.OnCancelActivationDismiss -> {
                sendEvent(MpinEvent.SetCancelActivationSheetVisible(false))
            }
            is MpinIntent.SubmitMpin -> executeMpin(intent.pin)
        }
    }

    override fun reduce(currentState: MpinState, event: MpinEvent): MpinState =
        when (event) {
            is MpinEvent.SetQuoteId -> currentState.copy(quoteId = event.quoteId)
            is MpinEvent.SetAlias -> currentState.copy(alias = event.alias)
            is MpinEvent.SetPurposeConfig -> currentState.copy(
                purpose = event.purpose,
                quoteId = event.quoteId,
                alias = event.alias,
                inquiryId = event.inquiryId,
                step = event.step
            )
            is MpinEvent.SetStrategyConfig -> currentState.copy(
                topBarTitleRes = event.topBarTitleRes,
                titleTextRes = event.titleTextRes,
                bannerTitleRes = event.bannerTitleRes,
                bannerMessageRes = event.bannerMessageRes,
                isTwoStep = event.isTwoStep,
                showTopBackgroundHeader = event.showTopBackgroundHeader
            )
            is MpinEvent.UpdateStepTitles -> currentState.copy(
                topBarTitleRes = event.topBarTitleRes,
                titleTextRes = event.titleTextRes,
                bannerTitleRes = event.bannerTitleRes,
                bannerMessageRes = event.bannerMessageRes
            )
            is MpinEvent.UpdatePin -> currentState.copy(
                currentPin = event.pin,
                isError = false,
                errorMessage = null
            )
            is MpinEvent.AdvanceToConfirm -> currentState.copy(
                step = MpinStep.CONFIRM,
                currentPin = "",
                createdPin = event.createdPin,
                isError = false,
                errorMessage = null
            )
            MpinEvent.ReturnToCreate -> currentState.copy(
                step = MpinStep.CREATE,
                currentPin = "",
                createdPin = "",
                isError = false,
                errorMessage = null
            )
            is MpinEvent.SetBannerVisible -> when (event.step) {
                MpinStep.CREATE -> currentState.copy(isCreateBannerVisible = event.isVisible)
                MpinStep.CONFIRM -> currentState.copy(isConfirmBannerVisible = event.isVisible)
                MpinStep.SINGLE -> currentState.copy(isSingleBannerVisible = event.isVisible)
            }
            is MpinEvent.SetCancelActivationSheetVisible -> currentState.copy(
                isCancelActivationSheetVisible = event.isVisible
            )
            MpinEvent.PinMismatch -> currentState.copy(
                isError = true,
                errorMessage = null
            )
            is MpinEvent.SetError -> currentState.copy(
                isError = event.isError,
                errorMessage = event.errorMessage
            )
            MpinEvent.ClearError -> currentState.copy(
                isError = false,
                errorMessage = null,
                currentPin = ""
            )
            MpinEvent.Submitting -> currentState.copy(
                mpinState = ScreenState.loading(),
                isError = false,
                errorMessage = null
            )
            is MpinEvent.SetSuccess -> currentState.copy(
                mpinState = ScreenState.success(event.data),
                isError = false,
                errorMessage = null
            )
            is MpinEvent.SubmitFailed -> currentState.copy(
                step = if (currentState.isTwoStep) MpinStep.CREATE else currentState.step,
                currentPin = "",
                createdPin = if (currentState.isTwoStep) "" else currentState.createdPin,
                isError = currentState.isError || event.customErrorMessage != null,
                errorMessage = event.customErrorMessage ?: currentState.errorMessage,
                mpinState = ScreenState.error(event.throwable, event.throwable.message.orEmpty())
            )
        }

    fun initPurpose(
        purpose: MpinPurpose,
        quoteId: String = "",
        alias: String? = null,
        inquiryId: String = ""
    ) {
        val resolvedStrategy = strategyProvider.getStrategy(purpose)
        strategy = resolvedStrategy

        val initialStep = if (resolvedStrategy.isTwoStep) MpinStep.CREATE else MpinStep.SINGLE
        val currentQuoteId = quoteId.ifEmpty { state.value.quoteId }
        val currentAlias = alias ?: state.value.alias
        val currentInquiryId = inquiryId.ifEmpty { state.value.inquiryId }

        sendEvent(
            MpinEvent.SetStrategyConfig(
                topBarTitleRes = resolvedStrategy.getTopBarTitle(initialStep),
                titleTextRes = resolvedStrategy.getTitleText(initialStep),
                bannerTitleRes = resolvedStrategy.getBannerTitle(initialStep),
                bannerMessageRes = resolvedStrategy.getBannerMessage(initialStep),
                isTwoStep = resolvedStrategy.isTwoStep,
                showTopBackgroundHeader = resolvedStrategy.showTopBackgroundHeader
            )
        )
        sendEvent(
            MpinEvent.SetPurposeConfig(
                purpose = purpose,
                quoteId = currentQuoteId,
                alias = currentAlias,
                inquiryId = currentInquiryId,
                step = initialStep
            )
        )
    }

    private fun handleNumberClick(number: String) {
        val currentState = state.value
        if (!currentState.isKeypadEnabled) return

        val basePin = if (currentState.isError) "" else currentState.currentPin
        if (basePin.length >= 6) return

        val newPin = basePin + number
        sendEvent(MpinEvent.UpdatePin(newPin))

        if (newPin.length == 6) {
            val activeStrategy = strategy ?: strategyProvider.getStrategy(currentState.purpose)
            if (currentState.isTwoStep) {
                when (currentState.step) {
                    MpinStep.CREATE -> {
                        if (isWeakPin(newPin)) {
                            sendEvent(
                                MpinEvent.SetError(
                                    isError = true,
                                    errorMessage = WEAK_PIN_ERROR_MESSAGE
                                )
                            )
                        } else {
                            viewModelScope.launch {
                                delay(200)
                                sendEvent(MpinEvent.AdvanceToConfirm(createdPin = newPin))
                                updateStepTitles(activeStrategy, MpinStep.CONFIRM)
                            }
                        }
                    }
                    MpinStep.CONFIRM -> {
                        if (newPin == currentState.createdPin) {
                            executeMpin(newPin)
                        } else {
                            sendEvent(MpinEvent.PinMismatch)
                        }
                    }
                    MpinStep.SINGLE -> executeMpin(newPin)
                }
            } else {
                executeMpin(newPin)
            }
        }
    }

    private fun handleDeleteClick() {
        val currentState = state.value
        if (!currentState.isKeypadEnabled || currentState.currentPin.isEmpty()) return
        val newPin = if (currentState.isError) "" else currentState.currentPin.dropLast(1)
        sendEvent(MpinEvent.UpdatePin(newPin))
    }

    private fun executeMpin(pin: String) {
        val currentState = state.value
        if (currentState.isSubmitting) return

        val activeStrategy = strategy ?: strategyProvider.getStrategy(currentState.purpose)
        val param = MpinParam(
            quoteId = currentState.quoteId,
            alias = currentState.alias,
            inquiryId = currentState.inquiryId,
        )

        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(MpinEvent.Submitting) },
                onError = { throwable ->
                    viewModelScope.launch {
                        val failureResult = activeStrategy.onFailed(
                            throwable = throwable,
                            param = param,
                            emitEffect = { effect -> sendEffect(effect) }
                        )
                        when (failureResult) {
                            MpinFailureResult.Default -> {
                                sendEvent(MpinEvent.SubmitFailed(throwable))
                            }
                            is MpinFailureResult.CustomError -> {
                                if (failureResult.returnToCreateStep) {
                                    sendEvent(
                                        MpinEvent.SubmitFailed(
                                            throwable = throwable,
                                            customErrorMessage = failureResult.errorMessage
                                        )
                                    )
                                    updateStepTitles(activeStrategy, MpinStep.CREATE)
                                } else {
                                    sendEvent(
                                        MpinEvent.SetError(
                                            isError = failureResult.isError,
                                            errorMessage = failureResult.errorMessage
                                        )
                                    )
                                    sendEvent(MpinEvent.SubmitFailed(throwable))
                                    failureResult.autoClearErrorMs?.let { delayMs ->
                                        viewModelScope.launch {
                                            delay(delayMs)
                                            sendEvent(MpinEvent.ClearError)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                onSuccess = { data ->
                    sendEvent(MpinEvent.SetSuccess(data))
                    viewModelScope.launch {
                        activeStrategy.onSuccess(
                            result = data,
                            param = param,
                            emitEffect = { effect -> sendEffect(effect) }
                        )
                    }
                }
            ) {
                var result: Any? = null
                activeStrategy.onNextAction(pin, param).collect { result = it }
                result ?: Unit
            }
        }
    }

    private fun handleBackClick() {
        val currentState = state.value
        if (currentState.isSubmitting) return

        val activeStrategy = strategy ?: strategyProvider.getStrategy(currentState.purpose)
        val result = activeStrategy.onBackPressed(currentState.step) { effect -> sendEffect(effect) }

        when (result) {
            MpinBackResult.ReturnToCreateStep -> {
                sendEvent(MpinEvent.ReturnToCreate)
                updateStepTitles(activeStrategy, MpinStep.CREATE)
            }
            MpinBackResult.ShowCancelActivationSheet -> {
                sendEvent(MpinEvent.SetCancelActivationSheetVisible(true))
            }
            MpinBackResult.NavigateBack -> {
                // Handled via emitEffect
            }
        }
    }

    private fun updateStepTitles(activeStrategy: MpinStrategy, step: MpinStep) {
        sendEvent(
            MpinEvent.UpdateStepTitles(
                topBarTitleRes = activeStrategy.getTopBarTitle(step),
                titleTextRes = activeStrategy.getTitleText(step),
                bannerTitleRes = activeStrategy.getBannerTitle(step),
                bannerMessageRes = activeStrategy.getBannerMessage(step)
            )
        )
    }
}
