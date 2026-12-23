package com.bsb.newmobile.transaction.presentation.virtualaccount.input

import androidx.annotation.StringRes
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.extensions.isConnectionLost
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
import com.bsb.newmobile.transaction.util.constants.VirtualAccountErrorCode
import com.bsb.newmobile.coreui.R as CoreUiR

data class VirtualAccountInputService(
    val serviceCode: String = "",
    val serviceName: String = "",
    val logoUrl: String = "",
    val categoryIconUrl: String = "",
    val prefixCode: String = "",
    val subscriberNumberMinLength: Int? = null,
    val subscriberNumberMaxLength: Int? = null,
)

data class VirtualAccountInputState(
    val isInitialized: Boolean = false,
    val service: VirtualAccountInputService = VirtualAccountInputService(),
    val subscriberNumber: String = "",
    val savedRecipientId: String? = null,
    val isLoading: Boolean = false,
    val inquiryError: VirtualAccountInquiryError? = null,
    val inquiry: VirtualAccountInquiry? = null,
    val isDetailSheetVisible: Boolean = false,
    val isSaveChecked: Boolean = false,
    val aliasName: String = "",
) {
    val isFormValid: Boolean
        get() = isInitialized && subscriberNumber.isNotEmpty()

    val isSaveAvailable: Boolean
        get() = inquiry?.savedRecipient?.let { !it.isAlreadySaved && it.canSaveMore } ?: false
}

enum class VirtualAccountInquiryError(
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
    @param:StringRes val buttonRes: Int,
) {
    NOT_FOUND(
        R.string.title_va_inquiry_not_found,
        R.string.desc_va_inquiry_not_found,
        R.string.action_va_inquiry_understood,
    ),
    BILL_EXPIRED(
        R.string.title_va_bill_expired,
        R.string.desc_va_bill_expired,
        R.string.action_va_ok,
    ),
    BILL_PAID(
        R.string.title_va_bill_paid,
        R.string.desc_va_bill_paid,
        R.string.action_va_ok,
    ),
    UNAVAILABLE(
        R.string.title_va_inquiry_unavailable,
        R.string.desc_va_inquiry_unavailable,
        CoreUiR.string.try_again_button,
    );

    val isRetryable: Boolean get() = this == UNAVAILABLE
}

// TODO(va-inquiry-api): sesuaikan dengan daftar kode error backend yang final
fun Throwable.toInquiryError(): VirtualAccountInquiryError? {
    if (isConnectionLost()) return null
    val api = this as? ApiException ?: return VirtualAccountInquiryError.UNAVAILABLE
    return when {
        api.code.equals(VirtualAccountErrorCode.VA_NOT_FOUND, ignoreCase = true) ->
            VirtualAccountInquiryError.NOT_FOUND
        api.code.equals(VirtualAccountErrorCode.BILL_EXPIRED, ignoreCase = true) ->
            VirtualAccountInquiryError.BILL_EXPIRED
        api.code.equals(VirtualAccountErrorCode.BILL_PAID, ignoreCase = true) ->
            VirtualAccountInquiryError.BILL_PAID
        api.httpStatusCode in 400..499 -> VirtualAccountInquiryError.NOT_FOUND
        else -> VirtualAccountInquiryError.UNAVAILABLE
    }
}

/** Inquiry yang berhasil tapi tagihannya sudah tidak bisa dibayar. */
// TODO(va-inquiry-api): konfirmasi nilai billStatus dari backend
fun VirtualAccountInquiry.toBillStatusError(): VirtualAccountInquiryError? =
    when (billStatus.trim().uppercase()) {
        VirtualAccountErrorCode.BILL_STATUS_EXPIRED -> VirtualAccountInquiryError.BILL_EXPIRED
        VirtualAccountErrorCode.BILL_STATUS_PAID -> VirtualAccountInquiryError.BILL_PAID
        else -> null
    }

sealed interface VirtualAccountInputIntent {
    data class Initialize(
        val service: VirtualAccountInputService,
        val subscriberNumber: String = "",
        val savedRecipientId: String? = null,
    ) : VirtualAccountInputIntent

    data class UpdateSubscriberNumber(val value: String) : VirtualAccountInputIntent
    data object CheckVa : VirtualAccountInputIntent
    data object RetryCheckVa : VirtualAccountInputIntent
    data class ToggleSave(val isChecked: Boolean) : VirtualAccountInputIntent
    data class UpdateAliasName(val alias: String) : VirtualAccountInputIntent
    data object DismissDetailSheet : VirtualAccountInputIntent
    data object DismissInquiryError : VirtualAccountInputIntent
    data object ConfirmPayment : VirtualAccountInputIntent
    data object ClickChangeService : VirtualAccountInputIntent
    data object ClickBack : VirtualAccountInputIntent
}

sealed interface VirtualAccountInputEvent {
    data class Initialized(
        val service: VirtualAccountInputService,
        val subscriberNumber: String,
        val savedRecipientId: String? = null,
    ) : VirtualAccountInputEvent

    data class SubscriberNumberUpdated(val value: String) : VirtualAccountInputEvent
    data object InquiryLoading : VirtualAccountInputEvent
    data class InquirySuccess(val inquiry: VirtualAccountInquiry) : VirtualAccountInputEvent
    data class InquiryFailed(val error: VirtualAccountInquiryError?) : VirtualAccountInputEvent
    data object InquiryErrorDismissed : VirtualAccountInputEvent
    data class SaveToggled(val isChecked: Boolean) : VirtualAccountInputEvent
    data class AliasNameUpdated(val alias: String) : VirtualAccountInputEvent
    data class DetailSheetVisibilityChanged(val isVisible: Boolean) : VirtualAccountInputEvent
}

sealed interface VirtualAccountInputEffect {
    data object NavigateBack : VirtualAccountInputEffect

    data class NavigateToChangeService(val subscriberNumber: String) : VirtualAccountInputEffect

    data class NavigateToPaymentConfirmation(
        val inquiry: VirtualAccountInquiry,
        val alias: String?,
    ) : VirtualAccountInputEffect
}