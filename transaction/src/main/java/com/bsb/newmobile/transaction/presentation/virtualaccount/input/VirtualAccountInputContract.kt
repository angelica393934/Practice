package com.bsb.newmobile.transaction.presentation.virtualaccount.input

import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry

data class VirtualAccountInputService(
    val serviceCode: String = "",
    val serviceName: String = "",
    val logoUrl: String = "",
    val prefixCode: String = "",
    val subscriberNumberMinLength: Int? = null,
    val subscriberNumberMaxLength: Int? = null,
)

data class VirtualAccountInputState(
    val isInitialized: Boolean = false,
    val service: VirtualAccountInputService = VirtualAccountInputService(),
    /** Angka setelah prefix, yang diketik pengguna. Tetap ada saat layanan diganti. */
    val subscriberNumber: String = "",
    val isLoading: Boolean = false,
    /** Kesalahan bisnis dari server (VA tidak ditemukan, dll), tampil di bottom sheet. */
    val errorBottomSheetMessage: String? = null,
    val inquiry: VirtualAccountInquiry? = null,
    val isDetailSheetVisible: Boolean = false,
    val isSaveChecked: Boolean = false,
    val aliasName: String = "",
    val generalError: GeneralError<VirtualAccountInputIntent>? = null,
) {
    val isFormValid: Boolean
        get() = isInitialized && subscriberNumber.isNotEmpty()

    val isSaveAvailable: Boolean
        get() = inquiry?.savedRecipient?.let { !it.isAlreadySaved && it.canSaveMore } ?: false
}

// TODO(va-inquiry-api): disesuikan kode error backend
//  setelah daftar kodenya ada. Sementara semua ApiException 400-499 dianggap kesalahan bisnis.
fun Throwable.isVirtualAccountInquiryError(): Boolean =
    (this as? ApiException)?.httpStatusCode?.let { it in 400..499 } == true

sealed interface VirtualAccountInputIntent {
    data class Initialize(
        val service: VirtualAccountInputService,
        val subscriberNumber: String = "",
    ) : VirtualAccountInputIntent

    data class UpdateSubscriberNumber(val value: String) : VirtualAccountInputIntent
    data object CheckVa : VirtualAccountInputIntent
    data class ToggleSave(val isChecked: Boolean) : VirtualAccountInputIntent
    data class UpdateAliasName(val alias: String) : VirtualAccountInputIntent
    data object DismissDetailSheet : VirtualAccountInputIntent
    data object DismissErrorBottomSheet : VirtualAccountInputIntent
    data object ConfirmPayment : VirtualAccountInputIntent
    data object ClickChangeService : VirtualAccountInputIntent
    data object ClickBack : VirtualAccountInputIntent
    data object DismissGeneralError : VirtualAccountInputIntent
}

sealed interface VirtualAccountInputEvent {
    data class Initialized(
        val service: VirtualAccountInputService,
        val subscriberNumber: String,
    ) : VirtualAccountInputEvent

    data class SubscriberNumberUpdated(val value: String) : VirtualAccountInputEvent
    data object InquiryLoading : VirtualAccountInputEvent
    data class InquirySuccess(val inquiry: VirtualAccountInquiry) : VirtualAccountInputEvent
    data class InquiryFailed(val message: String?) : VirtualAccountInputEvent
    data object ErrorSheetDismissed : VirtualAccountInputEvent
    data class SaveToggled(val isChecked: Boolean) : VirtualAccountInputEvent
    data class AliasNameUpdated(val alias: String) : VirtualAccountInputEvent
    data class DetailSheetVisibilityChanged(val isVisible: Boolean) : VirtualAccountInputEvent
    data class GeneralErrorChanged(val error: GeneralError<VirtualAccountInputIntent>?) :
        VirtualAccountInputEvent
}

sealed interface VirtualAccountInputEffect {
    data object NavigateBack : VirtualAccountInputEffect

    /** Nomor yang sudah diketik dibawa supaya tidak hilang setelah layanan diganti. */
    data class NavigateToChangeService(val subscriberNumber: String) : VirtualAccountInputEffect

    data class NavigateToPaymentConfirmation(
        val inquiry: VirtualAccountInquiry,
        val alias: String?,
    ) : VirtualAccountInputEffect
}