package com.bsb.newmobile.transaction.presentation.virtualaccount.input

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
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
                    sendEvent(
                        VirtualAccountInputEvent.Initialized(
                            service = intent.service,
                            subscriberNumber = intent.subscriberNumber,
                            savedRecipientId = intent.savedRecipientId,
                        )
                    )
                }
            }

            is VirtualAccountInputIntent.UpdateSubscriberNumber ->
                sendEvent(VirtualAccountInputEvent.SubscriberNumberUpdated(intent.value))

            // Coba Lagi memakai jalur yang sama, InquiryLoading otomatis menutup sheet error
            VirtualAccountInputIntent.CheckVa,
            VirtualAccountInputIntent.RetryCheckVa -> checkVa()

            is VirtualAccountInputIntent.ToggleSave ->
                sendEvent(VirtualAccountInputEvent.SaveToggled(intent.isChecked))

            is VirtualAccountInputIntent.UpdateAliasName ->
                sendEvent(VirtualAccountInputEvent.AliasNameUpdated(intent.alias))

            VirtualAccountInputIntent.DismissDetailSheet ->
                sendEvent(VirtualAccountInputEvent.DetailSheetVisibilityChanged(false))

            VirtualAccountInputIntent.DismissInquiryError ->
                sendEvent(VirtualAccountInputEvent.InquiryErrorDismissed)

            VirtualAccountInputIntent.ConfirmPayment -> confirmPayment()

            VirtualAccountInputIntent.ClickChangeService -> sendEffect(
                VirtualAccountInputEffect.NavigateToChangeService(state.value.subscriberNumber)
            )

            VirtualAccountInputIntent.ClickBack -> sendEffect(VirtualAccountInputEffect.NavigateBack)
        }
    }

    override fun reduce(
        currentState: VirtualAccountInputState,
        event: VirtualAccountInputEvent,
    ): VirtualAccountInputState = when (event) {
        is VirtualAccountInputEvent.Initialized -> {
            val sanitized = event.subscriberNumber.filter { it.isDigit() }
            currentState.copy(
                isInitialized = true,
                service = event.service,
                subscriberNumber = sanitized,
                savedRecipientId = event.savedRecipientId?.takeIf {
                    it.isNotBlank() && sanitized.isNotEmpty()
                },
            )
        }

        is VirtualAccountInputEvent.SubscriberNumberUpdated -> {
            val updated = sanitizeSubscriberNumber(
                previous = currentState.subscriberNumber,
                raw = event.value,
                prefix = currentState.service.prefixCode,
            )
            currentState.copy(
                subscriberNumber = updated,
                // Nomor diubah pengguna, jadi ID tersimpan tidak berlaku lagi
                savedRecipientId = currentState.savedRecipientId.takeIf {
                    updated == currentState.subscriberNumber
                },
            )
        }

        VirtualAccountInputEvent.InquiryLoading -> currentState.copy(
            isLoading = true,
            inquiryError = null,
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
            inquiryError = event.error,
        )

        VirtualAccountInputEvent.InquiryErrorDismissed -> currentState.copy(inquiryError = null)
        is VirtualAccountInputEvent.SaveToggled -> currentState.copy(isSaveChecked = event.isChecked)
        is VirtualAccountInputEvent.AliasNameUpdated -> currentState.copy(aliasName = event.alias)
        is VirtualAccountInputEvent.DetailSheetVisibilityChanged ->
            currentState.copy(isDetailSheetVisible = event.isVisible)
    }

    private fun checkVa() {
        val current = state.value
        if (!current.isFormValid || current.isLoading) return

        sendEvent(VirtualAccountInputEvent.InquiryLoading)
        viewModelScope.launch {
            startMviSuspend(
                // toInquiryError() null untuk koneksi terputus: sheet koneksi global yang tampil
                onError = { e -> sendEvent(VirtualAccountInputEvent.InquiryFailed(e.toInquiryError())) },
            ) {
                val inquiry = inquireVirtualAccountUseCase(
                    serviceCode = current.service.serviceCode,
                    prefixCode = current.service.prefixCode,
                    subscriberNumber = current.subscriberNumber,
                    savedRecipientId = current.savedRecipientId,
                )
                // Kedaluwarsa atau sudah dibayar bisa datang sebagai billStatus, bukan error API
                val billError = inquiry.toBillStatusError()
                if (billError != null) {
                    sendEvent(VirtualAccountInputEvent.InquiryFailed(billError))
                } else {
                    sendEvent(VirtualAccountInputEvent.InquirySuccess(inquiry))
                }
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
}