package com.bsb.newmobile.membership.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CustomerResponse(
    @SerialName("name")
    val name: String? = null,
    @SerialName("maskedPhone")
    val maskedPhone: String? = null
)
