package com.bsb.newmobile.authorization.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RequestActivationOtpRequest(
    @SerialName("phoneNumber")
    val phoneNumber: String
)
