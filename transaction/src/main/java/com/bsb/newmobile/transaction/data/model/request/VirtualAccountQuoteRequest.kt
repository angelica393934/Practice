package com.bsb.newmobile.transaction.data.model.request

import com.bsb.newmobile.transaction.data.model.response.VirtualAccountAmount
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// TODO(va-quote-api): kontrak dari proposal backend, cek nama field saat API aktif
@Serializable
data class VirtualAccountQuoteRequest(
    @SerialName("inquiryId") val inquiryId: String,
    @SerialName("sourceAccountNumber") val sourceAccountNumber: String,
    @SerialName("expectedBillAmount") val expectedBillAmount: VirtualAccountAmount,
    @SerialName("expectedAdminFee") val expectedAdminFee: VirtualAccountAmount,
    @SerialName("expectedTotalAmount") val expectedTotalAmount: VirtualAccountAmount,
    @SerialName("saveRecipient") val saveRecipient: VirtualAccountQuoteSaveRecipientRequest,
)

@Serializable
data class VirtualAccountQuoteSaveRecipientRequest(
    @SerialName("enabled") val enabled: Boolean,
    @SerialName("alias")
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    val alias: String? = null,
)