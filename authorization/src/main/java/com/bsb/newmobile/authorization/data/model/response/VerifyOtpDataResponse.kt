package com.bsb.newmobile.authorization.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VerifyOtpDataResponse(
    @SerialName("activationToken")
    val activationToken: String? = null,
    @SerialName("expiresIn")
    val expiresIn: Int? = null,
    @SerialName("userId")
    val userId: String? = null
)
