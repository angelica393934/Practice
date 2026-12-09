package com.bsb.newmobile.membership.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateCredentialsRequest(
    @SerialName("password")
    val password: String
)
