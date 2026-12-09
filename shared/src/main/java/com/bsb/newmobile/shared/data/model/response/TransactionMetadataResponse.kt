package com.bsb.newmobile.shared.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionMetadataResponse(
    @SerialName("limit")
    val limit: Int,
    @SerialName("skip")
    val skip: Int,
    @SerialName("count")
    val count: Int,
)
