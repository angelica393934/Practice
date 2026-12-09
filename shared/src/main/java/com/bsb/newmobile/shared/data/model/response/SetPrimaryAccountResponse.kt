package com.bsb.newmobile.shared.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SetPrimaryAccountResponse(
    @SerialName("accountNumber")
    val accountNumber: String? = null,
    @SerialName("isPrimary")
    val isPrimary: Boolean? = null,
)

