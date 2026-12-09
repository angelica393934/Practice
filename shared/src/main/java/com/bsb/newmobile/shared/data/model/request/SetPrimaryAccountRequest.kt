package com.bsb.newmobile.shared.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SetPrimaryAccountRequest(
    @SerialName("accountNumber")
    val accountNumber: String,
)

