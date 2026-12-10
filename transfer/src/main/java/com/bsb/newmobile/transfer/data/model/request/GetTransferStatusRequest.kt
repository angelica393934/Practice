package com.bsb.newmobile.transfer.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class GetTransferStatusRequest(
    val reference: String
)
