package com.bsb.newmobile.transaction.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VirtualAccountRecentTransactionsResponse(
    @SerialName("items")
    val items: List<VirtualAccountTransactionResponse>? = null,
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
    val billAmount: VirtualAccountAmount? = null,
    @SerialName("adminFee")
    val adminFee: VirtualAccountAmount? = null,
    @SerialName("totalAmount")
    val totalAmount: VirtualAccountAmount? = null,
    @SerialName("currency")
    val currency: String? = null,
    @SerialName("canPayAgain")
    val canPayAgain: Boolean? = null,
)
