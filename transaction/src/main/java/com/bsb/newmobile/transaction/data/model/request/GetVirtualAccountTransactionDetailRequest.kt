package com.bsb.newmobile.transaction.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GetVirtualAccountTransactionDetailRequest(
    @SerialName("transactionId")
    val transactionId: String,
)
