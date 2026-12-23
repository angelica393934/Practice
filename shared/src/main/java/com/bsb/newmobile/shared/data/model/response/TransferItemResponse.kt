package com.bsb.newmobile.shared.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransferItemResponse(
    @SerialName("reference")
    val reference: String,
    @SerialName("transactedAt")
    val transactedAt: String? = null,
    @SerialName("title")
    val title: String? = null,
    @SerialName("transferType")
    val transferType: String? = null,
    @SerialName("amount")
    val amount: String,
    @SerialName("sourceAccountNumber")
    val sourceAccountNumber: String? = null,
    @SerialName("destinationAccountNumber")
    val destinationAccountNumber: String? = null,
    @SerialName("destinationName")
    val destinationName: String? = null,
    @SerialName("status")
    val status: String? = null,
    // TODO(unconfirmed): field name "isRead" on transaction-history items is assumed (U8)
    @SerialName("isRead")
    val isRead: Boolean? = null,
)
