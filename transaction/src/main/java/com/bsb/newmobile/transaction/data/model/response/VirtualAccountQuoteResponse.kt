package com.bsb.newmobile.transaction.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VirtualAccountQuoteResponse(
    @SerialName("inquiryId") val inquiryId: String? = null,
    @SerialName("quoteId") val quoteId: String? = null,
    @SerialName("checkoutExpiresAt") val checkoutExpiresAt: String? = null,
    @SerialName("idempotencyKey") val idempotencyKey: String? = null,
    @SerialName("billUnchanged") val billUnchanged: Boolean? = null,
    @SerialName("verifiedSummary") val verifiedSummary: VirtualAccountQuoteSummaryResponse? = null,
)

@Serializable
data class VirtualAccountQuoteSummaryResponse(
    @SerialName("billAmount") val billAmount: VirtualAccountAmount? = null,
    @SerialName("adminFee") val adminFee: VirtualAccountAmount? = null,
    @SerialName("totalAmount") val totalAmount: VirtualAccountAmount? = null,
    @SerialName("sourceAccountNumberMasked") val sourceAccountNumberMasked: String? = null,
)