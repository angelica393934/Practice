package com.bsb.newmobile.shared.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AccountTransactionsResponse(
    @SerialName("accountNumber")
    val accountNumber: String? = null,
    @SerialName("items")
    val items: List<TransactionItemResponse> = emptyList(),
    @SerialName("metadata")
    val metadata: TransactionMetadataResponse? = null,
)
