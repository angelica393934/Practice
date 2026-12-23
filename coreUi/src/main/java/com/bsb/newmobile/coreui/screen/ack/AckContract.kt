package com.bsb.newmobile.coreui.screen.ack

data class AckState(
    val id: String = "",
    val receipt: AckReceipt? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface AckIntent {
    data class LoadReceipt(val id: String) : AckIntent
    data object ClickSaveReceipt : AckIntent
    data object ClickShareReceipt : AckIntent
    data object ClickPayAgain : AckIntent
    data object ClickRecheckStatus : AckIntent
    data object ClickBackToHome : AckIntent
    data object ClickScheduledList : AckIntent
}

sealed interface AckEvent {
    data class ReceiptLoading(val id: String) : AckEvent
    data class ReceiptLoaded(val receipt: AckReceipt) : AckEvent
    data class ReceiptFailed(val message: String) : AckEvent
}

sealed interface AckEffect {
    data object NavigateToHome : AckEffect
    data object NavigateToScheduledList : AckEffect
    data object NavigateToPayAgain : AckEffect
    data class ShowToast(val message: String) : AckEffect
    data class ShareReceipt(val receipt: AckReceipt) : AckEffect
    data class SaveReceipt(val receipt: AckReceipt) : AckEffect
}
