package com.bsb.newmobile.coreui.screen.ack

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import kotlinx.coroutines.launch

/**
 * Shared ACK ViewModel. It is not a Hilt ViewModel itself: each feature subclasses it with
 * `@HiltViewModel` and injects its own [AckStrategy].
 */
open class AckViewModel(
    private val strategy: AckStrategy,
) : BaseMviViewModel<AckIntent, AckEvent, AckState, AckEffect>(AckState()) {

    override fun onIntent(intent: AckIntent) {
        when (intent) {
            is AckIntent.LoadReceipt -> loadReceipt(intent.id)
            AckIntent.ClickSaveReceipt -> {
                val receipt = state.value.receipt ?: return
                sendEffect(AckEffect.SaveReceipt(receipt))
            }
            AckIntent.ClickShareReceipt -> {
                val receipt = state.value.receipt ?: return
                sendEffect(AckEffect.ShareReceipt(receipt))
            }
            AckIntent.ClickRecheckStatus -> {
                val id = state.value.id
                if (id.isNotBlank()) {
                    loadReceipt(id)
                }
            }
            AckIntent.ClickPayAgain -> sendEffect(AckEffect.NavigateToPayAgain)
            AckIntent.ClickBackToHome -> sendEffect(AckEffect.NavigateToHome)
            AckIntent.ClickScheduledList -> sendEffect(AckEffect.NavigateToScheduledList)
        }
    }

    override fun reduce(currentState: AckState, event: AckEvent): AckState =
        when (event) {
            is AckEvent.ReceiptLoading -> currentState.copy(
                isLoading = true,
                id = event.id,
                errorMessage = null,
            )
            is AckEvent.ReceiptLoaded -> currentState.copy(
                isLoading = false,
                receipt = event.receipt,
                errorMessage = null,
            )
            is AckEvent.ReceiptFailed -> currentState.copy(
                isLoading = false,
                errorMessage = event.message,
            )
        }

    private fun loadReceipt(id: String) {
        sendEvent(AckEvent.ReceiptLoading(id))
        viewModelScope.launch {
            startMviSuspend(
                onError = { e ->
                    val errorMsg = e.message ?: DEFAULT_ERROR_MESSAGE
                    sendEvent(AckEvent.ReceiptFailed(errorMsg))
                    // TODO: Adjust Edge Cases Message from Figma.
                    sendEffect(AckEffect.ShowToast(errorMsg))
                },
            ) {
                val receipt = strategy.load(id)
                sendEvent(AckEvent.ReceiptLoaded(receipt))
            }
        }
    }

    private companion object {
        const val DEFAULT_ERROR_MESSAGE = "Gagal memuat bukti transaksi"
    }
}
