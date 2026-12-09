package com.bsb.newmobile.transfer.presentation.ack

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.usecase.GetTransferReceiptUseCase
import com.bsb.newmobile.transfer.domain.usecase.SaveRecentRecipientUseCase
import com.bsb.newmobile.transfer.util.TransferAckStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransferAckViewModel @Inject constructor(
    private val getTransferReceiptUseCase: GetTransferReceiptUseCase,
    private val saveRecentRecipientUseCase: SaveRecentRecipientUseCase,
) : BaseMviViewModel<TransferAckIntent, TransferAckEvent, TransferAckState, TransferAckEffect>(TransferAckState()) {

    override fun onIntent(intent: TransferAckIntent) {
        when (intent) {
            is TransferAckIntent.LoadReceipt -> loadReceipt(intent.reference)
            TransferAckIntent.ToggleExpanded -> sendEvent(TransferAckEvent.ExpandedToggled)
            TransferAckIntent.ClickSaveReceipt -> {
                val receipt = state.value.receipt ?: return
                sendEffect(TransferAckEffect.SaveReceipt(receipt))
            }
            TransferAckIntent.ClickShareReceipt -> {
                val receipt = state.value.receipt ?: return
                sendEffect(TransferAckEffect.ShareReceipt(receipt))
            }
            TransferAckIntent.ClickRecheckStatus -> {
                val reference = state.value.reference
                if (reference.isNotBlank()) {
                    loadReceipt(reference)
                }
            }
            TransferAckIntent.ClickBackToHome -> sendEffect(TransferAckEffect.NavigateToHome)
        }
    }

    override fun reduce(currentState: TransferAckState, event: TransferAckEvent): TransferAckState =
        when (event) {
            is TransferAckEvent.ReceiptLoading -> currentState.copy(
                isLoading = true,
                reference = event.reference,
                errorMessage = null,
            )
            is TransferAckEvent.ReceiptLoaded -> currentState.copy(
                isLoading = false,
                receipt = event.receipt,
                errorMessage = null,
            )
            is TransferAckEvent.ReceiptFailed -> currentState.copy(
                isLoading = false,
                errorMessage = event.message,
            )
            TransferAckEvent.ExpandedToggled -> currentState.copy(
                isExpanded = !currentState.isExpanded
            )
        }

    private fun loadReceipt(reference: String) {
        sendEvent(TransferAckEvent.ReceiptLoading(reference))
        viewModelScope.launch {
            startMviSuspend(
                onError = { e ->
                    val errorMsg = e.message ?: "Gagal memuat bukti transfer"
                    sendEvent(TransferAckEvent.ReceiptFailed(errorMsg))
                    //TODO: Adjust Edge Cases Message from Figma.
                    sendEffect(TransferAckEffect.ShowToast(errorMsg))
                },
            ) {
                val receipt = getTransferReceiptUseCase(reference)
                sendEvent(TransferAckEvent.ReceiptLoaded(receipt))
                saveRecentRecipientIfSuccess(receipt)
            }
        }
    }

    private suspend fun saveRecentRecipientIfSuccess(receipt: TransferReceipt) {
        if (TransferAckStatus.from(receipt.status) != TransferAckStatus.SUCCESS) return
        // Saving recent recipient is best-effort, it must not affect the ack screen.
        runCatching { saveRecentRecipientUseCase(receipt) }
    }
}
