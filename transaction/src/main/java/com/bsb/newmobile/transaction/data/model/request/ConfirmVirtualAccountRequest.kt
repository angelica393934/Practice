package com.bsb.newmobile.transaction.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// The idempotencyKey travels as a request header, see TransactionApiClient
@Serializable
data class ConfirmVirtualAccountRequest(
    @SerialName("inquiryId")
    val inquiryId: String,
    @SerialName("quoteId")
    val quoteId: String,
    @SerialName("mpin")
    val mpin: String,
    @SerialName("saveRecipient")
    val saveRecipient: SaveVirtualAccountRecipientRequest? = null,
)

@Serializable
data class SaveVirtualAccountRecipientRequest(
    @SerialName("enabled")
    val enabled: Boolean,
    @SerialName("alias")
    val alias: String,
)
