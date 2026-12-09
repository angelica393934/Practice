package com.bsb.newmobile.membership.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateCredentialsDataResponse(
    @SerialName("userId")
    val userId: String? = null
)
