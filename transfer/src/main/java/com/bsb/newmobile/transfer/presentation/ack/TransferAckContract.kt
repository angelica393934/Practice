package com.bsb.newmobile.transfer.presentation.ack

import com.bsb.newmobile.transfer.domain.model.TransferReceipt

data class TransferAckState(
    val reference: String = "",
    val receipt: TransferReceipt? = null,
    val isLoading: Boolean = false,
    val isExpanded: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface TransferAckIntent {
    data class LoadReceipt(val reference: String) : TransferAckIntent
    data object ToggleExpanded : TransferAckIntent
    data object ClickSaveReceipt : TransferAckIntent
    data object ClickShareReceipt : TransferAckIntent
    data object ClickRecheckStatus : TransferAckIntent
    data object ClickBackToHome : TransferAckIntent
}

sealed interface TransferAckEvent {
    data class ReceiptLoading(val reference: String) : TransferAckEvent
    data class ReceiptLoaded(val receipt: TransferReceipt) : TransferAckEvent
    data class ReceiptFailed(val message: String) : TransferAckEvent
    data object ExpandedToggled : TransferAckEvent
}

sealed interface TransferAckEffect {
    data object NavigateToHome : TransferAckEffect
    data class ShowToast(val message: String) : TransferAckEffect
    data class ShareReceipt(val receipt: TransferReceipt) : TransferAckEffect
    data class SaveReceipt(val receipt: TransferReceipt) : TransferAckEffect
}

