package com.bsb.newmobile.transaction.presentation.virtualaccount.input

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.transaction.domain.usecase.InquireVirtualAccountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VirtualAccountInputViewModel @Inject constructor(
    private val inquireVirtualAccountUseCase: InquireVirtualAccountUseCase,
) : BaseMviViewModel<
        VirtualAccountInputIntent,
        VirtualAccountInputEvent,
        VirtualAccountInputState,
        VirtualAccountInputEffect,
        >(VirtualAccountInputState()) {

    override fun onIntent(intent: VirtualAccountInputIntent) {
        when (intent) {
            is VirtualAccountInputIntent.Initialize -> {
                if (!state.value.isInitialized) {
                    sendEvent(VirtualAccountInputEvent.Initialized(intent.service, intent.subscriberNumber))
                }
            }

            is VirtualAccountInputIntent.UpdateSubscriberNumber ->
                sendEvent(VirtualAccountInputEvent.SubscriberNumberUpdated(intent.value))

            VirtualAccountInputIntent.CheckVa -> checkVa()
            is VirtualAccountInputIntent.ToggleSave ->
                sendEvent(VirtualAccountInputEvent.SaveToggled(intent.isChecked))

            is VirtualAccountInputIntent.UpdateAliasName ->
                sendEvent(VirtualAccountInputEvent.AliasNameUpdated(intent.alias))

            VirtualAccountInputIntent.DismissDetailSheet ->
                sendEvent(VirtualAccountInputEvent.DetailSheetVisibilityChanged(false))

            VirtualAccountInputIntent.DismissErrorBottomSheet ->
                sendEvent(VirtualAccountInputEvent.ErrorSheetDismissed)

            VirtualAccountInputIntent.ConfirmPayment -> confirmPayment()
            VirtualAccountInputIntent.ClickChangeService -> sendEffect(
                VirtualAccountInputEffect.NavigateToChangeService(state.value.subscriberNumber)
            )

            VirtualAccountInputIntent.ClickBack -> sendEffect(VirtualAccountInputEffect.NavigateBack)
            VirtualAccountInputIntent.DismissGeneralError ->
                sendEvent(VirtualAccountInputEvent.GeneralErrorChanged(null))
        }
    }

    override fun reduce(
        currentState: VirtualAccountInputState,
        event: VirtualAccountInputEvent,
    ): VirtualAccountInputState = when (event) {
        is VirtualAccountInputEvent.Initialized -> currentState.copy(
            isInitialized = true,
            service = event.service,
            subscriberNumber = event.subscriberNumber.filter { it.isDigit() },
        )

        is VirtualAccountInputEvent.SubscriberNumberUpdated -> currentState.copy(
            subscriberNumber = sanitizeSubscriberNumber(
                previous = currentState.subscriberNumber,
                raw = event.value,
                prefix = currentState.service.prefixCode,
            ),
        )

        VirtualAccountInputEvent.InquiryLoading -> currentState.copy(
            isLoading = true,
            errorBottomSheetMessage = null,
        )

        is VirtualAccountInputEvent.InquirySuccess -> currentState.copy(
            isLoading = false,
            inquiry = event.inquiry,
            isDetailSheetVisible = true,
            isSaveChecked = false,
            aliasName = "",
        )

        is VirtualAccountInputEvent.InquiryFailed -> currentState.copy(
            isLoading = false,
            errorBottomSheetMessage = event.message,
        )

        VirtualAccountInputEvent.ErrorSheetDismissed -> currentState.copy(errorBottomSheetMessage = null)
        is VirtualAccountInputEvent.SaveToggled -> currentState.copy(isSaveChecked = event.isChecked)
        is VirtualAccountInputEvent.AliasNameUpdated -> currentState.copy(aliasName = event.alias)
        is VirtualAccountInputEvent.DetailSheetVisibilityChanged ->
            currentState.copy(isDetailSheetVisible = event.isVisible)

        is VirtualAccountInputEvent.GeneralErrorChanged -> currentState.copy(generalError = event.error)
    }

    private fun checkVa() {
        val current = state.value
        if (!current.isFormValid || current.isLoading) return

        sendEvent(VirtualAccountInputEvent.InquiryLoading)
        viewModelScope.launch {
            startMviSuspend(
                onError = { e ->
                    if (e.isVirtualAccountInquiryError()) {
                        sendEvent(VirtualAccountInputEvent.InquiryFailed(e.message ?: DEFAULT_ERROR_MESSAGE))
                    } else {
                        sendEvent(VirtualAccountInputEvent.InquiryFailed(null))
                        e.toGeneralError(retry = VirtualAccountInputIntent.CheckVa)
                            ?.let { sendEvent(VirtualAccountInputEvent.GeneralErrorChanged(it)) }
                    }
                },
            ) {
                val inquiry = inquireVirtualAccountUseCase(
                    serviceCode = current.service.serviceCode,
                    prefixCode = current.service.prefixCode,
                    subscriberNumber = current.subscriberNumber,
                )
                sendEvent(VirtualAccountInputEvent.InquirySuccess(inquiry))
            }
        }
    }

    private fun confirmPayment() {
        val current = state.value
        val inquiry = current.inquiry ?: return
        val alias = current.aliasName.trim().takeIf {
            current.isSaveChecked && current.isSaveAvailable && it.isNotEmpty()
        }
        sendEvent(VirtualAccountInputEvent.DetailSheetVisibilityChanged(false))
        sendEffect(VirtualAccountInputEffect.NavigateToPaymentConfirmation(inquiry, alias))
    }

    /**
     * Hanya angka, tanpa batas panjang. Kalau teks bertambah lebih dari satu karakter sekaligus
     * (paste) dan bagian yang masuk diawali prefix layanan saat ini, prefix itu dibuang.
     */
    private fun sanitizeSubscriberNumber(previous: String, raw: String, prefix: String): String {
        val digits = raw.filter { it.isDigit() }
        if (prefix.isEmpty() || digits.length - previous.length <= 1) return digits

        // Cari bagian yang baru masuk: buang awalan dan akhiran yang sama dengan nilai lama
        var start = 0
        while (start < previous.length && digits[start] == previous[start]) start++
        var end = 0
        while (end < previous.length - start &&
            digits[digits.length - 1 - end] == previous[previous.length - 1 - end]
        ) end++
        val inserted = digits.substring(start, digits.length - end)

        return if (inserted.startsWith(prefix)) digits.removeRange(start, start + prefix.length) else digits
    }

    private companion object {
        const val DEFAULT_ERROR_MESSAGE = "Nomor VA tidak dapat diproses"
    }
}