package com.bsb.newmobile.authorization.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OtpDataResponse(
    @SerialName("otpRef")
    val otpRef: String? = null,
    @SerialName("maskedPhone")
    val maskedPhone: String? = null,
    @SerialName("expiresIn")
    val expiresIn: Int? = null,
    @SerialName("resendIn")
    val resendIn: Int? = null
)
