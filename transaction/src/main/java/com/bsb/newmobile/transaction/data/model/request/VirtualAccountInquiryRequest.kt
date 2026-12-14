package com.bsb.newmobile.transaction.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VirtualAccountInquiryRequest(
    @SerialName("serviceCode")
    val serviceCode: String,
    @SerialName("prefixCode")
    val prefixCode: String,
    @SerialName("subscriberNumber")
    val subscriberNumber: String,
    @SerialName("fullVaNumber")
    val fullVaNumber: String,
    @SerialName("entryPoint")
    val entryPoint: String,
    @SerialName("sourceContext")
    val sourceContext: VirtualAccountInquirySourceContextRequest,
)

@Serializable
data class VirtualAccountInquirySourceContextRequest(
    @SerialName("previousTransactionId")
    val previousTransactionId: String? = null,
    @SerialName("savedRecipientId")
    val savedRecipientId: String? = null,
)