package com.bsb.newmobile.transaction.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VirtualAccountInquiryResponse(
    @SerialName("inquiryId") val inquiryId: String? = null,
    @SerialName("inquiryExpiresAt") val inquiryExpiresAt: String? = null,
    @SerialName("billStatus") val billStatus: String? = null,
    @SerialName("recipient") val recipient: VirtualAccountInquiryRecipientResponse? = null,
    @SerialName("billing") val billing: VirtualAccountInquiryBillingResponse? = null,
    @SerialName("amountComparison") val amountComparison: VirtualAccountAmountComparisonResponse? = null,
    @SerialName("additionalInfo") val additionalInfo: List<VirtualAccountAdditionalInfoResponse>? = null,
    @SerialName("savedRecipientState") val savedRecipientState: VirtualAccountSavedRecipientStateResponse? = null,
    @SerialName("dailyLimitInfo") val dailyLimitInfo: VirtualAccountDailyLimitInfoResponse? = null,
)

@Serializable
data class VirtualAccountInquiryRecipientResponse(
    @SerialName("serviceCode") val serviceCode: String? = null,
    @SerialName("serviceName") val serviceName: String? = null,
    @SerialName("categoryId") val categoryId: String? = null,
    @SerialName("categoryName") val categoryName: String? = null,
    @SerialName("fullVaNumber") val fullVaNumber: String? = null,
    @SerialName("prefixCode") val prefixCode: String? = null,
    @SerialName("subscriberNumber") val subscriberNumber: String? = null,
    @SerialName("customerName") val customerName: String? = null,
    @SerialName("billerReference") val billerReference: String? = null,
)

@Serializable
data class VirtualAccountInquiryBillingResponse(
    @SerialName("billingType") val billingType: String? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("billAmount") val billAmount: VirtualAccountAmount? = null,
    @SerialName("adminFee") val adminFee: VirtualAccountAmount? = null,
    @SerialName("totalAmount") val totalAmount: VirtualAccountAmount? = null,
    @SerialName("minAmount") val minAmount: VirtualAccountAmount? = null,
    @SerialName("maxAmount") val maxAmount: VirtualAccountAmount? = null,
    @SerialName("billExpiresAt") val billExpiresAt: String? = null,
    @SerialName("additionalNote") val additionalNote: String? = null,
)

@Serializable
data class VirtualAccountAmountComparisonResponse(
    @SerialName("hasAmountChanged") val hasAmountChanged: Boolean? = null,
    @SerialName("previousBillAmount") val previousBillAmount: VirtualAccountAmount? = null,
    @SerialName("currentBillAmount") val currentBillAmount: VirtualAccountAmount? = null,
)

@Serializable
data class VirtualAccountSavedRecipientStateResponse(
    @SerialName("isAlreadySaved") val isAlreadySaved: Boolean? = null,
    @SerialName("savedRecipientId") val savedRecipientId: String? = null,
    @SerialName("savedAlias") val savedAlias: String? = null,
    @SerialName("currentSavedCount") val currentSavedCount: Int? = null,
    @SerialName("maxSavedLimit") val maxSavedLimit: Int? = null,
    @SerialName("canSaveMore") val canSaveMore: Boolean? = null,
)

@Serializable
data class VirtualAccountDailyLimitInfoResponse(
    @SerialName("dailyLimit") val dailyLimit: VirtualAccountAmount? = null,
    @SerialName("usedToday") val usedToday: VirtualAccountAmount? = null,
    @SerialName("remainingDailyLimit") val remainingDailyLimit: VirtualAccountAmount? = null,
)