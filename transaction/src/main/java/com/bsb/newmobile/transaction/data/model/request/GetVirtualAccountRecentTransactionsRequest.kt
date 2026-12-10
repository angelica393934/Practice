package com.bsb.newmobile.transaction.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GetVirtualAccountRecentTransactionsRequest(
    @SerialName("limit")
    val limit: Int,
)
