package com.bsb.newmobile.transfer.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class TransferServicesRequest(
    val transferType: String,
    val bankCode: String
)
