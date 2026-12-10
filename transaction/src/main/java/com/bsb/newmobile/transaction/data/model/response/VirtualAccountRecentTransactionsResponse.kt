package com.bsb.newmobile.transaction.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Like the VA list, the transactions sit next to metadata at the top level, so this doesn't use BaseResponse
@Serializable
data class VirtualAccountRecentTransactionsResponse(
    @SerialName("success")
    val success: Boolean? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("data")
    val data: List<VirtualAccountTransactionResponse>? = null,
    @SerialName("metadata")
    val metadata: VirtualAccountListMetadataResponse? = null,
)

@Serializable
data class VirtualAccountTransactionResponse(
    @SerialName("transactionId")
    val transactionId: String? = null,
    @SerialName("transactionStatus")
    val transactionStatus: String? = null,
    @SerialName("transactionTime")
    val transactionTime: String? = null,
    @SerialName("serviceCode")
    val serviceCode: String? = null,
    @SerialName("serviceName")
    val serviceName: String? = null,
    @SerialName("categoryName")
    val categoryName: String? = null,
    @SerialName("logoUrl")
    val logoUrl: String? = null,
    @SerialName("fullVaNumber")
    val fullVaNumber: String? = null,
    @SerialName("customerName")
    val customerName: String? = null,
    @SerialName("billAmount")
    val billAmount: Long? = null,
    @SerialName("adminFee")
    val adminFee: Long? = null,
    @SerialName("totalAmount")
    val totalAmount: Long? = null,
    @SerialName("currency")
    val currency: String? = null,
    @SerialName("canPayAgain")
    val canPayAgain: Boolean? = null,
)
