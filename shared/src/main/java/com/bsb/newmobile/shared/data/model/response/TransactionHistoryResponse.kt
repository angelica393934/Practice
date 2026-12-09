package com.bsb.newmobile.shared.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionHistoryResponse(
    @SerialName("items")
    val items: List<TransferItemResponse> = emptyList(),
    @SerialName("metadata")
    val metadata: TransactionMetadataResponse? = null,
)
